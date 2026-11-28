"use client";

import React, { useState } from "react";
import useDialogState from "@/hooks/use-dialog-state";
import { AuditLogResponse } from "@/lib/features/monitoring/models/audit-log-model";

type AuditLogDialogType = "view" | null;

type AuditLogContextType = {
  open: AuditLogDialogType | null;
  setOpen: (str: AuditLogDialogType | null) => void;
  currentRow: AuditLogResponse | null;
  setCurrentRow: React.Dispatch<React.SetStateAction<AuditLogResponse | null>>;
};

const AuditLogContext = React.createContext<AuditLogContextType | null>(null);

export function AuditLogsProvider({ children }: { children: React.ReactNode }) {
  const [open, setOpen] = useDialogState<AuditLogDialogType>(null);
  const [currentRow, setCurrentRow] = useState<AuditLogResponse | null>(null);

  return (
    <AuditLogContext.Provider value={{ open, setOpen, currentRow, setCurrentRow }}>
      {children}
    </AuditLogContext.Provider>
  );
}

export const useAuditLogs = () => {
  const ctx = React.useContext(AuditLogContext);
  if (!ctx) throw new Error("useAuditLogs must be used within <AuditLogsProvider>");
  return ctx;
};
