import moduleGroupRepository from "@/lib/features/module-group/repositories/module-group-repository";
import { moduleGroupSchema } from "@/lib/features/module-group/validations/module-group-validation";
import {
  parseFiltersState,
  parseSortingState,
} from "@/lib/helpers/query-helper";
import { SortingState } from "@tanstack/react-table";
import { ModuleGroupRequest } from "@/lib/features/module-group/models/module-group-model";

export async function getById(id: number) {
  try {
    const res = await moduleGroupRepository().get(id);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Module Group Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function getAllForDialog(
  page: number = 0,
  size: number = 100,
  filter?: string
) {
  try {
    const res = await moduleGroupRepository().list(page, size, undefined, filter);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Module Group Load Error:", error);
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
    const res = await moduleGroupRepository().list(
      page,
      size,
      parseSortingState(sorting),
      parseFiltersState(columnFilters, globalFilter, ["name"])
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
    console.error("Module Group Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function createModuleGroupAction(_prevState: any, formData: FormData) {
  try {
    const requestData = moduleGroupSchema.safeParse({
      name: formData.get("name") as string,
      icon: formData.get("icon") as string,
      dashboardUrl: formData.get("dashboardUrl") as string,
      isEdit: false,
    });

    if (!requestData.success) {
      throw new Error(requestData.error.message);
    }

    const res = await moduleGroupRepository().create(requestData.data as ModuleGroupRequest);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Create Module Group Action Error:", error);
    return {
      errors: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function updateModuleGroupAction(_prevState: any, formData: FormData) {
  try {
    const requestData = moduleGroupSchema.safeParse({
      id: formData.get("id") as string,
      name: formData.get("name") as string,
      icon: formData.get("icon") as string,
      dashboardUrl: formData.get("dashboardUrl") as string,
      isEdit: true,
    });

    const res = await moduleGroupRepository().update(
      requestData.data as ModuleGroupRequest,
      Number(formData.get("id") as string)
    );

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Update Module Group Action Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function deleteModuleGroupAction(id: number) {
  try {
    const res = await moduleGroupRepository().delete(id);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Delete Module Group Action Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}
