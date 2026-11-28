import { PermissionGuard } from "@/components/common/permission-guard";
import { Button } from "@/components/ui/button";
import { Plus, Upload } from "lucide-react";
import { useTransactions } from "./transaction-provider";

export default function TransactionsPrimaryAction() {
  const { setOpen } = useTransactions();
  return (
    <div className="flex gap-2">
      <Button
        variant="secondary"
        className="space-x-1"
        onClick={() => setOpen("import")}
      >
        <span>Import</span> <Upload size={18} />
      </Button>
      <PermissionGuard module="transactions" permission="create">
        <Button className="space-x-1" onClick={() => setOpen("create")}>
          <span>Create</span> <Plus size={18} />
        </Button>
      </PermissionGuard>
    </div>
  );
}
