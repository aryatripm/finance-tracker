import httpClient from "@/lib/helpers/http-client";
import { buildQueryString } from "@/lib/helpers/query-builder";
import { WebResponse } from "@/lib/types/web-response";
import {
  TransactionRecurringRequest,
  TransactionRecurringResponse,
  TransactionOccurrence,
} from "../models/transaction-recurring-model";

export interface TransactionRecurringRepository {
  create(req: TransactionRecurringRequest): Promise<WebResponse<TransactionRecurringResponse>>;
  get(id: number): Promise<WebResponse<TransactionRecurringResponse>>;
  list(
    page?: number,
    size?: number,
    sort?: string,
    filter?: string,
  ): Promise<WebResponse<Array<TransactionRecurringResponse>>>;
  update(
    req: TransactionRecurringRequest,
    id: number,
  ): Promise<WebResponse<TransactionRecurringResponse>>;
  delete(id: number): Promise<WebResponse<string>>;
  getOccurrences(
    startDate: string,
    endDate: string,
  ): Promise<WebResponse<Array<TransactionOccurrence>>>;
}

export default function transactionRecurringRepository(): TransactionRecurringRepository {
  const create = async (
    req: TransactionRecurringRequest,
  ): Promise<WebResponse<TransactionRecurringResponse>> => {
    const response = await httpClient.post<WebResponse<TransactionRecurringResponse>>(
      "transactions/recurring/",
      req,
    );
    return response;
  };

  const get = async (id: number): Promise<WebResponse<TransactionRecurringResponse>> => {
    const response = await httpClient.get<WebResponse<TransactionRecurringResponse>>(
      `transactions/recurring/${id}`,
    );
    return response;
  };

  const list = async (
    page?: number,
    size?: number,
    sort?: string,
    filter?: string,
  ): Promise<WebResponse<Array<TransactionRecurringResponse>>> => {
    const response = await httpClient.get<WebResponse<Array<TransactionRecurringResponse>>>(
      `transactions/recurring/${buildQueryString({ page, size, sort, filter })}`,
    );
    return response;
  };

  const update = async (
    req: TransactionRecurringRequest,
    id: number,
  ): Promise<WebResponse<TransactionRecurringResponse>> => {
    const response = await httpClient.put<WebResponse<TransactionRecurringResponse>>(
      `transactions/recurring/${id}`,
      req,
    );
    return response;
  };

  const deleteRecurring = async (id: number): Promise<WebResponse<string>> => {
    const response = await httpClient.delete<WebResponse<string>>(`transactions/recurring/${id}`);
    return response;
  };

  const getOccurrences = async (
    startDate: string,
    endDate: string,
  ): Promise<WebResponse<Array<TransactionOccurrence>>> => {
    const response = await httpClient.get<WebResponse<Array<TransactionOccurrence>>>(
      `transactions/recurring/occurrences${buildQueryString({ startDate, endDate })}`,
    );
    return response;
  };

  return {
    create,
    get,
    list,
    update,
    delete: deleteRecurring,
    getOccurrences,
  };
}
