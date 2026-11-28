"use client";

import { DataTable } from "@/components/common/data-table";
import { DataTablePagination } from "@/components/common/data-table-pagination";
import { DataTableToolbar } from "@/components/common/data-table-toolbar";
import useDataTable from "@/hooks/use-data-table";
import { cn } from "@/lib/utils";
import { useQuery } from "@tanstack/react-query";
import {
  getCoreRowModel,
  getPaginationRowModel,
  getSortedRowModel,
  useReactTable,
} from "@tanstack/react-table";
import { useMemo } from "react";
import { toast } from "sonner";
import { getAll, getAllRoles } from "../_actions/users-action";
import { usersColumns } from "./users-column";
import UsersPrimaryAction from "./users-primary-action";
import { UserDialog } from "./users-dialog";

export default function UsersList() {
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
    data: users,
    isLoading,
    refetch,
  } = useQuery({
    queryKey: ["userList", pagination, sorting, columnFilters, globalFilter],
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

  const filteredData = useMemo(() => {
    return users?.data || [];
  }, [users]);

  const table = useReactTable({
    data: filteredData,
    columns: usersColumns,
    getCoreRowModel: getCoreRowModel(),
    manualPagination: true,
    manualSorting: true,
    manualFiltering: true,
    pageCount: users?.paging?.totalPage || 1,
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

  const { data: roles } = useQuery({
    queryKey: ["roleList"],
    queryFn: async () => {
      const res = await getAllRoles();
      if (res.status === "error") {
        toast.error("Get roles failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const filters = useMemo(() => {
    return [
      {
        columnId: "roles.name",
        title: "Roles",
        options:
          roles?.data?.map((role) => ({
            label: role.name,
            value: `eq ${role.name}`,
          })) || [],
      },
    ];
  }, [roles]);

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
            <h2 className="text-2xl font-bold tracking-tight">Users</h2>
            <p className="text-muted-foreground">
              Here&apos;s a list of your users!
            </p>
          </div>
          <UsersPrimaryAction />
        </div>
        <DataTableToolbar table={table} filters={filters} />
        <DataTable table={table} isLoading={isLoading} />
        <DataTablePagination table={table} className="mt-auto" />
      </div>
      <UserDialog table={table} refetch={refetch} />
    </div>
  );
}
