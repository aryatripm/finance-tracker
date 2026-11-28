"use client";

import useDialogState from "@/hooks/use-dialog-state";
import { TransactionResponse } from "@/lib/features/transaction/models/transaction-model";
import React, { useState } from "react";

type TransactionsDialogType = "create" | "update" | "delete" | "import" | "attach-recurring";

type TransactionsContextType = {
  open: TransactionsDialogType | null;
  setOpen: (str: TransactionsDialogType | null) => void;
  currentRow: TransactionResponse | null;
  setCurrentRow: React.Dispatch<
    React.SetStateAction<TransactionResponse | null>
  >;
};

const TransactionsContext = React.createContext<TransactionsContextType | null>(
  null,
);

export function TransactionsProvider({
  children,
}: {
  children: React.ReactNode;
}) {
  const [open, setOpen] = useDialogState<TransactionsDialogType>(null);
  const [currentRow, setCurrentRow] = useState<TransactionResponse | null>(
    null,
  );
  return (
    <TransactionsContext.Provider
      value={{ open, setOpen, currentRow, setCurrentRow }}
    >
      {children}
    </TransactionsContext.Provider>
  );
}

export const useTransactions = () => {
  const transactionContext = React.useContext(TransactionsContext);
  if (!transactionContext) {
    throw new Error(
      "useTransactions has to be used within <TransactionsContext.Provider>",
    );
  }

  return transactionContext;
};
