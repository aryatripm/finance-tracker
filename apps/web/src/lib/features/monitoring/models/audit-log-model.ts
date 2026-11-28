export type AuditLogResponse = {
  id: number;
  entityName: string;
  entityId: string;
  action: string;
  status: string;
  performedBy: string;
  performedAt: string;
  oldValue?: string | null;
  newValue?: string | null;
  errorMessage?: string | null;
  requestMethod?: string | null;
  requestPath?: string | null;
};

export type AuditLogListRequest = {
  page?: number;
  size?: number;
  sort?: string;
  filter?: string;
};
