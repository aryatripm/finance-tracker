import type { Metadata } from "next";
import TransactionIntegrationList from "./_components/transaction-integration-list";

export const metadata: Metadata = {
  title: "Transaction Integrations",
};

export default function TransactionIntegrationPage() {
  return (
    <TransactionIntegrationList />
  );
}

