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
  ForgotPasswordForm,
  forgotPasswordSchema,
} from "@/lib/features/auth/validations/auth-validation";
import { zodResolver } from "@hookform/resolvers/zod";
import { CheckCircle2, Loader2 } from "lucide-react";
import Link from "next/link";
import { startTransition, useActionState, useEffect } from "react";
import { useForm } from "react-hook-form";
import { toast } from "sonner";
import { forgotPasswordAction } from "../../_actions/auth-action";

export default function ForgotPassword() {
  const form = useForm<ForgotPasswordForm>({
    resolver: zodResolver(forgotPasswordSchema),
    defaultValues: {
      email: "",
    },
  });

  const [submitState, forgotPasswordFormAction, isPending] = useActionState(
    forgotPasswordAction,
    null
  );

  const onSubmit = form.handleSubmit(async (data) => {
    const formData = new FormData();
    formData.append("email", data.email);

    startTransition(() => {
      forgotPasswordFormAction(formData);
    });
  });

  useEffect(() => {
    if (submitState?.status === "error") {
      toast.error("Request Failed", {
        description: submitState.message,
      });
    }
    if (submitState?.status === "success") {
      toast.success("Reset Link Requested", {
        description: submitState.message,
      });
    }
  }, [submitState]);

  const isSuccess = submitState?.status === "success";

  return (
    <div className="flex flex-col gap-6">
      <Card>
        <CardHeader>
          <CardTitle className="text-xl font-bold">Forgot Password</CardTitle>
          <CardDescription className="text-muted-foreground text-balance">
            Enter your account email address and we&apos;ll send you a password
            reset link.
          </CardDescription>
        </CardHeader>
        <CardContent>
          {isSuccess ? (
            <div className="space-y-4">
              <div className="flex items-start gap-3 rounded-lg border border-emerald-500/30 bg-emerald-500/10 p-3 text-sm">
                <CheckCircle2 className="mt-0.5 size-4 shrink-0 text-emerald-600 dark:text-emerald-400" />
                <p className="text-foreground leading-relaxed">
                  {submitState.message}
                </p>
              </div>
              <Button asChild variant="outline" className="w-full">
                <Link href="/login">Back to Login</Link>
              </Button>
            </div>
          ) : (
            <Form {...form}>
              <form onSubmit={onSubmit} className="space-y-6">
                <FormInput
                  form={form}
                  name="email"
                  label="Email"
                  placeholder="you@example.com"
                  type="text"
                />
                <Button type="submit" className="w-full" disabled={isPending}>
                  {isPending ? (
                    <Loader2 className="animate-spin" />
                  ) : (
                    "Send Reset Link"
                  )}
                </Button>
                <div className="text-center text-sm">
                  Remember your password?{" "}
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
