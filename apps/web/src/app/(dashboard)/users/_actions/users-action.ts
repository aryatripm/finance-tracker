import authRepository from "@/lib/features/auth/repositories/auth-repository";
import { registerSchema } from "@/lib/features/auth/validations/auth-validation";
import roleRepository from "@/lib/features/role/repositories/role-repository";
import userRepository from "@/lib/features/user/repositories/user-repository";
import { userUpdateSchema } from "@/lib/features/user/validations/users-validation";
import {
  parseFiltersState,
  parseSortingState,
} from "@/lib/helpers/query-helper";
import { SortingState } from "@tanstack/react-table";

export async function getAll(
  page: number = 0,
  size: number = 10,
  sorting: SortingState = [],
  columnFilters: any = [],
  globalFilter: string = ""
) {
  try {
    const res = await userRepository().list(
      page,
      size,
      parseSortingState(sorting),
      parseFiltersState(columnFilters, globalFilter, ["username", "email"])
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
    console.error("Menu Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function getAllRoles() {
  try {
    const res = await roleRepository().list(0, 100, "", "");

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Roles Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function createUserAction(_prevState: any, formData: FormData) {
  try {
    const requestData = registerSchema.safeParse({
      username: formData.get("username") as string,
      email: formData.get("email") as string,
      password: formData.get("password") as string,
    });

    if (!requestData.success) {
      throw new Error(requestData.error.message);
    }

    const res = await authRepository().register(requestData.data);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("JWT Create User Action Error:", error);
    return {
      errors: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function updateUserAction(_prevState: any, formData: FormData) {
  try {
    const requestData = userUpdateSchema.safeParse({
      userId: formData.get("userId") as string,
      roleIds: formData.getAll("roleIds") as string[],
    });

    if (!requestData.success) {
      throw new Error(requestData.error.message);
    }

    const res = await userRepository().updateRole(requestData.data);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("JWT Update Module Action Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function deleteUser(id: string) {
  try {
    const res = await userRepository().delete(id);
    if (res.errors) {
      throw new Error(res.errors);
    }
    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("User Delete Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}
