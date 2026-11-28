import type { Metadata } from "next";
import { TransactionsProvider } from "./_components/transaction-provider";
import TransactionsList from "./_components/transaction-list";

export const metadata: Metadata = {
  title: "Transactions",
};

export default function TransactionPage() {
  return (
    <TransactionsProvider>
      <TransactionsList />
    </TransactionsProvider>
  );
}
