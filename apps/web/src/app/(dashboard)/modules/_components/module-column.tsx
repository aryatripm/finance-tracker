"use client";

import { DataTableHeader } from "@/components/common/data-table-header";
import { Checkbox } from "@/components/ui/checkbox";
import { ColumnDef } from "@tanstack/react-table";
import { ModuleResponse } from "@/lib/features/module/models/module-model";
import { ModuleListAction } from "./module-list-action";

export const moduleColumns: ColumnDef<ModuleResponse>[] = [
  {
    id: "select",
    header: ({ table }) => (
      <Checkbox
        checked={
          table.getIsAllPageRowsSelected()
            ? true
            : table.getIsSomePageRowsSelected()
            ? "indeterminate"
            : false
        }
        onCheckedChange={(value) => table.toggleAllPageRowsSelected(!!value)}
        aria-label="Select all"
        className="translate-y-[2px]"
      />
    ),
    cell: ({ row }) => (
      <Checkbox
        checked={row.getIsSelected()}
        onCheckedChange={(value) => row.toggleSelected(!!value)}
        aria-label="Select row"
        className="translate-y-[2px]"
      />
    ),
    enableSorting: false,
    enableHiding: false,
  },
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
    accessorKey: "moduleGroupId",
    id: "moduleGroupId",
    header: ({ column }) => <DataTableHeader column={column} title="Group ID" />,
  },
  {
    accessorKey: "actions",
    header: "Actions",
    size: 100,
    cell: ({ row }) => <ModuleListAction row={row} />,
    enableSorting: false,
    enableHiding: false,
  },
];
