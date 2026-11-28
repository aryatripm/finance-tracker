import { getAuthTokens } from "@/app/(auth)/_actions/auth-action";
import { WebResponse } from "../types/web-response";

export interface BaseHttpClientConfig {
  baseUrl?: string;
  headers?: Record<string, string>;
}

export class BaseHttpClient {
  baseUrl: string;
  headers?: Record<string, string>;

  constructor(config: BaseHttpClientConfig) {
    this.baseUrl = config.baseUrl ?? "";
    this.headers = config.headers ?? {};
  }

  getDefaultHeaders(): Record<string, string> {
    return {
      "Content-Type": "application/json",
    };
  }

  getMultipartHeaders(): Record<string, string> {
    return {
      "Content-Type": "multipart/form-data", // Let the browser set it including the boundary
    };
  }

  async getAuthToken() {
    const { accessToken } = await getAuthTokens();
    return { accessToken };
  }

  async getRefreshToken() {
    const { refreshToken } = await getAuthTokens();
    return { refreshToken };
  }

  private handleError(error: unknown): never {
    if (error instanceof Error) {
      throw error;
    }
    if (typeof error === "string") {
      throw new Error(error);
    }
    throw new Error(String(error) || "An unexpected error occurred");
  }

  private async handleResponse<T>(response: Response): Promise<T> {
    if (!response.ok) {
      if (response.status === 403) {
        const contentType = response.headers.get("content-type");
        if (contentType && contentType.includes("application/json")) {
          try {
            const errorBody = (await response.json()) as WebResponse<null>;
            return {
              ...errorBody,
              errors: errorBody?.errors || "Anda tidak memiliki hak akses untuk fitur ini",
            } as T;
          } catch {
            // ignore JSON parse error
          }
        }
        throw new Error("Anda tidak memiliki hak akses untuk fitur ini");
      }

      const contentType = response.headers.get("content-type");
      if (contentType && contentType.includes("application/json")) {
        const errorBody = (await response.json()) as WebResponse<null>;
        if (errorBody?.errors) {
          return errorBody as T;
        }
      }
      const errorText = await response.text().catch(() => "");
      throw new Error(errorText || `Request failed with status ${response.status}`);
    }
    return response.json() as T;
  }

  updateConfig(config: BaseHttpClientConfig): void {
    if (config.baseUrl) this.baseUrl = config.baseUrl;
    if (config.headers) this.headers = { ...this.headers, ...config.headers };
  }

  private async buildHeaders(
    headers: Record<string, string> = {},
  ): Promise<Record<string, string>> {
    const { accessToken } = await this.getAuthToken();
    return {
      ...this.getDefaultHeaders(),
      ...this.headers,
      ...headers,
      Authorization: `Bearer ${accessToken}`,
    };
  }

  private async buildHeadersRefresh(): Promise<Record<string, string>> {
    const { refreshToken } = await this.getRefreshToken();
    return {
      ...this.getDefaultHeaders(),
      ...this.headers,
      Authorization: `Bearer ${refreshToken}`,
    };
  }

  private buildPublicHeaders(
    headers: Record<string, string> = {},
  ): Record<string, string> {
    return {
      ...this.getDefaultHeaders(),
      ...this.headers,
      ...headers,
    };
  }

  private async makeRequest<T>(url: string, config: RequestInit): Promise<T> {
    try {
      const headers =
        url !== "auth/refresh-token"
          ? await this.buildHeaders(config.headers as Record<string, string>)
          : await this.buildHeadersRefresh();
      const requestOptions = {
        ...config,
        headers,
      };

      if (config.method === "GET" || config.method === "HEAD") {
        delete requestOptions.body;
      }

      const response = await fetch(`${this.baseUrl}${url}`, requestOptions);

      return await this.handleResponse<T>(response);
    } catch (error) {
      return this.handleError(error);
    }
  }

  private async makePublicRequest<T>(url: string, config: RequestInit): Promise<T> {
    try {
      const headers = this.buildPublicHeaders(config.headers as Record<string, string>);
      const requestOptions = {
        ...config,
        headers,
      };

      if (config.method === "GET" || config.method === "HEAD") {
        delete requestOptions.body;
      }

      const response = await fetch(`${this.baseUrl}${url}`, requestOptions);

      return await this.handleResponse<T>(response);
    } catch (error) {
      return this.handleError(error);
    }
  }

  async get<T>(url: string, config?: RequestInit): Promise<T> {
    return this.makeRequest<T>(url, {
      ...config,
      method: "GET",
    });
  }

  async publicGet<T>(url: string, config?: RequestInit): Promise<T> {
    return this.makePublicRequest<T>(url, {
      ...config,
      method: "GET",
    });
  }

  async post<T>(url: string, data?: object, config?: RequestInit): Promise<T> {
    return this.makeRequest<T>(url, {
      ...config,
      body: JSON.stringify(data),
      method: "POST",
    });
  }

  async publicPost<T>(url: string, data?: object, config?: RequestInit): Promise<T> {
    return this.makePublicRequest<T>(url, {
      ...config,
      body: JSON.stringify(data),
      method: "POST",
    });
  }

  async postMultiPart<T>(url: string, data?: FormData, config?: RequestInit): Promise<T> {
    try {
      const { accessToken } = await this.getAuthToken();
      const headers = {
        Authorization: `Bearer ${accessToken}`,
      };
      const requestOptions = {
        ...config,
        headers,
        body: data,
        method: "POST",
      };

      const response = await fetch(`${this.baseUrl}${url}`, requestOptions);

      return await this.handleResponse<T>(response);
    } catch (error) {
      return this.handleError(error);
    }
  }

  async patch<T>(url: string, data?: object, config?: RequestInit): Promise<T> {
    return this.makeRequest<T>(url, {
      ...config,
      body: JSON.stringify(data),
      method: "PATCH",
    });
  }

  async delete<T>(url: string, config?: RequestInit): Promise<T> {
    return this.makeRequest<T>(url, {
      ...config,
      method: "DELETE",
    });
  }

  async put<T>(url: string, data?: object, config?: RequestInit): Promise<T> {
    return this.makeRequest<T>(url, {
      ...config,
      body: JSON.stringify(data),
      method: "PUT",
    });
  }

  async postBlob(url: string, data?: object, config?: RequestInit): Promise<Blob> {
    try {
      const headers = await this.buildHeaders(config?.headers as Record<string, string>);
      const requestOptions = {
        ...config,
        headers,
        method: "POST",
        body: JSON.stringify(data),
      };

      const response = await fetch(`${this.baseUrl}${url}`, requestOptions);

      if (!response.ok) {
        if (response.status === 403) {
          return this.handleError("Anda tidak memiliki hak akses untuk fitur ini");
        }
        const contentType = response.headers.get("content-type");
        if (contentType && contentType.includes("application/json")) {
          const errorBody = (await response.json()) as WebResponse<null>;
          return this.handleError(errorBody?.errors || "Failed to generate file");
        }
        const errorText = await response.text().catch(() => "");
        return this.handleError(errorText || `Request failed with status ${response.status}`);
      }

      return await response.blob();
    } catch (error) {
      return this.handleError(error);
    }
  }

  /**
   * @deprecated Use `postBlob` instead.
   */
  async getBlob(url: string, data?: object, config?: RequestInit): Promise<Blob> {
    return this.postBlob(url, data, config);
  }
}

const httpClient = new BaseHttpClient({
  baseUrl:
    typeof window === "undefined"
      ? (process.env.BACKEND_API_URL ?? "") // Server-side
      : (process.env.NEXT_PUBLIC_BACKEND_API_URL ?? ""), // Client-side
});

export default httpClient;
