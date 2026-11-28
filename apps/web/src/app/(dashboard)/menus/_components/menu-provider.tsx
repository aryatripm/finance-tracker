"use client";

import useDialogState from "@/hooks/use-dialog-state";
import { type MenuResponse } from "@/lib/features/menu/models/menu-model";
import React, { useState } from "react";

type MenusDialogType = "create" | "update" | "delete";

type MenusContextType = {
  open: MenusDialogType | null;
  setOpen: (str: MenusDialogType | null) => void;
  currentRow: MenuResponse | null;
  setCurrentRow: React.Dispatch<React.SetStateAction<MenuResponse | null>>;
};

const MenusContext = React.createContext<MenusContextType | null>(null);

export function MenusProvider({ children }: { children: React.ReactNode }) {
  const [open, setOpen] = useDialogState<MenusDialogType>(null);
  const [currentRow, setCurrentRow] = useState<MenuResponse | null>(null);

  return (
    <MenusContext.Provider value={{ open, setOpen, currentRow, setCurrentRow }}>
      {children}
    </MenusContext.Provider>
  );
}

export const useMenus = () => {
  const menusContext = React.useContext(MenusContext);

  if (!menusContext) {
    throw new Error("useMenus has to be used within <MenusContext>");
  }

  return menusContext;
};
