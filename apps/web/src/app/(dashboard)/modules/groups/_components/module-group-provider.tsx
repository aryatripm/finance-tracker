"use client";

import useDialogState from "@/hooks/use-dialog-state";
import { ModuleGroupResponse } from "@/lib/features/module-group/models/module-group-model";
import React, { useState } from "react";

type ModuleGroupsDialogType = "create" | "update" | "delete";

type ModuleGroupsContextType = {
  open: ModuleGroupsDialogType | null;
  setOpen: (str: ModuleGroupsDialogType | null) => void;
  currentRow: ModuleGroupResponse | null;
  setCurrentRow: React.Dispatch<React.SetStateAction<ModuleGroupResponse | null>>;
};

const ModuleGroupsContext = React.createContext<ModuleGroupsContextType | null>(null);

export function ModuleGroupsProvider({ children }: { children: React.ReactNode }) {
  const [open, setOpen] = useDialogState<ModuleGroupsDialogType>(null);
  const [currentRow, setCurrentRow] = useState<ModuleGroupResponse | null>(null);
  return (
    <ModuleGroupsContext.Provider
      value={{ open, setOpen, currentRow, setCurrentRow }}
    >
      {children}
    </ModuleGroupsContext.Provider>
  );
}

export const useModuleGroups = () => {
  const moduleGroupsContext = React.useContext(ModuleGroupsContext);

  if (!moduleGroupsContext) {
    throw new Error("useModuleGroups has to be used within <ModuleGroupsContext>");
  }

  return moduleGroupsContext;
};
