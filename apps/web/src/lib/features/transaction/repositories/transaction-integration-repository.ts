import httpClient from "@/lib/helpers/http-client";
import { buildQueryString } from "@/lib/helpers/query-builder";
import { WebResponse } from "@/lib/types/web-response";
import {
  TestWebhookPayload,
  TransactionIntegrationLogResponse,
  TransactionIntegrationResponse,
  WebhookResponse,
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
  ): Promise<WebResponse<Array<TransactionIntegrationLogResponse>>>;
  updateStatus(
    id: number,
    status: "ACTIVE" | "PAUSED"
  ): Promise<WebResponse<TransactionIntegrationResponse>>;
  remove(id: number): Promise<WebResponse<string>>;
  testWebhook(
    apiKey: string,
    payload: TestWebhookPayload
  ): Promise<WebResponse<WebhookResponse>>;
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
  ): Promise<WebResponse<Array<TransactionIntegrationLogResponse>>> => {
    const response = await httpClient.get<
      WebResponse<Array<TransactionIntegrationLogResponse>>
    >(
      `transactions/integrations/logs/${buildQueryString({ page, size, sort, filter })}`
    );
    return response;
  };

  const updateStatus = async (
    id: number,
    status: "ACTIVE" | "PAUSED"
  ): Promise<WebResponse<TransactionIntegrationResponse>> => {
    const response = await httpClient.patch<
      WebResponse<TransactionIntegrationResponse>
    >(`transactions/integrations/${id}/status`, { status });
    return response;
  };

  const remove = async (id: number): Promise<WebResponse<string>> => {
    const response = await httpClient.delete<WebResponse<string>>(
      `transactions/integrations/${id}`
    );
    return response;
  };

  const testWebhook = async (
    apiKey: string,
    payload: TestWebhookPayload
  ): Promise<WebResponse<WebhookResponse>> => {
    const response = await httpClient.publicPost<WebResponse<WebhookResponse>>(
      "webhook/email-transaction",
      payload,
      {
        headers: {
          "X-API-KEY": apiKey,
        },
      }
    );
    return response;
  };

  return {
    list,
    listLogs,
    updateStatus,
    remove,
    testWebhook,
  };
}

