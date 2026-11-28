"use client";

import useDialogState from "@/hooks/use-dialog-state";
import { TransactionRecurringResponse } from "@/lib/features/transaction/models/transaction-recurring-model";
import React, { useState } from "react";

type RecurringTransactionsDialogType = "create" | "edit" | "delete" | "attach";

type RecurringTransactionsContextType = {
  open: RecurringTransactionsDialogType;
  setOpen: (str: RecurringTransactionsDialogType) => void;
  currentRow: TransactionRecurringResponse | null;
  setCurrentRow: React.Dispatch<React.SetStateAction<TransactionRecurringResponse | null>>;
};

const RecurringTransactionsContext = React.createContext<RecurringTransactionsContextType | null>(
  null,
);

export function RecurringTransactionsProvider({ children }: { children: React.ReactNode }) {
  const [open, setOpen] = useDialogState<RecurringTransactionsDialogType>(null);
  const [currentRow, setCurrentRow] = useState<TransactionRecurringResponse | null>(null);

  return (
    <RecurringTransactionsContext.Provider value={{ open, setOpen, currentRow, setCurrentRow }}>
      {children}
    </RecurringTransactionsContext.Provider>
  );
}

export const useRecurringTransactions = () => {
  const context = React.useContext(RecurringTransactionsContext);
  if (!context) {
    throw new Error(
      "useRecurringTransactions has to be used within <RecurringTransactionsProvider>",
    );
  }

  return context;
};
