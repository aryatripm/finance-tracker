"use client";

import { useState } from "react";
import {
  Activity,
  CalendarIcon,
  CheckCircle2,
  ExternalLink,
  History,
  Mail,
  Pause,
  Play,
  Smartphone,
  Trash2,
  XCircle,
  ZapIcon,
  AlertTriangle,
} from "lucide-react";
import { Card, CardContent, CardFooter, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { PermissionGuard } from "@/components/common/permission-guard";
import { ConfirmDialog } from "@/components/common/confirm-dialog";
import { TransactionIntegrationResponse } from "@/lib/features/transaction/models/transaction-integration-model";

interface IntegrationCardProps {
  integration: TransactionIntegrationResponse;
  onToggleStatus: (id: number, nextStatus: "ACTIVE" | "PAUSED") => Promise<void>;
  onDelete: (id: number) => Promise<void>;
  onViewLogs: (integrationName: string) => void;
}

const INTEGRATION_LABELS: Record<string, string> = {
  "GMAIL-INTEGRATION": "Gmail Auto-Forwarding",
  "BCA-EMAIL": "BCA Email Sync",
  "WEBHOOK-SHORTCUT": "iOS Shortcut & Webhook",
};

function formatLocalDate(value?: string | null) {
  if (!value) return null;
  const dateObj = new Date(value);
  if (Number.isNaN(dateObj.getTime())) return value;
  return new Intl.DateTimeFormat(undefined, {
    dateStyle: "medium",
    timeStyle: "short",
  }).format(dateObj);
}

export function IntegrationCard({
  integration,
  onToggleStatus,
  onDelete,
  onViewLogs,
}: IntegrationCardProps) {
  const [isUpdating, setIsUpdating] = useState(false);
  const [confirmDisconnectOpen, setConfirmDisconnectOpen] = useState(false);

  const normalizedStatus = (integration.status || "").toUpperCase();
  const isActive = normalizedStatus === "ACTIVE" || normalizedStatus === "SUCCESS";
  const isVerifying = normalizedStatus === "VERIFYING" || normalizedStatus === "SYNCING";
  const isManualVerify = normalizedStatus === "MANUAL-VERIFYING";
  const isPaused = normalizedStatus === "PAUSED";

  const friendlyTitle =
    integration.displayName ||
    INTEGRATION_LABELS[integration.integrationName] ||
    integration.integrationName;

  const isWebhookChannel = integration.channel === "WEBHOOK_SHORTCUT";
  const isEmailChannel = integration.channel === "EMAIL_FORWARD";

  const connectedText = formatLocalDate(integration.integrationDate) || "-";
  const lastSyncedText = formatLocalDate(integration.lastSyncedAt);

  const handleTogglePause = async () => {
    setIsUpdating(true);
    try {
      await onToggleStatus(integration.id, isPaused || isManualVerify ? "ACTIVE" : "PAUSED");
    } finally {
      setIsUpdating(false);
    }
  };

  const handleConfirmDelete = async () => {
    setIsUpdating(true);
    try {
      await onDelete(integration.id);
    } finally {
      setIsUpdating(false);
      setConfirmDisconnectOpen(false);
    }
  };

  return (
    <>
      <Card className="flex flex-col overflow-hidden border-border/80 transition-shadow hover:shadow-md">
        <CardHeader className="flex flex-row items-start justify-between gap-3 pb-3">
          <div className="flex items-start gap-3">
            <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-primary/10 text-primary">
              {isWebhookChannel ? (
                <Smartphone className="h-5 w-5" aria-hidden="true" />
              ) : isEmailChannel ? (
                <Mail className="h-5 w-5" aria-hidden="true" />
              ) : (
                <ZapIcon className="h-5 w-5" aria-hidden="true" />
              )}
            </div>
            <div>
              <CardTitle className="text-base font-semibold leading-snug">
                {friendlyTitle}
              </CardTitle>
              <p className="mt-0.5 font-mono text-xs text-muted-foreground">
                {integration.integrationName}
              </p>
            </div>
          </div>

          {isActive && (
            <Badge className="shrink-0 gap-1 bg-emerald-600 text-white hover:bg-emerald-600">
              <CheckCircle2 className="h-3 w-3" aria-hidden="true" />
              <span>Active</span>
            </Badge>
          )}
          {isVerifying && (
            <Badge variant="secondary" className="shrink-0 gap-1">
              <Activity className="h-3 w-3 animate-pulse" aria-hidden="true" />
              <span>Verifying</span>
            </Badge>
          )}
          {isManualVerify && (
            <Badge
              variant="outline"
              className="shrink-0 gap-1 border-amber-500/50 bg-amber-500/10 text-amber-700 dark:text-amber-300"
            >
              <AlertTriangle className="h-3 w-3" aria-hidden="true" />
              <span>Action Required</span>
            </Badge>
          )}
          {isPaused && (
            <Badge variant="secondary" className="shrink-0 gap-1 text-muted-foreground">
              <Pause className="h-3 w-3" aria-hidden="true" />
              <span>Paused</span>
            </Badge>
          )}
          {!isActive && !isVerifying && !isManualVerify && !isPaused && (
            <Badge variant="destructive" className="shrink-0 gap-1">
              <XCircle className="h-3 w-3" aria-hidden="true" />
              <span>Failed</span>
            </Badge>
          )}
        </CardHeader>

        <CardContent className="flex flex-1 flex-col gap-3 pb-4 text-sm">
          <div className="space-y-1.5 text-muted-foreground">
            <div className="flex items-center gap-2 text-xs">
              <CalendarIcon className="h-3.5 w-3.5 shrink-0" aria-hidden="true" />
              <span>Connected: {connectedText}</span>
            </div>
            <div className="flex items-center justify-between text-xs">
              <span>Recorded events:</span>
              <span className="font-mono font-semibold text-foreground">
                {integration.syncedCount ?? 0}
              </span>
            </div>
            {lastSyncedText && (
              <div className="flex items-center justify-between text-xs">
                <span>Last synced:</span>
                <span className="text-foreground">{lastSyncedText}</span>
              </div>
            )}
          </div>

          {isManualVerify && integration.verificationUrl && (
            <div className="space-y-2 rounded-lg border border-amber-500/40 bg-amber-500/10 p-3 text-xs">
              <p className="text-amber-800 dark:text-amber-200">
                Open Google&apos;s confirmation link in your browser to finish verifying auto-forwarding.
              </p>
              <div className="flex flex-wrap gap-2">
                <Button asChild size="sm" variant="default" className="h-7 gap-1.5 text-xs">
                  <a
                    href={integration.verificationUrl}
                    target="_blank"
                    rel="noopener noreferrer"
                  >
                    <ExternalLink className="h-3 w-3" aria-hidden="true" />
                    <span>Verify Forwarding Link</span>
                  </a>
                </Button>
                <PermissionGuard module="transactions" permission="update">
                  <Button
                    type="button"
                    size="sm"
                    variant="outline"
                    disabled={isUpdating}
                    onClick={handleTogglePause}
                    className="h-7 text-xs"
                  >
                    Mark as Active
                  </Button>
                </PermissionGuard>
              </div>
            </div>
          )}

          {!isActive && integration.lastErrorMessage && !isManualVerify && (
            <div className="rounded-lg border border-destructive/30 bg-destructive/10 p-2.5 text-xs text-destructive">
              {integration.lastErrorMessage}
            </div>
          )}
        </CardContent>

        <CardFooter className="flex flex-wrap items-center justify-between gap-2 border-t bg-muted/20 px-4 py-2.5">
          <Button
            type="button"
            variant="ghost"
            size="sm"
            onClick={() => onViewLogs(integration.integrationName)}
            className="h-8 gap-1.5 px-2 text-xs"
          >
            <History className="h-3.5 w-3.5" aria-hidden="true" />
            <span>Logs</span>
          </Button>

          <div className="flex items-center gap-1">
            <PermissionGuard module="transactions" permission="update">
              {!isManualVerify && (
                <Button
                  type="button"
                  variant="ghost"
                  size="sm"
                  disabled={isUpdating}
                  onClick={handleTogglePause}
                  className="h-8 gap-1 px-2 text-xs"
                >
                  {isPaused ? (
                    <>
                      <Play className="h-3.5 w-3.5" aria-hidden="true" />
                      <span>Resume</span>
                    </>
                  ) : (
                    <>
                      <Pause className="h-3.5 w-3.5" aria-hidden="true" />
                      <span>Pause</span>
                    </>
                  )}
                </Button>
              )}
            </PermissionGuard>

            <PermissionGuard module="transactions" permission="delete">
              <Button
                type="button"
                variant="ghost"
                size="sm"
                disabled={isUpdating}
                onClick={() => setConfirmDisconnectOpen(true)}
                aria-label={`Disconnect ${friendlyTitle}`}
                className="h-8 px-2 text-xs text-destructive hover:bg-destructive/10 hover:text-destructive"
              >
                <Trash2 className="h-3.5 w-3.5" aria-hidden="true" />
              </Button>
            </PermissionGuard>
          </div>
        </CardFooter>
      </Card>

      <ConfirmDialog
        open={confirmDisconnectOpen}
        onOpenChange={setConfirmDisconnectOpen}
        title="Disconnect Integration"
        desc={`Remove "${friendlyTitle}" from your active integrations? Historical transactions and logs will remain intact.`}
        confirmText="Disconnect"
        destructive
        isLoading={isUpdating}
        handleConfirm={handleConfirmDelete}
      />
    </>
  );
}
