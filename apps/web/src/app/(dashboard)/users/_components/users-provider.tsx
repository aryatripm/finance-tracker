"use client";

import useDialogState from "@/hooks/use-dialog-state";
import { UserResponse } from "@/lib/features/user/models/user-model";
import React, { useState } from "react";

type UsersDialogType = "create" | "update" | "delete";

type UsersContextType = {
  open: UsersDialogType | null;
  setOpen: (str: UsersDialogType | null) => void;
  currentRow: UserResponse | null;
  setCurrentRow: React.Dispatch<React.SetStateAction<UserResponse | null>>;
};

const UsersContext = React.createContext<UsersContextType | null>(null);

export function UsersProvider({ children }: { children: React.ReactNode }) {
  const [open, setOpen] = useDialogState<UsersDialogType>(null);
  const [currentRow, setCurrentRow] = useState<UserResponse | null>(null);
  return (
    <UsersContext.Provider value={{ open, setOpen, currentRow, setCurrentRow }}>
      {children}
    </UsersContext.Provider>
  );
}

export const useUsers = () => {
  const usersContext = React.useContext(UsersContext);

  if (!usersContext) {
    throw new Error("useUsers has to be used within <UsersContext>");
  }

  return usersContext;
};
