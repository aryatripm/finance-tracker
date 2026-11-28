"use client";

import useDialogState from "@/hooks/use-dialog-state";
import { ModuleResponse } from "@/lib/features/module/models/module-model";
import React, { useState } from "react";

type ModulesDialogType = "create" | "update" | "delete";

type ModulesContextType = {
  open: ModulesDialogType | null;
  setOpen: (str: ModulesDialogType | null) => void;
  currentRow: ModuleResponse | null;
  setCurrentRow: React.Dispatch<React.SetStateAction<ModuleResponse | null>>;
};

const ModulesContext = React.createContext<ModulesContextType | null>(null);

export function ModulesProvider({ children }: { children: React.ReactNode }) {
  const [open, setOpen] = useDialogState<ModulesDialogType>(null);
  const [currentRow, setCurrentRow] = useState<ModuleResponse | null>(null);
  return (
    <ModulesContext.Provider
      value={{ open, setOpen, currentRow, setCurrentRow }}
    >
      {children}
    </ModulesContext.Provider>
  );
}

export const useModules = () => {
  const modulesContext = React.useContext(ModulesContext);

  if (!modulesContext) {
    throw new Error("useModules has to be used within <ModulesContext>");
  }

  return modulesContext;
};
