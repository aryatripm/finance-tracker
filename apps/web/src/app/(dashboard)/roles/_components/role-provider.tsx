"use client";

import useDialogState from "@/hooks/use-dialog-state";
import { RoleResponse } from "@/lib/features/role/models/role-model";
import React, { useState } from "react";

type RolesDialogType = "create" | "update" | "delete" | "detail";

type RolesContextType = {
  open: RolesDialogType | null;
  setOpen: (str: RolesDialogType | null) => void;
  currentRow: RoleResponse | null;
  setCurrentRow: React.Dispatch<React.SetStateAction<RoleResponse | null>>;
};

const RolesContext = React.createContext<RolesContextType | null>(null);

export function RolesProvider({ children }: { children: React.ReactNode }) {
  const [open, setOpen] = useDialogState<RolesDialogType>(null);
  const [currentRow, setCurrentRow] = useState<RoleResponse | null>(null);
  return (
    <RolesContext.Provider value={{ open, setOpen, currentRow, setCurrentRow }}>
      {children}
    </RolesContext.Provider>
  );
}

export const useRoles = () => {
  const rolesContext = React.useContext(RolesContext);

  if (!rolesContext) {
    throw new Error("useRoles has to be used within <RolesContext>");
  }

  return rolesContext;
};
