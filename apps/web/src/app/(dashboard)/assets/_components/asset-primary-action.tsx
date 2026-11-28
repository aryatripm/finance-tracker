import { PermissionGuard } from "@/components/common/permission-guard";
import { Button } from "@/components/ui/button";
import { Plus } from "lucide-react";
import { useAssets } from "./asset-provider";

export default function AssetsPrimaryAction() {
  const { setOpen } = useAssets();
  return (
    <div className="flex gap-2">
      <PermissionGuard module="assets" permission="create">
        <Button className="space-x-1" onClick={() => setOpen("create")}>
          <span>Create</span> <Plus size={18} />
        </Button>
      </PermissionGuard>
    </div>
  );
}
