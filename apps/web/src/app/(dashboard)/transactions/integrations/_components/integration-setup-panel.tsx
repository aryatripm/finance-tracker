"use client";

import Link from "next/link";
import { useState } from "react";
import {
  AlertTriangle,
  ArrowRight,
  Eye,
  EyeOff,
  FileUp,
  KeyRound,
  Mail,
  RefreshCw,
  Send,
  Smartphone,
  Sparkles,
} from "lucide-react";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Skeleton } from "@/components/ui/skeleton";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { ConfirmDialog } from "@/components/common/confirm-dialog";
import { ApiKeyResponse } from "@/lib/features/user/models/apikeys-model";
import { CopyActionButton } from "./copy-action-button";
import { GmailGuideDialog } from "./gmail-guide-dialog";

interface IntegrationSetupPanelProps {
  apiKeyData: ApiKeyResponse | null | undefined;
  isLoading: boolean;
  onActivateKey: () => Promise<void>;
  onRotateKey: () => Promise<void>;
  onSendTestWebhook: (apiKey: string) => Promise<void>;
}

export function IntegrationSetupPanel({
  apiKeyData,
  isLoading,
  onActivateKey,
  onRotateKey,
  onSendTestWebhook,
}: IntegrationSetupPanelProps) {
  const [revealKey, setRevealKey] = useState(false);
  const [isMutatingKey, setIsMutatingKey] = useState(false);
  const [isTestingWebhook, setIsTestingWebhook] = useState(false);
  const [confirmRotateOpen, setConfirmRotateOpen] = useState(false);
  const [confirmTestOpen, setConfirmTestOpen] = useState(false);

  const forwardDomain = process.env.NEXT_PUBLIC_FORWARD_EMAIL_DOMAIN || "example.com";
  const isPlaceholderDomain = forwardDomain === "example.com";

  const apiBaseUrl = (process.env.NEXT_PUBLIC_BACKEND_API_URL || "http://localhost:3001/api/v1/").replace(
    /\/?$/,
    "/"
  );
  const webhookUrl = `${apiBaseUrl}webhook/email-transaction`;

  const rawKey = apiKeyData?.apiKey || "";
  const maskedKey =
    rawKey.length > 8 ? `${rawKey.slice(0, 4)}••••••••${rawKey.slice(-4)}` : "••••••••";
  const displayKey = revealKey ? rawKey : maskedKey;

  const forwardEmail = rawKey ? `mail+${rawKey}@${forwardDomain}` : "";
  const maskedForwardEmail = rawKey ? `mail+${maskedKey}@${forwardDomain}` : "";

  const sampleWebhookPayload = JSON.stringify(
    {
      date: new Date().toISOString().slice(0, 10),
      description: "Merchant or Payee Name",
      amount: "35000",
      type: "EXPENSE",
      source: "iOS Shortcut",
    },
    null,
    2
  );

  const handleActivate = async () => {
    setIsMutatingKey(true);
    try {
      await onActivateKey();
    } finally {
      setIsMutatingKey(false);
    }
  };

  const handleConfirmRotate = async () => {
    setIsMutatingKey(true);
    try {
      await onRotateKey();
    } finally {
      setIsMutatingKey(false);
      setConfirmRotateOpen(false);
    }
  };

  const handleConfirmTest = async () => {
    if (!rawKey) return;
    setIsTestingWebhook(true);
    try {
      await onSendTestWebhook(rawKey);
    } finally {
      setIsTestingWebhook(false);
      setConfirmTestOpen(false);
    }
  };

  if (isLoading) {
    return (
      <Card className="border-border/80">
        <CardHeader>
          <Skeleton className="h-5 w-48" />
          <Skeleton className="h-4 w-72" />
        </CardHeader>
        <CardContent className="space-y-3">
          <Skeleton className="h-10 w-full" />
          <Skeleton className="h-24 w-full" />
        </CardContent>
      </Card>
    );
  }

  if (!rawKey) {
    return (
      <Card className="border-dashed border-primary/40 bg-primary/5">
        <CardHeader>
          <div className="flex items-start gap-3">
            <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-primary/15 text-primary">
              <Sparkles className="h-5 w-5" aria-hidden="true" />
            </div>
            <div className="space-y-1">
              <CardTitle className="text-lg">Activate Automatic Transaction Sync</CardTitle>
              <CardDescription>
                Generate your private integration key to unlock both your email forwarding address
                and your iOS Shortcut webhook endpoint.
              </CardDescription>
            </div>
          </div>
        </CardHeader>
        <CardContent className="flex flex-wrap items-center gap-3 pt-0">
          <Button
            type="button"
            disabled={isMutatingKey}
            onClick={handleActivate}
            className="gap-2"
          >
            <KeyRound className="h-4 w-4" aria-hidden="true" />
            <span>{isMutatingKey ? "Activating..." : "Activate Integration Key"}</span>
          </Button>
          <Button asChild variant="outline">
            <Link href="/account">Manage in Account Settings</Link>
          </Button>
          <Button asChild variant="ghost" className="gap-1.5">
            <Link href="/transactions">
              <span>Or Import BCA PDF Statement</span>
              <ArrowRight className="h-4 w-4" aria-hidden="true" />
            </Link>
          </Button>
        </CardContent>
      </Card>
    );
  }

  return (
    <>
      <Card className="border-border/80 shadow-sm">
        <CardHeader className="pb-4">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div>
              <CardTitle className="text-lg">Sync Channels &amp; Setup</CardTitle>
              <CardDescription>
                Choose how you want transactions to flow into your Finance Tracker ledger.
              </CardDescription>
            </div>

            <div className="flex flex-wrap items-center gap-2">
              <div className="flex items-center gap-1.5 rounded-lg border bg-muted/40 px-2.5 py-1 text-xs">
                <KeyRound className="h-3.5 w-3.5 text-muted-foreground" aria-hidden="true" />
                <span className="text-muted-foreground">Key:</span>
                <code className="font-mono font-medium text-foreground">{displayKey}</code>
                <Button
                  type="button"
                  variant="ghost"
                  size="icon"
                  onClick={() => setRevealKey((v) => !v)}
                  aria-label={revealKey ? "Hide API key" : "Reveal API key"}
                  className="h-6 w-6"
                >
                  {revealKey ? (
                    <EyeOff className="h-3.5 w-3.5" aria-hidden="true" />
                  ) : (
                    <Eye className="h-3.5 w-3.5" aria-hidden="true" />
                  )}
                </Button>
              </div>

              <Button
                type="button"
                variant="outline"
                size="sm"
                disabled={isMutatingKey}
                onClick={() => setConfirmRotateOpen(true)}
                className="gap-1.5 text-xs"
              >
                <RefreshCw className="h-3.5 w-3.5" aria-hidden="true" />
                <span>Rotate Key</span>
              </Button>
            </div>
          </div>
        </CardHeader>

        <CardContent>
          <Tabs defaultValue="email" className="w-full">
            <TabsList className="flex w-full justify-start overflow-x-auto">
              <TabsTrigger value="email" className="gap-1.5 whitespace-nowrap">
                <Mail className="h-3.5 w-3.5" aria-hidden="true" />
                <span>Email Auto-Forward</span>
              </TabsTrigger>
              <TabsTrigger value="webhook" className="gap-1.5 whitespace-nowrap">
                <Smartphone className="h-3.5 w-3.5" aria-hidden="true" />
                <span>iOS Shortcut &amp; Webhook</span>
              </TabsTrigger>
              <TabsTrigger value="pdf" className="gap-1.5 whitespace-nowrap">
                <FileUp className="h-3.5 w-3.5" aria-hidden="true" />
                <span>PDF Statement</span>
              </TabsTrigger>
            </TabsList>

            <TabsContent value="email" className="mt-4 space-y-4">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <div className="flex flex-wrap items-center gap-2">
                  <Badge variant="secondary">Supported: BCA Notification Emails</Badge>
                  {isPlaceholderDomain && (
                    <Badge
                      variant="outline"
                      className="gap-1 border-amber-500/50 bg-amber-500/10 text-amber-700 dark:text-amber-300"
                    >
                      <AlertTriangle className="h-3 w-3" aria-hidden="true" />
                      <span>Domain placeholder (example.com)</span>
                    </Badge>
                  )}
                </div>
                <GmailGuideDialog />
              </div>

              <div className="flex flex-col gap-2 rounded-xl border bg-muted/30 p-3 sm:flex-row sm:items-center sm:justify-between">
                <div className="min-w-0">
                  <p className="text-xs font-medium text-muted-foreground">
                    Private Forwarding Address
                  </p>
                  <p className="mt-0.5 break-all font-mono text-sm text-foreground">
                    {revealKey ? forwardEmail : maskedForwardEmail}
                  </p>
                </div>
                <CopyActionButton
                  value={forwardEmail}
                  label="Copy Address"
                  ariaLabel="Copy private forwarding email address"
                  successMessage="Forwarding email copied"
                />
              </div>

              <p className="text-xs text-muted-foreground">
                Currently supports automated parsing for <strong className="text-foreground">BCA</strong>{" "}
                transaction alert emails and Gmail forwarding verification emails. Keep this address
                private—anyone with the key can submit transactions to your ledger.
              </p>
            </TabsContent>

            <TabsContent value="webhook" className="mt-4 space-y-4">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <Badge variant="secondary">Works with Any Bank or E-Wallet</Badge>
                <Button
                  type="button"
                  variant="outline"
                  size="sm"
                  disabled={isTestingWebhook}
                  onClick={() => setConfirmTestOpen(true)}
                  className="gap-1.5"
                >
                  <Send className="h-3.5 w-3.5" aria-hidden="true" />
                  <span>{isTestingWebhook ? "Sending..." : "Send Test Ping"}</span>
                </Button>
              </div>

              <div className="grid gap-3 md:grid-cols-2">
                <div className="flex flex-col justify-between gap-2 rounded-xl border bg-muted/30 p-3">
                  <div className="min-w-0">
                    <p className="text-xs font-medium text-muted-foreground">
                      Webhook Endpoint (POST)
                    </p>
                    <p className="mt-0.5 break-all font-mono text-xs text-foreground">
                      {webhookUrl}
                    </p>
                  </div>
                  <div className="flex justify-end">
                    <CopyActionButton
                      value={webhookUrl}
                      label="Copy URL"
                      ariaLabel="Copy webhook URL"
                      successMessage="Webhook URL copied"
                    />
                  </div>
                </div>

                <div className="flex flex-col justify-between gap-2 rounded-xl border bg-muted/30 p-3">
                  <div className="min-w-0">
                    <p className="text-xs font-medium text-muted-foreground">
                      Required Header: <code>X-API-KEY</code>
                    </p>
                    <p className="mt-0.5 break-all font-mono text-xs text-foreground">
                      {displayKey}
                    </p>
                  </div>
                  <div className="flex justify-end">
                    <CopyActionButton
                      value={rawKey}
                      label="Copy Key"
                      ariaLabel="Copy API key"
                      successMessage="API key copied"
                    />
                  </div>
                </div>
              </div>

              <div className="space-y-2 rounded-xl border bg-muted/30 p-3">
                <div className="flex items-center justify-between gap-2">
                  <p className="text-xs font-medium text-muted-foreground">
                    JSON Request Body Example (<code>type</code> defaults to <code>EXPENSE</code>,
                    supports <code>EXPENSE</code> or <code>INCOME</code>)
                  </p>
                  <CopyActionButton
                    value={sampleWebhookPayload}
                    label="Copy JSON"
                    ariaLabel="Copy sample JSON payload"
                    successMessage="Sample JSON copied"
                  />
                </div>
                <pre className="overflow-x-auto rounded-lg bg-background p-2.5 font-mono text-xs text-foreground">
                  {sampleWebhookPayload}
                </pre>
              </div>

              <p className="text-xs text-muted-foreground">
                In <strong className="text-foreground">Apple Shortcuts</strong>, create an
                Automation triggered by Apple Pay or banking app notifications, then use{" "}
                <strong className="text-foreground">Get Contents of URL</strong> (Method:{" "}
                <code>POST</code>, Header: <code>X-API-KEY</code>, Request Body: JSON).
              </p>
            </TabsContent>

            <TabsContent value="pdf" className="mt-4 space-y-3">
              <div className="flex flex-wrap items-center gap-2">
                <Badge variant="secondary">Supported: BCA Debit &amp; Credit Card PDF</Badge>
              </div>
              <p className="text-sm text-muted-foreground">
                Prefer uploading monthly statements instead of real-time forwarding? Use the built-in
                PDF importer on the Transactions page—complete with automatic category matching and
                duplicate detection.
              </p>
              <Button asChild size="sm" className="gap-1.5">
                <Link href="/transactions">
                  <FileUp className="h-3.5 w-3.5" aria-hidden="true" />
                  <span>Go to Transactions Import</span>
                </Link>
              </Button>
            </TabsContent>
          </Tabs>
        </CardContent>
      </Card>

      <ConfirmDialog
        open={confirmRotateOpen}
        onOpenChange={setConfirmRotateOpen}
        title="Rotate Integration Key"
        desc="Generating a new key immediately revokes your current key. You will need to update your Gmail forwarding filter and any iOS Shortcuts."
        confirmText="Rotate Key"
        destructive
        isLoading={isMutatingKey}
        handleConfirm={handleConfirmRotate}
      />

      <ConfirmDialog
        open={confirmTestOpen}
        onOpenChange={setConfirmTestOpen}
        title="Send Test Webhook Event"
        desc="This will send a live request to your webhook endpoint using your active API key and create a Rp 1 test transaction labeled '[TEST] Integration Webhook Ping' so you can verify your integration and logs."
        confirmText="Send Test Ping"
        isLoading={isTestingWebhook}
        handleConfirm={handleConfirmTest}
      />
    </>
  );
}
