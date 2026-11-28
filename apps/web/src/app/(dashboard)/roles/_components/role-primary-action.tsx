import { Button } from "@/components/ui/button";
import { Plus } from "lucide-react";
import { useRoles } from "./role-provider";
import { PermissionGuard } from "@/components/common/permission-guard";

export default function RolePrimaryAction() {
  const { setOpen } = useRoles();
  return (
    <div className="flex gap-2">
      <PermissionGuard module="roles" permission="create">
        <Button className="space-x-1" onClick={() => setOpen("create")}>
          <span>Create</span> <Plus size={18} />
        </Button>
      </PermissionGuard>
    </div>
  );
}
