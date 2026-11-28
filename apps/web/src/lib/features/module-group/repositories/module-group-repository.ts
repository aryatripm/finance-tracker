import httpClient from "@/lib/helpers/http-client";
import { buildQueryString } from "@/lib/helpers/query-builder";
import { WebResponse } from "@/lib/types/web-response";
import { ModuleGroupRequest, ModuleGroupResponse } from "../models/module-group-model";

export interface ModuleGroupRepository {
  create(req: ModuleGroupRequest): Promise<WebResponse<ModuleGroupResponse>>;
  get(id: number): Promise<WebResponse<ModuleGroupResponse>>;
  list(
    page?: number,
    size?: number,
    sort?: string,
    filter?: string
  ): Promise<WebResponse<Array<ModuleGroupResponse>>>;
  update(req: ModuleGroupRequest, id: number): Promise<WebResponse<ModuleGroupResponse>>;
  delete(id: number): Promise<WebResponse<string>>;
}

export default function moduleGroupRepository(): ModuleGroupRepository {
  const create = async (
    req: ModuleGroupRequest
  ): Promise<WebResponse<ModuleGroupResponse>> => {
    const response = await httpClient.post<WebResponse<ModuleGroupResponse>>(
      "module-groups/",
      req
    );
    return response;
  };

  const get = async (id: number): Promise<WebResponse<ModuleGroupResponse>> => {
    const response = await httpClient.get<WebResponse<ModuleGroupResponse>>(
      `module-groups/${id}`
    );
    return response;
  };

  const list = async (
    page?: number,
    size?: number,
    sort?: string,
    filter?: string
  ): Promise<WebResponse<Array<ModuleGroupResponse>>> => {
    const response = await httpClient.get<WebResponse<Array<ModuleGroupResponse>>>(
      `module-groups/${buildQueryString({ page, size, sort, filter })}`
    );
    return response;
  };

  const update = async (
    req: ModuleGroupRequest,
    id: number
  ): Promise<WebResponse<ModuleGroupResponse>> => {
    const response = await httpClient.put<WebResponse<ModuleGroupResponse>>(
      `module-groups/${id}`,
      req
    );
    return response;
  };

  const deleteModuleGroup = async (id: number): Promise<WebResponse<string>> => {
    const response = await httpClient.delete<WebResponse<string>>(
      `module-groups/${id}`
    );
    return response;
  };

  return {
    create,
    get,
    list,
    update,
    delete: deleteModuleGroup,
  };
}
