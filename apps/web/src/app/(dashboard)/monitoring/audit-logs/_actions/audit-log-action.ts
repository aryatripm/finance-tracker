import auditLogRepository from "@/lib/features/monitoring/repositories/audit-log-repository";
import { parseFiltersState, parseSortingState } from "@/lib/helpers/query-helper";
import { SortingState } from "@tanstack/react-table";

export async function getAllAuditLogs(
  page: number = 0,
  size: number = 10,
  sorting: SortingState = [],
  columnFilters: any = [],
  globalFilter: string = "",
) {
  try {
    const res = await auditLogRepository().list(
      page,
      size,
      parseSortingState(sorting) || "performedAt desc",
      parseFiltersState(columnFilters, globalFilter, ["entityName", "performedBy", "requestPath"]),
    );

    if (res.errors) {
      throw new Error(res.errors);
    }

    return { data: res.data, status: "success", paging: res.paging };
  } catch (error) {
    console.error("Audit Log Load Error:", error);
    return { message: error instanceof Error ? error.message : "Unknown error", status: "error" };
  }
}

export async function getAuditLogById(id: number) {
  try {
    const res = await auditLogRepository().get(id);
    if (res.errors) throw new Error(res.errors);
    return { data: res.data, status: "success" };
  } catch (error) {
    console.error("Audit Log Load Error:", error);
    return { message: error instanceof Error ? error.message : "Unknown error", status: "error" };
  }
}
