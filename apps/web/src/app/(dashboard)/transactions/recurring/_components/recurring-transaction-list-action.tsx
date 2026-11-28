"use client";

import { PermissionGuard } from "@/components/common/permission-guard";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import { Button } from "@/components/ui/button";
import { MoreHorizontal, Pencil, Trash2, LinkIcon } from "lucide-react";
import { Row } from "@tanstack/react-table";
import { TransactionRecurringResponse } from "@/lib/features/transaction/models/transaction-recurring-model";
import { useRecurringTransactions } from "./recurring-transaction-provider";

interface RecurringTransactionListActionProps {
  row: Row<TransactionRecurringResponse>;
}

export function RecurringTransactionListAction({ row }: RecurringTransactionListActionProps) {
  const { setOpen, setCurrentRow } = useRecurringTransactions();
  const recurring = row.original;

  const handleEdit = () => {
    setCurrentRow(recurring);
    setOpen("edit");
  };

  const handleDelete = () => {
    setCurrentRow(recurring);
    setOpen("delete");
  };

  return (
    <DropdownMenu>
      <DropdownMenuTrigger asChild>
        <Button variant="ghost" className="h-8 w-8 p-0">
          <span className="sr-only">Open menu</span>
          <MoreHorizontal className="h-4 w-4" />
        </Button>
      </DropdownMenuTrigger>
      <DropdownMenuContent align="end">
        <PermissionGuard module="transactions" permission="update">
          <DropdownMenuItem onClick={handleEdit}>
            <Pencil className="mr-2 h-4 w-4" />
            Edit
          </DropdownMenuItem>
        </PermissionGuard>
        <PermissionGuard module="transactions" permission="delete">
          <DropdownMenuItem onClick={handleDelete} variant="destructive">
            <Trash2 className="mr-2 h-4 w-4" />
            Delete
          </DropdownMenuItem>
        </PermissionGuard>
      </DropdownMenuContent>
    </DropdownMenu>
  );
}
