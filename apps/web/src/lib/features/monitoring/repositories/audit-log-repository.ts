import httpClient from "@/lib/helpers/http-client";
import { buildQueryString } from "@/lib/helpers/query-builder";
import { WebResponse } from "@/lib/types/web-response";
import { AuditLogResponse } from "../models/audit-log-model";

export interface AuditLogRepository {
  list(page?: number, size?: number, sort?: string, filter?: string): Promise<WebResponse<Array<AuditLogResponse>>>;
  get(id: number): Promise<WebResponse<AuditLogResponse>>;
}

export default function auditLogRepository(): AuditLogRepository {
  const list = async (
    page?: number,
    size?: number,
    sort?: string,
    filter?: string,
  ): Promise<WebResponse<Array<AuditLogResponse>>> => {
    const response = await httpClient.get<WebResponse<Array<AuditLogResponse>>>(
      `audit-logs${buildQueryString({ page, size, sort, filter })}`,
    );
    return response;
  };

  const get = async (id: number): Promise<WebResponse<AuditLogResponse>> => {
    const response = await httpClient.get<WebResponse<AuditLogResponse>>(`audit-logs/${id}`);
    return response;
  };

  return { list, get };
}
