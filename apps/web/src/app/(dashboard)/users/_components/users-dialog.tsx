import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Form, FormControl, FormField, FormLabel } from "@/components/ui/form";
import FormInput from "@/components/common/form-input";
import { Button } from "@/components/ui/button";
import { useForm, useFieldArray } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { startTransition, useActionState, useEffect, useMemo } from "react";
import { toast } from "sonner";
import { useQuery } from "@tanstack/react-query";
import { Table } from "@tanstack/react-table";
import { ConfirmDialog } from "@/components/common/confirm-dialog";
import { useUsers } from "./users-provider";
import { deleteModuleAction } from "../../modules/_actions/module-action";
import { UserResponse } from "@/lib/features/user/models/user-model";
import {
  RegisterForm,
  registerSchema,
} from "@/lib/features/auth/validations/auth-validation";
import {
  createUserAction,
  deleteUser,
  getAllRoles,
  updateUserAction,
} from "../_actions/users-action";
import {
  UpdateUserForm,
  userUpdateSchema,
} from "@/lib/features/user/validations/users-validation";
import { Input } from "@/components/ui/input";

export function UserDialog<TData>({
  table,
  refetch,
}: {
  table: Table<TData>;
  refetch: () => void;
}) {
  const { open, setOpen, currentRow, setCurrentRow } = useUsers();
  return (
    <>
      <CreateUserDialog
        key="user-add"
        open={open === "create"}
        onOpenChange={() => setOpen("create")}
        table={table}
        refetch={refetch}
      />

      {currentRow && (
        <>
          <UpdateUserDialog
            key={`user-update-${currentRow.id}`}
            currentRow={currentRow}
            open={open === "update"}
            onOpenChange={() => setOpen("update")}
            table={table}
            refetch={refetch}
          />
          <ConfirmDialog
            key="user-delete"
            title="Delete User"
            destructive
            desc="Are you sure you want to delete this user? This action cannot be undone."
            open={open === "delete"}
            onOpenChange={() => {
              setOpen("delete");
              setTimeout(() => {
                setCurrentRow(null);
              }, 500);
            }}
            handleConfirm={() => {
              deleteUser(currentRow.id)
                .then(() => {
                  setOpen(null);
                  setTimeout(() => {
                    setCurrentRow(null);
                  }, 500);

                  toast.success("User Deleted", {
                    description: `User ${currentRow?.username} has been deleted.`,
                  });
                  refetch();
                })
                .catch((error) => {
                  toast.error("User Delete Failed", {
                    description:
                      error instanceof Error ? error.message : "Unknown error",
                  });
                });
            }}
            confirmText="Delete"
            className="max-w-md"
          />
        </>
      )}
    </>
  );
}

