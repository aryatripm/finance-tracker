import httpClient from "@/lib/helpers/http-client";
import { buildQueryString } from "@/lib/helpers/query-builder";
import { WebResponse } from "@/lib/types/web-response";
import { ModuleRequest, ModuleResponse } from "../models/module-model";

export interface ModuleRepository {
  create(req: ModuleRequest): Promise<WebResponse<ModuleResponse>>;
  get(id: number): Promise<WebResponse<ModuleResponse>>;
  list(
    page?: number,
    size?: number,
    sort?: string,
    filter?: string
  ): Promise<WebResponse<Array<ModuleResponse>>>;
  update(req: ModuleRequest, id: number): Promise<WebResponse<ModuleResponse>>;
  delete(id: number): Promise<WebResponse<string>>;
}

export default function moduleRepository(): ModuleRepository {
  const create = async (
    req: ModuleRequest
  ): Promise<WebResponse<ModuleResponse>> => {
    const response = await httpClient.post<WebResponse<ModuleResponse>>(
      "modules/",
      req
    );
    return response;
  };

  const get = async (id: number): Promise<WebResponse<ModuleResponse>> => {
    const response = await httpClient.get<WebResponse<ModuleResponse>>(
      `modules/${id}`
    );
    return response;
  };

  const list = async (
    page?: number,
    size?: number,
    sort?: string,
    filter?: string
  ): Promise<WebResponse<Array<ModuleResponse>>> => {
    const response = await httpClient.get<WebResponse<Array<ModuleResponse>>>(
      `modules/${buildQueryString({ page, size, sort, filter })}`
    );
    return response;
  };

  const update = async (
    req: ModuleRequest,
    id: number
  ): Promise<WebResponse<ModuleResponse>> => {
    const response = await httpClient.put<WebResponse<ModuleResponse>>(
      `modules/${id}`,
      req
    );
    return response;
  };

  const deleteModule = async (id: number): Promise<WebResponse<string>> => {
    const response = await httpClient.delete<WebResponse<string>>(
      `modules/${id}`
    );
    return response;
  };

  return {
    create,
    get,
    list,
    update,
    delete: deleteModule,
  };
}
