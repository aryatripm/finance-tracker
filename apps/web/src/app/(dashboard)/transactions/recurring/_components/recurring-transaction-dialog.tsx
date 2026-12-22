"use client";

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
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { startTransition, useActionState, useEffect, useMemo, useRef } from "react";
import { Loader2 } from "lucide-react";
import { toast } from "sonner";
import { useQuery } from "@tanstack/react-query";
import { Table } from "@tanstack/react-table";
import { ConfirmDialog } from "@/components/common/confirm-dialog";
import { useRecurringTransactions } from "./recurring-transaction-provider";
import {
  createRecurringAction,
  deleteRecurringAction,
  updateRecurringAction,
  getRecurringList,
} from "../../_actions/transaction-recurring-action";
import { getAll as getTransactionList } from "../../_actions/transaction-action";
import {
  TransactionRecurringForm,
  transactionRecurringSchema,
} from "@/lib/features/transaction/validations/transaction-recurring-validation";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";

export function RecurringTransactionsDialog<TData>({
  table,
  refetch,
}: {
  table: Table<TData>;
  refetch: () => void;
}) {
  const { open, setOpen, currentRow, setCurrentRow } = useRecurringTransactions();

  return (
    <>
      <RecurringTransactionsActionDialog
        key="recurring-add"
        open={open === "create"}
        onOpenChange={() => setOpen("create")}
        table={table}
        refetch={refetch}
      />

      {currentRow && (
        <>
          <RecurringTransactionsActionDialog
            key={`recurring-update-${currentRow.id}`}
            currentRow={currentRow}
            open={open === "edit"}
            onOpenChange={() => setOpen("edit")}
            table={table}
            refetch={refetch}
          />
          <ConfirmDialog
            key="recurring-delete"
            title="Delete Recurring Transaction"
            destructive
            desc="Are you sure you want to delete this recurring transaction pattern? This action cannot be undone."
            open={open === "delete"}
            onOpenChange={() => {
              setOpen("delete");
              setTimeout(() => {
                setCurrentRow(null);
              }, 500);
            }}
            handleConfirm={() => {
              deleteRecurringAction(currentRow.id)
                .then(() => {
                  setOpen(null);
                  setTimeout(() => {
                    setCurrentRow(null);
                  }, 500);

                  toast.success("Recurring Transaction Deleted", {
                    description: `"${currentRow?.name}" has been deleted.`,
                  });
                  refetch();
                })
                .catch((error) => {
                  toast.error("Delete Failed", {
                    description: error instanceof Error ? error.message : "Unknown error",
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

function RecurringTransactionsActionDialog<TData>({
  currentRow,
  open,
  onOpenChange,
  refetch,
  table,
}: {
  currentRow?: any;
  open: boolean;
  onOpenChange: (open: boolean) => void;
  refetch: () => void;
  table: Table<TData>;
}) {
  const isEdit = !!currentRow;
  const form = useForm<TransactionRecurringForm>({
    resolver: zodResolver(transactionRecurringSchema),
    defaultValues: isEdit
      ? {
          name: currentRow?.name || "",
          period: currentRow?.period || "MONTHLY",
          frequency: currentRow?.frequency || 1,
          startDate: currentRow?.startDate || "",
          isEdit: true,
        }
      : {
          name: "",
          period: "MONTHLY",
          frequency: 1,
          startDate: "",
          isEdit: false,
        },
  });

  const [submitState, recurringFormAction, submitPending] = useActionState(
    isEdit ? updateRecurringAction : createRecurringAction,
    null,
  );
  const handledStateRef = useRef(submitState);

  const onSubmit = form.handleSubmit(async (data) => {
    const formData = new FormData();

    if (isEdit) {
      formData.append("id", currentRow?.id.toString() || "");
    }

    Object.entries(data).forEach(([key, value]) => {
      formData.append(key, String(value ?? ""));
    });

    startTransition(() => {
      recurringFormAction(formData);
    });
  });

  useEffect(() => {
    if (!submitState || handledStateRef.current === submitState) {
      return;
    }
    handledStateRef.current = submitState;

    if (submitState.status === "error") {
      toast.error("Recurring Transaction Error", {
        description: submitState.errors,
      });
    }

    if (submitState.status === "success") {
      toast.success(`Recurring Transaction ${isEdit ? "updated" : "created"} successfully`);
      form.reset();
      onOpenChange(false);
      table.resetColumnFilters();
      table.setGlobalFilter("");
      table.resetSorting();
      table.reset();
      refetch();
    }
  }, [submitState, isEdit, refetch, form, onOpenChange, table]);

  const periodOptions = [
    { value: "DAILY", label: "Daily" },
    { value: "WEEKLY", label: "Weekly" },
    { value: "MONTHLY", label: "Monthly" },
    { value: "YEARLY", label: "Yearly" },
  ];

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
            {isEdit ? "Edit Recurring Transaction" : "Add New Recurring Transaction"}
          </ResponsiveDialogTitle>
          <ResponsiveDialogDescription>
            {isEdit
              ? "Update the recurring transaction pattern here. "
              : "Create new recurring transaction pattern here. "}
            Click save when you&apos;re done.
          </ResponsiveDialogDescription>
        </ResponsiveDialogHeader>
        <div className="w-[calc(100%+0.75rem)] overflow-y-auto py-1 pe-3">
          <Form {...form}>
            <form id="recurring-transaction-form" onSubmit={onSubmit} className="space-y-4 px-0.5">
              <FormInput
                form={form}
                name="name"
                label="Pattern Name"
                placeholder="e.g., Monthly Rent"
                type="text"
              />
              <FormInput
                form={form}
                name="period"
                label="Period"
                placeholder="Select period"
                type="select"
                selectOptions={periodOptions}
              />
              <FormInput
                form={form}
                name="frequency"
                label="Frequency"
                placeholder="e.g., 1, 2, 3"
                type="number"
              />
              <FormInput
                form={form}
                name="startDate"
                label="Start Date"
                placeholder="Select start date"
                type="date"
              />
            </form>
          </Form>
        </div>
        <ResponsiveDialogFooter>
          <Button type="submit" form="recurring-transaction-form" disabled={submitPending}>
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
