import moduleRepository from "@/lib/features/module/repositories/module-repository";
import { moduleSchema } from "@/lib/features/module/validations/module-validation";
import {
  parseFiltersState,
  parseSortingState,
} from "@/lib/helpers/query-helper";
import { SortingState } from "@tanstack/react-table";
import { ModuleRequest } from "@/lib/features/module/models/module-model";

export async function getById(id: number) {
  try {
    const res = await moduleRepository().get(id);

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

export async function getAllForDialog(
  page: number = 0,
  size: number = 100,
  filter?: string
) {
  try {
    const res = await moduleRepository().list(page, size, undefined, filter);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Module Load Error:", error);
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
    const res = await moduleRepository().list(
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
    console.error("Menu Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function createModuleAction(_prevState: any, formData: FormData) {
  try {
    const requestData = moduleSchema.safeParse({
      name: formData.get("name") as string,
      moduleGroupId: formData.get("moduleGroupId") as string,
      isEdit: false,
    });

    if (!requestData.success) {
      throw new Error(requestData.error.message);
    }

    const res = await moduleRepository().create(requestData.data as ModuleRequest);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("JWT Create Module Action Error:", error);
    return {
      errors: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function updateModuleAction(_prevState: any, formData: FormData) {
  try {
    const requestData = moduleSchema.safeParse({
      id: formData.get("id") as string,
      name: formData.get("name") as string,
      moduleGroupId: formData.get("moduleGroupId") as string,
      isEdit: true,
    });

    const res = await moduleRepository().update(
      requestData.data as ModuleRequest,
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
    console.error("JWT Update Module Action Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function deleteModuleAction(id: number) {
  try {
    const res = await moduleRepository().delete(id);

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
