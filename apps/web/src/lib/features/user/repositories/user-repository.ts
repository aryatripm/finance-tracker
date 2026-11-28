import { WebResponse } from "@/lib/types/web-response";
import { UpdateRoleRequest, UserResponse } from "../models/user-model";
import httpClient from "@/lib/helpers/http-client";
import { buildQueryString } from "@/lib/helpers/query-builder";

export interface UserRepository {
  get(username: string): Promise<WebResponse<UserResponse>>;
  list(
    page?: number,
    size?: number,
    sort?: string,
    filter?: string
  ): Promise<WebResponse<Array<UserResponse>>>;
  delete(id: string): Promise<WebResponse<string>>;
  updateRole(req: UpdateRoleRequest): Promise<WebResponse<UserResponse>>;
}

export default function userRepository(): UserRepository {
  const get = async (username: string): Promise<WebResponse<UserResponse>> => {
    const response = await httpClient.get<WebResponse<UserResponse>>(
      `users/${username}`
    );
    return response;
  };

  const list = async (
    page?: number,
    size?: number,
    sort?: string,
    filter?: string
  ): Promise<WebResponse<Array<UserResponse>>> => {
    const response = await httpClient.get<WebResponse<Array<UserResponse>>>(
      `users/${buildQueryString({ page, size, sort, filter })}`
    );
    return response;
  };

  const updateRole = async (
    req: UpdateRoleRequest
  ): Promise<WebResponse<UserResponse>> => {
    const response = await httpClient.put<WebResponse<UserResponse>>(
      `roles/update-user`,
      req
    );
    return response;
  };
  const deleteUser = async (id: string): Promise<WebResponse<string>> => {
    const response = await httpClient.delete<WebResponse<string>>(
      `users/${id}`
    );
    return response;
  };

  return {
    get,
    list,
    delete: deleteUser,
    updateRole,
  };
}
