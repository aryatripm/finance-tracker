import { PermissionGuard } from "@/components/common/permission-guard";
import { Button } from "@/components/ui/button";
import { Plus } from "lucide-react";
import { useTransactionCategory } from "./transaction-category-provider";

export default function TransactionCategoryPrimaryAction() {
  const { setOpen } = useTransactionCategory();
  return (
    <div className="flex gap-2">
      <PermissionGuard module="transactions" permission="create">
        <Button className="space-x-1" onClick={() => setOpen("create")}>
          <span>Create</span> <Plus size={18} />
        </Button>
      </PermissionGuard>
    </div>
  );
}