export function CreateUserDialog<TData>({
  open,
  onOpenChange,
  refetch,
  table,
}: {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  refetch: () => void;
  table: Table<TData>;
}) {
  const form = useForm<RegisterForm>({
    resolver: zodResolver(registerSchema),
    defaultValues: {
      username: "",
      email: "",
      password: "",
    },
  });

  const [submitState, userFormAction, submitPending] = useActionState(
    createUserAction,
    null
  );

  const onSubmit = form.handleSubmit(async (data) => {
    const formData = new FormData();

    Object.entries(data).forEach(([key, value]) => {
      if (Array.isArray(value)) {
        value.forEach((val) => formData.append(key, String(val)));
        return;
      }

      formData.append(key, String(value ?? ""));
    });

    startTransition(() => {
      userFormAction(formData);
    });

    form.reset();
    onOpenChange(false);

    table.resetColumnFilters();
    table.setGlobalFilter("");
    table.resetSorting();
    table.reset();
  });

  useEffect(() => {
    if (submitState?.status === "error") {
      toast.error("User Error", {
        description: submitState?.errors,
      });
      refetch();
    }

    if (submitState?.status === "success") {
      refetch();
      toast.success("User created successfully");
    }
  }, [submitState, refetch]);

  return (
    <Dialog
      open={open}
      onOpenChange={(state) => {
        onOpenChange(state);
        if (!state) {
          form.reset();
        }
      }}
    >
      <DialogContent className="sm:max-w-lg max-h-[80vh] overflow-y-auto">
        <DialogHeader className="text-start">
          <DialogTitle>Add New User</DialogTitle>
          <DialogDescription>
            Create new user here. Click save when you&apos;re done.
          </DialogDescription>
        </DialogHeader>
        <div className="w-[calc(100%+0.75rem)] overflow-y-auto py-1 pe-3">
          <Form {...form}>
            <form
              id="user-form"
              onSubmit={onSubmit}
              className="space-y-4 px-0.5"
            >
              <FormInput
                form={form}
                name="username"
                label="Name"
                placeholder="Insert user name"
                type="text"
              />
              <FormInput
                form={form}
                name="email"
                label="Email"
                placeholder="Insert user email"
                type="text"
              />
              <FormInput
                form={form}
                name="password"
                label="Password"
                placeholder="Insert user password"
                type="password"
              />
            </form>
          </Form>
        </div>
        <DialogFooter>
          <Button type="submit" form="user-form" disabled={submitPending}>
            Save changes
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}

export function UpdateUserDialog<TData>({
  currentRow,
  open,
  onOpenChange,
  refetch,
  table,
}: {
  currentRow: UserResponse;
  open: boolean;
  onOpenChange: (open: boolean) => void;
  refetch: () => void;
  table: Table<TData>;
}) {
  const form = useForm<UpdateUserForm>({
    resolver: zodResolver(userUpdateSchema),
    defaultValues: {
      userId: currentRow.id,
      roleIds: currentRow.roles?.map((r) => r.id) || [currentRow.role?.id].filter(Boolean),
    },
  });

  const [submitState, userFormAction, submitPending] = useActionState(
    updateUserAction,
    null
  );

  const onSubmit = form.handleSubmit(async (data) => {
    const formData = new FormData();

    formData.append("userId", currentRow.id);
    Object.entries(data).forEach(([key, value]) => {
      if (Array.isArray(value)) {
        value.forEach((val) => formData.append(key, String(val)));
        return;
      }

      formData.append(key, String(value ?? ""));
    });

    startTransition(() => {
      userFormAction(formData);
    });

    form.reset();
    onOpenChange(false);

    table.resetColumnFilters();
    table.setGlobalFilter("");
    table.resetSorting();
    table.reset();
  });

  useEffect(() => {
    if (submitState?.status === "error") {
      toast.error("User Error", {
        description: submitState?.errors,
      });
      refetch();
    }

    if (submitState?.status === "success") {
      refetch();
      toast.success("User created successfully");
    }
  }, [submitState, refetch]);

  const { data: roles } = useQuery({
    queryKey: ["roleList"],
    queryFn: async () => {
      const res = await getAllRoles();
      if (res.status === "error") {
        toast.error("Get roles failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const roleOptions = useMemo(() => {
    return (
      roles?.data?.map((role) => ({
        value: role.id,
        label: role.name,
      })) || []
    );
  }, [roles]);

  return (
    <Dialog
      open={open}
      onOpenChange={(state) => {
        onOpenChange(state);
        if (!state) {
          form.reset();
        }
      }}
    >
      <DialogContent className="sm:max-w-lg max-h-[80vh] overflow-y-auto">
        <DialogHeader className="text-start">
          <DialogTitle>Update User</DialogTitle>
          <DialogDescription>
            Update user here. Click save when you&apos;re done.
          </DialogDescription>
        </DialogHeader>
        <div className="w-[calc(100%+0.75rem)] overflow-y-auto py-1 pe-3">
          <Form {...form}>
            <form
              id="user-form"
              onSubmit={onSubmit}
              className="space-y-4 px-0.5"
            >
              <FormLabel className="mb-2">Username</FormLabel>
              <Input type="text" value={currentRow.username} disabled />
              <FormLabel className="mb-2">Email</FormLabel>
              <Input type="text" value={currentRow.email} disabled />
              <FormInput
                form={form}
                name="roleIds"
                label="Roles"
                type="checkbox"
                checkboxOptions={roleOptions}
              />
            </form>
          </Form>
        </div>
        <DialogFooter>
          <Button type="submit" form="user-form" disabled={submitPending}>
            Save changes
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
