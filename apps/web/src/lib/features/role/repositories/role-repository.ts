import httpClient from "@/lib/helpers/http-client";
import { buildQueryString } from "@/lib/helpers/query-builder";
import { WebResponse } from "@/lib/types/web-response";
import {
  PermissionResponse,
  RoleRequest,
  RoleResponse,
} from "../models/role-model";

export interface RoleRepository {
  create(req: RoleRequest): Promise<WebResponse<RoleResponse>>;
  get(id: string): Promise<WebResponse<RoleResponse>>;
  getPermissions(): Promise<WebResponse<PermissionResponse>>;
  list(
    page?: number,
    size?: number,
    sort?: string,
    filter?: string
  ): Promise<WebResponse<Array<RoleResponse>>>;
  update(req: RoleRequest, id: string): Promise<WebResponse<RoleResponse>>;
  delete(id: string): Promise<WebResponse<RoleResponse>>;
}

export default function roleRepository(): RoleRepository {
  const create = async (
    req: RoleRequest
  ): Promise<WebResponse<RoleResponse>> => {
    const response = await httpClient.post<WebResponse<RoleResponse>>(
      "roles/",
      req
    );
    return response;
  };

  const get = async (id: string): Promise<WebResponse<RoleResponse>> => {
    const response = await httpClient.get<WebResponse<RoleResponse>>(
      `roles/${id}`
    );
    return response;
  };

  const getPermissions = async (): Promise<WebResponse<PermissionResponse>> => {
    const response = await httpClient.get<WebResponse<PermissionResponse>>(
      `roles/permissions`
    );
    return response;
  };

  const list = async (
    page?: number,
    size?: number,
    sort?: string,
    filter?: string
  ): Promise<WebResponse<Array<RoleResponse>>> => {
    const response = await httpClient.get<WebResponse<Array<RoleResponse>>>(
      `roles/${buildQueryString({ page, size, sort, filter })}`
    );
    return response;
  };

  const update = async (
    req: RoleRequest,
    id: string
  ): Promise<WebResponse<RoleResponse>> => {
    const response = await httpClient.put<WebResponse<RoleResponse>>(
      `roles/${id}`,
      req
    );
    return response;
  };

  const deleteRole = async (id: string): Promise<WebResponse<RoleResponse>> => {
    const response = await httpClient.delete<WebResponse<RoleResponse>>(
      `roles/${id}`
    );
    return response;
  };

  return {
    create,
    get,
    getPermissions,
    list,
    update,
    delete: deleteRole,
  };
}
