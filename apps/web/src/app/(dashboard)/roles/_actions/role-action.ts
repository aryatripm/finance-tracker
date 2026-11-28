import moduleRepository from "@/lib/features/module/repositories/module-repository";
import roleRepository from "@/lib/features/role/repositories/role-repository";
import { roleSchema } from "@/lib/features/role/validations/role-validation";
import {
  parseFiltersState,
  parseSortingState,
} from "@/lib/helpers/query-helper";
import { SortingState } from "@tanstack/react-table";

export async function getById(id: string) {
  try {
    const res = await roleRepository().get(id);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Role Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function getAll(
  page: number = 0,
  size: number = 10,
  sorting: SortingState = [],
  columnFilters: any = [],
  globalFilter: string = ""
) {
  try {
    const res = await roleRepository().list(
      page,
      size,
      parseSortingState(sorting),
      parseFiltersState(columnFilters, globalFilter, [
        "name",
        "modulePermissions.module.id",
      ])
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

export async function getAllPermissions() {
  try {
    const res = await roleRepository().getPermissions();
    if (res.errors) {
      throw new Error(res.errors);
    }
    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Get Permissions Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function getAllModules() {
  try {
    const res = await moduleRepository().list(0, 1000, "", "");
    if (res.errors) {
      throw new Error(res.errors);
    }
    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Get Modules Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function createRoleAction(_prevState: any, formData: FormData) {
  try {
    if (!formData.get("modules")) {
      throw new Error("Modules are required");
    }

    const requestData = roleSchema.safeParse({
      name: formData.get("name") as string,
      modules: formData
        .getAll("modules")
        .map((raw) => JSON.parse(raw as string)),
      isEdit: false,
    });

    if (!requestData.success) {
      throw new Error(requestData.error.message);
    }

    const res = await roleRepository().create(requestData.data);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("JWT Create Menu Action Error:", error);
    return {
      errors: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function updateRoleAction(_prevState: any, formData: FormData) {
  try {
    const requestData = roleSchema.safeParse({
      id: formData.get("id") as string,
      name: formData.get("name") as string,
      modules: formData
        .getAll("modules")
        .map((raw) => JSON.parse(raw as string)),
      isEdit: true,
    });

    const res = await roleRepository().update(
      requestData.data,
      formData.get("id") as string
    );

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("JWT Update Menu Action Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function deleteRoleAction(id: string) {
  try {
    const res = await roleRepository().delete(id);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("JWT Delete Menu Action Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}
