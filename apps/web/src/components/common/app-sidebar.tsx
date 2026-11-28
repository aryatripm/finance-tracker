"use client";

import {
  ArrowUp,
  BadgeCheck,
  ChevronRight,
  ChevronsUpDown,
  Circle,
  Command,
  Folder,
  LogOut,
  LucideIcon,
  MoreHorizontal,
  Share,
  Trash2,
} from "lucide-react";
import * as LucideIcons from "lucide-react";
import {
  Sidebar,
  SidebarContent,
  SidebarFooter,
  SidebarGroup,
  SidebarGroupContent,
  SidebarGroupLabel,
  SidebarHeader,
  SidebarMenu,
  SidebarMenuAction,
  SidebarMenuButton,
  SidebarMenuItem,
  SidebarMenuSub,
  SidebarMenuSubButton,
  SidebarMenuSubItem,
  useSidebar,
} from "../ui/sidebar";
import { Collapsible, CollapsibleContent, CollapsibleTrigger } from "../ui/collapsible";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuGroup,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "../ui/dropdown-menu";
import { Avatar, AvatarFallback, AvatarImage } from "../ui/avatar";
import { useAuthStore } from "@/lib/stores/auth-store";
import { Skeleton } from "../ui/skeleton";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { BASE_URL } from "@/lib/constants/route";

