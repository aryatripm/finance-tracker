"use client";

import * as LucideIcons from "lucide-react";
import { DataTableHeader } from "@/components/common/data-table-header";
import { Checkbox } from "@/components/ui/checkbox";
import { MenuResponse } from "@/lib/features/menu/models/menu-model";
import { ColumnDef } from "@tanstack/react-table";
import { MenuListAction } from "./menu-list-action";

export const menuColumns: ColumnDef<MenuResponse>[] = [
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
    accessorKey: "path",
    header: ({ column }) => <DataTableHeader column={column} title="Path" />,
  },
  {
    accessorKey: "icon",
    header: ({ column }) => <DataTableHeader column={column} title="Icon" />,
    cell: ({ row }) => {
      const iconName = row.original.icon;
      const IconComponent = iconName ? (LucideIcons as any)[iconName] : null;
      return (
        <div className="flex items-center gap-2">
          {IconComponent ? <IconComponent className="h-4 w-4" /> : null}
          <span>{iconName || "-"}</span>
        </div>
      );
    },
  },
  {
    accessorKey: "order",
    id: "menuOrder",
    header: ({ column }) => <DataTableHeader column={column} title="Order" />,
  },
  {
    accessorKey: "parent.name",
    id: "parent.name",
    header: ({ column }) => <DataTableHeader column={column} title="Parent" />,
    cell: ({ row }) => row.original.parent?.name || "-",
  },
  {
    accessorKey: "module.name",
    id: "module.name",
    header: ({ column }) => <DataTableHeader column={column} title="Module" />,
    cell: ({ row }) => row.original.module?.name || "— (Public)",
  },
  {
    accessorKey: "actions",
    header: "Actions",
    size: 100,
    cell: ({ row }) => <MenuListAction row={row} />,
    enableSorting: false,
    enableHiding: false,
  },
];
