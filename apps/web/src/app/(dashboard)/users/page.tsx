import type { Metadata } from "next";
import UsersList from "./_components/users-list";
import { UsersProvider } from "./_components/users-provider";

export const metadata: Metadata = {
  title: "Users",
};

export default function UsersPage() {
  return (
    <UsersProvider>
      <UsersList />
    </UsersProvider>
  );
}
