import { Button } from "@/components/ui/button";
import { useMenus } from "./menu-provider";
import { Plus } from "lucide-react";
import { PermissionGuard } from "@/components/common/permission-guard";

export default function MenuPrimaryAction() {
  const { setOpen } = useMenus();
  return (
    <div className="flex gap-2">
      <PermissionGuard module="menus" permission="create">
        <Button className="space-x-1" onClick={() => setOpen("create")}>
          <span>Create</span> <Plus size={18} />
        </Button>
      </PermissionGuard>
    </div>
  );
}
