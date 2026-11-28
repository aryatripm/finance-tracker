import type { Metadata } from "next";
import TransactionCategoryList from "./_components/transaction-category-list";
import { TransactionCategoryProvider } from "./_components/transaction-category-provider";

export const metadata: Metadata = {
  title: "Transaction Categories",
};

export default function TransactionCategoryPage() {
  return (
    <TransactionCategoryProvider>
      <TransactionCategoryList />
    </TransactionCategoryProvider>
  );
}
