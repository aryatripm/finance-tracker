"use client";

import useDialogState from "@/hooks/use-dialog-state";
import { ApiKeyResponse } from "@/lib/features/user/models/apikeys-model";
import React, { useState } from "react";

type ApiKeysDialogType = "create" | "revoke";

type ApiKeysContextType = {
  open: ApiKeysDialogType | null;
  setOpen: (str: ApiKeysDialogType | null) => void;
  currentRow: ApiKeyResponse | null;
  setCurrentRow: React.Dispatch<React.SetStateAction<ApiKeyResponse | null>>;
};

const ApiKeysContext = React.createContext<ApiKeysContextType | null>(null);

export function ApiKeysProvider({ children }: { children: React.ReactNode }) {
  const [open, setOpen] = useDialogState<ApiKeysDialogType>(null);
  const [currentRow, setCurrentRow] = useState<ApiKeyResponse | null>(null);
  return (
    <ApiKeysContext.Provider value={{ open, setOpen, currentRow, setCurrentRow }}>
      {children}
    </ApiKeysContext.Provider>
  );
}

export const useApiKeys = () => {
  const apiKeysContext = React.useContext(ApiKeysContext);

  if (!apiKeysContext) {
    throw new Error("useApiKeys has to be used within <ApiKeysContext>");
  }

  return apiKeysContext;
};
