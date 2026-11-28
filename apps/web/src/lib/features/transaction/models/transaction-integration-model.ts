export type TransactionIntegrationResponse = {
  id: number;
  integrationName: string;
  integrationDate: string;
  status: string;
};
export type TransactionIntegrationLogResponse = {
  id: number;
  timestamp: string;
  status: string;
  content: string;
  sender: string;
};
