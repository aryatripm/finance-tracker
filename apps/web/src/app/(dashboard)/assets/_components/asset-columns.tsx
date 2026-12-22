"use client";

import { DataTableHeader } from "@/components/common/data-table-header";
import { Checkbox } from "@/components/ui/checkbox";
import { AssetResponse, AssetType } from "@/lib/features/asset/models/asset-model";
import { ColumnDef } from "@tanstack/react-table";
import { Badge } from "@/components/ui/badge";
import { AssetsListAction } from "./asset-list-action";

export function formatCurrency(amount: number, currencyCode: string = "IDR") {
  const code = (currencyCode || "IDR").toUpperCase();
  try {
    const locale = code === "IDR" ? "id-ID" : "en-US";
    return new Intl.NumberFormat(locale, {
      style: "currency",
      currency: code,
      maximumFractionDigits: code === "IDR" ? 0 : 2,
    }).format(amount);
  } catch (e) {
    return `${code} ${amount.toLocaleString()}`;
  }
}

function getAssetTypeBadgeColor(type: AssetType): string {
  switch (type) {
    case "STOCK":
      return "bg-blue-50 text-blue-700 dark:bg-blue-950/40 dark:text-blue-300 border-blue-200/50";
    case "CRYPTO":
      return "bg-purple-50 text-purple-700 dark:bg-purple-950/40 dark:text-purple-300 border-purple-200/50";
    case "FOREX":
      return "bg-amber-50 text-amber-700 dark:bg-amber-950/40 dark:text-amber-300 border-amber-200/50";
    case "GOLD":
      return "bg-yellow-50 text-yellow-700 dark:bg-yellow-950/40 dark:text-yellow-300 border-yellow-200/50";
    case "CASH":
      return "bg-success/10 text-success border-success/25";
    case "PROPERTY":
      return "bg-indigo-50 text-indigo-700 dark:bg-indigo-950/40 dark:text-indigo-300 border-indigo-200/50";
    case "VEHICLE":
      return "bg-cyan-50 text-cyan-700 dark:bg-cyan-950/40 dark:text-cyan-300 border-cyan-200/50";
    case "BOND":
      return "bg-teal-50 text-teal-700 dark:bg-teal-950/40 dark:text-teal-300 border-teal-200/50";
    case "MUTUAL_FUND":
      return "bg-violet-50 text-violet-700 dark:bg-violet-950/40 dark:text-violet-300 border-violet-200/50";
    default:
      return "bg-muted text-muted-foreground border-border";
  }
}

export const assetColumns: ColumnDef<AssetResponse>[] = [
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
        className="translate-y-0.5"
      />
    ),
    cell: ({ row }) => (
      <Checkbox
        checked={row.getIsSelected()}
        onCheckedChange={(value) => row.toggleSelected(!!value)}
        aria-label="Select row"
        className="translate-y-0.5"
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
    header: ({ column }) => <DataTableHeader column={column} title="Asset Name" />,
    cell: ({ row }) => {
      const name = row.getValue("name") as string;
      const symbol = row.original.symbol;
      return (
        <div className="flex flex-col">
          <span className="">{name}</span>
          {symbol && <span className="text-xs text-muted-foreground uppercase">{symbol}</span>}
        </div>
      );
    },
  },
  {
    accessorKey: "type",
    id: "type",
    header: ({ column }) => <DataTableHeader column={column} title="Type" />,
    cell: ({ row }) => {
      const type = row.getValue("type") as AssetType;
      return (
        <Badge variant="outline" className={getAssetTypeBadgeColor(type)}>
          {type.replace("_", " ")}
        </Badge>
      );
    },
  },
  {
    accessorKey: "quantity",
    id: "quantity",
    header: ({ column }) => <DataTableHeader column={column} title="Quantity" />,
    cell: ({ row }) => {
      const qty = Number(row.getValue("quantity"));
      return <span className="">{qty.toLocaleString(undefined, { maximumFractionDigits: 8 })}</span>;
    },
  },
  {
    accessorKey: "purchasePrice",
    id: "purchasePrice",
    header: ({ column }) => <DataTableHeader column={column} title="Purchase Price" />,
    cell: ({ row }) => {
      const price = Number(row.getValue("purchasePrice"));
      const currency = row.original.currency || "IDR";
      return <span className="">{formatCurrency(price, currency)}</span>;
    },
  },
  {
    accessorKey: "currentPrice",
    id: "currentPrice",
    header: ({ column }) => <DataTableHeader column={column} title="Current Price" />,
    cell: ({ row }) => {
      const price = Number(row.getValue("currentPrice"));
      const currency = row.original.currency || "IDR";
      const provider = row.original.priceProvider;
      return (
        <div className="flex flex-col">
          <span>{formatCurrency(price, currency)}</span>
          {provider && (
            <span className="text-[11px] text-muted-foreground capitalize">
              Source: {provider}
            </span>
          )}
        </div>
      );
    },
  },
  {
    accessorKey: "totalCost",
    id: "totalCost",
    header: ({ column }) => <DataTableHeader column={column} title="Total Cost" />,
    cell: ({ row }) => {
      const cost = Number(row.original.totalCost);
      const currency = row.original.currency || "IDR";
      return <span className=" ">{formatCurrency(cost, currency)}</span>;
    },
  },
  {
    accessorKey: "totalValue",
    id: "totalValue",
    header: ({ column }) => <DataTableHeader column={column} title="Total Value" />,
    cell: ({ row }) => {
      const val = Number(row.original.totalValue);
      const currency = row.original.currency || "IDR";
      return <span className=" font-semibold">{formatCurrency(val, currency)}</span>;
    },
  },
  {
    accessorKey: "profitLoss",
    id: "profitLoss",
    header: ({ column }) => <DataTableHeader column={column} title="Profit/Loss" />,
    cell: ({ row }) => {
      const pl = Number(row.original.profitLoss);
      const plPercentage = Number(row.original.profitLossPercentage);
      const currency = row.original.currency || "IDR";
      const isPositive = pl > 0;
      const isNegative = pl < 0;

      const formattedPL = formatCurrency(pl, currency);
      const formattedPercent = `${isPositive ? "+" : ""}${plPercentage.toFixed(2)}%`;

      return (
        <div className="flex flex-col items-start ">
          <span
            className={
              isPositive
                ? "text-success"
                : isNegative
                  ? "text-destructive"
                  : "text-muted-foreground"
            }
          >
            {isPositive ? "+" : ""}
            {formattedPL}
          </span>
          <span
            className={
              isPositive
                ? "text-xs text-success"
                : isNegative
                  ? "text-xs text-destructive"
                  : "text-xs text-muted-foreground"
            }
          >
            {formattedPercent}
          </span>
        </div>
      );
    },
  },
  {
    accessorKey: "purchaseDate",
    id: "purchaseDate",
    header: ({ column }) => <DataTableHeader column={column} title="Purchase Date" />,
    cell: ({ row }) => {
      const date = row.getValue("purchaseDate") as string;
      if (!date) return <span className="text-muted-foreground text-sm">-</span>;
      return <span className="text-sm ">{date}</span>;
    },
  },
  {
    accessorKey: "actions",
    header: "Actions",
    size: 60,
    cell: ({ row }) => <AssetsListAction row={row} />,
    enableSorting: false,
    enableHiding: false,
  },
];
