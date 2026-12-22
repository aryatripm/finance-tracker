import { WebResponse } from "@/lib/types/web-response";
import { ApiKeyRequest, ApiKeyResponse } from "../models/apikeys-model";
import httpClient from "@/lib/helpers/http-client";
import { buildQueryString } from "@/lib/helpers/query-builder";

export interface ApiKeysRepository {
  create(req: ApiKeyRequest): Promise<WebResponse<ApiKeyResponse>>;
  rotate(req: ApiKeyRequest): Promise<WebResponse<ApiKeyResponse>>;
  get(): Promise<WebResponse<ApiKeyResponse>>;
  list(
    page?: number,
    size?: number,
    sort?: string,
    filter?: string,
  ): Promise<WebResponse<Array<ApiKeyResponse>>>;
  revoke(apiKey: string): Promise<WebResponse<string>>;
}

export default function apiKeysRepository(): ApiKeysRepository {
  const get = async (): Promise<WebResponse<ApiKeyResponse>> => {
    const response = await httpClient.get<WebResponse<ApiKeyResponse>>("api-keys/me");
    return response;
  };

  const list = async (
    page?: number,
    size?: number,
    sort?: string,
    filter?: string,
  ): Promise<WebResponse<Array<ApiKeyResponse>>> => {
    const response = await httpClient.get<WebResponse<Array<ApiKeyResponse>>>(
      `api-keys/${buildQueryString({ page, size, sort, filter })}`,
    );
    return response;
  };

  const create = async (req: ApiKeyRequest): Promise<WebResponse<ApiKeyResponse>> => {
    const response = await httpClient.post<WebResponse<ApiKeyResponse>>(`api-keys/`, req);
    return response;
  };

  const rotate = async (req: ApiKeyRequest): Promise<WebResponse<ApiKeyResponse>> => {
    const response = await httpClient.post<WebResponse<ApiKeyResponse>>(`api-keys/rotate`, req);
    return response;
  };

  const revoke = async (apiKey: string): Promise<WebResponse<string>> => {
    const response = await httpClient.delete<WebResponse<string>>(
      `api-keys/${buildQueryString({ key: apiKey })}`,
    );
    return response;
  };

  return {
    get,
    list,
    revoke,
    create,
    rotate,
  };
}
