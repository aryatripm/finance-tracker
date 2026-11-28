import { AuditLogResponse } from "@/lib/features/monitoring/models/audit-log-model";
import { Row } from "@tanstack/react-table";
import { useAuditLogs } from "./audit-log-provider";
import { Button } from "@/components/ui/button";
import { Info } from "lucide-react";
import { PermissionGuard } from "@/components/common/permission-guard";

type AuditLogListActionProps<AuditLogResponse> = {
  row: Row<AuditLogResponse>;
};

export function AuditLogListAction({ row }: AuditLogListActionProps<AuditLogResponse>) {
  const { setOpen, setCurrentRow } = useAuditLogs();

  return (
    <div className="flex items-center gap-2">
      <PermissionGuard module="monitoring" permission="read">
        <Button
          variant="ghost"
          size="sm"
          className="h-8 w-8 p-0"
          onClick={() => {
            setCurrentRow(row.original);
            setOpen("view");
          }}
        >
          <span className="sr-only">Open detail</span>
          <Info />
        </Button>
      </PermissionGuard>
    </div>
  );
}