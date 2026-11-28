"use client";

import AppBreadcrumb from "@/components/common/app-breadcrumb";
import AppSidebar from "@/components/common/app-sidebar";
import { Separator } from "@/components/ui/separator";
import {
  SidebarInset,
  SidebarProvider,
  SidebarTrigger,
} from "@/components/ui/sidebar";
import { ReactNode, useEffect, useMemo } from "react";
import { loadMenu, loadUserInfo, loadPinnedProjects } from "./_actions/sidebar-action";
import { logoutAction } from "../(auth)/_actions/auth-action";
import { useQuery } from "@tanstack/react-query";
import { usePathname, useRouter } from "next/navigation";
import { ThemeSwitch } from "@/components/common/theme-switch";
import { useAuthStore } from "@/lib/stores/auth-store";

import { SidebarResponse, MenuResponse } from "@/lib/features/menu/models/menu-model";

export default function DashboardLayout({ children }: { children: ReactNode }) {
  const menus = useQuery({
    queryKey: ["menus"],
    queryFn: loadMenu,
  });

  const projects = useQuery({
    queryKey: ["projects"],
    queryFn: loadPinnedProjects,
  });

  const { data: users } = useQuery({
    queryKey: ["users"],
    queryFn: async () => {
      try {
        const { data, status } = await loadUserInfo();

        if (status !== "success") {
          return null;
        }

        return data;
      } catch (err) {
        return null;
      }
    },
  });

  useEffect(() => {
    useAuthStore.getState().setUser(users);
  }, [users]);

  const pathname = usePathname();
  const router = useRouter();

  useEffect(() => {
    if (menus.isSuccess && (!menus.data?.data || menus.data.data.length === 0)) {
      router.replace("/403");
    }
  }, [menus.isSuccess, menus.data?.data, router]);

  const normalizePath = (p?: string | null) => {
    if (!p) return "";
    let np = p.replace(/\/$/, ""); // remove trailing slash
    if (np && !np.startsWith("/")) np = "/" + np; // ensure leading slash
    return np;
  };

  const moduleGroups = useMemo<SidebarResponse[]>(
    () => menus?.data?.data || [],
    [menus?.data?.data]
  );

  const activeModuleGroup = useMemo<SidebarResponse | null>(() => {
    if (!moduleGroups.length) return null;

    // Find group where the current pathname matches its dashboardUrl or one of its menus' paths
    for (const group of moduleGroups) {
      const groupUrl = normalizePath(group.dashboardUrl);
      if (groupUrl && (pathname === groupUrl || pathname.startsWith(`${groupUrl}/`))) {
        return group;
      }

      const hasMatchingMenu = group.menus?.some((m: MenuResponse) => {
        const p = normalizePath(m.path);
        if (p && (pathname === p || pathname.startsWith(`${p}/`))) return true;

        return m.children?.some((c: MenuResponse) => {
          const cp = normalizePath(c.path);
          return cp && (pathname === cp || pathname.startsWith(`${cp}/`));
        });
      });

      if (hasMatchingMenu) return group;
    }

    // Default to the first one if no match
    return moduleGroups[0];
  }, [moduleGroups, pathname]);

  const activeMenus = useMemo<MenuResponse[]>(
    () => activeModuleGroup?.menus || [],
    [activeModuleGroup]
  );

  return (
    <SidebarProvider>
      <AppSidebar
        data={{
          teams: moduleGroups.map((group) => ({
            id: group.id,
            name: group.name,
            icon: group.icon || "Folder",
            dashboardUrl: group.dashboardUrl || group.menus?.[0]?.path || "#",
          })),
          activeTeam: activeModuleGroup
            ? {
                id: activeModuleGroup.id,
                name: activeModuleGroup.name,
                icon: activeModuleGroup.icon || "Folder",
                dashboardUrl:
                  activeModuleGroup.dashboardUrl ||
                  activeModuleGroup.menus?.[0]?.path ||
                  "#",
              }
            : undefined,
          navMain: activeMenus.map((menu) => {
            const mPath = normalizePath(menu.path);
            return {
              title: menu.name,
              url: menu.path || "#",
              icon: menu.icon || "Circle",
              isActive:
                (mPath && (pathname === mPath || pathname.startsWith(`${mPath}/`))) ||
                menu.children?.some((child) => {
                  const cPath = normalizePath(child.path);
                  return cPath && (pathname === cPath || pathname.startsWith(`${cPath}/`));
                }),
              items: menu.children?.map((child) => {
                const cPath = normalizePath(child.path);
                return {
                  title: child.name,
                  url: child.path || "#",
                  isActive: cPath && pathname === cPath,
                };
              }),
            };
          }),
          projects: projects?.data?.data || [],
          navSecondary: [
            {
              title: "Privacy Policy",
              url: "/privacy-policy",
              icon: "ShieldCheck",
            },
            {
              title: "Terms & Conditions",
              url: "/terms-conditions",
              icon: "FileText",
            },
            {
              title: "Landing Page",
              url: "/",
              icon: "Globe",
            },
          ],
          isNavMainLoading: menus.isLoading,
          isProjectsLoading: projects.isLoading,
        }}
        onLogoutAction={logoutAction}
      />
      <SidebarInset>
        <header className="flex h-16 shrink-0 items-center gap-2">
          <div className="flex items-center gap-2 px-4">
            <SidebarTrigger className="-ml-1" />
            <Separator
              orientation="vertical"
              className="mr-2 data-[orientation=vertical]:h-4"
            />
            <AppBreadcrumb />
          </div>
          <div className="ms-auto px-4">
            <ThemeSwitch />
          </div>
        </header>
        <main className="p-4 pt-0 flex flex-1 flex-col gap-4 sm:gap-6">
          {children}
        </main>
      </SidebarInset>
    </SidebarProvider>
  );
}
