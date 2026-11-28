import { Button } from "@/components/ui/button";
import { Plus } from "lucide-react";
import { useModuleGroups } from "./module-group-provider";
import { PermissionGuard } from "@/components/common/permission-guard";

export default function ModuleGroupPrimaryAction() {
  const { setOpen } = useModuleGroups();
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
