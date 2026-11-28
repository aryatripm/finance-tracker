import { DataTableBulkActions } from "@/components/common/bulk-action-toolbar";
import { ConfirmDialog } from "@/components/common/confirm-dialog";
import { Button } from "@/components/ui/button";
import {
  Tooltip,
  TooltipContent,
  TooltipTrigger,
} from "@/components/ui/tooltip";
import { Table } from "@tanstack/react-table";
import { Trash2Icon } from "lucide-react";
import { useState } from "react";
import { toast } from "sonner";
import { deleteBulkMenuAction } from "../_actions/menu-action";
import { MenuResponse } from "@/lib/features/menu/models/menu-model";
import { PermissionGuard } from "@/components/common/permission-guard";

type MenuBulkActionProps<MenuResponse> = {
  table: Table<MenuResponse>;
};

export function MenuBulkAction({ table }: MenuBulkActionProps<MenuResponse>) {
  const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);
  const selectedRows = table.getFilteredSelectedRowModel().rows;

  return (
    <>
      <DataTableBulkActions table={table} entityName="menu">
        <PermissionGuard module="menus" permission="delete">
          <Tooltip>
            <TooltipTrigger asChild>
              <Button
                variant="destructive"
                size="icon"
                onClick={() => setShowDeleteConfirm(true)}
                className="size-8"
                aria-label="Delete selected tasks"
                title="Delete selected tasks"
              >
                <Trash2Icon />
                <span className="sr-only">Delete selected tasks</span>
              </Button>
            </TooltipTrigger>
            <TooltipContent>
              <p>Delete selected tasks</p>
            </TooltipContent>
          </Tooltip>
        </PermissionGuard>
      </DataTableBulkActions>

      {selectedRows.length > 0 && (
        <ConfirmDialog
          key="menu-delete"
          title="Delete Menu"
          destructive
          desc="Are you sure you want to delete these menus? This action cannot be undone."
          open={showDeleteConfirm}
          onOpenChange={() => {
            setShowDeleteConfirm(false);
            setTimeout(() => {
              table.resetRowSelection();
            }, 500);
          }}
          handleConfirm={() => {
            deleteBulkMenuAction(selectedRows.map((row) => row.original.id))
              .then(() => {
                setShowDeleteConfirm(false);
                setTimeout(() => {
                  table.resetRowSelection();
                }, 500);

                toast.success("Menu Deleted", {
                  description: `Menus have been deleted.`,
                });
              })
              .catch((error) => {
                toast.error("Menu Delete Failed", {
                  description:
                    error instanceof Error ? error.message : "Unknown error",
                });
              });
          }}
          confirmText="Delete"
          className="max-w-md"
        />
      )}
    </>
  );
}
