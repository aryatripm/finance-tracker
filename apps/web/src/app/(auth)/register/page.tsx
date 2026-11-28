import { Metadata } from "next";
import Register from "./_components/register";

export const metadata: Metadata = {
  title: "Register | Finance Tracker",
};

export default function RegisterPage() {
  return <Register />;
}
