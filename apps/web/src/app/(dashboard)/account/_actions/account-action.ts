import authRepository from "@/lib/features/auth/repositories/auth-repository";
import { changePasswordSchema } from "@/lib/features/auth/validations/change-password-validation";
import apiKeysRepository from "@/lib/features/user/repositories/api-keys-repository";
import { apiKeySchema } from "@/lib/features/user/validations/api-keys-validation";
import { parseFiltersState, parseSortingState } from "@/lib/helpers/query-helper";
import { SortingState } from "@tanstack/react-table";

export async function currentUser() {
  try {
    const res = await authRepository().getUser();

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("User Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function getAllAPIKeys(
  page: number = 0,
  size: number = 10,
  sorting: SortingState = [],
  columnFilters: any = [],
  globalFilter: string = "",
) {
  try {
    const res = await apiKeysRepository().list(
      page,
      size,
      parseSortingState(sorting),
      parseFiltersState(columnFilters, globalFilter, ["name", "path", "icon", "parent.name"]),
    );

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
      paging: res.paging,
    };
  } catch (error) {
    console.error("API Keys Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function getById() {
  try {
    const res = await apiKeysRepository().get();

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("API Key Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function createAPIKeyAction(_prevState: any, formData: FormData) {
  try {
    const requestData = apiKeySchema.safeParse({
      name: formData.get("name") as string,
    });

    if (!requestData.success) {
      throw new Error(requestData.error.message);
    }

    const res = await apiKeysRepository().create(requestData.data);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("JWT Create API Key Action Error:", error);
    return {
      errors: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function revokeAPIKey(apiKey: string) {
  try {
    const res = await apiKeysRepository().revoke(apiKey);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("JWT Revoke API Key Action Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function changePassword(_prevState: any, formData: FormData) {
  try {
    const requestData = changePasswordSchema.safeParse({
      oldPassword: formData.get("oldPassword") as string,
      newPassword: formData.get("newPassword") as string,
      confirmPassword: formData.get("confirmPassword") as string,
    });

    if (!requestData.success) {
      throw new Error(requestData.error.message);
    }

    const res = await authRepository().changePassword(requestData.data);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Change Password Action Error:", error);
    return {
      errors: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}