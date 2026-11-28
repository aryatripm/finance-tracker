"use client";

import { Button } from "@/components/ui/button";
import { LayoutGrid, Calendar } from "lucide-react";
import { cn } from "@/lib/utils";

type ViewMode = "table" | "calendar";

interface RecurringTransactionsModesProps {
  viewMode: ViewMode;
  setViewMode: (mode: ViewMode) => void;
}

export function RecurringTransactionsModes({
  viewMode,
  setViewMode,
}: RecurringTransactionsModesProps) {
  return (
    <div className="flex gap-2">
      <Button
        variant={viewMode === "table" ? "default" : "outline"}
        size="sm"
        onClick={() => setViewMode("table")}
        className="gap-2"
      >
        <LayoutGrid className="h-4 w-4" />
        Table View
      </Button>
      <Button
        variant={viewMode === "calendar" ? "default" : "outline"}
        size="sm"
        onClick={() => setViewMode("calendar")}
        className="gap-2"
      >
        <Calendar className="h-4 w-4" />
        Calendar View
      </Button>
    </div>
  );
}
