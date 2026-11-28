import httpClient from "@/lib/helpers/http-client";
import { buildQueryString } from "@/lib/helpers/query-builder";
import { WebResponse } from "@/lib/types/web-response";
import {
  TransactionCategoryRequest,
  TransactionCategoryResponse,
} from "../models/transaction-category-model";

export interface TransactionCategoryRepository {
  create(
    req: TransactionCategoryRequest
  ): Promise<WebResponse<TransactionCategoryResponse>>;
  get(id: number): Promise<WebResponse<TransactionCategoryResponse>>;
  list(
    page?: number,
    size?: number,
    sort?: string,
    filter?: string
  ): Promise<WebResponse<Array<TransactionCategoryResponse>>>;
  listParent(
    page?: number,
    size?: number,
    sort?: string,
    filter?: string
  ): Promise<WebResponse<Array<TransactionCategoryResponse>>>;
  update(
    req: TransactionCategoryRequest,
    id: number
  ): Promise<WebResponse<TransactionCategoryResponse>>;
  delete(id: number): Promise<WebResponse<string>>;
}

export default function transactionCategoryRepository(): TransactionCategoryRepository {
  const create = async (
    req: TransactionCategoryRequest
  ): Promise<WebResponse<TransactionCategoryResponse>> => {
    const response = await httpClient.post<
      WebResponse<TransactionCategoryResponse>
    >("transactions/categories/", req);
    return response;
  };

  const get = async (
    id: number
  ): Promise<WebResponse<TransactionCategoryResponse>> => {
    const response = await httpClient.get<
      WebResponse<TransactionCategoryResponse>
    >(`transactions/categories/${id}`);
    return response;
  };

  const list = async (
    page?: number,
    size?: number,
    sort?: string,
    filter?: string
  ): Promise<WebResponse<Array<TransactionCategoryResponse>>> => {
    const response = await httpClient.get<
      WebResponse<Array<TransactionCategoryResponse>>
    >(
      `transactions/categories/${buildQueryString({ page, size, sort, filter })}`
    );
    return response;
  };

  const listParent = async (
    page?: number,
    size?: number,
    sort?: string,
    filter?: string
  ): Promise<WebResponse<Array<TransactionCategoryResponse>>> => {
    const response = await httpClient.get<
      WebResponse<Array<TransactionCategoryResponse>>
    >(
      `transactions/categories/parents${buildQueryString({ page, size, sort, filter })}`
    );
    return response;
  };

  const update = async (
    req: TransactionCategoryRequest,
    id: number
  ): Promise<WebResponse<TransactionCategoryResponse>> => {
    const response = await httpClient.put<
      WebResponse<TransactionCategoryResponse>
    >(`transactions/categories/${id}`, req);
    return response;
  };
  const deleteTransactionCategory = async (
    id: number
  ): Promise<WebResponse<string>> => {
    const response = await httpClient.delete<WebResponse<string>>(
      `transactions/categories/${id}`
    );
    return response;
  };

  return {
    create,
    get,
    list,
    listParent,
    update,
    delete: deleteTransactionCategory,
  };
}
