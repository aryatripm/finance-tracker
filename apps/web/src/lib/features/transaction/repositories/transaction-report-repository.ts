import { WebResponse } from "@/lib/types/web-response";
import {
  TransactionChartItem,
  TransactionReportResponse,
} from "../models/transaction-report-model";
import httpClient from "@/lib/helpers/http-client";
import { buildQueryString } from "@/lib/helpers/query-builder";

export interface TransactionChartParams {
  month: number;
  year: number;
  groupBy?: "daily" | "weekly" | "monthly";
  monthsBack?: number;
  categoryIds?: number[];
  filter?: string;
}

export interface TransactionReportRepository {
  report(month: number, year: number): Promise<WebResponse<TransactionReportResponse>>;
  transactions(
    params: TransactionChartParams | string,
  ): Promise<WebResponse<Array<TransactionChartItem>>>;
  categories(filter: string): Promise<
    WebResponse<
      Array<{
        description: string;
        expense: number;
        income: number;
      }>
    >
  >;
}

export default function transactionReportRepository(): TransactionReportRepository {
  const report = async (
    month: number,
    year: number,
  ): Promise<WebResponse<TransactionReportResponse>> => {
    const response = await httpClient.get<WebResponse<TransactionReportResponse>>(
      `transactions/reports/${buildQueryString({ month, year })}`,
    );
    return response;
  };

  const transactions = async (
    params: TransactionChartParams | string,
  ): Promise<WebResponse<Array<TransactionChartItem>>> => {
    let query = "";
    if (typeof params === "string") {
      query = buildQueryString({ filter: params });
    } else {
      const q: Record<string, string | number> = {
        month: params.month,
        year: params.year,
      };
      if (params.groupBy) q.groupBy = params.groupBy;
      if (params.monthsBack) q.monthsBack = params.monthsBack;
      if (params.categoryIds && params.categoryIds.length > 0) {
        q.categoryIds = params.categoryIds.join(",");
      }
      if (params.filter) q.filter = params.filter;
      query = buildQueryString(q);
    }
    const response = await httpClient.get<WebResponse<Array<TransactionChartItem>>>(
      `transactions/reports/transactions${query}`,
    );
    return response;
  };

  const categories = async (
    filter: string,
  ): Promise<
    WebResponse<
      Array<{
        description: string;
        expense: number;
        income: number;
      }>
    >
  > => {
    const response = await httpClient.get<
      WebResponse<
        Array<{
          description: string;
          expense: number;
          income: number;
        }>
      >
    >(`transactions/reports/categories${buildQueryString({ filter })}`);
    return response;
  };

  return {
    report,
    transactions,
    categories,
  };
}
