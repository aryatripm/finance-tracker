import { DataTableBulkActions } from "@/components/common/bulk-action-toolbar";
import { PermissionGuard } from "@/components/common/permission-guard";
import { ConfirmDialog } from "@/components/common/confirm-dialog";
import { Button } from "@/components/ui/button";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import { Tooltip, TooltipContent, TooltipTrigger } from "@/components/ui/tooltip";
import { TransactionResponse } from "@/lib/features/transaction/models/transaction-model";
import { Table } from "@tanstack/react-table";
import { CircleArrowUp, Trash2Icon } from "lucide-react";
import { useState } from "react";
import { toast } from "sonner";
import { updateBulkTransactionCategoryAction } from "../_actions/transaction-action";
import { TransactionCategoryResponse } from "@/lib/features/transaction/models/transaction-category-model";

type TransactionBulkActionProps<TransactionResponse> = {
  table: Table<TransactionResponse>;
  categories: Array<TransactionCategoryResponse>;
  refetch: () => void;
};

export function TransactionBulkAction({
  table,
  categories,
  refetch,
}: TransactionBulkActionProps<TransactionResponse>) {
  const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);
  const selectedRows = table.getFilteredSelectedRowModel().rows;

  const handleBulkCategoryChange = (category: TransactionCategoryResponse) => {
    const selectedTransactions = selectedRows.map((row) => row.original as TransactionResponse);
    toast.promise(
      updateBulkTransactionCategoryAction(
        selectedTransactions.map((t) => t.id),
        category.id,
      ),
      {
        loading: "Updating category...",
        success: () => {
          table.resetRowSelection();
          refetch();
          return `Category updated to "${category.name}" for ${selectedTransactions.length} transaction${selectedTransactions.length > 1 ? "s" : ""}.`;
        },
        error: "Error",
      },
    );
    table.resetRowSelection();
  };

  return (
    <>
      <DataTableBulkActions table={table} entityName="transaction">
        <DropdownMenu>
          <Tooltip>
            <TooltipTrigger asChild>
              <DropdownMenuTrigger asChild>
                <Button
                  variant="outline"
                  size="icon"
                  className="size-8"
                  aria-label="Update Category"
                  title="Update Category"
                >
                  <CircleArrowUp />
                  <span className="sr-only">Update Category</span>
                </Button>
              </DropdownMenuTrigger>
            </TooltipTrigger>
            <TooltipContent>
              <p>Update Category</p>
            </TooltipContent>
          </Tooltip>
          <DropdownMenuContent sideOffset={14}>
            {categories.map((category) => (
              <DropdownMenuItem
                key={category.id}
                defaultValue={category.id}
                onClick={() => handleBulkCategoryChange(category)}
              >
                {category.name}
              </DropdownMenuItem>
            ))}
          </DropdownMenuContent>
        </DropdownMenu>

        <PermissionGuard module="transactions" permission="delete">
          <Tooltip>
            <TooltipTrigger asChild>
              <Button
                variant="destructive"
                size="icon"
                onClick={() => setShowDeleteConfirm(true)}
                className="size-8"
                aria-label="Delete selected transactions"
                title="Delete selected transactions"
              >
                <Trash2Icon />
                <span className="sr-only">Delete selected transactions</span>
              </Button>
            </TooltipTrigger>
            <TooltipContent>
              <p>Delete selected transactions</p>
            </TooltipContent>
          </Tooltip>
        </PermissionGuard>
      </DataTableBulkActions>

      {selectedRows.length > 0 && (
        <ConfirmDialog
          key="transaction-delete"
          title="Delete Transactions"
          destructive
          desc="Are you sure you want to delete these transactions? This action cannot be undone."
          open={showDeleteConfirm}
          onOpenChange={() => {
            setShowDeleteConfirm(false);
            setTimeout(() => {
              table.resetRowSelection();
            }, 500);
          }}
          handleConfirm={() => {
            // deleteBulkMenuAction(selectedRows.map((row) => row.original.id))
            //   .then(() => {
            //     setShowDeleteConfirm(false);
            //     setTimeout(() => {
            //       table.resetRowSelection();
            //     }, 500);
            //     toast.success("Menu Deleted", {
            //       description: `Menus have been deleted.`,
            //     });
            //   })
            //   .catch((error) => {
            //     toast.error("Menu Delete Failed", {
            //       description:
            //         error instanceof Error ? error.message : "Unknown error",
            //     });
            //   });
          }}
          confirmText="Delete"
          className="max-w-md"
        />
      )}
    </>
  );
}
