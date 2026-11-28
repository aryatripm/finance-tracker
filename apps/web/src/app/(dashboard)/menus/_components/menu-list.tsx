"use client";

import { menuColumns } from "./menu-column";
import { DataTable } from "@/components/common/data-table";
import { useQuery } from "@tanstack/react-query";
import { getAll, getAllModules } from "../_actions/menu-action";
import { useMemo } from "react";
import useDataTable from "@/hooks/use-data-table";
import { toast } from "sonner";
import {
  getCoreRowModel,
  useReactTable,
} from "@tanstack/react-table";
import { DataTableToolbar } from "@/components/common/data-table-toolbar";
import { MenuBulkAction } from "./menu-bulk-action";
import { DataTablePagination } from "@/components/common/data-table-pagination";
import { cn } from "@/lib/utils";
import { MenuDialog } from "./menu-dialog";
import MenuPrimaryAction from "./menu-primary-action";

export default function MenuList() {
  const {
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
  } = useDataTable();

  const {
    data: menus,
    isLoading,
    refetch,
  } = useQuery({
    queryKey: ["menuList", pagination, sorting, columnFilters, globalFilter],
    queryFn: async () => {
      const res = await getAll(
        pagination.pageIndex,
        pagination.pageSize,
        sorting,
        columnFilters,
        globalFilter
      );
      if (res.status === "error") {
        toast.error("Get data failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const { data: modules } = useQuery({
    queryKey: ["moduleList"],
    queryFn: async () => {
      const res = await getAllModules();
      if (res.status === "error") {
        toast.error("Get modules failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const filteredData = useMemo(() => {
    return menus?.data || [];
  }, [menus]);

  const filters = useMemo(() => {
    return [
      {
        columnId: "module.name",
        title: "Module",
        options: [
          { label: "General (No Module)", value: "eq null" },
          ...(modules?.data?.map((mod) => ({
            label: mod.name,
            value: `eq ${mod.name}`,
          })) || []),
        ],
      },
      {
        columnId: "parent.name",
        title: "Parent",
        options: [
          { label: "No Parent", value: "eq null" },
          { label: "Has Parent", value: "ne null" },
        ],
      },
    ];
  }, [modules]);

  const table = useReactTable({
    data: filteredData,
    columns: menuColumns,
    getCoreRowModel: getCoreRowModel(),
    manualPagination: true,
    manualSorting: true,
    manualFiltering: true,
    pageCount: menus?.paging?.totalPage || 1,
    enableRowSelection: true,
    state: {
      pagination,
      sorting,
      rowSelection,
      columnVisibility,
      columnFilters,
      globalFilter,
    },
    onPaginationChange: setPagination,
    onSortingChange: setSorting,
    onRowSelectionChange: setRowSelection,
    onColumnVisibilityChange: setColumnVisibility,
    onColumnFiltersChange: setColumnFilters,
    onGlobalFilterChange: setGlobalFilter,
  });

  return (
    <div
      className={cn(
        'max-sm:has-[div[role="toolbar"]]:mb-16', // Add margin bottom to the table on mobile when the toolbar is visible
        "flex flex-1 flex-col gap-4"
      )}
    >
      <div className="flex flex-1 flex-col gap-4 sm:gap-6">
        <div className="flex flex-wrap items-end justify-between gap-2">
          <div>
            <h2 className="text-2xl font-bold tracking-tight">Menus</h2>
            <p className="text-muted-foreground">
              Here&apos;s a list of your menus!
            </p>
          </div>
          <MenuPrimaryAction />
        </div>
        <DataTableToolbar table={table} filters={filters} />
        <DataTable table={table} isLoading={isLoading} />
        <DataTablePagination table={table} className="mt-auto" />
        <MenuBulkAction table={table} />
      </div>
      <MenuDialog table={table} refetch={refetch} />
    </div>
  );
}
