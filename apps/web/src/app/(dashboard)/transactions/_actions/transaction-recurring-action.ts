"use server";

import transactionRecurringRepository from "@/lib/features/transaction/repositories/transaction-recurring-repository";
import { transactionRecurringSchema } from "@/lib/features/transaction/validations/transaction-recurring-validation";
import { parseFiltersState, parseSortingState } from "@/lib/helpers/query-helper";
import { SortingState } from "@tanstack/react-table";

export async function getRecurringList(
  page: number = 0,
  size: number = 10,
  sorting: SortingState = [],
  columnFilters: any = [],
  globalFilter: string = "",
) {
  try {
    const res = await transactionRecurringRepository().list(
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
    console.error("Recurring Transaction Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function getRecurringById(id: number) {
  try {
    const res = await transactionRecurringRepository().get(id);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Recurring Transaction Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function getRecurringOccurrences(startDate: string, endDate: string) {
  try {
    const res = await transactionRecurringRepository().getOccurrences(startDate, endDate);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
      paging: res.paging,
    };
  } catch (error) {
    console.error("Recurring Transaction Occurrences Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function createRecurringAction(_prevState: any, formData: FormData) {
  try {
    const requestData = transactionRecurringSchema.safeParse({
      name: formData.get("name") as string,
      period: formData.get("period") as string,
      frequency: Number(formData.get("frequency")),
      startDate: formData.get("startDate") as string,
      isEdit: false,
    });

    if (!requestData.success) {
      throw new Error(requestData.error.message);
    }

    const res = await transactionRecurringRepository().create(requestData.data);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Create Recurring Transaction Action Error:", error);
    return {
      errors: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function updateRecurringAction(_prevState: any, formData: FormData) {
  try {
    const requestData = transactionRecurringSchema.safeParse({
      name: formData.get("name") as string,
      period: formData.get("period") as string,
      frequency: Number(formData.get("frequency")),
      startDate: formData.get("startDate") as string,
      isEdit: true,
    });

    if (!requestData.success) {
      throw new Error(requestData.error.message);
    }

    const res = await transactionRecurringRepository().update(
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
    console.error("Update Recurring Transaction Action Error:", error);
    return {
      errors: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function deleteRecurringAction(id: number) {
  try {
    const res = await transactionRecurringRepository().delete(id);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Delete Recurring Transaction Action Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}