const buildHref = (url?: string) => {
  if (!url) return "#";
  if (/^https?:\/\//.test(url)) return url;
  if (url.startsWith("#")) return url;
  return url.startsWith("/") ? url : `/${url}`;
};

export default function AppSidebar({
  data,
  onLogoutAction,
  ...props
}: {
  data: {
    isNavMainLoading?: boolean;
    isNavSecondaryLoading?: boolean;
    isProjectsLoading?: boolean;
    teams?: Array<{
      id: number;
      name: string;
      icon: string;
      dashboardUrl: string;
    }>;
    activeTeam?: {
      id: number;
      name: string;
      icon: string;
      dashboardUrl: string;
    };
    navMain:
      | Array<{
          title: string;
          url: string;
          icon: string;
          isActive: boolean;
          items: {
            title: string;
            url: string;
            isActive: boolean;
          }[];
        }>
      | [];
    navSecondary?:
      | {
          title: string;
          url: string;
          icon: string;
        }[]
      | [];
    projects?:
      | {
          name: string;
          url: string;
          icon: string;
        }[]
      | [];
  };
  onLogoutAction?: () => void;
  props?: React.ComponentProps<typeof Sidebar>;
}) {
  return (
    <Sidebar collapsible="icon" variant="inset" {...props}>
      <SidebarHeader>
        {data.teams && data.activeTeam ? (
          <TeamSwitcher teams={data.teams} activeTeam={data.activeTeam} />
        ) : (
          <SidebarMenu>
            <SidebarMenuItem>
              <SidebarMenuButton size="lg" asChild>
                <Link href="/dashboard">
                  <div className="bg-sidebar-primary text-sidebar-primary-foreground flex aspect-square size-8 items-center justify-center rounded-lg">
                    <Command className="size-4" />
                  </div>
                  <div className="grid flex-1 text-left text-sm leading-tight">
                    <span className="truncate font-medium">Finance Tracker</span>
                    <span className="truncate text-xs">Dashboard</span>
                  </div>
                </Link>
              </SidebarMenuButton>
            </SidebarMenuItem>
          </SidebarMenu>
        )}
      </SidebarHeader>
      <SidebarContent>
        <NavMain
          items={data?.navMain?.map((item) => ({
            ...item,
            icon: (LucideIcons as any)[item.icon] || Circle,
          }))}
          isLoading={data.isNavMainLoading}
        />
        {data.projects && (
          <NavProjects
            projects={data.projects.map((project) => ({
              ...project,
              icon: (LucideIcons as any)[project.icon] || Circle,
            }))}
            isLoading={data.isProjectsLoading}
          />
        )}
        {data.navSecondary && (
          <NavSecondary
            items={data.navSecondary.map((item) => ({
              ...item,
              icon: (LucideIcons as any)[item.icon] || Circle,
            }))}
            className="mt-auto"
            isLoading={data.isNavSecondaryLoading}
          />
        )}
      </SidebarContent>
      <SidebarFooter>
        <NavUser onLogoutAction={onLogoutAction} />
      </SidebarFooter>
    </Sidebar>
  );
}

export function NavMain({
  items,
  isLoading,
}: {
  items:
    | {
        title: string;
        url: string;
        icon: LucideIcon;
        isActive?: boolean;
        items?: {
          title: string;
          url: string;
          isActive: boolean;
        }[];
      }[]
    | [];
  isLoading?: boolean;
}) {
  return (
    <SidebarGroup>
      <SidebarGroupLabel>Main Menu</SidebarGroupLabel>
      <SidebarMenu>
        {isLoading && (
          <div className="space-y-2 p-2">
            <Skeleton className="h-8 w-full rounded-md" />
            <Skeleton className="h-8 w-full rounded-md" />
            <Skeleton className="h-8 w-full rounded-md" />
          </div>
        )}
        {items?.map((item) => (
          <Collapsible key={item.title} asChild defaultOpen={item.isActive}>
            <SidebarMenuItem>
              <SidebarMenuButton asChild tooltip={item.title}>
                <Link href={buildHref(item.url)}>
                  <item.icon />
                  <span>{item.title}</span>
                </Link>
              </SidebarMenuButton>
              {item.items?.length ? (
                <>
                  <CollapsibleTrigger asChild>
                    <SidebarMenuAction className="data-[state=open]:rotate-90">
                      <ChevronRight />
                      <span className="sr-only">Toggle</span>
                    </SidebarMenuAction>
                  </CollapsibleTrigger>
                  <CollapsibleContent>
                    <SidebarMenuSub>
                      {item.items?.map((subItem) => (
                        <SidebarMenuSubItem key={subItem.title}>
                          <SidebarMenuSubButton asChild isActive={subItem.isActive}>
                            <Link href={buildHref(subItem.url)}>
                              <span>{subItem.title}</span>
                            </Link>
                          </SidebarMenuSubButton>
                        </SidebarMenuSubItem>
                      ))}
                    </SidebarMenuSub>
                  </CollapsibleContent>
                </>
              ) : null}
            </SidebarMenuItem>
          </Collapsible>
        ))}
      </SidebarMenu>
    </SidebarGroup>
  );
}

export function NavProjects({
  projects,
  isLoading,
}: {
  projects: {
    name: string;
    url: string;
    icon: LucideIcon;
  }[];
  isLoading?: boolean;
}) {
  const { isMobile } = useSidebar();

  return (
    <SidebarGroup className="group-data-[collapsible=icon]:hidden">
      <SidebarGroupLabel>Projects</SidebarGroupLabel>
      <SidebarMenu>
        {isLoading && (
          <div className="space-y-2 p-2">
            <Skeleton className="h-8 w-full rounded-md" />
            <Skeleton className="h-8 w-full rounded-md" />
            <Skeleton className="h-8 w-full rounded-md" />
          </div>
        )}
        {projects?.map((item) => (
          <SidebarMenuItem key={item.name}>
            <SidebarMenuButton asChild>
              <Link href={buildHref(item.url)}>
                <item.icon />
                <span>{item.name}</span>
              </Link>
            </SidebarMenuButton>
            <DropdownMenu>
              <DropdownMenuTrigger asChild>
                <SidebarMenuAction showOnHover>
                  <MoreHorizontal />
                  <span className="sr-only">More</span>
                </SidebarMenuAction>
              </DropdownMenuTrigger>
              <DropdownMenuContent
                className="w-48"
                side={isMobile ? "bottom" : "right"}
                align={isMobile ? "end" : "start"}
              >
                <DropdownMenuItem>
                  <Folder className="text-muted-foreground" />
                  <span>View Project</span>
                </DropdownMenuItem>
                <DropdownMenuItem>
                  <Share className="text-muted-foreground" />
                  <span>Share Project</span>
                </DropdownMenuItem>
                <DropdownMenuSeparator />
                <DropdownMenuItem>
                  <Trash2 className="text-muted-foreground" />
                  <span>Delete Project</span>
                </DropdownMenuItem>
              </DropdownMenuContent>
            </DropdownMenu>
          </SidebarMenuItem>
        ))}
        <SidebarMenuItem>
          <SidebarMenuButton>
            <MoreHorizontal />
            <span>Coming Soon</span>
          </SidebarMenuButton>
        </SidebarMenuItem>
      </SidebarMenu>
    </SidebarGroup>
  );
}

export function NavSecondary({
  items,
  isLoading,
  ...props
}: {
  items: {
    title: string;
    url: string;
    icon: LucideIcon;
  }[];
  isLoading?: boolean;
} & React.ComponentPropsWithoutRef<typeof SidebarGroup>) {
  return (
    <SidebarGroup {...props}>
      <SidebarGroupContent>
        <SidebarMenu>
          {isLoading && (
            <div className="space-y-2 p-2">
              <Skeleton className="h-8 w-full rounded-md" />
              <Skeleton className="h-8 w-full rounded-md" />
            </div>
          )}
          {items?.map((item) => (
            <SidebarMenuItem key={item.title}>
              <SidebarMenuButton asChild size="sm" tooltip={item.title}>
                <Link href={buildHref(item.url)}>
                  <item.icon />
                  <span>{item.title}</span>
                </Link>
              </SidebarMenuButton>
            </SidebarMenuItem>
          ))}
        </SidebarMenu>
      </SidebarGroupContent>
    </SidebarGroup>
  );
}

export function NavUser({ onLogoutAction }: { onLogoutAction: () => void }) {
  const { isMobile } = useSidebar();
  const user = useAuthStore((state) => state.user);

  return (
    <SidebarMenu>
      <SidebarMenuItem>
        <DropdownMenu>
          <DropdownMenuTrigger asChild>
            <SidebarMenuButton
              size="lg"
              className="data-[state=open]:bg-sidebar-accent data-[state=open]:text-sidebar-accent-foreground"
            >
              {user ? (
                <Avatar className="h-8 w-8 rounded-lg">
                  <AvatarImage src={user.username} alt={user.username} />
                  <AvatarFallback className="rounded-lg">{user.username.charAt(0)}</AvatarFallback>
                </Avatar>
              ) : (
                <Skeleton className="h-8 w-8 rounded-lg" />
              )}
              <div className="grid flex-1 text-left text-sm leading-tight">
                {user ? (
                  <>
                    <span className="truncate font-medium">{user.username}</span>
                    <span className="truncate text-xs">{user.email}</span>
                  </>
                ) : (
                  <div className="space-y-1">
                    <Skeleton className="h-3 w-full" />
                    <Skeleton className="h-3 w-full" />
                  </div>
                )}
              </div>
              <ChevronsUpDown className="ml-auto size-4" />
            </SidebarMenuButton>
          </DropdownMenuTrigger>
          <DropdownMenuContent
            className="w-(--radix-dropdown-menu-trigger-width) min-w-56 rounded-lg"
            side={isMobile ? "bottom" : "right"}
            align="end"
            sideOffset={4}
          >
            <DropdownMenuLabel className="p-0 font-normal">
              <div className="flex items-center gap-2 px-1 py-1.5 text-left text-sm">
                {user ? (
                  <Avatar className="h-8 w-8 rounded-lg">
                    <AvatarImage src={user.username} alt={user.username} />
                    <AvatarFallback className="rounded-lg">
                      {user.username.charAt(0)}
                    </AvatarFallback>
                  </Avatar>
                ) : (
                  <Skeleton className="h-8 w-8 rounded-lg" />
                )}
                <div className="grid flex-1 text-left text-sm leading-tight">
                  {user ? (
                    <>
                      <span className="truncate font-medium">{user.username}</span>
                      <span className="truncate text-xs">{user.email}</span>
                    </>
                  ) : (
                    <>
                      <Skeleton className="h-4 w-[200px]" />
                      <Skeleton className="h-4 w-[250px]" />
                    </>
                  )}
                </div>
              </div>
            </DropdownMenuLabel>
            <DropdownMenuSeparator />
            <DropdownMenuGroup>
              <DropdownMenuItem asChild>
                <Link href={buildHref("/account")} className="flex items-center gap-2">
                  <BadgeCheck />
                  <span>Account</span>
                </Link>
              </DropdownMenuItem>
            </DropdownMenuGroup>
            <DropdownMenuSeparator />
            <DropdownMenuItem onClick={onLogoutAction}>
              <LogOut />
              Log out
            </DropdownMenuItem>
          </DropdownMenuContent>
        </DropdownMenu>
      </SidebarMenuItem>
    </SidebarMenu>
  );
}

export function TeamSwitcher({
  teams,
  activeTeam,
}: {
  teams: {
    id: number;
    name: string;
    icon: string;
    dashboardUrl: string;
  }[];
  activeTeam?: {
    id: number;
    name: string;
    icon: string;
    dashboardUrl: string;
  };
}) {
  const { isMobile } = useSidebar();
  const ActiveIcon = activeTeam ? ((LucideIcons as any)[activeTeam.icon] || Circle) : Circle;

  return (
    <SidebarMenu>
      <SidebarMenuItem>
        <DropdownMenu>
          <DropdownMenuTrigger asChild>
            <SidebarMenuButton
              size="lg"
              className="data-[state=open]:bg-sidebar-accent data-[state=open]:text-sidebar-accent-foreground"
            >
              <div className="flex aspect-square size-8 items-center justify-center rounded-lg bg-sidebar-primary text-sidebar-primary-foreground">
                <ActiveIcon className="size-4" />
              </div>
              <div className="grid flex-1 text-left text-sm leading-tight">
                <span className="truncate font-semibold">
                  {activeTeam ? activeTeam.name : "Select Module"}
                </span>
                <span className="truncate text-xs">Free Tier</span>
              </div>
              <ChevronsUpDown className="ml-auto" />
            </SidebarMenuButton>
          </DropdownMenuTrigger>
          <DropdownMenuContent
            className="w-(--radix-dropdown-menu-trigger-width) min-w-56 rounded-lg"
            align="start"
            side={isMobile ? "bottom" : "right"}
            sideOffset={4}
          >
            <DropdownMenuLabel className="text-xs text-muted-foreground">
              Applications
            </DropdownMenuLabel>
            {teams.map((team) => {
              const Icon = (LucideIcons as any)[team.icon] || Circle;
              return (
                <DropdownMenuItem key={team.id} asChild className="gap-2 p-2">
                  <Link href={buildHref(team.dashboardUrl)}>
                    <div className="flex size-6 items-center justify-center rounded-sm border">
                      <Icon className="size-4 shrink-0" />
                    </div>
                    {team.name}
                  </Link>
                </DropdownMenuItem>
              );
            })}
            <DropdownMenuSeparator />
            <DropdownMenuItem className="gap-2 p-2">
              <div className="flex size-6 items-center justify-center rounded-md border bg-transparent">
                <ArrowUp className="size-4" />
              </div>
              <div className="font-medium text-muted-foreground">Upgrade Tier</div>
            </DropdownMenuItem>
          </DropdownMenuContent>
        </DropdownMenu>
      </SidebarMenuItem>
    </SidebarMenu>
  );
}
