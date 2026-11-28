import { Button } from "@/components/ui/button";
import { Plus } from "lucide-react";
import { useUsers } from "./users-provider";
import { PermissionGuard } from "@/components/common/permission-guard";

export default function UsersPrimaryAction() {
  const { setOpen } = useUsers();
  return (
    <div className="flex gap-2">
      <PermissionGuard module="users" permission="create">
        <Button className="space-x-1" onClick={() => setOpen("create")}>
          <span>Create</span> <Plus size={18} />
        </Button>
      </PermissionGuard>
    </div>
  );
}
