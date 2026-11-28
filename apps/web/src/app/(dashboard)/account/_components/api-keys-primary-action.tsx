import { Button } from "@/components/ui/button";
import { Plus } from "lucide-react";
import { useApiKeys } from "./api-keys-provider";
import { PermissionGuard } from "@/components/common/permission-guard";

export default function ApiKeysPrimaryAction() {
  const { setOpen } = useApiKeys();
  return (
    <div className="flex gap-2">
      <PermissionGuard module="account" permission="create">
        <Button className="space-x-1" onClick={() => setOpen("create")}>
          <span>Generate</span> <Plus size={18} />
        </Button>
      </PermissionGuard>
    </div>
  );
}
