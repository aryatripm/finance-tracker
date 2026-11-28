import {
  DEFAULT_LIMIT,
  DEFAULT_PAGE,
} from "@/lib/constants/data-table-constant";
import {
  ColumnFiltersState,
  SortingState,
  VisibilityState,
} from "@tanstack/react-table";
import { useState } from "react";

interface UseDataTableProps {
  initialPagination?: { pageIndex: number; pageSize: number };
  initialRowSelection?: Record<string, boolean>;
  initialSorting?: SortingState;
  initialColumnVisibility?: VisibilityState;
  initialColumnFilters?: ColumnFiltersState;
  initialGlobalFilter?: string;
}

export default function useDataTable(initialState?: UseDataTableProps) {
  const [pagination, setPagination] = useState(
    initialState?.initialPagination || {
      pageIndex: DEFAULT_PAGE,
      pageSize: DEFAULT_LIMIT,
    }
  );
  const [rowSelection, setRowSelection] = useState(initialState?.initialRowSelection || {});
  const [sorting, setSorting] = useState<SortingState>(initialState?.initialSorting || []);
  const [columnVisibility, setColumnVisibility] = useState<VisibilityState>(
    initialState?.initialColumnVisibility || {}
  );
  const [columnFilters, setColumnFilters] = useState<ColumnFiltersState>(
    initialState?.initialColumnFilters || []
  );
  const [globalFilter, setGlobalFilter] = useState(initialState?.initialGlobalFilter || "");

  return {
    pagination,
    setPagination,
    rowSelection,
    setRowSelection,
    sorting,
    setSorting,
    columnVisibility,
    setColumnVisibility,
    columnFilters,
    setColumnFilters,
    globalFilter,
    setGlobalFilter,
  };
}
