import menuRepository from "@/lib/features/menu/repositories/menu-repository";
import { menuSchema } from "@/lib/features/menu/validations/menu-validation";
import moduleRepository from "@/lib/features/module/repositories/module-repository";
import roleRepository from "@/lib/features/role/repositories/role-repository";
import { parseFiltersState, parseSortingState } from "@/lib/helpers/query-helper";
import { SortingState } from "@tanstack/react-table";
import { CreateMenuRequest, UpdateMenuRequest } from "@/lib/features/menu/models/menu-model";

export async function getAll(
  page: number = 0,
  size: number = 10,
  sorting: SortingState = [],
  columnFilters: any = [],
  globalFilter: string = "",
) {
  try {
    const res = await menuRepository().list(
      page,
      size,
      parseSortingState(sorting),
      parseFiltersState(columnFilters, globalFilter, ["name", "path", "icon", "parent.name", "module.name"]),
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

export async function getAllForDialog(page: number = 0, size: number = 10, filter: string = "") {
  try {
    const res = await menuRepository().list(page, size, "", filter);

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
    console.error("Modules Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function getAllParentMenu() {
  try {
    const res = await menuRepository().parent();

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Parent Menu Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function createMenuAction(_prevState: any, formData: FormData) {
  try {
    const rawParentId = formData.get("parentId");
    const parentId =
      rawParentId && rawParentId !== "null" && rawParentId !== "" && !Number.isNaN(Number(rawParentId))
        ? Number(rawParentId)
        : null;

    const rawModuleId = formData.get("moduleId");
    const moduleId =
      rawModuleId && rawModuleId !== "null" && rawModuleId !== "" && !Number.isNaN(Number(rawModuleId))
        ? Number(rawModuleId)
        : null;

    const requestData = menuSchema.safeParse({
      name: formData.get("name") as string,
      path: (formData.get("path") as string) || undefined,
      icon: (formData.get("icon") as string) || undefined,
      order: formData.get("order") ? Number(formData.get("order")) : 1,
      parentId,
      moduleId,
      isEdit: false,
    });

    if (!requestData.success) {
      throw new Error(requestData.error.message);
    }

    const payload: CreateMenuRequest = {
      name: requestData.data.name,
      path: requestData.data.path || undefined,
      icon: requestData.data.icon || undefined,
      order: requestData.data.order,
      parentId: requestData.data.parentId ?? null,
      moduleId: requestData.data.moduleId ?? null,
    };

    const res = await menuRepository().create(payload);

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

export async function updateMenuAction(_prevState: any, formData: FormData) {
  try {
    const rawParentId = formData.get("parentId");
    const parentId =
      rawParentId && rawParentId !== "null" && rawParentId !== "" && !Number.isNaN(Number(rawParentId))
        ? Number(rawParentId)
        : null;

    const rawModuleId = formData.get("moduleId");
    const moduleId =
      rawModuleId && rawModuleId !== "null" && rawModuleId !== "" && !Number.isNaN(Number(rawModuleId))
        ? Number(rawModuleId)
        : null;

    const requestData = menuSchema.safeParse({
      name: formData.get("name") as string,
      path: (formData.get("path") as string) || undefined,
      icon: (formData.get("icon") as string) || undefined,
      order: formData.get("order") ? Number(formData.get("order")) : 1,
      parentId,
      moduleId,
      isEdit: true,
    });

    if (!requestData.success) {
      throw new Error(requestData.error.message);
    }

    const payload: UpdateMenuRequest = {
      name: requestData.data.name,
      path: requestData.data.path || undefined,
      icon: requestData.data.icon || undefined,
      order: requestData.data.order,
      parentId: requestData.data.parentId ?? null,
      moduleId: requestData.data.moduleId ?? null,
    };

    const res = await menuRepository().update(payload, Number(formData.get("id")));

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

export async function deleteMenuAction(id: number) {
  try {
    const res = await menuRepository().delete(id);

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

export async function deleteBulkMenuAction(ids: number[]) {
  try {
    const res = await menuRepository().deleteBulk(ids);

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
