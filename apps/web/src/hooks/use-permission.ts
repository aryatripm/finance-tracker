import { useAuthStore } from "@/lib/stores/auth-store";

type Permission = "read" | "create" | "update" | "delete";

/**
 * Hook to check user permissions for a specific module.
 * Reads from the authenticated user's role modules in the auth store.
 *
 * @param moduleName - The module name to check permissions for (case-insensitive)
 * @returns Object with boolean flags for each permission type
 *
 * @example
 * const { canCreate, canUpdate, canDelete } = usePermission("assets");
 */
export function usePermission(moduleName: string) {
  const user = useAuthStore((state) => state.user);

  const moduleDataList = [];
  if (user?.roles && user.roles.length > 0) {
    for (const r of user.roles) {
      const m = r.modules?.find(
        (mod) => mod.name.toLowerCase() === moduleName.toLowerCase()
      );
      if (m) moduleDataList.push(m);
    }
  } else if (user?.role) {
    const m = user.role.modules?.find(
      (mod) => mod.name.toLowerCase() === moduleName.toLowerCase()
    );
    if (m) moduleDataList.push(m);
  }

  const permissionSet = new Set<string>();
  for (const m of moduleDataList) {
    if (m.permissions) {
      m.permissions.forEach((p) => permissionSet.add(p.toLowerCase()));
    }
  }
  const permissions = Array.from(permissionSet);

  return {
    canRead: permissions.includes("read"),
    canCreate: permissions.includes("create"),
    canUpdate: permissions.includes("update"),
    canDelete: permissions.includes("delete"),
    hasPermission: (perm: Permission) => permissions.includes(perm),
  };
}
