import httpClient from "@/lib/helpers/http-client";
import { LoginRequest, LoginResponse } from "../models/login-model";
import { UserResponse } from "../../user/models/user-model";
import { WebResponse } from "@/lib/types/web-response";
import { RegisterRequest, RegisterResponse } from "../models/register-model";
import { ChangePasswordRequest } from "../models/change-password-model";
import { ModuleGroupResponse } from "../../module-group/models/module-group-model";
import { SidebarResponse } from "../../menu/models/menu-model";

export interface AuthRepository {
  login(req: LoginRequest): Promise<WebResponse<LoginResponse>>;
  register(req: RegisterRequest): Promise<WebResponse<RegisterResponse>>;
  logout(): Promise<void>;
  refreshToken(): Promise<WebResponse<LoginResponse>>;
  getUser(): Promise<WebResponse<UserResponse>>;
  parent(): Promise<WebResponse<Array<SidebarResponse>>>;
  changePassword(req: ChangePasswordRequest): Promise<WebResponse<{ message: string }>>;
  forgotPassword(req: { email: string }): Promise<WebResponse<{ message: string }>>;
  resetPassword(req: { token: string; newPassword: string; confirmPassword: string }): Promise<WebResponse<{ message: string }>>;
}

export default function authRepository(): AuthRepository {
  const login = async (
    req: LoginRequest
  ): Promise<WebResponse<LoginResponse>> => {
    const response = await httpClient.post<WebResponse<LoginResponse>>(
      "auth/login",
      req
    );
    return response;
  };

  const register = async (
    req: RegisterRequest
  ): Promise<WebResponse<RegisterResponse>> => {
    const response = await httpClient.post<WebResponse<RegisterResponse>>(
      "auth/register",
      req
    );
    return response;
  };

  const logout = async (): Promise<void> => {
    await httpClient.post<void>("auth/logout");
  };

  const refreshToken = async (): Promise<WebResponse<LoginResponse>> => {
    const response = await httpClient.post<WebResponse<LoginResponse>>(
      "auth/refresh-token"
    );
    return response;
  };

  const getUser = async (): Promise<WebResponse<UserResponse>> => {
    const response = await httpClient.get<WebResponse<UserResponse>>(
      "profiles/current"
    );
    return response;
  };

  const parent = async (): Promise<WebResponse<Array<SidebarResponse>>> => {
    const response = await httpClient.get<WebResponse<Array<SidebarResponse>>>(
      "profiles/menus"
    );
    return response;
  };

  const changePassword = async (req: ChangePasswordRequest): Promise<WebResponse<{ message: string }>> => {
    const response = await httpClient.patch<WebResponse<{ message: string }>>(
      "profiles/change-password",
      req
    );
    return response;
  };

  const forgotPassword = async (req: { email: string }): Promise<WebResponse<{ message: string }>> => {
    const response = await httpClient.post<WebResponse<{ message: string }>>(
      "auth/forgot-password",
      req
    );
    return response;
  };

  const resetPassword = async (req: {
    token: string;
    newPassword: string;
    confirmPassword: string;
  }): Promise<WebResponse<{ message: string }>> => {
    const response = await httpClient.post<WebResponse<{ message: string }>>(
      "auth/reset-password",
      req
    );
    return response;
  };

  return {
    login,
    register,
    logout,
    refreshToken,
    getUser,
    parent,
    changePassword,
    forgotPassword,
    resetPassword,
  };
}
