"use client";

import FormInput from "@/components/common/form-input";
import { Button } from "@/components/ui/button";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { Form } from "@/components/ui/form";
import {
  ResetPasswordForm,
  resetPasswordSchema,
} from "@/lib/features/auth/validations/auth-validation";
import { zodResolver } from "@hookform/resolvers/zod";
import { AlertCircle, CheckCircle2, Loader2 } from "lucide-react";
import Link from "next/link";
import { useSearchParams } from "next/navigation";
import { startTransition, useActionState, useEffect } from "react";
import { useForm } from "react-hook-form";
import { toast } from "sonner";
import { resetPasswordAction } from "../../_actions/auth-action";

export default function ResetPassword() {
  const searchParams = useSearchParams();
  const token = searchParams.get("token")?.trim() || "";

  const form = useForm<ResetPasswordForm>({
    resolver: zodResolver(resetPasswordSchema),
    defaultValues: {
      token,
      newPassword: "",
      confirmPassword: "",
    },
  });

  useEffect(() => {
    form.setValue("token", token);
  }, [token, form]);

  const [submitState, resetPasswordFormAction, isPending] = useActionState(
    resetPasswordAction,
    null
  );

  const onSubmit = form.handleSubmit(async (data) => {
    const formData = new FormData();
    formData.append("token", data.token);
    formData.append("newPassword", data.newPassword);
    formData.append("confirmPassword", data.confirmPassword);

    startTransition(() => {
      resetPasswordFormAction(formData);
    });
  });

  useEffect(() => {
    if (submitState?.status === "error") {
      toast.error("Reset Failed", {
        description: submitState.message,
      });
    }
    if (submitState?.status === "success") {
      toast.success("Password Updated", {
        description: submitState.message,
      });
    }
  }, [submitState]);

  const isSuccess = submitState?.status === "success";

  return (
    <div className="flex flex-col gap-6">
      <Card>
        <CardHeader>
          <CardTitle className="text-xl font-bold">Reset Password</CardTitle>
          <CardDescription className="text-muted-foreground text-balance">
            Choose a new password for your Finance Tracker account.
          </CardDescription>
        </CardHeader>
        <CardContent>
          {!token ? (
            <div className="space-y-4">
              <div className="border-destructive/30 bg-destructive/10 text-destructive flex items-start gap-3 rounded-lg border p-3 text-sm">
                <AlertCircle className="mt-0.5 size-4 shrink-0" />
                <p>
                  Missing or invalid password reset link. Please request a new
                  password reset email.
                </p>
              </div>
              <Button asChild className="w-full">
                <Link href="/forgot-password">Request New Reset Link</Link>
              </Button>
            </div>
          ) : isSuccess ? (
            <div className="space-y-4">
              <div className="flex items-start gap-3 rounded-lg border border-emerald-500/30 bg-emerald-500/10 p-3 text-sm">
                <CheckCircle2 className="mt-0.5 size-4 shrink-0 text-emerald-600 dark:text-emerald-400" />
                <p className="text-foreground leading-relaxed">
                  {submitState.message}
                </p>
              </div>
              <Button asChild className="w-full">
                <Link href="/login">Continue to Login</Link>
              </Button>
            </div>
          ) : (
            <Form {...form}>
              <form onSubmit={onSubmit} className="space-y-5">
                <FormInput
                  form={form}
                  name="newPassword"
                  label="New Password"
                  placeholder="At least 6 characters"
                  type="password"
                />
                <FormInput
                  form={form}
                  name="confirmPassword"
                  label="Confirm Password"
                  placeholder="Re-enter your new password"
                  type="password"
                />
                <Button type="submit" className="w-full" disabled={isPending}>
                  {isPending ? (
                    <Loader2 className="animate-spin" />
                  ) : (
                    "Reset Password"
                  )}
                </Button>
                <div className="text-center text-sm">
                  <Link href="/login" className="underline underline-offset-4">
                    Back to Login
                  </Link>
                </div>
              </form>
            </Form>
          )}
        </CardContent>
      </Card>
    </div>
  );
}
