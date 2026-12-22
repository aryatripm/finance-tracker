export type TransactionIntegrationStatus =
  | "ACTIVE"
  | "SUCCESS"
  | "VERIFYING"
  | "SYNCING"
  | "MANUAL-VERIFYING"
  | "PAUSED"
  | "FAILED";

export type TransactionIntegrationResponse = {
  id: number;
  integrationName: string;
  channel?: string | null;
  displayName?: string | null;
  status: string;
  verificationUrl?: string | null;
  lastErrorMessage?: string | null;
  integrationDate: string;
  lastSyncedAt?: string | null;
  syncedCount?: number;
  userId?: string;
};

export type TransactionIntegrationLogResponse = {
  id: number;
  timestamp: string;
  status: string;
  content: string;
  sender: string;
  integrationName?: string | null;
  source?: string | null;
  transactionId?: number | null;
};

export type TestWebhookPayload = {
  date: string;
  description: string;
  amount: string;
  type?: "EXPENSE" | "INCOME";
  source?: string;
};

export type WebhookResponse = {
  status: string;
  message: string;
};
