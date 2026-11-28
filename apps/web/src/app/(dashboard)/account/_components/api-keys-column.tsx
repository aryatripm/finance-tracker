"use client";

import { DataTableHeader } from "@/components/common/data-table-header";
import { Checkbox } from "@/components/ui/checkbox";
import { ApiKeyResponse } from "@/lib/features/user/models/apikeys-model";
import { ColumnDef } from "@tanstack/react-table";
import { ApiKeysListAction } from "./api-keys-list-action";

export const apiKeysColumns: ColumnDef<ApiKeyResponse>[] = [
  {
    accessorKey: "no",
    header: ({ column }) => <DataTableHeader column={column} title="No" />,
    cell: ({ row, table }) => {
      const currentPage = table.getState().pagination.pageIndex;
      const pageSize = table.getState().pagination.pageSize;
      const rowNumber = currentPage * pageSize + row.index + 1;
      return rowNumber;
    },
    enableSorting: false,
    enableHiding: false,
  },
  {
    accessorKey: "name",
    id: "name",
    header: ({ column }) => <DataTableHeader column={column} title="Name" />,
  },
  {
    accessorKey: "apiKey",
    id: "apiKey",
    header: ({ column }) => <DataTableHeader column={column} title="API Key" />,
  },
  {
    accessorKey: "revoked",
    id: "revoked",
    header: ({ column }) => <DataTableHeader column={column} title="Revoked" />,
    cell: ({ row }) => (
      <Checkbox checked={row.original.revoked} disabled className="pointer-events-none" />
    ),
  },
  {
    accessorKey: "actions",
    header: "Actions",
    size: 100,
    cell: ({ row }) => <ApiKeysListAction row={row} />,
    enableSorting: false,
    enableHiding: false,
  },
];
