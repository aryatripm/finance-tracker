"use client";

import { ColumnDef } from "@tanstack/react-table";
import { Badge } from "@/components/ui/badge";
import { TransactionIntegrationLogResponse } from "@/lib/features/transaction/models/transaction-integration-model";
import { DataTableHeader } from "@/components/common/data-table-header";
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogTrigger } from "@/components/ui/dialog";
import { Button } from "@/components/ui/button";
import { Eye } from "lucide-react";

export const logsColumns: ColumnDef<TransactionIntegrationLogResponse>[] = [
  {
    accessorKey: "id",
    header: ({ column }) => (
      <DataTableHeader column={column} title="Log ID" />
    ),
    cell: ({ row }) => <div className="w-[80px]">{row.getValue("id")}</div>,
    enableSorting: false,
    enableHiding: false,
  },
  {
    accessorKey: "timestamp",
    header: ({ column }) => (
      <DataTableHeader column={column} title="Date" />
    ),
    cell: ({ row }) => {
      let formattedDate = row.getValue("timestamp") as string;
      try {
        const dateObj = new Date(formattedDate);
        if (!isNaN(dateObj.getTime())) {
          formattedDate = new Intl.DateTimeFormat("en-ID", {
            dateStyle: "medium",
            timeStyle: "short",
          }).format(dateObj);
        }
      } catch (e) {
        // Fallback to raw string
      }
      return <div>{formattedDate}</div>;
    },
  },
  {
    accessorKey: "sender",
    header: ({ column }) => (
      <DataTableHeader column={column} title="Sender" />
    ),
    cell: ({ row }) => <div>{row.getValue("sender") || "-"}</div>,
  },
  {
    accessorKey: "status",
    header: ({ column }) => (
      <DataTableHeader column={column} title="Status" />
    ),
    cell: ({ row }) => {
      const status = row.getValue("status") as string;
      const isSuccess = status?.toLowerCase() === "success" || status?.toLowerCase() === "active";
      return (
        <Badge variant={isSuccess ? "default" : "destructive"} className="capitalize">
          {status || "Unknown"}
        </Badge>
      );
    },
  },
  {
    accessorKey: "content",
    header: ({ column }) => (
      <DataTableHeader column={column} title="Content" />
    ),
    cell: ({ row }) => {
      const contentStr = row.getValue("content") as string;
      if (!contentStr) return <div>-</div>;
      return (
        <div className="flex items-center gap-2">
          <p className="line-clamp-2 text-sm text-muted-foreground max-w-[200px] md:max-w-[400px]">
            {contentStr}
          </p>
          <Dialog>
            <DialogTrigger asChild>
              <Button variant="ghost" size="icon" className="shrink-0 h-8 w-8">
                <Eye className="h-4 w-4" />
              </Button>
            </DialogTrigger>
            <DialogContent className="w-[90vw] sm:max-w-[800px] max-h-[80vh] flex flex-col">
              <DialogHeader>
                <DialogTitle>Log Content Details</DialogTitle>
              </DialogHeader>
              <div className="flex-1 overflow-auto bg-muted p-4 rounded-md mt-2">
                <pre className="text-sm whitespace-pre-wrap break-all font-mono">
                  {contentStr}
                </pre>
              </div>
            </DialogContent>
          </Dialog>
        </div>
      );
    },
  },
];
