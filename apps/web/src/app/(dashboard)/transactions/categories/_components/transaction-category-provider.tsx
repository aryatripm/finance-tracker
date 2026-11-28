"use client";

import useDialogState from "@/hooks/use-dialog-state";
import { TransactionCategoryResponse } from "@/lib/features/transaction/models/transaction-category-model";
import React, { useState } from "react";

type TransactionCategoryDialogType = "create" | "update" | "delete";

type TransactionCategoryContextType = {
  open: TransactionCategoryDialogType | null;
  setOpen: (str: TransactionCategoryDialogType | null) => void;
  currentRow: TransactionCategoryResponse | null;
  setCurrentRow: React.Dispatch<
    React.SetStateAction<TransactionCategoryResponse | null>
  >;
};

const TransactionCategoryContext =
  React.createContext<TransactionCategoryContextType | null>(null);

export function TransactionCategoryProvider({
  children,
}: {
  children: React.ReactNode;
}) {
  const [open, setOpen] = useDialogState<TransactionCategoryDialogType>(null);
  const [currentRow, setCurrentRow] =
    useState<TransactionCategoryResponse | null>(null);
  return (
    <TransactionCategoryContext.Provider
      value={{ open, setOpen, currentRow, setCurrentRow }}
    >
      {children}
    </TransactionCategoryContext.Provider>
  );
}

export const useTransactionCategory = () => {
  const transactionCategoryContext = React.useContext(
    TransactionCategoryContext
  );

  if (!transactionCategoryContext) {
    throw new Error(
      "useTransactionCategory has to be used within <TransactionCategoryContext.Provider>"
    );
  }

  return transactionCategoryContext;
};
