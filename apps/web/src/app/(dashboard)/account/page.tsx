import { Metadata } from "next";
import Account from "./_components/account-page";

export const metadata: Metadata = {
  title: "Account Settings",
};

export default function AccountPage() {
  return <Account />;
}
