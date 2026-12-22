"use client";

import { useMemo, useState } from "react";
import { useQuery, useQueryClient } from "@tanstack/react-query";
import { Activity, History, RefreshCw } from "lucide-react";
import { toast } from "sonner";
import { Card, CardContent, CardHeader } from "@/components/ui/card";
import { Skeleton } from "@/components/ui/skeleton";
import { Button } from "@/components/ui/button";
import { TransactionIntegrationResponse } from "@/lib/features/transaction/models/transaction-integration-model";
import {
  activateIntegrationKeyAction,
  deleteIntegrationAction,
  getAll,
  getAPIKey,
  rotateIntegrationKeyAction,
  testWebhookTransactionAction,
  updateIntegrationStatusAction,
} from "../_actions/transaction-integration-action";
import { IntegrationSetupPanel } from "./integration-setup-panel";
import { IntegrationCard } from "./integration-card";
import { TransactionIntegrationLogsDialog } from "./transaction-integration-logs-dialog";

export default function TransactionIntegrationList() {
  const queryClient = useQueryClient();
  const [logsDialogOpen, setLogsDialogOpen] = useState(false);
  const [logsFilterText, setLogsFilterText] = useState("");

  const {
    data: transactionIntegrations,
    isLoading,
    isFetching,
    refetch,
  } = useQuery({
    queryKey: ["transactionIntegrationsList"],
    queryFn: async () => {
      const res = await getAll(0, 100, [{ id: "id", desc: true }], [], "");
      if (res.status === "error") {
        toast.error("Failed to load integrations", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const {
    data: apiKeyResponse,
    isLoading: isApiKeyLoading,
    refetch: refetchApiKey,
  } = useQuery({
    queryKey: ["transactionIntegrationsApiKey"],
    queryFn: async () => {
      const res = await getAPIKey();
      if (res.status === "error") {
        toast.error("Failed to check API key", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const data = useMemo(() => transactionIntegrations?.data || [], [transactionIntegrations]);

  const handleActivateKey = async () => {
    const res = await activateIntegrationKeyAction();
    if (res.status === "error") {
      toast.error("Activation failed", { description: res.message });
      return;
    }
    toast.success("Integration key activated");
    await refetchApiKey();
  };

  const handleRotateKey = async () => {
    const res = await rotateIntegrationKeyAction();
    if (res.status === "error") {
      toast.error("Key rotation failed", { description: res.message });
      return;
    }
    toast.success("Integration key rotated", {
      description: "Update your Gmail forwarding rule and iOS Shortcuts with the new key.",
    });
    await refetchApiKey();
  };

  const handleSendTestWebhook = async (apiKey: string) => {
    const res = await testWebhookTransactionAction(apiKey);
    if (res.status === "error") {
      toast.error("Test webhook failed", { description: res.message });
      return;
    }
    toast.success("Test webhook recorded", {
      description: res.data?.message || "Check Connected Services and Integration Logs.",
    });
    await Promise.all([
      refetch(),
      queryClient.invalidateQueries({ queryKey: ["transactionIntegrationLogs"] }),
    ]);
  };

  const handleToggleStatus = async (id: number, nextStatus: "ACTIVE" | "PAUSED") => {
    const res = await updateIntegrationStatusAction(id, nextStatus);
    if (res.status === "error") {
      toast.error("Status update failed", { description: res.message });
      return;
    }
    toast.success(nextStatus === "PAUSED" ? "Integration paused" : "Integration activated");
    await refetch();
  };

  const handleDeleteIntegration = async (id: number) => {
    const res = await deleteIntegrationAction(id);
    if (res.status === "error") {
      toast.error("Disconnect failed", { description: res.message });
      return;
    }
    toast.success("Integration disconnected");
    await refetch();
  };

  const openLogsForIntegration = (integrationName: string) => {
    setLogsFilterText(integrationName);
    setLogsDialogOpen(true);
  };

  return (
    <div className="flex flex-1 flex-col gap-6">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <h2 className="text-2xl font-bold tracking-tight">Transaction Integrations</h2>
          <p className="mt-1 text-muted-foreground">
            Connect email auto-forwarding, iOS Shortcuts, or PDF imports to record spending automatically.
          </p>
        </div>

        <div className="flex items-center gap-2">
          <Button
            type="button"
            variant="outline"
            size="sm"
            disabled={isFetching}
            onClick={() => refetch()}
            className="gap-1.5"
          >
            <RefreshCw className={`h-4 w-4 ${isFetching ? "animate-spin" : ""}`} aria-hidden="true" />
            <span>Refresh</span>
          </Button>
          <Button
            type="button"
            variant="outline"
            size="sm"
            onClick={() => {
              setLogsFilterText("");
              setLogsDialogOpen(true);
            }}
            className="gap-1.5"
          >
            <History className="h-4 w-4" aria-hidden="true" />
            <span>View Logs</span>
          </Button>
        </div>
      </div>

      <IntegrationSetupPanel
        apiKeyData={apiKeyResponse?.data}
        isLoading={isApiKeyLoading}
        onActivateKey={handleActivateKey}
        onRotateKey={handleRotateKey}
        onSendTestWebhook={handleSendTestWebhook}
      />

      <section className="space-y-3" aria-labelledby="connected-services-heading">
        <div className="flex items-center justify-between">
          <div>
            <h3 id="connected-services-heading" className="text-lg font-semibold tracking-tight">
              Connected Services
            </h3>
            <p className="text-xs text-muted-foreground">
              Active sync channels appear automatically once an email forwarding verification, BCA email, or webhook event arrives.
            </p>
          </div>
        </div>

        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {isLoading ? (
            Array.from({ length: 3 }).map((_, i) => (
              <Card key={i} className="overflow-hidden">
                <CardHeader className="pb-4">
                  <Skeleton className="mb-2 h-10 w-10 rounded-xl" />
                  <Skeleton className="h-5 w-3/4" />
                  <Skeleton className="h-4 w-1/2" />
                </CardHeader>
                <CardContent>
                  <Skeleton className="mb-2 h-4 w-full" />
                  <Skeleton className="h-4 w-2/3" />
                </CardContent>
              </Card>
            ))
          ) : data.length === 0 ? (
            <div className="col-span-full flex flex-col items-center justify-center rounded-xl border border-dashed bg-muted/30 p-10 text-center">
              <Activity className="mb-3 h-10 w-10 text-muted-foreground/50" aria-hidden="true" />
              <h4 className="text-base font-semibold">No Connected Integrations Yet</h4>
              <p className="mt-1 max-w-md text-sm text-muted-foreground">
                Follow the Email Auto-Forward guide or send a test webhook event above—your active
                sync channels will show up here automatically.
              </p>
            </div>
          ) : (
            data.map((integration: TransactionIntegrationResponse) => (
              <IntegrationCard
                key={integration.id}
                integration={integration}
                onToggleStatus={handleToggleStatus}
                onDelete={handleDeleteIntegration}
                onViewLogs={openLogsForIntegration}
              />
            ))
          )}
        </div>
      </section>

      <TransactionIntegrationLogsDialog
        open={logsDialogOpen}
        onOpenChange={setLogsDialogOpen}
        initialFilterText={logsFilterText}
      />
    </div>
  );
}
