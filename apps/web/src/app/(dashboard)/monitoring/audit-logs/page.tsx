import type { Metadata } from "next";
import { AuditLogsProvider } from "./_components/audit-log-provider";
import AuditLogList from "./_components/audit-log-list";

export const metadata: Metadata = {
  title: "Audit Logs",
};

export default function AuditLogsPage() {
  return (
    <AuditLogsProvider>
      <AuditLogList />
    </AuditLogsProvider>
  );
}
