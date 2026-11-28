import { Metadata } from "next";
import Dashboard from "./_components/dashboard";

export const metadata: Metadata = {
  title: "Dashboard — Server Monitoring",
};

export default function DashboardPage() {
  return <Dashboard />;
}
