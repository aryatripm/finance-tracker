import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Form } from "@/components/ui/form";
import FormInput from "@/components/common/form-input";
import { Button } from "@/components/ui/button";
import { useForm, useFieldArray } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { startTransition, useActionState, useEffect, useMemo } from "react";
import { toast } from "sonner";
import { useQuery } from "@tanstack/react-query";
import { Table } from "@tanstack/react-table";
import { ConfirmDialog } from "@/components/common/confirm-dialog";
import { useRoles } from "./role-provider";
import {
  createRoleAction,
  deleteRoleAction,
  getAllModules,
  getAllPermissions,
  updateRoleAction,
} from "../_actions/role-action";
import {
  RoleForm,
  roleSchema,
} from "@/lib/features/role/validations/role-validation";
import { RoleResponse } from "@/lib/features/role/models/role-model";
import {
  Collapsible,
  CollapsibleContent,
  CollapsibleTrigger,
} from "@/components/ui/collapsible";
import { ChevronDown, ChevronsDown, ChevronsUpDown } from "lucide-react";

export function RoleDialog<TData>({
  table,
  refetch,
}: {
  table: Table<TData>;
  refetch: () => void;
}) {
  const { open, setOpen, currentRow, setCurrentRow } = useRoles();
  return (
    <>
      <RoleActionDialog
        key="role-add"
        open={open === "create"}
        onOpenChange={() => setOpen("create")}
        table={table}
        refetch={refetch}
      />

      {currentRow && (
        <>
          <RoleDetailDialog
            key={`role-detail-${currentRow.id}`}
            currentRow={currentRow}
            open={open === "detail"}
            onOpenChange={() => setOpen("detail")}
          />
          <RoleActionDialog
            key={`role-update-${currentRow.id}`}
            currentRow={currentRow}
            open={open === "update"}
            onOpenChange={() => setOpen("update")}
            table={table}
            refetch={refetch}
          />
          <ConfirmDialog
            key="role-delete"
            title="Delete Role"
            destructive
            desc="Are you sure you want to delete this role? This action cannot be undone."
            open={open === "delete"}
            onOpenChange={() => {
              setOpen("delete");
              setTimeout(() => {
                setCurrentRow(null);
              }, 500);
            }}
            handleConfirm={() => {
              deleteRoleAction(currentRow.id)
                .then(() => {
                  setOpen(null);
                  setTimeout(() => {
                    setCurrentRow(null);
                  }, 500);

                  toast.success("Role Deleted", {
                    description: `Role ${currentRow?.name} has been deleted.`,
                  });
                  refetch();
                })
                .catch((error) => {
                  toast.error("Role Delete Failed", {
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

export function RoleActionDialog<TData>({
  currentRow,
  open,
  onOpenChange,
  refetch,
  table,
}: {
  currentRow?: RoleResponse;
  open: boolean;
  onOpenChange: (open: boolean) => void;
  refetch: () => void;
  table: Table<TData>;
}) {
  const isEdit = !!currentRow;
  const form = useForm<RoleForm>({
    resolver: zodResolver(roleSchema),
    defaultValues: isEdit
      ? {
          ...currentRow,
          modules: currentRow.modules.map((m) => ({
            moduleId: m.id,
            permissions: m?.permissions || [],
          })),
          isEdit,
        }
      : {
          name: "",
          modules: [],
          isEdit,
        },
  });

  const [submitState, roleFormAction, submitPending] = useActionState(
    isEdit ? updateRoleAction : createRoleAction,
    null
  );

  const onSubmit = form.handleSubmit(async (data) => {
    const formData = new FormData();

    formData.append("id", currentRow?.id.toString() || "");
    Object.entries(data).forEach(([key, value]) => {
      if (key === "modules" && Array.isArray(value)) {
        value
          .filter(
            (m) => Array.isArray(m.permissions) && m.permissions.length > 0
          )
          .map((m) => ({
            moduleId: Number((m as any).moduleId),
            permissions: m.permissions,
          }))
          .forEach((m) => formData.append("modules", JSON.stringify(m)));
        return;
      }

      if (Array.isArray(value)) {
        value.forEach((val) => formData.append(key, String(val)));
        return;
      }

      formData.append(key, String(value ?? ""));
    });

    startTransition(() => {
      roleFormAction(formData);
    });

    resetToInitial();
    onOpenChange(false);

    table.resetColumnFilters();
    table.setGlobalFilter("");
    table.resetSorting();
    table.reset();
  });

  useEffect(() => {
    if (submitState?.status === "error") {
      toast.error("Role Error", {
        description: submitState?.errors,
      });
      refetch();
    }

    if (submitState?.status === "success") {
      refetch();
      toast.success(`Role ${isEdit ? "updated" : "created"} successfully`);
    }
  }, [submitState, isEdit, refetch]);

  const { data: modules } = useQuery({
    queryKey: ["modules"],
    queryFn: async () => {
      const res = await getAllModules();
      if (res.status === "error") {
        toast.error("Get data failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const modulesOptions = useMemo(() => {
    return modules?.data || [];
  }, [modules]);

  const { data: permissions } = useQuery({
    queryKey: ["permissions"],
    queryFn: async () => {
      const res = await getAllPermissions();
      if (res.status === "error") {
        toast.error("Get data failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const permissionsOptions = useMemo(() => {
    return permissions?.data.permissions || [];
  }, [permissions]);

  const { control } = form;
  const { fields, replace } = useFieldArray({
    name: "modules",
    control,
  });

  useEffect(() => {
    if (modulesOptions.length > 0) {
      const initialModules = modulesOptions.map((m) => ({
        moduleId: m.id,
        permissions: isEdit
          ? currentRow?.modules.find((cm) => cm.id === m.id)?.permissions || []
          : [],
      }));
      // set fields using replace to ensure nested array fields are registered
      replace(initialModules);
    }
  }, [modulesOptions, isEdit, currentRow, replace]);

  // when resetting on close/open, reset with initial values so fields remain registered
  const resetToInitial = () => {
    const initial = isEdit
      ? {
          ...currentRow,
          modules: modulesOptions.map((m) => ({
            moduleId: m.id,
            permissions:
              currentRow?.modules.find((cm) => cm.id === m.id)?.permissions ||
              [],
          })),
          isEdit,
        }
      : {
          name: "",
          modules: modulesOptions.map((m) => ({
            moduleId: m.id,
            permissions: [],
          })),
          isEdit,
        };
    form.reset(initial);
    replace(initial.modules);
  };

  return (
    <Dialog
      open={open}
      onOpenChange={(state) => {
        onOpenChange(state);
        if (!state) {
          resetToInitial();
        }
      }}
    >
      <DialogContent className="sm:max-w-lg max-h-[80vh] overflow-y-auto">
        <DialogHeader className="text-start">
          <DialogTitle>{isEdit ? "Edit Role" : "Add New Role"}</DialogTitle>
          <DialogDescription>
            {isEdit ? "Update the role here. " : "Create new role here. "}
            Click save when you&apos;re done.
          </DialogDescription>
        </DialogHeader>
        <div className="w-[calc(100%+0.75rem)] overflow-y-auto py-1 pe-3">
          <Form {...form}>
            <form
              id="role-form"
              onSubmit={onSubmit}
              className="space-y-4 px-0.5"
            >
              <FormInput
                form={form}
                name="name"
                label="Name"
                placeholder="Insert role name"
                type="text"
              />
              <div>
                <h2 className="mb-2 font-medium">Modules & Permissions</h2>
                {modulesOptions.length > 0 && (
                  <div className="space-y-4 grid grid-cols-4 gap-4">
                    {modulesOptions.map((module, idx) => {
                      // const module = modulesOptions[idx];
                      return (
                        <div key={module.id} className="mb-4">
                          <h4 className="mb-2 font-medium">
                            {module?.name.charAt(0) +
                              module?.name.slice(1).toLowerCase()}
                          </h4>
                          <input
                            type="hidden"
                            {...form.register(
                              `modules.${idx}.moduleId` as const
                            )}
                            value={module?.id}
                          />
                          <div className="flex gap-2">
                            {permissionsOptions.length > 0 && (
                              <FormInput
                                form={form}
                                name={`modules.${idx}.permissions` as const}
                                type="checkbox"
                                checkboxOptions={permissionsOptions.map(
                                  (p) => ({
                                    value: p,
                                    label: p,
                                  })
                                )}
                                label=""
                              />
                            )}
                          </div>
                        </div>
                      );
                    })}
                  </div>
                )}
              </div>
            </form>
          </Form>
        </div>
        <DialogFooter>
          <Button type="submit" form="role-form" disabled={submitPending}>
            Save changes
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}

export function RoleDetailDialog({
  currentRow,
  open,
  onOpenChange,
}: {
  currentRow?: RoleResponse;
  open: boolean;
  onOpenChange: (open: boolean) => void;
}) {
  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-lg">
        <DialogHeader className="text-start">
          <DialogTitle>{currentRow?.name}</DialogTitle>
          <DialogDescription>
            View the role details below. Click close when you&apos;re done.
          </DialogDescription>
        </DialogHeader>
        <div className="w-[calc(100%+0.75rem)] overflow-y-auto py-1 pe-3">
          <div className="space-y-4 px-0.5">
            <div>
              <h2 className="mb-1 font-medium">Modules</h2>
              <div className="flex flex-col gap-2">
                {currentRow?.modules.map((module) => (
                  <Collapsible
                    key={module.id}
                    className="flex w-full flex-col gap-2"
                  >
                    <div className="flex items-center justify-between gap-4">
                      <h4 className="text-sm font-semibold">
                        {module.name.charAt(0) +
                          module.name.slice(1).toLowerCase()}
                      </h4>
                      <CollapsibleTrigger asChild>
                        <Button variant="ghost" size="icon" className="size-8">
                          <ChevronDown />
                          <span className="sr-only">Toggle</span>
                        </Button>
                      </CollapsibleTrigger>
                    </div>
                    <CollapsibleContent className="flex flex-col gap-2">
                      {module.permissions.map((permission) => (
                        <div
                          key={module.id + "-" + permission}
                          className="rounded-md border px-4 py-2 font-mono text-sm"
                        >
                          {permission}
                        </div>
                      ))}
                    </CollapsibleContent>
                  </Collapsible>
                ))}
              </div>
            </div>
          </div>
        </div>
      </DialogContent>
    </Dialog>
  );
}
