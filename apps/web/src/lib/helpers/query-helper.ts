import { SortingState } from "@tanstack/react-table";

export function parseSortingState(sorting: SortingState): string {
  return Array.isArray(sorting) && sorting.length > 0
    ? sorting.map((sort) => `${String(sort.id)} ${sort.desc ? "desc" : "asc"}`).join(",")
    : "";
}

export function parseFiltersState(filters: any[], globalFilter: string, column: string[]): string {
  const filterString =
    Array.isArray(filters) && filters.length > 0
      ? filters
          .map((filter) =>
            filter.value.map((value: string) => `${String(filter.id)} ${value}`).join(" or "),
          )
          .join(" and ")
      : "";

  const searchString =
    Array.isArray(column) && column.length > 0 && globalFilter !== ""
      ? column.map((col) => `${col} lk ${encodeURIComponent(globalFilter)}`).join(" or ")
      : "";

  return filterString !== "" && searchString !== ""
    ? `${filterString} and ${searchString}`
    : filterString !== ""
      ? filterString
      : searchString;
}
