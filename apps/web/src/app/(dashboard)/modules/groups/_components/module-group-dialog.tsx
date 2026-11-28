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
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { startTransition, useActionState, useEffect } from "react";
import { toast } from "sonner";
import { Table } from "@tanstack/react-table";
import { ConfirmDialog } from "@/components/common/confirm-dialog";
import { useModuleGroups } from "./module-group-provider";
import {
  createModuleGroupAction,
  deleteModuleGroupAction,
  updateModuleGroupAction,
} from "../_actions/module-group-action";
import { ModuleGroupResponse } from "@/lib/features/module-group/models/module-group-model";
import {
  ModuleGroupForm,
  ModuleGroupFormInput,
  moduleGroupSchema,
} from "@/lib/features/module-group/validations/module-group-validation";

export function ModuleGroupDialog<TData>({
  table,
  refetch,
}: {
  table: Table<TData>;
  refetch: () => void;
}) {
  const { open, setOpen, currentRow, setCurrentRow } = useModuleGroups();
  return (
    <>
      <ModuleGroupActionDialog
        key="module-group-add"
        open={open === "create"}
        onOpenChange={() => setOpen("create")}
        table={table}
        refetch={refetch}
      />

      {currentRow && (
        <>
          <ModuleGroupActionDialog
            key={`module-group-update-${currentRow.id}`}
            currentRow={currentRow}
            open={open === "update"}
            onOpenChange={() => setOpen("update")}
            table={table}
            refetch={refetch}
          />
          <ConfirmDialog
            key="module-group-delete"
            title="Delete Module Group"
            destructive
            desc="Are you sure you want to delete this module group? This action cannot be undone."
            open={open === "delete"}
            onOpenChange={() => {
              setOpen("delete");
              setTimeout(() => {
                setCurrentRow(null);
              }, 500);
            }}
            handleConfirm={() => {
              deleteModuleGroupAction(currentRow.id)
                .then(() => {
                  setOpen(null);
                  setTimeout(() => {
                    setCurrentRow(null);
                  }, 500);

                  toast.success("Module Group Deleted", {
                    description: `Module Group ${currentRow?.name} has been deleted.`,
                  });
                  refetch();
                })
                .catch((error) => {
                  toast.error("Module Group Delete Failed", {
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

export function ModuleGroupActionDialog<TData>({
  currentRow,
  open,
  onOpenChange,
  refetch,
  table,
}: {
  currentRow?: ModuleGroupResponse;
  open: boolean;
  onOpenChange: (open: boolean) => void;
  refetch: () => void;
  table: Table<TData>;
}) {
  const isEdit = !!currentRow;
  const form = useForm<ModuleGroupFormInput, unknown, ModuleGroupForm>({
    resolver: zodResolver(moduleGroupSchema),
    defaultValues: isEdit
      ? {
          name: currentRow?.name || "",
          icon: currentRow?.icon || "",
          dashboardUrl: currentRow?.dashboardUrl || "",
          isEdit,
        }
      : {
          name: "",
          icon: "",
          dashboardUrl: "",
          isEdit,
        },
  });

  const [submitState, moduleGroupFormAction, submitPending] = useActionState(
    isEdit ? updateModuleGroupAction : createModuleGroupAction,
    null
  );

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
      moduleGroupFormAction(formData);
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
      toast.error("Module Group Error", {
        description: submitState?.errors,
      });
      refetch();
    }

    if (submitState?.status === "success") {
      refetch();
      toast.success(`Module Group ${isEdit ? "updated" : "created"} successfully`);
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
          <DialogTitle>{isEdit ? "Edit Module Group" : "Add New Module Group"}</DialogTitle>
          <DialogDescription>
            {isEdit ? "Update the module group here. " : "Create new module group here. "}
            Click save when you&apos;re done.
          </DialogDescription>
        </DialogHeader>
        <div className="w-[calc(100%+0.75rem)] overflow-y-auto py-1 pe-3">
          <Form {...form}>
            <form
              id="module-group-form"
              onSubmit={onSubmit}
              className="space-y-4 px-0.5"
            >
              <FormInput
                form={form}
                name="name"
                label="Name"
                placeholder="Insert module group name"
                type="text"
              />
              <FormInput
                form={form}
                name="icon"
                label="Icon"
                placeholder="Insert icon name (e.g. Wallet)"
                type="icon-picker"
              />
              <FormInput
                form={form}
                name="dashboardUrl"
                label="Dashboard URL"
                placeholder="Insert dashboard url (e.g. /assets)"
                type="text"
              />
            </form>
          </Form>
        </div>
        <DialogFooter>
          <Button type="submit" form="module-group-form" disabled={submitPending}>
            Save changes
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
