import transactionIntegrationRepository from "@/lib/features/transaction/repositories/transaction-integration-repository";
import apiKeysRepository from "@/lib/features/user/repositories/api-keys-repository";
import { parseFiltersState, parseSortingState } from "@/lib/helpers/query-helper";
import { ColumnFiltersState, SortingState } from "@tanstack/react-table";

export async function getAll(
  page: number = 0,
  size: number = 100,
  sorting: SortingState = [{ id: "id", desc: true }],
  columnFilters: ColumnFiltersState = [],
  globalFilter: string = "",
) {
  try {
    const res = await transactionIntegrationRepository().list(
      page,
      size,
      parseSortingState(sorting),
      parseFiltersState(columnFilters, globalFilter, ["integrationName", "displayName", "status"]),
    );

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success" as const,
      paging: res.paging,
    };
  } catch (error) {
    console.error("Transaction Integration Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error" as const,
    };
  }
}

export async function getAPIKey() {
  try {
    const res = await apiKeysRepository().get();

    if (res.errors) {
      if (res.errors.toLowerCase().includes("not found")) {
        return {
          data: null,
          status: "success" as const,
        };
      }
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success" as const,
    };
  } catch (error) {
    console.error("Transaction Integration API Key Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error" as const,
    };
  }
}

export async function activateIntegrationKeyAction() {
  try {
    const res = await apiKeysRepository().create({
      name: "Transaction Integration",
    });

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success" as const,
    };
  } catch (error) {
    console.error("Activate Integration Key Error:", error);
    return {
      message: error instanceof Error ? error.message : "Failed to activate integration key",
      status: "error" as const,
    };
  }
}

export async function rotateIntegrationKeyAction() {
  try {
    const res = await apiKeysRepository().rotate({
      name: "Transaction Integration",
    });

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success" as const,
    };
  } catch (error) {
    console.error("Rotate Integration Key Error:", error);
    return {
      message: error instanceof Error ? error.message : "Failed to rotate integration key",
      status: "error" as const,
    };
  }
}

export async function updateIntegrationStatusAction(
  id: number,
  status: "ACTIVE" | "PAUSED",
) {
  try {
    const res = await transactionIntegrationRepository().updateStatus(id, status);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success" as const,
    };
  } catch (error) {
    console.error("Update Integration Status Error:", error);
    return {
      message: error instanceof Error ? error.message : "Failed to update integration status",
      status: "error" as const,
    };
  }
}

export async function deleteIntegrationAction(id: number) {
  try {
    const res = await transactionIntegrationRepository().remove(id);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success" as const,
    };
  } catch (error) {
    console.error("Delete Integration Error:", error);
    return {
      message: error instanceof Error ? error.message : "Failed to disconnect integration",
      status: "error" as const,
    };
  }
}

export async function testWebhookTransactionAction(apiKey: string) {
  try {
    const today = new Date().toISOString().slice(0, 10);
    const res = await transactionIntegrationRepository().testWebhook(apiKey, {
      date: today,
      description: "[TEST] Integration Webhook Ping",
      amount: "1",
      type: "EXPENSE",
      source: "Web Setup Test",
    });

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success" as const,
    };
  } catch (error) {
    console.error("Test Webhook Transaction Error:", error);
    return {
      message: error instanceof Error ? error.message : "Failed to send test webhook event",
      status: "error" as const,
    };
  }
}

export async function getLogs(
  page: number = 0,
  size: number = 10,
  sorting: SortingState = [{ id: "id", desc: true }],
  columnFilters: ColumnFiltersState = [],
  globalFilter: string = "",
) {
  try {
    const effectiveSorting = sorting.length > 0 ? sorting : [{ id: "id", desc: true }];
    const res = await transactionIntegrationRepository().listLogs(
      page,
      size,
      parseSortingState(effectiveSorting),
      parseFiltersState(columnFilters, globalFilter, ["sender", "status", "content", "integrationName"]),
    );

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success" as const,
      paging: res.paging,
    };
  } catch (error) {
    console.error("Transaction Integration Logs Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error" as const,
    };
  }
}
