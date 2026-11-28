import httpClient from "@/lib/helpers/http-client";
import { buildQueryString } from "@/lib/helpers/query-builder";
import { WebResponse } from "@/lib/types/web-response";
import {
  TransactionIntegrationResponse,
} from "../models/transaction-integration-model";

export interface TransactionIntegrationRepository {
  list(
    page?: number,
    size?: number,
    sort?: string,
    filter?: string
  ): Promise<WebResponse<Array<TransactionIntegrationResponse>>>;
  listLogs(
    page?: number,
    size?: number,
    sort?: string,
    filter?: string
  ): Promise<WebResponse<Array<any>>>;
}

export default function transactionIntegrationRepository(): TransactionIntegrationRepository {
  const list = async (
    page?: number,
    size?: number,
    sort?: string,
    filter?: string
  ): Promise<WebResponse<Array<TransactionIntegrationResponse>>> => {
    const response = await httpClient.get<
      WebResponse<Array<TransactionIntegrationResponse>>
    >(
      `transactions/integrations/${buildQueryString({ page, size, sort, filter })}`
    );
    return response;
  };

  const listLogs = async (
    page?: number,
    size?: number,
    sort?: string,
    filter?: string
  ): Promise<WebResponse<Array<any>>> => {
    const response = await httpClient.get<
      WebResponse<Array<any>>
    >(
      `transactions/integrations/logs/${buildQueryString({ page, size, sort, filter })}`
    );
    return response;
  };

  return {
    list,
    listLogs,
  };
}

