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
  LoginForm,
  loginSchema,
} from "@/lib/features/auth/validations/auth-validation";
import { zodResolver } from "@hookform/resolvers/zod";
import { startTransition, useActionState, useEffect } from "react";
import { useForm } from "react-hook-form";
import { loginAction } from "../../_actions/auth-action";
import { Loader2 } from "lucide-react";
import Link from "next/link";
import { toast } from "sonner";

export default function Login() {
  const form = useForm<LoginForm>({
    resolver: zodResolver(loginSchema),
    defaultValues: {
      username: "",
      password: "",
    },
  });

  const [loginState, loginFormAction, loginPending] = useActionState(
    loginAction,
    null
  );

  const onSubmit = form.handleSubmit(async (data) => {
    const formData = new FormData();
    Object.entries(data).forEach(([key, value]) => {
      formData.append(key, value);
    });

    startTransition(() => {
      loginFormAction(formData);
    });
  });

  useEffect(() => {
    if (loginState?.status === "error") {
      toast.error("Login Error", {
        description: loginState?.message,
      });
    }
  }, [loginState]);

  return (
    <div className="flex flex-col gap-6">
      <Card>
        <CardHeader>
          <CardTitle className="text-xl font-bold">Welcome Back</CardTitle>
          <CardDescription className="text-muted-foreground text-balance">
            Login to your account
          </CardDescription>
        </CardHeader>
        <CardContent>
          <Form {...form}>
            <form onSubmit={onSubmit}>
              <div className="flex flex-col gap-6">
                <div className="grid gap-3">
                  <FormInput
                    form={form}
                    name="username"
                    label="Username"
                    placeholder="Insert your username"
                    type="text"
                  />
                </div>
                <div className="grid gap-3">
                  <FormInput
                    form={form}
                    name="password"
                    label="Password"
                    placeholder="******"
                    type="password"
                  />
                  <div className="flex justify-end">
                    <Link
                      href="/forgot-password"
                      className="text-muted-foreground hover:text-foreground text-xs underline underline-offset-4"
                    >
                      Forgot your password?
                    </Link>
                  </div>
                </div>
                <div className="flex flex-col gap-3">
                  <Button type="submit" className="w-full" disabled={loginPending}>
                    {loginPending ? (
                      <Loader2 className="animate-spin" />
                    ) : (
                      "Login"
                    )}
                  </Button>
                </div>
              </div>
              <div className="mt-4 text-center text-sm">
                Don&apos;t have an account?{" "}
                <Link href="/register" className="underline underline-offset-4">
                  Sign up
                </Link>
              </div>
            </form>
          </Form>
        </CardContent>
      </Card>
    </div>
  );
}
