"use client";

import { DataTableHeader } from "@/components/common/data-table-header";
import { UserResponse } from "@/lib/features/user/models/user-model";
import { ColumnDef } from "@tanstack/react-table";
import { UsersListAction } from "./users-list-action";

export const usersColumns: ColumnDef<UserResponse>[] = [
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
    accessorKey: "username",
    header: ({ column }) => (
      <DataTableHeader column={column} title="Username" />
    ),
  },
  {
    accessorKey: "email",
    header: ({ column }) => <DataTableHeader column={column} title="Email" />,
  },
  {
    accessorKey: "roles",
    id: "roles.name",
    header: ({ column }) => <DataTableHeader column={column} title="Roles" />,
    cell: ({ row }) => row.original.roles.map((role) => role.name).join(", "),
  },
  {
    accessorKey: "actions",
    header: "Actions",
    size: 100,
    cell: ({ row }) => <UsersListAction row={row} />,
    enableSorting: false,
    enableHiding: false,
  },
];
