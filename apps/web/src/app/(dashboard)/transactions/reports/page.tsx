import type { Metadata } from "next";
import TransactionReport from "./_components/transactions-report";

export const metadata: Metadata = {
  title: "Reports | Transactions",
};

export default function TransactionReportPage() {
  return <TransactionReport />;
}
