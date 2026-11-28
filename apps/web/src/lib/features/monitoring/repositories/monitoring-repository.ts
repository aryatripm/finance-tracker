import httpClient from "@/lib/helpers/http-client";
import { buildQueryString } from "@/lib/helpers/query-builder";
import { WebResponse } from "@/lib/types/web-response";
import { MonitoringResponse } from "../models/monitoring-model";

export interface MonitoringRepository {
  getCurrent(): Promise<WebResponse<MonitoringResponse>>;
  getHistory(
    from: string,
    to: string,
    bucketMinutes?: number,
  ): Promise<WebResponse<MonitoringResponse[]>>;
  getRecentHistory(
    minutes?: number,
    bucketMinutes?: number,
  ): Promise<WebResponse<MonitoringResponse[]>>;
}

export default function monitoringRepository(): MonitoringRepository {
  const getCurrent = async (): Promise<WebResponse<MonitoringResponse>> => {
    const response = await httpClient.get<WebResponse<MonitoringResponse>>(
      "monitoring/current",
    );
    return response;
  };

  const getHistory = async (
    from: string,
    to: string,
    bucketMinutes?: number,
  ): Promise<WebResponse<MonitoringResponse[]>> => {
    const response = await httpClient.get<WebResponse<MonitoringResponse[]>>(
      `monitoring/history${buildQueryString({ from, to, bucketMinutes })}`,
    );
    return response;
  };

  const getRecentHistory = async (
    minutes?: number,
    bucketMinutes?: number,
  ): Promise<WebResponse<MonitoringResponse[]>> => {
    const response = await httpClient.get<WebResponse<MonitoringResponse[]>>(
      `monitoring/history/recent${buildQueryString({ minutes, bucketMinutes })}`,
    );
    return response;
  };

  return { getCurrent, getHistory, getRecentHistory };
}
