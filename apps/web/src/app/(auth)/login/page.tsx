import { Metadata } from "next";
import Login from "./_components/login";

export const metadata: Metadata = {
  title: "Login | Finance Tracker",
};

export default function LoginPage() {
  return <Login />;
}
