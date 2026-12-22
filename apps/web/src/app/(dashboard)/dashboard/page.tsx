import { Metadata } from "next";
import Dashboard from "./_components/dashboard";

export const metadata: Metadata = {
  title: "Dashboard | Finance Tracker",
};

export default function DashboardPage() {
  return <Dashboard />;
}
