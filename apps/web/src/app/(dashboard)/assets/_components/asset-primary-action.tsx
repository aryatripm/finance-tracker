import { PermissionGuard } from "@/components/common/permission-guard";
import { Button } from "@/components/ui/button";
import { Plus, RefreshCw } from "lucide-react";
import { useAssets } from "./asset-provider";

type AssetsPrimaryActionProps = {
  onRefreshPrices?: () => void;
  isRefreshingPrices?: boolean;
};

export default function AssetsPrimaryAction({
  onRefreshPrices,
  isRefreshingPrices = false,
}: AssetsPrimaryActionProps) {
  const { setOpen } = useAssets();
  return (
    <div className="flex flex-wrap items-center gap-2">
      {onRefreshPrices && (
        <PermissionGuard module="assets" permission="update">
          <Button
            type="button"
            variant="outline"
            onClick={onRefreshPrices}
            disabled={isRefreshingPrices}
          >
            <RefreshCw
              className={`mr-2 size-4 ${isRefreshingPrices ? "animate-spin" : ""}`}
            />
            {isRefreshingPrices ? "Refreshing..." : "Refresh Prices"}
          </Button>
        </PermissionGuard>
      )}
      <PermissionGuard module="assets" permission="create">
        <Button className="space-x-1" onClick={() => setOpen("create")}>
          <span>Create</span> <Plus size={18} />
        </Button>
      </PermissionGuard>
    </div>
  );
}
