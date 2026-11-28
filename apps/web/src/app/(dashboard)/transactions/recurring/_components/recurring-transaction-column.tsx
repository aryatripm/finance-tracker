"use client";

import { DataTableHeader } from "@/components/common/data-table-header";
import { Checkbox } from "@/components/ui/checkbox";
import { TransactionRecurringResponse } from "@/lib/features/transaction/models/transaction-recurring-model";
import { ColumnDef } from "@tanstack/react-table";
import { Badge } from "@/components/ui/badge";
import { formatDate, addDays, addWeeks, addMonths, addYears, isBefore, startOfDay, differenceInDays } from "date-fns";
import { RecurringTransactionListAction } from "./recurring-transaction-list-action";
import { CalendarClock } from "lucide-react";

const periodColors: Record<string, string> = {
  DAILY: "bg-primary/10 text-primary border-primary/25",
  WEEKLY: "bg-primary/10 text-primary border-primary/25",
  MONTHLY: "bg-warning/10 text-warning border-warning/25",
  YEARLY: "bg-destructive/10 text-destructive border-destructive/25",
};

function getNextOccurrence(startDateStr: string, period: string, frequency: number): Date {
  let date = startOfDay(new Date(startDateStr));
  const today = startOfDay(new Date());

  if (!isBefore(date, today)) {
    return date;
  }

  let iterations = 0;
  while (isBefore(date, today) && iterations < 1000) {
    switch (period.toUpperCase()) {
      case 'DAILY':
        date = addDays(date, frequency);
        break;
      case 'WEEKLY':
        date = addWeeks(date, frequency);
        break;
      case 'MONTHLY':
        date = addMonths(date, frequency);
        break;
      case 'YEARLY':
        date = addYears(date, frequency);
        break;
      default:
        return date;
    }
    iterations++;
  }
  return date;
}

export const recurringTransactionsColumns: ColumnDef<TransactionRecurringResponse>[] = [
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
    accessorKey: "name",
    id: "name",
    header: ({ column }) => <DataTableHeader column={column} title="Name" />,
    cell: ({ row }) => {
      return <div className="font-medium">{row.getValue("name")}</div>;
    }
  },
  {
    accessorKey: "frequency",
    id: "frequency",
    header: ({ column }) => <DataTableHeader column={column} title="Frequency" />,
    cell: ({ row }) => {
      const frequency = row.getValue("frequency") as number;
      const period = row.original.period;
      const text = frequency === 1 ? period : `Every ${frequency} ${period.toLowerCase()}s`;
      return <span className="text-muted-foreground capitalize text-sm">{text}</span>;
    },
  },
  {
    id: "nextPayment",
    header: ({ column }) => <DataTableHeader column={column} title="Next Payment" />,
    cell: ({ row }) => {
      const startDate = row.original.startDate;
      const period = row.original.period;
      const frequency = row.original.frequency;
      
      const nextDate = getNextOccurrence(startDate, period, frequency);
      const today = startOfDay(new Date());
      const diffDays = differenceInDays(nextDate, today);
      
      let statusText = "";
      let statusColor = "";
      
      if (diffDays === 0) {
        statusText = "Today";
        statusColor = "text-destructive font-semibold";
      } else if (diffDays === 1) {
        statusText = "Tomorrow";
        statusColor = "text-warning font-semibold";
      } else if (diffDays <= 3) {
        statusText = `In ${diffDays} days`;
        statusColor = "text-warning font-medium";
      } else if (diffDays <= 7) {
        statusText = `In ${diffDays} days`;
        statusColor = "text-primary";
      } else {
        statusText = `In ${diffDays} days`;
        statusColor = "text-muted-foreground";
      }
      
      return (
        <div className="flex flex-col gap-1">
          <div className="flex items-center gap-2 text-sm">
            <CalendarClock className="h-3.5 w-3.5 text-muted-foreground" />
            <span>{formatDate(nextDate, "dd MMM yyyy")}</span>
          </div>
          <span className={`text-xs ${statusColor}`}>{statusText}</span>
        </div>
      );
    },
  },
  {
    accessorKey: "startDate",
    id: "startDate",
    header: ({ column }) => <DataTableHeader column={column} title="Start Date" />,
    cell: ({ row }) => {
      const date = row.getValue("startDate") as string;
      return <span className="text-muted-foreground text-sm">{formatDate(new Date(date), "dd MMM yyyy")}</span>;
    },
  },
  {
    id: "actions",
    header: ({ column }) => <DataTableHeader column={column} title="Actions" />,
    cell: ({ row }) => <RecurringTransactionListAction row={row} />,
    enableSorting: false,
    enableHiding: false,
  },
];
