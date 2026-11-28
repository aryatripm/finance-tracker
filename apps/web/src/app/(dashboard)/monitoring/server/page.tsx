import type { Metadata } from "next";
import ServerMonitoring from "./_components/server-monitoring";

export const metadata: Metadata = {
  title: "Server Monitoring",
};

export default function AuditLogsPage() {
  return (
      <ServerMonitoring />
  );
}
