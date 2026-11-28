import RoleList from "./_components/role-list";
import type { Metadata } from "next";
import { RolesProvider } from "./_components/role-provider";

export const metadata: Metadata = {
  title: "Roles",
};

export default function RolesPage() {
  return (
    <RolesProvider>
      <RoleList />
    </RolesProvider>
  );
}
