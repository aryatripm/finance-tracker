import type { Metadata } from "next";
import ForgotPassword from "./_components/forgot-password";

export const metadata: Metadata = {
  title: "Forgot Password | Finance Tracker",
};

export default function ForgotPasswordPage() {
  return <ForgotPassword />;
}
