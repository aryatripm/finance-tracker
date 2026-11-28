"use client";

import { DataTableHeader } from "@/components/common/data-table-header";
import { Checkbox } from "@/components/ui/checkbox";
import { TransactionCategoryResponse } from "@/lib/features/transaction/models/transaction-category-model";
import { idrFormatter } from "@/lib/helpers/format-helper";
import { ColumnDef } from "@tanstack/react-table";
import { TransactionCategoryListAction } from "./transaction-category-list-action";
import * as LucideIcons from "lucide-react";

export const transactionCategoryColumns: ColumnDef<TransactionCategoryResponse>[] =
  [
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
      cell: ({ row }) => {
        return (
          <div
            style={{
              paddingLeft: `${row.depth * 2}rem`,
            }}
            className="flex items-center gap-2"
          >
            {row.getCanExpand() ? (
              <button
                className="cursor-pointer"
                onClick={row.getToggleExpandedHandler()}
              >
                {row.getIsExpanded() ? <LucideIcons.ChevronDown className="w-4 h-4" /> : <LucideIcons.ChevronRight className="w-4 h-4" />}
              </button>
            ) : (
              <span className="w-4" /> // spacer
            )}
            {row.original.name}
          </div>
        )
      },
    },
    {
      accessorKey: "icon",
      id: "icon",
      header: ({ column }) => <DataTableHeader column={column} title="Icon" />,
      cell: ({ row }) => {
        const iconName = row.original.icon;
        if (!iconName) return null;
        
        // Ensure first letter is capitalized for Lucide icon names
        const formattedIconName = iconName.charAt(0).toUpperCase() + iconName.slice(1);
        const IconComponent = (LucideIcons as any)[formattedIconName] || LucideIcons.HelpCircle;

        return (
          <span className="flex items-center gap-2">
            <IconComponent className="w-4 h-4 text-muted-foreground" />
            <span>{iconName}</span>
          </span>
        );
      }
    },
    {
      accessorKey: "budget",
      id: "budget",
      header: ({ column }) => <DataTableHeader column={column} title="Budget" />,
      cell: ({ row }) =>
        idrFormatter().format(Number(row.original.budget ?? 0)),
    },
    {
      accessorKey: "actions",
      header: "Actions",
      size: 100,
      cell: ({ row }) => <TransactionCategoryListAction row={row} />,
      enableSorting: false,
      enableHiding: false,
    },
  ];
