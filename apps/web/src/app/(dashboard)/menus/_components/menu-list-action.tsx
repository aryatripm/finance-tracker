import { Row } from "@tanstack/react-table";
import { useMenus } from "./menu-provider";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuShortcut,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import { Button } from "@/components/ui/button";
import { MoreHorizontal, Pencil, Trash2, UserPen } from "lucide-react";
import { MenuResponse } from "@/lib/features/menu/models/menu-model";
import { PermissionGuard } from "@/components/common/permission-guard";

type MenuListActionProps<MenuResponse> = {
  row: Row<MenuResponse>;
};

export function MenuListAction({ row }: MenuListActionProps<MenuResponse>) {
  const { setOpen, setCurrentRow } = useMenus();

  return (
    <DropdownMenu>
      <DropdownMenuTrigger asChild>
        <Button variant="ghost" className="h-8 w-8 p-0">
          <span className="sr-only">Open menu</span>
          <MoreHorizontal />
        </Button>
      </DropdownMenuTrigger>
      <DropdownMenuContent align="end">
        <DropdownMenuLabel>Actions</DropdownMenuLabel>
        <PermissionGuard module="menus" permission="update">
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
        <PermissionGuard module="menus" permission="delete">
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
  );
}
