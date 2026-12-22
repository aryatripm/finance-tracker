import { TransactionRequest } from "@/lib/features/transaction/models/transaction-model";
import transactionCategoryRepository from "@/lib/features/transaction/repositories/transaction-category-repository";
import transactionRepository from "@/lib/features/transaction/repositories/transaction-repository";
import { transactionImportSchema } from "@/lib/features/transaction/validations/import-transaction-validation";
import { transactionSchema } from "@/lib/features/transaction/validations/transaction-validation";
import { parseFiltersState, parseSortingState } from "@/lib/helpers/query-helper";
import { SortingState } from "@tanstack/react-table";

export async function getById(id: number) {
  try {
    const res = await transactionRepository().get(id);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Transaction Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function getOverview() {
  try {
    const res = await transactionRepository().overview();

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Transaction Load Error:", error);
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
  globalFilter: string = "",
) {
  try {
    const res = await transactionRepository().list(
      page,
      size,
      parseSortingState(sorting) || "date desc",
      parseFiltersState(columnFilters, globalFilter, ["description"]),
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
    console.error("Transaction Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function getAllCategories(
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

export async function createTransactionAction(_prevState: any, formData: FormData) {
  try {
    const rawCategoryId = formData.get("categoryId");
    const rawRecurringId = formData.get("recurringId");
    const requestData = transactionSchema.safeParse({
      description: formData.get("description") as string,
      amount: formData.get("amount") as string,
      date: formData.get("date") as string,
      type: formData.get("type") as string,
      categoryId:
        rawCategoryId && rawCategoryId !== "null" ? Number(rawCategoryId) : undefined,
      recurringId:
        rawRecurringId && rawRecurringId !== "null" ? Number(rawRecurringId) : undefined,
      isEdit: false,
    });

    if (!requestData.success) {
      throw new Error(requestData.error.message);
    }

    const res = await transactionRepository().create(requestData.data);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("JWT Create Transaction Action Error:", error);
    return {
      errors: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function createBulkTransactionAction(
  _prevState: any,
  data: Array<TransactionRequest>,
) {
  try {
    if (data == null || data.length == 0) {
      throw new Error("No to insert");
    }

    const req = {
      transactions: data,
    };
    const res = await transactionRepository().createBulk(req);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("JWT Create Transaction Action Error:", error);
    return {
      errors: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function updateTransactionAction(_prevState: any, formData: FormData) {
  try {
    const rawCategoryId = formData.get("categoryId");
    const rawRecurringId = formData.get("recurringId");
    const requestData = transactionSchema.safeParse({
      description: formData.get("description") as string,
      amount: formData.get("amount") as string,
      date: formData.get("date") as string,
      type: formData.get("type") as string,
      categoryId:
        rawCategoryId && rawCategoryId !== "null" ? Number(rawCategoryId) : undefined,
      recurringId:
        rawRecurringId && rawRecurringId !== "null" ? Number(rawRecurringId) : undefined,
      isEdit: true,
    });

    if (!requestData.success) {
      throw new Error(requestData.error.message);
    }

    const res = await transactionRepository().update(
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
    console.error("JWT Update Transaction Action Error:", error);
    return {
      errors: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function deleteTransactionAction(id: number) {
  try {
    const res = await transactionRepository().delete(id);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("JWT Delete Transaction Action Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function importTransactionAction(_prevState: any, formData: FormData) {
  try {
    const requestData = transactionImportSchema.safeParse({
      files: formData.getAll("files"),
    });

    if (!requestData.success) {
      throw new Error(requestData.error.message);
    }

    const res = await transactionRepository().import(formData);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("JWT Import Transaction Action Error:", error);
    return {
      errors: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function updateBulkTransactionCategoryAction(
  transactionIds: number[],
  categoryId: number,
) {
  try {
    const res = await transactionRepository().updateCategoryBulk({
      transactionIds,
      categoryId,
    });

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("JWT Update Bulk Transaction Category Action Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}
