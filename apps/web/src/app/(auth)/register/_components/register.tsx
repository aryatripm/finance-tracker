"use client";

import FormInput from "@/components/common/form-input";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Form } from "@/components/ui/form";
import { RegisterForm, registerSchema } from "@/lib/features/auth/validations/auth-validation";
import { zodResolver } from "@hookform/resolvers/zod";
import { startTransition, useActionState, useEffect } from "react";
import { useForm } from "react-hook-form";
import { registerAction } from "../../_actions/auth-action";
import { Loader2 } from "lucide-react";
import Link from "next/link";
import { toast } from "sonner";

export default function Register() {
  const form = useForm<RegisterForm>({
    resolver: zodResolver(registerSchema),
    defaultValues: {
      email: "",
      username: "",
      password: "",
    },
  });

  const [registerState, registerFormAction, registerPending] = useActionState(registerAction, null);

  const onSubmit = form.handleSubmit(async (data) => {
    const formData = new FormData();
    Object.entries(data).forEach(([key, value]) => {
      formData.append(key, value);
    });

    startTransition(() => {
      registerFormAction(formData);
    });
  });

  useEffect(() => {
    if (registerState?.status === "error") {
      toast.error("Register Error", {
        description: registerState?.message,
      });
    }
  }, [registerState]);

  return (
    <div className="flex flex-col gap-6">
      <Card>
        <CardHeader>
          <CardTitle className="text-xl font-bold">Hi,</CardTitle>
          <CardDescription className="text-muted-foreground text-balance">
            Register your account
          </CardDescription>
        </CardHeader>
        <CardContent>
          <Form {...form}>
            <form onSubmit={onSubmit}>
              <div className="flex flex-col gap-6">
                <div className="grid gap-3">
                  <FormInput
                    form={form}
                    name="email"
                    label="Email"
                    placeholder="Insert your email"
                    type="text"
                  />
                </div>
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
                </div>
                <div className="flex flex-col gap-3">
                  <Button type="submit" className="w-full">
                    {registerPending ? <Loader2 className="animate-spin" /> : "Register"}
                  </Button>
                  <Button variant="outline" className="w-full">
                    Register with Google
                  </Button>
                </div>
              </div>
              <div className="mt-4 text-center text-sm">
                Already have an account?{" "}
                <Link href="/login" className="underline underline-offset-4">
                  Login
                </Link>
              </div>
            </form>
          </Form>
        </CardContent>
      </Card>
    </div>
  );
}
