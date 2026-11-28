"use client";

import { DataTableHeader } from "@/components/common/data-table-header";
import { Badge } from "@/components/ui/badge";
import { ColumnDef } from "@tanstack/react-table";
import { AuditLogResponse } from "@/lib/features/monitoring/models/audit-log-model";
import { Info } from "lucide-react";
import { Button } from "@/components/ui/button";
import { useAuditLogs } from "./audit-log-provider";
import { AuditLogListAction } from "./audit-log-list-action";

export const auditLogColumns: ColumnDef<AuditLogResponse>[] = [
  {
    id: "no",
    header: ({ column }) => <DataTableHeader column={column} title="No" />,
    cell: ({ row, table }) => {
      const currentPage = table.getState().pagination.pageIndex;
      const pageSize = table.getState().pagination.pageSize;
      const rowNumber = currentPage * pageSize + row.index + 1;
      return rowNumber;
    },
    enableSorting: false,
  },
  {
    accessorKey: "entityName",
    id: "entityName",
    header: ({ column }) => <DataTableHeader column={column} title="Entity" />,
  },
  {
    accessorKey: "entityId",
    id: "entityId",
    header: ({ column }) => <DataTableHeader column={column} title="Entity ID" />,
  },
  {
    accessorKey: "action",
    id: "action",
    header: ({ column }) => <DataTableHeader column={column} title="Action" />,
  },
  {
    accessorKey: "status",
    id: "status",
    header: ({ column }) => <DataTableHeader column={column} title="Status" />,
    cell: ({ row }) => {
      const status = row.getValue("status") as string;
      return (
        <Badge variant="default" className={status === "SUCCESS" ? "bg-success/10 text-success border-success/25" : "bg-destructive/10 text-destructive border-destructive/25"}>
          {status.charAt(0).toUpperCase() + status.slice(1).toLowerCase()}
        </Badge>
      );
    },
  },
  {
    accessorKey: "performedBy",
    id: "performedBy",
    header: ({ column }) => <DataTableHeader column={column} title="Performed By" />,
  },
  {
    accessorKey: "performedAt",
    id: "performedAt",
    header: ({ column }) => <DataTableHeader column={column} title="Performed At" />,
    cell: ({ row }) => new Date(row.getValue("performedAt") as string).toLocaleString(),
  },
  {
    accessorKey: "requestPath",
    id: "requestPath",
    header: ({ column }) => <DataTableHeader column={column} title="Request Path" />,
  },
  {
    accessorKey: "actions",
    header: "Actions",
    size: 120,
    cell: ({ row }) => <AuditLogListAction row={row} />,
    enableSorting: false,
  },
];
