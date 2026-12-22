import type { Metadata } from "next";
import { Suspense } from "react";
import ResetPassword from "./_components/reset-password";

export const metadata: Metadata = {
  title: "Reset Password | Finance Tracker",
};

export default function ResetPasswordPage() {
  return (
    <Suspense
      fallback={
        <div className="text-muted-foreground text-center text-sm">
          Loading reset form...
        </div>
      }
    >
      <ResetPassword />
    </Suspense>
  );
}
