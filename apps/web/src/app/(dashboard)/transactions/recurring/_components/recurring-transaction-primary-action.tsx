"use client";

import { PermissionGuard } from "@/components/common/permission-guard";
import { Button } from "@/components/ui/button";
import { Plus } from "lucide-react";
import { useRecurringTransactions } from "./recurring-transaction-provider";

export default function RecurringTransactionsPrimaryAction() {
  const { setOpen } = useRecurringTransactions();

  return (
    <PermissionGuard module="transactions" permission="create">
      <Button onClick={() => setOpen("create")} size="sm">
        <Plus className="mr-2 h-4 w-4" />
        Add Recurring
      </Button>
    </PermissionGuard>
  );
}
