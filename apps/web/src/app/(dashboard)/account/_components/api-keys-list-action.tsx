import { Row } from "@tanstack/react-table";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuShortcut,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import { Button } from "@/components/ui/button";
import { MoreHorizontal, Pencil, Trash2 } from "lucide-react";
import { ApiKeyResponse } from "@/lib/features/user/models/apikeys-model";
import { useApiKeys } from "./api-keys-provider";
import { PermissionGuard } from "@/components/common/permission-guard";

type ApiKeysListActionProps<ApiKeyResponse> = {
  row: Row<ApiKeyResponse>;
};

export function ApiKeysListAction({ row }: ApiKeysListActionProps<ApiKeyResponse>) {
  const { setOpen, setCurrentRow } = useApiKeys();

  return (
    <div className="flex items-center gap-2">
      <DropdownMenu>
        <DropdownMenuTrigger asChild>
          <Button variant="ghost" className="h-8 w-8 p-0">
            <span className="sr-only">Open menu</span>
            <MoreHorizontal />
          </Button>
        </DropdownMenuTrigger>
        <DropdownMenuContent align="end">
          <DropdownMenuLabel>Actions</DropdownMenuLabel>
          <PermissionGuard module="account" permission="delete">
            <DropdownMenuItem
              variant="destructive"
              onClick={() => {
                setCurrentRow(row.original);
                setOpen("revoke");
              }}
            >
              Revoke
              <DropdownMenuShortcut>
                <Trash2 size={16} />
              </DropdownMenuShortcut>
            </DropdownMenuItem>
          </PermissionGuard>
        </DropdownMenuContent>
      </DropdownMenu>
    </div>
  );
}
