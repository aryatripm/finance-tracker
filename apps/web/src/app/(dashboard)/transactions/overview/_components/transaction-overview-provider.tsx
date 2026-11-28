"use client";

import useDialogState from "@/hooks/use-dialog-state";
import React, { useState } from "react";

type TransactionAreaChartType = "daily" | "weekly" | "monthly";

type TransactionOverviewContextType = {
  range: TransactionAreaChartType | null;
  setRange: (str: TransactionAreaChartType | null) => void;
};

const TransactionOverviewContext =
  React.createContext<TransactionOverviewContextType | null>(null);

export function TransactionOverviewProvider({
  children,
}: {
  children: React.ReactNode;
}) {
  const [range, setRange] = useDialogState<TransactionAreaChartType>("daily");
  return (
    <TransactionOverviewContext.Provider value={{ range, setRange }}>
      {children}
    </TransactionOverviewContext.Provider>
  );
}

export const useTransactionOverview = () => {
  const transactionOverviewContext = React.useContext(
    TransactionOverviewContext,
  );

  if (!transactionOverviewContext) {
    throw new Error(
      "useTransactionOverview has to be used within <TransactionOverviewContext.Provider>",
    );
  }

  return transactionOverviewContext;
};
