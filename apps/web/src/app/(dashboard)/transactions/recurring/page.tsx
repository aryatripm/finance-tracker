import { Metadata } from "next";
import { RecurringTransactionsProvider } from "./_components/recurring-transaction-provider";
import RecurringTransactionsList from "./_components/recurring-transaction-list";

export const metadata: Metadata = {
  title: "Recurring Transactions",
};

export default function RecurringTransactionsPage() {
  return (
    <RecurringTransactionsProvider>
      <RecurringTransactionsList />
    </RecurringTransactionsProvider>
  );
}
