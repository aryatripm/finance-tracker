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
import { useModules } from "./module-provider";
import {
  createModuleAction,
  deleteModuleAction,
  updateModuleAction,
} from "../_actions/module-action";
import { getAllForDialog as getAllModuleGroupsForDialog } from "../groups/_actions/module-group-action";
import { ModuleResponse } from "@/lib/features/module/models/module-model";
import {
  ModuleForm,
  ModuleFormInput,
  moduleSchema,
} from "@/lib/features/module/validations/module-validation";

export function ModuleDialog<TData>({
  table,
  refetch,
}: {
  table: Table<TData>;
  refetch: () => void;
}) {
  const { open, setOpen, currentRow, setCurrentRow } = useModules();
  return (
    <>
      <ModuleActionDialog
        key="module-add"
        open={open === "create"}
        onOpenChange={() => setOpen("create")}
        table={table}
        refetch={refetch}
      />

      {currentRow && (
        <>
          <ModuleActionDialog
            key={`module-update-${currentRow.id}`}
            currentRow={currentRow}
            open={open === "update"}
            onOpenChange={() => setOpen("update")}
            table={table}
            refetch={refetch}
          />
          <ConfirmDialog
            key="module-delete"
            title="Delete Module"
            destructive
            desc="Are you sure you want to delete this module? This action cannot be undone."
            open={open === "delete"}
            onOpenChange={() => {
              setOpen("delete");
              setTimeout(() => {
                setCurrentRow(null);
              }, 500);
            }}
            handleConfirm={() => {
              deleteModuleAction(currentRow.id)
                .then(() => {
                  setOpen(null);
                  setTimeout(() => {
                    setCurrentRow(null);
                  }, 500);

                  toast.success("Module Deleted", {
                    description: `Module ${currentRow?.name} has been deleted.`,
                  });
                  refetch();
                })
                .catch((error) => {
                  toast.error("Module Delete Failed", {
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

export function ModuleActionDialog<TData>({
  currentRow,
  open,
  onOpenChange,
  refetch,
  table,
}: {
  currentRow?: ModuleResponse;
  open: boolean;
  onOpenChange: (open: boolean) => void;
  refetch: () => void;
  table: Table<TData>;
}) {
  const isEdit = !!currentRow;
  const form = useForm<ModuleFormInput, unknown, ModuleForm>({
    resolver: zodResolver(moduleSchema),
    defaultValues: isEdit
      ? {
          name: currentRow?.name || "",
          moduleGroupId: currentRow?.moduleGroupId || undefined,
          isEdit,
        }
      : {
          name: "",
          moduleGroupId: undefined,
          isEdit,
        },
  });

  const [submitState, moduleFormAction, submitPending] = useActionState(
    isEdit ? updateModuleAction : createModuleAction,
    null
  );

  const { data: moduleGroups } = useQuery({
    queryKey: ["moduleGroupsForDialog"],
    queryFn: async () => {
      const res = await getAllModuleGroupsForDialog(0, 100);
      if (res.status === "error") {
        toast.error("Get data failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const moduleGroupOptions = useMemo(() => {
    return (
      moduleGroups?.data?.map((group) => ({
        value: group.id.toString(),
        label: group.name,
      })) || []
    );
  }, [moduleGroups]);

  const onSubmit = form.handleSubmit(async (data) => {
    const formData = new FormData();

    formData.append("id", currentRow?.id.toString() || "");
    Object.entries(data).forEach(([key, value]) => {
      if (Array.isArray(value)) {
        value.forEach((val) => formData.append(key, String(val)));
        return;
      }

      formData.append(key, String(value ?? ""));
    });

    startTransition(() => {
      moduleFormAction(formData);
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
      toast.error("Module Error", {
        description: submitState?.errors,
      });
      refetch();
    }

    if (submitState?.status === "success") {
      refetch();
      toast.success(`Module ${isEdit ? "updated" : "created"} successfully`);
    }
  }, [submitState, isEdit, refetch]);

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
          <DialogTitle>{isEdit ? "Edit Module" : "Add New Module"}</DialogTitle>
          <DialogDescription>
            {isEdit ? "Update the module here. " : "Create new module here. "}
            Click save when you&apos;re done.
          </DialogDescription>
        </DialogHeader>
        <div className="w-[calc(100%+0.75rem)] overflow-y-auto py-1 pe-3">
          <Form {...form}>
            <form
              id="module-form"
              onSubmit={onSubmit}
              className="space-y-4 px-0.5"
            >
              <FormInput
                form={form}
                name="name"
                label="Name"
                placeholder="Insert module name"
                type="text"
              />
              <FormInput
                form={form}
                name="moduleGroupId"
                label="Module Group"
                placeholder="Select module group"
                type="select"
                selectOptions={moduleGroupOptions}
              />
            </form>
          </Form>
        </div>
        <DialogFooter>
          <Button type="submit" form="module-form" disabled={submitPending}>
            Save changes
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
