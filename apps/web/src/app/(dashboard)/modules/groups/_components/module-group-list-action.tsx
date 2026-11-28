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
import { ModuleGroupResponse } from "@/lib/features/module-group/models/module-group-model";
import { useModuleGroups } from "./module-group-provider";
import { PermissionGuard } from "@/components/common/permission-guard";

type ModuleGroupListActionProps<ModuleGroupResponse> = {
  row: Row<ModuleGroupResponse>;
};

export function ModuleGroupListAction({
  row,
}: ModuleGroupListActionProps<ModuleGroupResponse>) {
  const { setOpen, setCurrentRow } = useModuleGroups();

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
          <PermissionGuard module="modules" permission="update">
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
          <PermissionGuard module="modules" permission="delete">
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
