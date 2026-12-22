"use server";

import assetRepository from "@/lib/features/asset/repositories/asset-repository";
import { assetSchema } from "@/lib/features/asset/validations/asset-validation";
import { parseFiltersState, parseSortingState } from "@/lib/helpers/query-helper";
import { SortingState } from "@tanstack/react-table";

export async function getAssetById(id: number) {
  try {
    const res = await assetRepository().get(id);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Asset Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function getAssetSummary() {
  try {
    const res = await assetRepository().summary();

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Asset Summary Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function getAssetsList(
  page: number = 0,
  size: number = 10,
  sorting: SortingState = [],
  columnFilters: any = [],
  globalFilter: string = "",
) {
  try {
    const res = await assetRepository().list(
      page,
      size,
      parseSortingState(sorting) || "id desc",
      parseFiltersState(columnFilters, globalFilter, ["name", "symbol"]),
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
    console.error("Assets List Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function createAssetAction(_prevState: any, formData: FormData) {
  try {
    const requestData = assetSchema.safeParse({
      name: formData.get("name") as string,
      type: formData.get("type") as string,
      symbol: formData.get("symbol") as string,
      quantity: formData.get("quantity") as string,
      purchasePrice: formData.get("purchasePrice") as string,
      currentPrice: formData.get("currentPrice") as string,
      currency: formData.get("currency") as string,
      purchaseDate: formData.get("purchaseDate") as string,
      notes: formData.get("notes") as string,
      isEdit: false,
    });

    if (!requestData.success) {
      throw new Error(requestData.error.message);
    }

    const res = await assetRepository().create(requestData.data);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Create Asset Action Error:", error);
    return {
      errors: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function updateAssetAction(_prevState: any, formData: FormData) {
  try {
    const id = Number(formData.get("id"));
    if (Number.isNaN(id) || !id) {
      throw new Error("Asset ID is required for updates");
    }

    const requestData = assetSchema.safeParse({
      name: formData.get("name") as string,
      type: formData.get("type") as string,
      symbol: formData.get("symbol") as string,
      quantity: formData.get("quantity") as string,
      purchasePrice: formData.get("purchasePrice") as string,
      currentPrice: formData.get("currentPrice") as string,
      currency: formData.get("currency") as string,
      purchaseDate: formData.get("purchaseDate") as string,
      notes: formData.get("notes") as string,
      isEdit: true,
    });

    if (!requestData.success) {
      throw new Error(requestData.error.message);
    }

    const res = await assetRepository().update(id, requestData.data);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Update Asset Action Error:", error);
    return {
      errors: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function deleteAssetAction(id: number) {
  try {
    const res = await assetRepository().delete(id);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Delete Asset Action Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function refreshAssetPricesAction(force: boolean = true) {
  try {
    const res = await assetRepository().refreshPrices(force);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success" as const,
    };
  } catch (error) {
    console.error("Refresh Asset Prices Action Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error" as const,
    };
  }
}
