"use client";

import { DataTableHeader } from "@/components/common/data-table-header";
import { Checkbox } from "@/components/ui/checkbox";
import { TransactionResponse } from "@/lib/features/transaction/models/transaction-model";
import { ColumnDef } from "@tanstack/react-table";
import { TransactionsListAction } from "./transaction-list-action";
import { idrFormatter } from "@/lib/helpers/format-helper";
import { Badge } from "@/components/ui/badge";
import { BadgeMinus, BadgePlus } from "lucide-react";
import * as LucideIcons from "lucide-react";

export const transactionsColumns: ColumnDef<TransactionResponse>[] = [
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
    accessorKey: "description",
    id: "description",
    header: ({ column }) => <DataTableHeader column={column} title="Description" />,
  },
  {
    accessorKey: "amount",
    id: "amount",
    header: ({ column }) => <DataTableHeader column={column} title="Amount" />,
    cell: ({ row }) => {
      return idrFormatter().format(Number(row.getValue("amount")));
    },
  },
  {
    accessorKey: "type",
    id: "type",
    header: ({ column }) => <DataTableHeader column={column} title="Type" />,
    cell: ({ row }) => {
      const type = row.getValue("type") as string;
      return (
        <Badge
          variant="default"
          className={
            type == "INCOME"
              ? "bg-success/15 text-success border-success/30"
              : "bg-destructive/15 text-destructive border-destructive/30"
          }
        >
          {type == "INCOME" ? (
            <BadgePlus data-icon="inline-start" />
          ) : (
            <BadgeMinus data-icon="inline-start" />
          )}
          {type.charAt(0).toUpperCase() + type.slice(1).toLowerCase()}
        </Badge>
      );
    },
  },
  {
    accessorKey: "date",
    id: "date",
    header: ({ column }) => <DataTableHeader column={column} title="Date" />,
  },
  {
    accessorKey: "category.name",
    id: "category.id",
    header: ({ column }) => <DataTableHeader column={column} title="Category" />,
    cell: ({ row }) => {
      const category = row.original.category;
      if (!category) return <span className="text-muted-foreground">-</span>;
      
      const iconName = category.icon;
      let IconComponent = null;
      if (iconName) {
        const formatted = iconName.charAt(0).toUpperCase() + iconName.slice(1);
        IconComponent = (LucideIcons as any)[formatted] || (LucideIcons as any)[iconName] || LucideIcons.HelpCircle;
      }
      return (
        <div className="flex items-center gap-2">
          {IconComponent && <IconComponent className="h-4 w-4 text-muted-foreground" />}
          <span>{category.name}</span>
        </div>
      );
    },
  },
  {
    accessorKey: "actions",
    header: "Actions",
    size: 100,
    cell: ({ row }) => <TransactionsListAction row={row} />,
    enableSorting: false,
    enableHiding: false,
  },
];
