import httpClient from "@/lib/helpers/http-client";
import { buildQueryString } from "@/lib/helpers/query-builder";
import { WebResponse } from "@/lib/types/web-response";
import {
  AssetPriceRefreshResponse,
  AssetResponse,
  AssetSummaryResponse,
  CreateAssetRequest,
  UpdateAssetRequest,
} from "../models/asset-model";

export interface AssetRepository {
  create(req: CreateAssetRequest): Promise<WebResponse<AssetResponse>>;
  get(id: number): Promise<WebResponse<AssetResponse>>;
  list(
    page?: number,
    size?: number,
    sort?: string,
    filter?: string,
  ): Promise<WebResponse<Array<AssetResponse>>>;
  update(id: number, req: UpdateAssetRequest): Promise<WebResponse<AssetResponse>>;
  delete(id: number): Promise<WebResponse<string>>;
  summary(): Promise<WebResponse<AssetSummaryResponse>>;
  refreshPrices(force?: boolean): Promise<WebResponse<AssetPriceRefreshResponse>>;
}

export default function assetRepository(): AssetRepository {
  const create = async (req: CreateAssetRequest): Promise<WebResponse<AssetResponse>> => {
    const response = await httpClient.post<WebResponse<AssetResponse>>("assets/", req);
    return response;
  };

  const get = async (id: number): Promise<WebResponse<AssetResponse>> => {
    const response = await httpClient.get<WebResponse<AssetResponse>>(`assets/${id}`);
    return response;
  };

  const list = async (
    page?: number,
    size?: number,
    sort?: string,
    filter?: string,
  ): Promise<WebResponse<Array<AssetResponse>>> => {
    const response = await httpClient.get<WebResponse<Array<AssetResponse>>>(
      `assets/${buildQueryString({ page, size, sort, filter })}`,
    );
    return response;
  };

  const update = async (
    id: number,
    req: UpdateAssetRequest,
  ): Promise<WebResponse<AssetResponse>> => {
    const response = await httpClient.put<WebResponse<AssetResponse>>(`assets/${id}`, req);
    return response;
  };

  const deleteAsset = async (id: number): Promise<WebResponse<string>> => {
    const response = await httpClient.delete<WebResponse<string>>(`assets/${id}`);
    return response;
  };

  const summary = async (): Promise<WebResponse<AssetSummaryResponse>> => {
    const response = await httpClient.get<WebResponse<AssetSummaryResponse>>("assets/summary");
    return response;
  };

  const refreshPrices = async (force: boolean = false): Promise<WebResponse<AssetPriceRefreshResponse>> => {
    const response = await httpClient.post<WebResponse<AssetPriceRefreshResponse>>(
      `assets/refresh-prices?force=${force ? "true" : "false"}`,
    );
    return response;
  };

  return {
    create,
    get,
    list,
    update,
    delete: deleteAsset,
    summary,
    refreshPrices,
  };
}
