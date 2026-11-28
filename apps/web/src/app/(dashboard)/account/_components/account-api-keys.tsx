import { DataTable } from "@/components/common/data-table";
import { Separator } from "@/components/ui/separator";
import { useQuery } from "@tanstack/react-query";
import { getCoreRowModel, useReactTable } from "@tanstack/react-table";
import { useMemo } from "react";
import { toast } from "sonner";
import { getAllAPIKeys } from "../_actions/account-action";
import useDataTable from "@/hooks/use-data-table";
import { apiKeysColumns } from "./api-keys-column";
import ApiKeysPrimaryAction from "./api-keys-primary-action";
import { DataTablePagination } from "@/components/common/data-table-pagination";
import { ApiKeysDialog } from "./api-keys-dialog";

export default function AccountAPIKeys() {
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
    data: apiKeys,
    isLoading,
    refetch,
  } = useQuery({
    queryKey: ["apiKeys", pagination, sorting, columnFilters, globalFilter],
    queryFn: async () => {
      const res = await getAllAPIKeys(
        pagination.pageIndex,
        pagination.pageSize,
        sorting,
        columnFilters,
        globalFilter,
      );
      if (res.status === "error") {
        toast.error("Get data failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const filteredData = useMemo(() => {
    return apiKeys?.data || [];
  }, [apiKeys]);

  const table = useReactTable({
    data: filteredData,
    columns: apiKeysColumns,
    getCoreRowModel: getCoreRowModel(),
    manualPagination: true,
    manualSorting: true,
    manualFiltering: true,
    pageCount: apiKeys?.paging?.totalPage || 1,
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
    <section className="flex flex-1 flex-col gap-4 sm:gap-6">
      <div className="flex flex-wrap items-end justify-between gap-2">
        <div>
          <h2 className="text-2xl font-bold tracking-tight">API Keys</h2>
          <p className="text-muted-foreground">Here&apos;s a list of your API keys!</p>
        </div>
        <ApiKeysPrimaryAction />
      </div>
      <DataTable table={table} isLoading={isLoading} />
      <DataTablePagination table={table} className="mt-auto" />
      <ApiKeysDialog table={table} refetch={refetch} />
    </section>
  );
}
