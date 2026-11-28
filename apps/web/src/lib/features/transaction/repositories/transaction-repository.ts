import httpClient from "@/lib/helpers/http-client";
import { buildQueryString } from "@/lib/helpers/query-builder";
import { WebResponse } from "@/lib/types/web-response";
import {
  TransactionBulkRequest,
  TransactionRequest,
  TransactionResponse,
  UpdateCategoryBulkRequest,
} from "../models/transaction-model";
import { TransactionOverviewResponse } from "../models/transaction-overview-model";

export interface TransactionRepository {
  create(req: TransactionRequest): Promise<WebResponse<TransactionResponse>>;
  createBulk(req: TransactionBulkRequest): Promise<WebResponse<Array<TransactionResponse>>>;
  get(id: number): Promise<WebResponse<TransactionResponse>>;
  list(
    page?: number,
    size?: number,
    sort?: string,
    filter?: string,
  ): Promise<WebResponse<Array<TransactionResponse>>>;
  update(req: TransactionRequest, id: number): Promise<WebResponse<TransactionResponse>>;
  delete(id: number): Promise<WebResponse<string>>;
  overview(): Promise<WebResponse<TransactionOverviewResponse>>;
  import(formData: FormData): Promise<
    WebResponse<
      Array<{
        isDuplicate: boolean;
        existingTransaction?: TransactionResponse;
        transaction: TransactionResponse;
      }>
    >
  >;
  updateCategoryBulk(
    req: UpdateCategoryBulkRequest,
  ): Promise<WebResponse<Array<TransactionResponse>>>;
}

export default function transactionRepository(): TransactionRepository {
  const create = async (req: TransactionRequest): Promise<WebResponse<TransactionResponse>> => {
    const response = await httpClient.post<WebResponse<TransactionResponse>>("transactions/", req);
    return response;
  };

  const createBulk = async (
    req: TransactionBulkRequest,
  ): Promise<WebResponse<Array<TransactionResponse>>> => {
    const response = await httpClient.post<WebResponse<Array<TransactionResponse>>>(
      "transactions/bulk",
      req,
    );
    return response;
  };

  const get = async (id: number): Promise<WebResponse<TransactionResponse>> => {
    const response = await httpClient.get<WebResponse<TransactionResponse>>(`transactions/${id}`);
    return response;
  };

  const list = async (
    page?: number,
    size?: number,
    sort?: string,
    filter?: string,
  ): Promise<WebResponse<Array<TransactionResponse>>> => {
    const response = await httpClient.get<WebResponse<Array<TransactionResponse>>>(
      `transactions/${buildQueryString({ page, size, sort, filter })}`,
    );
    return response;
  };

  const update = async (
    req: TransactionRequest,
    id: number,
  ): Promise<WebResponse<TransactionResponse>> => {
    const response = await httpClient.put<WebResponse<TransactionResponse>>(
      `transactions/${id}`,
      req,
    );
    return response;
  };

  const deleteTransaction = async (id: number): Promise<WebResponse<string>> => {
    const response = await httpClient.delete<WebResponse<string>>(`transactions/${id}`);
    return response;
  };

  const overview = async (): Promise<WebResponse<TransactionOverviewResponse>> => {
    const response =
      await httpClient.get<WebResponse<TransactionOverviewResponse>>("transactions/overview");
    return response;
  };

  const importFiles = async (
    formData: FormData,
  ): Promise<
    WebResponse<
      Array<{
        isDuplicate: boolean;
        existingTransaction?: TransactionResponse;
        transaction: TransactionResponse;
      }>
    >
  > => {
    const response = await httpClient.postMultiPart<
      WebResponse<
        Array<{
          isDuplicate: boolean;
          existingTransaction?: TransactionResponse;
          transaction: TransactionResponse;
        }>
      >
    >("transactions/import", formData);
    return response;
  };

  const updateCategoryBulk = async (
    req: UpdateCategoryBulkRequest,
  ): Promise<WebResponse<Array<TransactionResponse>>> => {
    const response = await httpClient.put<WebResponse<Array<TransactionResponse>>>(
      "transactions/bulk/category",
      req,
    );
    return response;
  };

  return {
    create,
    createBulk,
    get,
    list,
    update,
    delete: deleteTransaction,
    overview,
    import: importFiles,
    updateCategoryBulk,
  };
}
