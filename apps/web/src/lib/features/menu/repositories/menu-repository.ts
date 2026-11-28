import httpClient from "@/lib/helpers/http-client";
import { buildQueryString } from "@/lib/helpers/query-builder";
import { WebResponse } from "@/lib/types/web-response";
import {
  CreateMenuRequest,
  MenuResponse,
  UpdateMenuRequest,
} from "../models/menu-model";

export interface MenuRepository {
  create(req: CreateMenuRequest): Promise<WebResponse<MenuResponse>>;
  get(id: number): Promise<WebResponse<MenuResponse>>;
  list(
    page?: number,
    size?: number,
    sort?: string,
    filter?: string
  ): Promise<WebResponse<Array<MenuResponse>>>;
  parent(): Promise<WebResponse<Array<MenuResponse>>>;
  update(req: UpdateMenuRequest, id: number): Promise<WebResponse<MenuResponse>>;
  delete(id: number): Promise<WebResponse<string>>;
  deleteBulk(ids: number[]): Promise<WebResponse<string>>;
}

export default function menuRepository(): MenuRepository {
  const create = async (
    req: CreateMenuRequest
  ): Promise<WebResponse<MenuResponse>> => {
    const response = await httpClient.post<WebResponse<MenuResponse>>(
      "menus/",
      req
    );
    return response;
  };

  const get = async (id: number): Promise<WebResponse<MenuResponse>> => {
    const response = await httpClient.get<WebResponse<MenuResponse>>(
      `menus/${id}`
    );
    return response;
  };

  const list = async (
    page?: number,
    size?: number,
    sort?: string,
    filter?: string
  ): Promise<WebResponse<Array<MenuResponse>>> => {
    const response = await httpClient.get<WebResponse<Array<MenuResponse>>>(
      `menus/${buildQueryString({ page, size, sort, filter })}`
    );
    return response;
  };

  const parent = async (): Promise<WebResponse<Array<MenuResponse>>> => {
    const response = await httpClient.get<WebResponse<Array<MenuResponse>>>(
      "menus/parent"
    );
    return response;
  };

  const update = async (
    req: UpdateMenuRequest,
    id: number
  ): Promise<WebResponse<MenuResponse>> => {
    const response = await httpClient.put<WebResponse<MenuResponse>>(
      `menus/${id}`,
      req
    );
    return response;
  };

  const deleteMenu = async (id: number): Promise<WebResponse<string>> => {
    const response = await httpClient.delete<WebResponse<string>>(
      `menus/${id}`
    );
    return response;
  };

  const deleteBulk = async (ids: number[]): Promise<WebResponse<string>> => {
    const response = await httpClient.post<WebResponse<string>>(`menus/bulk`, {
      data: ids,
    });
    return response;
  };

  return {
    create,
    get,
    list,
    parent,
    update,
    delete: deleteMenu,
    deleteBulk,
  };
}
