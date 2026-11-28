import transactionCategoryRepository from "@/lib/features/transaction/repositories/transaction-category-repository";
import { transactionCategorySchema } from "@/lib/features/transaction/validations/transaction-category-validation";
import { parseFiltersState, parseSortingState } from "@/lib/helpers/query-helper";
import { SortingState } from "@tanstack/react-table";

export async function getById(id: number) {
  try {
    const res = await transactionCategoryRepository().get(id);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Transaction Category Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function getAll(
  page: number = 0,
  size: number = 100,
  sorting: SortingState = [],
  columnFilters: any = [],
  globalFilter: string = "",
) {
  try {
    const res = await transactionCategoryRepository().list(
      page,
      size,
      parseSortingState(sorting),
      parseFiltersState(columnFilters, globalFilter, ["name"]),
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
    console.error("Transaction Category Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function getAllParent(
  page: number = 0,
  size: number = 100,
  sorting: SortingState = [],
  columnFilters: any = [],
  globalFilter: string = "",
) {
  try {
    const res = await transactionCategoryRepository().listParent(
      page,
      size,
      parseSortingState(sorting),
      parseFiltersState(columnFilters, globalFilter, ["name"]),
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
    console.error("Transaction Category Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function createTransactionCategoryAction(_prevState: any, formData: FormData) {
  try {
    const requestData = transactionCategorySchema.safeParse({
      name: formData.get("name") as string,
      icon: formData.get("icon") ? (formData.get("icon") as string) : null,
      parentId: formData.get("parentId") ? Number(formData.get("parentId")) : undefined,
      budget: formData.get("budget") === null || formData.get("budget") === "" ? 0 : Number(formData.get("budget")),
      isEdit: false,
    });

    if (!requestData.success) {
      throw new Error(requestData.error.message);
    }

    const res = await transactionCategoryRepository().create(requestData.data);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("JWT Create Transaction Category Action Error:", error);
    return {
      errors: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function updateTransactionCategoryAction(_prevState: any, formData: FormData) {
  try {
    const requestData = transactionCategorySchema.safeParse({
      name: formData.get("name") as string,
      icon: formData.get("icon") ? (formData.get("icon") as string) : null,
      parentId: formData.get("parentId") ? Number(formData.get("parentId")) : null,
      budget: formData.get("budget") === null || formData.get("budget") === "" ? 0 : Number(formData.get("budget")),
      isEdit: true,
    });

    if (!requestData.success) {
      throw new Error(requestData.error.message);
    }

    const res = await transactionCategoryRepository().update(
      requestData.data,
      Number(formData.get("id") as string),
    );

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("JWT Update Transaction Category Action Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function deleteTransactionCategoryAction(id: number) {
  try {
    const res = await transactionCategoryRepository().delete(id);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("JWT Delete Transaction Category Action Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}
