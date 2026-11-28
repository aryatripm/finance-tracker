"use client";

import { DataTableHeader } from "@/components/common/data-table-header";
import { Checkbox } from "@/components/ui/checkbox";
import { ColumnDef } from "@tanstack/react-table";
import { ModuleGroupResponse } from "@/lib/features/module-group/models/module-group-model";
import { ModuleGroupListAction } from "./module-group-list-action";

export const moduleGroupColumns: ColumnDef<ModuleGroupResponse>[] = [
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
    accessorKey: "icon",
    id: "icon",
    header: ({ column }) => <DataTableHeader column={column} title="Icon" />,
  },
  {
    accessorKey: "dashboardUrl",
    id: "dashboardUrl",
    header: ({ column }) => <DataTableHeader column={column} title="Dashboard URL" />,
  },
  {
    accessorKey: "modules",
    id: "modules",
    header: ({ column }) => <DataTableHeader column={column} title="Modules" />,
    cell: ({ row }) => {
      const modules = row.original.modules;
      return modules ? modules.length : 0;
    },
  },
  {
    accessorKey: "actions",
    header: "Actions",
    size: 100,
    cell: ({ row }) => <ModuleGroupListAction row={row} />,
    enableSorting: false,
    enableHiding: false,
  },
];
