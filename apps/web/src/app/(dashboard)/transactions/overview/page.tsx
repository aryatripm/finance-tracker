import type { Metadata } from "next";
import { TransactionOverviewProvider } from "./_components/transaction-overview-provider";
import TransactionOverview from "./_components/transaction-overview";

export const metadata: Metadata = {
  title: "Overview | Transactions",
};

export default function TransactionOverviewPage() {
  return (
    <TransactionOverviewProvider>
      <TransactionOverview />
    </TransactionOverviewProvider>
  );
}
