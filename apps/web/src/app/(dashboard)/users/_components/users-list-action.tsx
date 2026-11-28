import { Row } from "@tanstack/react-table";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuShortcut,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import { Button } from "@/components/ui/button";
import {
  Info,
  Menu,
  MoreHorizontal,
  Pencil,
  Trash2,
  UserPen,
} from "lucide-react";
import { RoleResponse } from "@/lib/features/role/models/role-model";
import { ModuleResponse } from "@/lib/features/module/models/module-model";
import { useUsers } from "./users-provider";
import { UserResponse } from "@/lib/features/user/models/user-model";
import { PermissionGuard } from "@/components/common/permission-guard";

type UsersListActionProps<UserResponse> = {
  row: Row<UserResponse>;
};

export function UsersListAction({ row }: UsersListActionProps<UserResponse>) {
  const { setOpen, setCurrentRow } = useUsers();

  return (
    <div className="flex items-center gap-2">
      <DropdownMenu>
        <DropdownMenuTrigger asChild>
          <Button variant="ghost" className="h-8 w-8 p-0">
            <span className="sr-only">Open menu</span>
            <MoreHorizontal />
          </Button>
        </DropdownMenuTrigger>
        <DropdownMenuContent align="end">
          <DropdownMenuLabel>Actions</DropdownMenuLabel>
          <PermissionGuard module="users" permission="update">
            <DropdownMenuItem
              onClick={() => {
                setCurrentRow(row.original);
                setOpen("update");
              }}
            >
              Edit
              <DropdownMenuShortcut>
                <Pencil size={16} />
              </DropdownMenuShortcut>
            </DropdownMenuItem>
          </PermissionGuard>
          <PermissionGuard module="users" permission="delete">
            <DropdownMenuItem
              variant="destructive"
              onClick={() => {
                setCurrentRow(row.original);
                setOpen("delete");
              }}
            >
              Delete
              <DropdownMenuShortcut>
                <Trash2 size={16} />
              </DropdownMenuShortcut>
            </DropdownMenuItem>
          </PermissionGuard>
        </DropdownMenuContent>
      </DropdownMenu>
    </div>
  );
}
