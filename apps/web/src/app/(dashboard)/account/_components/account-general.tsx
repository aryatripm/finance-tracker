import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Separator } from "@/components/ui/separator";
import { useQuery } from "@tanstack/react-query";
import { toast } from "sonner";
import { changePassword, currentUser } from "../_actions/account-action";
import { useForm } from "react-hook-form";
import { ChangePasswordForm, changePasswordSchema } from "@/lib/features/auth/validations/change-password-validation";
import { zodResolver } from "@hookform/resolvers/zod";
import { startTransition, useActionState, useEffect, useRef } from "react";
import { Form } from "@/components/ui/form";
import FormInput from "@/components/common/form-input";

export default function AccountGeneral() {
  const { data: user } = useQuery({
    queryKey: ["currentUser"],
    queryFn: async () => {
      const res = await currentUser();
      if (res.status === "error") {
        toast.error("Get data failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const form = useForm<ChangePasswordForm>({
    resolver: zodResolver(changePasswordSchema),
    defaultValues: {
      oldPassword: "",
      newPassword: "",
      confirmPassword: "",
    },
  });

  const [submitState, changePasswordAction, submitPending] = useActionState(
    changePassword,
    null
  );
  const handledStateRef = useRef(submitState);

  const onSubmit = form.handleSubmit(async (data) => {
    const formData = new FormData();

    Object.entries(data).forEach(([key, value]) => {
      formData.append(key, String(value ?? ""));
    });

    startTransition(() => {
      changePasswordAction(formData);
    });
  });

  useEffect(() => {
    if (!submitState || handledStateRef.current === submitState) {
      return;
    }
    handledStateRef.current = submitState;

    if (submitState.status === "error") {
      toast.error("Change Password Error", {
        description: submitState.errors,
      });
    }

    if (submitState.status === "success") {
      toast.success("Password changed successfully");
      form.reset();
    }
  }, [submitState, form]);

  return (
    <section className="py-3">
      <div className="mx-auto max-w-7xl">
        <div className="grid grid-cols-1 gap-10 lg:grid-cols-3">
          <div className="flex flex-col space-y-1">
            <h3 className="font-semibold">Personal Information</h3>
            <p className="text-muted-foreground text-sm">Manage your personal information.</p>
          </div>
          <div className="space-y-4 lg:col-span-2">
            <div className="space-y-2">
              <Label htmlFor="account-username">Username</Label>
              <Input
                id="account-username"
                value={user?.data?.username ?? ""}
                disabled
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="account-email">Email</Label>
              <Input
                id="account-email"
                value={user?.data?.email ?? ""}
                disabled
              />
            </div>
          </div>
        </div>
        <Separator className="my-10" />
        <div className="grid grid-cols-1 gap-10 lg:grid-cols-3">
          <div className="flex flex-col space-y-1">
            <h3 className="font-semibold">Change Password</h3>
            <p className="text-muted-foreground text-sm">Manage your password.</p>
          </div>
          <div className="space-y-6 lg:col-span-2">
            <Form {...form}>
              <form id="change-password-form" onSubmit={onSubmit} className="space-y-4">
                <FormInput
                  form={form}
                  name="oldPassword"
                  label="Current Password"
                  placeholder="Current Password"
                  type="password"
                />
                <FormInput
                  form={form}
                  name="newPassword"
                  label="New Password"
                  placeholder="New Password"
                  type="password"
                />
                <FormInput
                  form={form}
                  name="confirmPassword"
                  label="Confirm New Password"
                  placeholder="Confirm New Password"
                  type="password"
                />
              </form>
            </Form>
            <Button variant="default" form="change-password-form" disabled={submitPending}>
              Change Password
            </Button>
          </div>
        </div>
      </div>
    </section>
  );
}
