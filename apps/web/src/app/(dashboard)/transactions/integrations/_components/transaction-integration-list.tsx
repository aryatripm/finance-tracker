"use client";

import { useQuery } from "@tanstack/react-query";
import { toast } from "sonner";
import { getAll, getAPIKey } from "../_actions/transaction-integration-action";
import { Card, CardContent, CardHeader, CardTitle, CardDescription, CardFooter } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { cn } from "@/lib/utils";
import { Skeleton } from "@/components/ui/skeleton";
import { CalendarIcon, ZapIcon, Activity, CheckCircle2, XCircle, Mail, Copy, Info } from "lucide-react";
import { TransactionIntegrationResponse } from "@/lib/features/transaction/models/transaction-integration-model";
import { useMemo } from "react";
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle, DialogTrigger } from "@/components/ui/dialog";
import { TransactionIntegrationLogsDialog } from "./transaction-integration-logs-dialog";

export default function TransactionIntegrationList() {
  const {
    data: transactionIntegrations,
    isLoading,
  } = useQuery({
    queryKey: ["transactionIntegrationsList"],
    queryFn: async () => {
      const res = await getAll(
        0,
        100, // select all basically
        [],
        [],
        "",
      );
      if (res.status === "error") {
        toast.error("Get data failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const {
    data: apiKey,
    isLoading: isApiKeyLoading,
  } = useQuery({
    queryKey: ["transactionIntegrationsApiKey"],
    queryFn: async () => {
      const res = await getAPIKey();
      if (res.status === "error") {
        toast.error("Get API Key failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const data = useMemo(() => transactionIntegrations?.data || [], [transactionIntegrations]);
  const forwardDomain = process.env.NEXT_PUBLIC_FORWARD_EMAIL_DOMAIN || "example.com";
  const forwardEmail = apiKey?.data?.apiKey
    ? `mail+${apiKey.data.apiKey}@${forwardDomain}`
    : "Please create an API key first to get your forwarding email address.";

  const copyForwardEmail = async () => {
    if (!apiKey?.data?.apiKey) {
      toast.info("API key is still loading.");
      return;
    }

    try {
      if (typeof navigator === "undefined" || !navigator.clipboard) {
        throw new Error("Clipboard is unavailable");
      }

      await navigator.clipboard.writeText(forwardEmail);
      toast.success("Forwarding email copied");
    } catch {
      toast.error("Unable to copy forwarding email");
    }
  };

  return (
    <div className="flex flex-1 flex-col gap-4 sm:gap-6">
      <div className="flex flex-wrap items-end justify-between gap-2">
        <div>
          <h2 className="text-2xl font-bold tracking-tight">
            Transaction Integrations
          </h2>
          <p className="text-muted-foreground mt-1">
            Manage your connected services for automatic transaction recording.
          </p>
        </div>
        <TransactionIntegrationLogsDialog />
      </div>

      <div className="rounded-2xl border border-border/80 p-4 shadow-sm">
        <div className="flex items-center justify-between gap-3">
          <div className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-primary/10 text-primary">
              <Mail className="h-5 w-5" />
            </div>
            <div>
              <p className="text-[10px] font-medium uppercase tracking-[0.22em] text-muted-foreground">
                Forwarding
              </p>
              <p className="text-sm text-muted-foreground">
                Email inbox destination
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2">
            <Dialog>
              <DialogTrigger asChild>
                <button
                  type="button"
                  className="inline-flex items-center gap-2 rounded-full border border-border bg-background/80 px-3 py-1.5 text-xs font-medium text-foreground transition-colors hover:bg-accent"
                >
                  <Info className="h-3.5 w-3.5" />
                  Guide
                </button>
              </DialogTrigger>
              <DialogContent className="sm:max-w-xl">
                <DialogHeader>
                  <DialogTitle>Auto-forwarding with Gmail</DialogTitle>
                  <DialogDescription>
                    Follow these steps to automatically forward receipts to your integration email.
                  </DialogDescription>
                </DialogHeader>
                <div className="space-y-3 text-sm mt-4 text-muted-foreground">
                  <p><strong className="text-foreground">1.</strong> Copy the forwarding email address.</p>
                  <p><strong className="text-foreground">2.</strong> Open Gmail, click the gear icon (Settings) and click <strong>See all settings</strong>.</p>
                  <p><strong className="text-foreground">3.</strong> Go to the <strong>Forwarding and POP/IMAP</strong> tab and click <strong>Add a forwarding address</strong>.</p>
                  <p><strong className="text-foreground">4.</strong> Paste the forwarding address and click <strong>Next</strong> &rarr; <strong>Proceed</strong> &rarr; <strong>OK</strong>.</p>
                  <p><strong className="text-foreground">5.</strong> Wait for a confirmation email to arrive in your Integration Logs and verify it.</p>
                  <p><strong className="text-foreground">6.</strong> Go back to Gmail settings, click the search options icon in the search bar.</p>
                  <p><strong className="text-foreground">7.</strong> Enter criteria for your receipts (e.g., from: <code>receipts@gojek.com</code>).</p>
                  <p><strong className="text-foreground">8.</strong> Click <strong>Create filter</strong>, check <strong>Forward it to:</strong>, select your Finance Tracker forwarding address, and click <strong>Create filter</strong>.</p>
                </div>
              </DialogContent>
            </Dialog>

            <button
              type="button"
              onClick={copyForwardEmail}
              disabled={!apiKey?.data?.apiKey}
              className="inline-flex items-center gap-2 rounded-full border border-border bg-background/80 px-3 py-1.5 text-xs font-medium text-foreground transition-colors hover:bg-accent disabled:cursor-not-allowed disabled:opacity-60"
            >
              <Copy className="h-3.5 w-3.5" />
              Copy
            </button>
          </div>
        </div>

        <div className="mt-4 rounded-xl border border-border/70 bg-background/80 px-3 py-2.5 shadow-inner">
          <span className="block break-all font-mono text-sm sm:text-base">{forwardEmail}</span>
        </div>
      </div>

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 mt-4">
        {isLoading ? (
          // Loading Skeletons
          Array.from({ length: 4 }).map((_, i) => (
            <Card key={i} className="overflow-hidden">
              <CardHeader className="pb-4">
                <Skeleton className="h-12 w-12 rounded-lg mb-2" />
                <Skeleton className="h-5 w-3/4" />
                <Skeleton className="h-4 w-1/2" />
              </CardHeader>
              <CardContent>
                <Skeleton className="h-4 w-full mb-2" />
                <Skeleton className="h-4 w-2/3" />
              </CardContent>
            </Card>
          ))
        ) : data.length === 0 ? (
          <div className="col-span-full flex flex-col items-center justify-center p-12 text-center border rounded-xl border-dashed bg-muted/30">
            <Activity className="h-12 w-12 text-muted-foreground/50 mb-4" />
            <h3 className="text-lg font-semibold">No Integrations Found</h3>
            <p className="text-muted-foreground text-sm mt-1 max-w-md">
              You haven&apos;t connected any services yet. Integrations allow you to automatically sync and record transactions.
            </p>
          </div>
        ) : (
          data.map((integration: TransactionIntegrationResponse) => (
            <IntegrationCard key={integration.id} integration={integration} />
          ))
        )}
      </div>
    </div>
  );
}

function IntegrationCard({ integration }: { integration: TransactionIntegrationResponse }) {
  const isSyncing = integration.status.toLowerCase() === "syncing";
  const isActive = integration.status.toLowerCase() === "active" || integration.status.toLowerCase() === "success";

  // Format the date if it's valid
  let formattedDate = integration.integrationDate;
  try {
    const dateObj = new Date(integration.integrationDate);
    if (!isNaN(dateObj.getTime())) {
      formattedDate = new Intl.DateTimeFormat("en-ID", {
        dateStyle: "medium",
        timeStyle: "short",
      }).format(dateObj);
    }
  } catch (e) {
    // Fallback to raw string
  }

  return (
    <Card className="flex flex-col overflow-hidden transition-all hover:shadow-md border-muted-foreground/20">
      <CardHeader className="pb-3 flex flex-row items-start justify-between">
        <div className="space-y-1.5">
          <div className="flex h-12 w-12 items-center justify-center rounded-lg bg-primary/10 text-primary mb-2">
            <ZapIcon className="h-6 w-6" />
          </div>
          <CardTitle className="text-lg font-semibold leading-tight">
            {integration.integrationName}
          </CardTitle>
        </div>
        <Badge
          variant={isActive ? "default" : isSyncing ? "secondary" : "destructive"}
          className="capitalize flex items-center gap-1"
        >
          {isActive && <CheckCircle2 className="h-3 w-3 mr-1" />}
          {!isActive && !isSyncing && <XCircle className="h-3 w-3 mr-1" />}
          {isSyncing && <Activity className="h-3 w-3 mr-1 animate-pulse" />}
          {integration.status}
        </Badge>
      </CardHeader>
      <CardContent className="flex-1 pb-4">
        <div className="text-sm text-muted-foreground flex flex-col gap-2 mt-2">
          <div className="flex items-center gap-2">
            <CalendarIcon className="h-4 w-4" />
            <span>Connected: {formattedDate}</span>
          </div>
        </div>
      </CardContent>
    </Card>
  );
}
