"use client";

import useDialogState from "@/hooks/use-dialog-state";
import { AssetResponse } from "@/lib/features/asset/models/asset-model";
import React, { useState } from "react";

type AssetsDialogType = "create" | "update" | "delete";

type AssetsContextType = {
  open: AssetsDialogType | null;
  setOpen: (str: AssetsDialogType | null) => void;
  currentRow: AssetResponse | null;
  setCurrentRow: React.Dispatch<React.SetStateAction<AssetResponse | null>>;
};

const AssetsContext = React.createContext<AssetsContextType | null>(null);

export function AssetsProvider({ children }: { children: React.ReactNode }) {
  const [open, setOpen] = useDialogState<AssetsDialogType>(null);
  const [currentRow, setCurrentRow] = useState<AssetResponse | null>(null);

  return (
    <AssetsContext.Provider value={{ open, setOpen, currentRow, setCurrentRow }}>
      {children}
    </AssetsContext.Provider>
  );
}

export const useAssets = () => {
  const assetsContext = React.useContext(AssetsContext);
  if (!assetsContext) {
    throw new Error("useAssets has to be used within <AssetsContext.Provider>");
  }

  return assetsContext;
};
