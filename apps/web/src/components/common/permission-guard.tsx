"use client";

import { usePermission } from "@/hooks/use-permission";
import { ReactNode } from "react";

type Permission = "read" | "create" | "update" | "delete";

interface PermissionGuardProps {
  /** The module name to check permissions for (case-insensitive) */
  module: string;
  /** Single permission or array of permissions to check */
  permission: Permission | Permission[];
  children: ReactNode;
  /** If true, all permissions must be met. Default: false (any one is sufficient) */
  requireAll?: boolean;
}

/**
 * Declarative wrapper component that hides its children
 * if the current user lacks the specified permission(s).
 *
 * @example
 * <PermissionGuard module="assets" permission="create">
 *   <Button>Create Asset</Button>
 * </PermissionGuard>
 *
 * @example
 * <PermissionGuard module="transactions" permission={["update", "delete"]} requireAll>
 *   <Button>Manage</Button>
 * </PermissionGuard>
 */
export function PermissionGuard({
  module,
  permission,
  children,
  requireAll = false,
}: PermissionGuardProps) {
  const { hasPermission } = usePermission(module);
  const permissions = Array.isArray(permission) ? permission : [permission];

  const hasAccess = requireAll
    ? permissions.every(hasPermission)
    : permissions.some(hasPermission);

  if (!hasAccess) return null;

  return <>{children}</>;
}
