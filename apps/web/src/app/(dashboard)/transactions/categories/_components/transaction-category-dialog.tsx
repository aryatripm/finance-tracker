import {
  ResponsiveDialog,
  ResponsiveDialogContent,
  ResponsiveDialogDescription,
  ResponsiveDialogFooter,
  ResponsiveDialogHeader,
  ResponsiveDialogTitle,
} from "@/components/common/responsive-dialog";
import { Form } from "@/components/ui/form";
import FormInput from "@/components/common/form-input";
import { Button } from "@/components/ui/button";
import { useForm, useFieldArray } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { startTransition, useActionState, useEffect, useMemo, useRef } from "react";
import { Loader2 } from "lucide-react";
import { toast } from "sonner";
import { useQuery } from "@tanstack/react-query";
import { Table } from "@tanstack/react-table";
import { ConfirmDialog } from "@/components/common/confirm-dialog";
import { ModuleResponse } from "@/lib/features/module/models/module-model";
import {
  ModuleForm,
  moduleSchema,
} from "@/lib/features/module/validations/module-validation";
import { useTransactionCategory } from "./transaction-category-provider";
import {
  createTransactionCategoryAction,
  deleteTransactionCategoryAction,
  getAll,
  getAllParent,
  updateTransactionCategoryAction,
} from "../_actions/transaction-category-action";
import { TransactionCategoryResponse } from "@/lib/features/transaction/models/transaction-category-model";
import {
  TransactionCategoryForm,
  TransactionCategoryFormInput,
  transactionCategorySchema,
} from "@/lib/features/transaction/validations/transaction-category-validation";
import is from "zod/v4/locales/is.cjs";

export function TransactionCategoryDialog<TData>({
  table,
  refetch,
}: {
  table: Table<TData>;
  refetch: () => void;
}) {
  const { open, setOpen, currentRow, setCurrentRow } = useTransactionCategory();
  return (
    <>
      <TransactionCategoryActionDialog
        key="transaction-category-add"
        open={open === "create"}
        onOpenChange={() => setOpen("create")}
        table={table}
        refetch={refetch}
      />

      {currentRow && (
        <>
          <TransactionCategoryActionDialog
            key={`transaction-category-update-${currentRow.id}`}
            currentRow={currentRow}
            open={open === "update"}
            onOpenChange={() => setOpen("update")}
            table={table}
            refetch={refetch}
          />
          <ConfirmDialog
            key="transaction-category-delete"
            title="Delete Transaction Category"
            destructive
            desc="Are you sure you want to delete this transaction category? This action cannot be undone."
            open={open === "delete"}
            onOpenChange={() => {
              setOpen("delete");
              setTimeout(() => {
                setCurrentRow(null);
              }, 500);
            }}
            handleConfirm={() => {
              deleteTransactionCategoryAction(currentRow.id)
                .then(() => {
                  setOpen(null);
                  setTimeout(() => {
                    setCurrentRow(null);
                  }, 500);

                  toast.success("Transaction Category Deleted", {
                    description: `Transaction Category ${currentRow?.name} has been deleted.`,
                  });
                  refetch();
                })
                .catch((error) => {
                  toast.error("Transaction Category Delete Failed", {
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

export function TransactionCategoryActionDialog<TData>({
  currentRow,
  open,
  onOpenChange,
  refetch,
  table,
}: {
  currentRow?: TransactionCategoryResponse;
  open: boolean;
  onOpenChange: (open: boolean) => void;
  refetch: () => void;
  table: Table<TData>;
}) {
  const isEdit = !!currentRow;
  const form = useForm<TransactionCategoryFormInput, unknown, TransactionCategoryForm>({
    resolver: zodResolver(transactionCategorySchema),
    defaultValues: isEdit
      ? {
        name: currentRow?.name || "",
        icon: currentRow?.icon || "",
        parentId: currentRow?.parent?.id != null ? String(currentRow.parent.id) : null,
        budget: Number(currentRow?.budget ?? 0),
        isEdit,
      }
      : {
        name: "",
        icon: "",
        parentId: null,
        budget: 0,
        isEdit,
      },
  });

  const [submitState, transactionCategoryFormAction, submitPending] =
    useActionState(
      isEdit
        ? updateTransactionCategoryAction
        : createTransactionCategoryAction,
      null,
    );
  const handledStateRef = useRef(submitState);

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
      transactionCategoryFormAction(formData);
    });
  });

  useEffect(() => {
    if (!submitState || handledStateRef.current === submitState) {
      return;
    }
    handledStateRef.current = submitState;

    if (submitState.status === "error") {
      toast.error("Transaction Category Error", {
        description: submitState.errors,
      });
    }

    if (submitState.status === "success") {
      toast.success(
        `Transaction Category ${isEdit ? "updated" : "created"} successfully`,
      );
      form.reset();
      onOpenChange(false);
      table.resetColumnFilters();
      table.setGlobalFilter("");
      table.resetSorting();
      table.reset();
      refetch();
    }
  }, [submitState, isEdit, refetch, form, onOpenChange, table]);

  const { data: parentTransactionCategories } = useQuery({
    queryKey: ["parentTransactionCategories", open, currentRow?.id],
    queryFn: async () => {
      const res = await getAllParent();
      if (res.status === "error") {
        toast.error("Get data failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const parentCategoryOptions = useMemo(() => {
    return (
      parentTransactionCategories?.data
        ?.filter((menu) => menu.id !== currentRow?.id)
        .map((menu) => ({
          value: menu.id,
          label: menu.name,
        })) || []
    );
  }, [parentTransactionCategories, currentRow?.id]);

  return (
    <ResponsiveDialog
      open={open}
      onOpenChange={(state) => {
        onOpenChange(state);
        if (!state) {
          form.reset();
        }
      }}
    >
      <ResponsiveDialogContent className="sm:max-w-lg max-h-[80vh] overflow-y-auto">
        <ResponsiveDialogHeader className="text-start">
          <ResponsiveDialogTitle>
            {isEdit
              ? "Edit Transaction Category"
              : "Add New Transaction Category"}
          </ResponsiveDialogTitle>
          <ResponsiveDialogDescription>
            {isEdit
              ? "Update the transaction category here. "
              : "Create new transaction category here. "}
            Click save when you&apos;re done.
          </ResponsiveDialogDescription>
        </ResponsiveDialogHeader>
        <div className="w-[calc(100%+0.75rem)] overflow-y-auto py-1 pe-3">
          <Form {...form}>
            <form
              id="transaction-category-form"
              onSubmit={onSubmit}
              className="space-y-4 px-0.5"
            >
              <FormInput
                form={form}
                name="name"
                label="Name"
                placeholder="Insert transaction category name"
                type="text"
              />
              <FormInput
                form={form}
                name="icon"
                label="Icon"
                placeholder="Insert transaction category icon"
                type="icon-picker"
              />
              <FormInput
                form={form}
                name="parentId"
                label="Parent"
                placeholder="Select parent menu"
                type="select"
                selectOptions={parentCategoryOptions}
              />
              <FormInput
                form={form}
                name="budget"
                label="Budget"
                placeholder="0"
                type="number"
              />
            </form>
          </Form>
        </div>
        <ResponsiveDialogFooter>
          <Button
            type="submit"
            form="transaction-category-form"
            disabled={submitPending}
          >
            {submitPending ? (
              <>
                <Loader2 className="mr-2 size-4 animate-spin" />
                Saving...
              </>
            ) : (
              "Save changes"
            )}
          </Button>
        </ResponsiveDialogFooter>
      </ResponsiveDialogContent>
    </ResponsiveDialog>
  );
}
