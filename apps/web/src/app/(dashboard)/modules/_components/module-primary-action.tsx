import { Button } from "@/components/ui/button";
import { Plus } from "lucide-react";
import { useModules } from "./module-provider";
import { PermissionGuard } from "@/components/common/permission-guard";

export default function ModulePrimaryAction() {
  const { setOpen } = useModules();
  return (
    <div className="flex gap-2">
      <PermissionGuard module="modules" permission="create">
        <Button className="space-x-1" onClick={() => setOpen("create")}>
          <span>Create</span> <Plus size={18} />
        </Button>
      </PermissionGuard>
    </div>
  );
}
