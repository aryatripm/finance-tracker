import {
  ResponsiveDialog,
  ResponsiveDialogClose,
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
import { startTransition, useActionState, useEffect, useMemo, useRef, useState } from "react";
import { Loader2 } from "lucide-react";
import { toast } from "sonner";
import { useQuery } from "@tanstack/react-query";
import { Table } from "@tanstack/react-table";
import { ConfirmDialog } from "@/components/common/confirm-dialog";
import { useTransactions } from "./transaction-provider";
import {
  createBulkTransactionAction,
  createTransactionAction,
  deleteTransactionAction,
  importTransactionAction,
  updateTransactionAction,
} from "../_actions/transaction-action";
import { getRecurringList } from "../_actions/transaction-recurring-action";
import { TransactionResponse } from "@/lib/features/transaction/models/transaction-model";
import {
  TransactionForm,
  TransactionFormInput,
  transactionSchema,
} from "@/lib/features/transaction/validations/transaction-validation";
import { getAll, getAllParent } from "../categories/_actions/transaction-category-action";
import {
  TransactionImportForm,
  transactionImportSchema,
} from "@/lib/features/transaction/validations/import-transaction-validation";
import {
  Table as MyTable,
  TableBody,
  TableCaption,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import {
  Select,
  SelectContent,
  SelectGroup,
  SelectItem,
  SelectLabel,
  SelectSeparator,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Checkbox } from "@/components/ui/checkbox";
import { BadgeMinus, BadgePlus, CircleAlert, Pencil } from "lucide-react";
import {
  InputGroup,
  InputGroupAddon,
  InputGroupButton,
  InputGroupInput,
} from "@/components/ui/input-group";
import { Badge } from "@/components/ui/badge";
import { Tooltip, TooltipContent, TooltipTrigger } from "@/components/ui/tooltip";
import React from "react";

export function TransactionsDialog<TData>({
  table,
  refetch,
}: {
  table: Table<TData>;
  refetch: () => void;
}) {
  const { open, setOpen, currentRow, setCurrentRow } = useTransactions();
  return (
    <>
      <TransactionsActionDialog
        key="transaction-add"
        open={open === "create"}
        onOpenChange={() => setOpen("create")}
        table={table}
        refetch={refetch}
      />

      <TransactionImportDialog
        key="transaction-import"
        open={open === "import"}
        onOpenChange={() => setOpen("import")}
        table={table}
        refetch={refetch}
      />

      {currentRow && (
        <>
          <TransactionsActionDialog
            key={`transaction-update-${currentRow.id}`}
            currentRow={currentRow}
            open={open === "update"}
            onOpenChange={() => setOpen("update")}
            table={table}
            refetch={refetch}
          />
          <ConfirmDialog
            key="transaction-delete"
            title="Delete Transaction"
            destructive
            desc="Are you sure you want to delete this transaction? This action cannot be undone."
            open={open === "delete"}
            onOpenChange={() => {
              setOpen("delete");
              setTimeout(() => {
                setCurrentRow(null);
              }, 500);
            }}
            handleConfirm={() => {
              deleteTransactionAction(currentRow.id)
                .then(() => {
                  setOpen(null);
                  setTimeout(() => {
                    setCurrentRow(null);
                  }, 500);

                  toast.success("Transaction Deleted", {
                    description: `Transaction ${currentRow?.description} has been deleted.`,
                  });
                  refetch();
                })
                .catch((error) => {
                  toast.error("Transaction Delete Failed", {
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

export function TransactionsActionDialog<TData>({
  currentRow,
  open,
  onOpenChange,
  refetch,
  table,
}: {
  currentRow?: TransactionResponse;
  open: boolean;
  onOpenChange: (open: boolean) => void;
  refetch: () => void;
  table: Table<TData>;
}) {
  const isEdit = !!currentRow;
  const form = useForm<TransactionFormInput, unknown, TransactionForm>({
    resolver: zodResolver(transactionSchema),
    defaultValues: isEdit
      ? {
        description: currentRow?.description || "",
        amount: currentRow?.amount.toString() || "",
        date: currentRow?.date || "",
        type: currentRow?.type || "",
        categoryId: currentRow?.category?.id?.toString() || null,
        recurringId: currentRow?.recurring?.id?.toString() || null,
        isEdit,
      }
      : {
        description: "",
        amount: "",
        date: "",
        categoryId: null,
        recurringId: null,
        isEdit,
      },
  });

  const [submitState, transactionsFormAction, submitPending] = useActionState(
    isEdit ? updateTransactionAction : createTransactionAction,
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
      transactionsFormAction(formData);
    });
  });

  useEffect(() => {
    if (!submitState || handledStateRef.current === submitState) {
      return;
    }
    handledStateRef.current = submitState;

    if (submitState.status === "error") {
      toast.error("Transaction Error", {
        description: submitState.errors,
      });
    }

    if (submitState.status === "success") {
      toast.success(`Transaction ${isEdit ? "updated" : "created"} successfully`);
      form.reset();
      onOpenChange(false);
      table.resetColumnFilters();
      table.setGlobalFilter("");
      table.resetSorting();
      table.reset();
      refetch();
    }
  }, [submitState, isEdit, refetch, form, onOpenChange, table]);

  const { data: transactionCategories } = useQuery({
    queryKey: ["transactionCategories"],
    queryFn: async () => {
      const res = await getAll();
      if (res.status === "error") {
        toast.error("Get data failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const categoriesOptions = useMemo(() => {
    return (
      transactionCategories?.data?.map((menu) => ({
        value: menu.id,
        label: menu.name,
      })) || []
    );
  }, [transactionCategories]);

  const { data: transactionRecurrences } = useQuery({
    queryKey: ["transactionRecurrences"],
    queryFn: async () => {
      const res = await getRecurringList(0, 100);
      if (res.status === "error") {
        toast.error("Get data failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const recurrencesOptions = useMemo(() => {
    return (
      transactionRecurrences?.data?.map((menu) => ({
        value: menu.id,
        label: menu.name,
      })) || []
    );
  }, [transactionRecurrences]);

  const transactionOptions = [
    { value: "INCOME", label: "Income" },
    { value: "EXPENSE", label: "Expense" },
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
          <ResponsiveDialogTitle>{isEdit ? "Edit Transaction" : "Add New Transaction"}</ResponsiveDialogTitle>
          <ResponsiveDialogDescription>
            {isEdit ? "Update the transaction here. " : "Create new transaction here. "}
            Click save when you&apos;re done.
          </ResponsiveDialogDescription>
        </ResponsiveDialogHeader>
        <div className="w-[calc(100%+0.75rem)] overflow-y-auto py-1 pe-3">
          <Form {...form}>
            <form id="transaction-form" onSubmit={onSubmit} className="space-y-4 px-0.5">
              <FormInput
                form={form}
                name="description"
                label="Description"
                placeholder="Insert transaction description"
                type="text"
              />
              <FormInput
                form={form}
                name="amount"
                label="Amount"
                placeholder="Insert transaction amount"
                type="text"
              />
              <FormInput
                form={form}
                name="date"
                label="Date"
                placeholder="Insert transaction date"
                type="date"
              />
              <FormInput
                form={form}
                name="type"
                label="Type"
                placeholder="Insert transaction type"
                type="select"
                selectOptions={transactionOptions}
              />
              <FormInput
                form={form}
                name="categoryId"
                label="Category (Optional)"
                placeholder="Select category (optional)"
                type="select"
                selectOptions={categoriesOptions}
              />
              <FormInput
                form={form}
                name="recurringId"
                label="Recurring"
                placeholder="Select recurring"
                type="select"
                selectOptions={recurrencesOptions}
              />
            </form>
          </Form>
        </div>
        <ResponsiveDialogFooter>
          <Button type="submit" form="transaction-form" disabled={submitPending}>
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

export function TransactionImportDialog<TData>({
  open,
  onOpenChange,
  refetch,
}: {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  refetch: () => void;
  table: Table<TData>;
}) {
  const [tempTransactions, setTempTransactions] = useState<
    {
      isDuplicate: boolean;
      existingTransaction?: TransactionResponse;
      transaction: TransactionResponse;
      isChecked: boolean;
    }[]
  >([]);
  const [editingIndex, setEditingIndex] = useState<number | null>(null);
  const [editingDescription, setEditingDescription] = useState<string>("");

  const form = useForm<TransactionImportForm>({
    resolver: zodResolver(transactionImportSchema),
    defaultValues: {
      files: [],
    },
  });

  const [submitState, transactionsFormAction, submitPending] = useActionState(
    importTransactionAction,
    null,
  );

  const [sendState, createBulkTransactionsFormAction, sendPending] = useActionState(
    createBulkTransactionAction,
    null,
  );

  const onSubmit = form.handleSubmit(async (data) => {
    const formData = new FormData();
    if (Array.isArray(data.files)) {
      data.files.forEach((file) => {
        formData.append("files", file);
      });
    }

    startTransition(() => {
      transactionsFormAction(formData);
    });

    form.reset();
  });

  const onSend = () => {
    startTransition(() => {
      createBulkTransactionsFormAction(
        tempTransactions
          .filter((x) => x.isChecked)
          .map((x) => ({
            description: x.transaction.description,
            amount: x.transaction.amount,
            type: x.transaction.type,
            date: x.transaction.date,
            categoryId: x.transaction?.category?.id || undefined,
          })),
      );
    });

    form.reset();
  };

  useEffect(() => {
    if (submitState?.status === "error") {
      toast.error("Import Error", {
        description: submitState?.errors,
      });
    }

    if (submitState?.status === "success") {
      toast.success("Transactions imported successfully");
      setTempTransactions(submitState.data || []);
    }
  }, [submitState]);

  useEffect(() => {
    if (sendState?.status === "error") {
      toast.error("Import Error", {
        description: sendState?.errors,
      });
    }

    if (sendState?.status === "success") {
      toast.success("Transactions imported successfully");
      setTempTransactions([]);
      refetch();
    }
  }, [sendState, refetch]);

  const { data: transactionCategories } = useQuery({
    queryKey: ["transactionCategories2"],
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

  const categoriesOptions =
    transactionCategories?.data?.map((menu) => ({
      parentLabel: menu.name,
      children: [
        {
          value: menu.id,
          label: menu.name,
        },
      ].concat(
        menu?.children?.map((child) => ({
          value: child.id,
          label: child.name,
        })) || [],
      ),
    })) || [];

  return (
    <ResponsiveDialog
      open={open}
      onOpenChange={(val) => {
        onOpenChange(val);
      }}
    >
      <ResponsiveDialogContent className="gap-2 sm:max-w-5xl max-h-[80vh] overflow-y-auto">
        <ResponsiveDialogHeader className="text-start">
          <ResponsiveDialogTitle>Import Transactions</ResponsiveDialogTitle>
          <ResponsiveDialogDescription>Import transactions quickly from a PDF file.</ResponsiveDialogDescription>
        </ResponsiveDialogHeader>
        <div className="py-1 pe-3">
          <div className="flex mb-4">
            <Form {...form}>
              <form id="import-transaction-form" onSubmit={onSubmit} className="flex w-full gap-2">
                <div className="">
                  <FormInput
                    form={form}
                    name="files"
                    label="Files"
                    placeholder="Insert transaction files"
                    type="file"
                    fileOptions={{ multiple: true }}
                  />
                </div>
                <Button
                  type="submit"
                  form="import-transaction-form"
                  disabled={submitPending}
                  className="mt-auto"
                >
                  Submit
                </Button>
                <Button
                  type="button"
                  variant="outline"
                  className="mt-auto"
                  onClick={() => {
                    setTempTransactions([]);
                  }}
                >
                  Clear
                </Button>
              </form>
            </Form>
          </div>
          <div className="flex flex-col">
            <label className="text-sm font-medium">Transactions</label>
            <div className="mt-2 space-y-2 max-h-[400px] overflow-y-auto overflow-x-auto">
              <MyTable className="min-w-full text-sm">
                <TableHeader>
                  <TableRow>
                    <TableHead>
                      <Checkbox
                        aria-label="Select all"
                        className="translate-y-[2px]"
                        onCheckedChange={(e) => {
                          const isChecked = e === true;
                          const updatedTransactions = tempTransactions.map((t) => ({
                            ...t,
                            isChecked: isChecked,
                          }));
                          setTempTransactions(updatedTransactions);
                        }}
                      />
                    </TableHead>
                    <TableHead>No</TableHead>
                    <TableHead>Description</TableHead>
                    <TableHead>Date</TableHead>
                    <TableHead>Amount</TableHead>
                    <TableHead>Type</TableHead>
                    <TableHead>Category</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {tempTransactions.length > 0 &&
                    tempTransactions?.map((transaction, index) => (
                      <TableRow key={index}>
                        <TableCell>
                          <Checkbox
                            aria-label="Select all"
                            className="translate-y-[2px]"
                            checked={transaction.isChecked}
                            onCheckedChange={(value) => {
                              const updatedTransactions = tempTransactions.map((t, i) =>
                                i === index ? { ...t, isChecked: !!value } : t,
                              );
                              setTempTransactions(updatedTransactions);
                            }}
                          />
                        </TableCell>
                        <TableCell>{index + 1}</TableCell>
                        <TableCell>
                          {editingIndex === index ? (
                            <div className="flex gap-2 items-center">
                              <InputGroup>
                                <InputGroupInput
                                  value={editingDescription}
                                  onChange={(e) =>
                                    setEditingDescription(
                                      (tempTransactions[index].transaction.description =
                                        e.target.value),
                                    )
                                  }
                                />
                                <InputGroupAddon align="inline-end">
                                  <InputGroupButton
                                    variant="default"
                                    onClick={() => {
                                      const updated = tempTransactions.map((t, i) =>
                                        i === index
                                          ? {
                                            ...t,
                                            transaction: {
                                              ...t.transaction,
                                              description: editingDescription,
                                            },
                                          }
                                          : t,
                                      );
                                      setTempTransactions(updated);
                                      setEditingIndex(null);
                                      setEditingDescription("");
                                    }}
                                  >
                                    Done
                                  </InputGroupButton>
                                  <InputGroupButton
                                    variant="destructive"
                                    onClick={() => {
                                      setEditingIndex(null);
                                      setEditingDescription("");
                                    }}
                                  >
                                    Cancel
                                  </InputGroupButton>
                                </InputGroupAddon>
                              </InputGroup>
                            </div>
                          ) : (
                            <div className="flex items-center justify-between">
                              <span>
                                {transaction?.transaction?.description.slice(0, 30) +
                                  (transaction?.transaction?.description.length > 30 ? "..." : "")}
                              </span>
                              <div className="flex gap-2">
                                <button
                                  aria-label="Edit description"
                                  title="Edit"
                                  className="ms-2 text-muted-foreground hover:text-foreground"
                                  onClick={() => {
                                    setEditingIndex(index);
                                    setEditingDescription(
                                      transaction.transaction.description || "",
                                    );
                                  }}
                                >
                                  <Pencil className="w-4 h-4" />
                                </button>
                                {transaction.isDuplicate && (
                                  <Tooltip>
                                    <TooltipTrigger asChild>
                                      <CircleAlert className="w-4 h-4 text-warning" />
                                    </TooltipTrigger>
                                    <TooltipContent>
                                      <p>Transaction possibly already inserted.</p>
                                    </TooltipContent>
                                  </Tooltip>
                                )}
                              </div>
                            </div>
                          )}
                        </TableCell>
                        <TableCell>{transaction?.transaction?.date}</TableCell>
                        <TableCell>{transaction?.transaction?.amount}</TableCell>
                        <TableCell>
                          <Badge
                            variant="default"
                            className={
                              transaction?.transaction?.type == "INCOME"
                                ? "bg-success/15 text-success border-success/30"
                                : "bg-destructive/15 text-destructive border-destructive/30"
                            }
                          >
                            {transaction?.transaction?.type == "INCOME" ? (
                              <BadgePlus data-icon="inline-start" />
                            ) : (
                              <BadgeMinus data-icon="inline-start" />
                            )}
                            {transaction?.transaction?.type.slice(0, 1) +
                              transaction?.transaction?.type.slice(1).toLowerCase()}
                          </Badge>
                        </TableCell>
                        <TableCell>
                          <Select
                            defaultValue={transaction?.transaction?.category?.id?.toString() || ""}
                            value={transaction?.transaction?.category?.id?.toString() || ""}
                            onValueChange={(value) => {
                              const updatedTransactions = tempTransactions.map((t, i) =>
                                i === index
                                  ? {
                                    ...t,
                                    transaction: {
                                      ...t.transaction,
                                      category: {
                                        id: Number(value),
                                        name: t.transaction.category
                                          ? t.transaction.category.name
                                          : "",
                                      },
                                    },
                                  }
                                  : t,
                              );
                              setTempTransactions(updatedTransactions);
                            }}
                          >
                            <SelectTrigger className="w-full max-w-48">
                              <SelectValue placeholder="Select a category" />
                            </SelectTrigger>
                            <SelectContent>
                              {categoriesOptions.length > 0 &&
                                categoriesOptions.map((group) => (
                                  <SelectGroup key={group.parentLabel}>
                                    <SelectLabel>{group.parentLabel}</SelectLabel>
                                    <SelectSeparator />
                                    {group.children?.map((item) => (
                                      <SelectItem key={item.value} value={item.value.toString()}>
                                        {item.label}
                                      </SelectItem>
                                    ))}
                                  </SelectGroup>
                                ))}
                            </SelectContent>
                          </Select>
                        </TableCell>
                      </TableRow>
                    ))}
                  {tempTransactions.length === 0 && (
                    <TableRow>
                      <TableCell colSpan={7} className="h-24 text-center text-muted-foreground">
                        No transactions to import.
                      </TableCell>
                    </TableRow>
                  )}
                </TableBody>
              </MyTable>
            </div>
          </div>
        </div>
        <ResponsiveDialogFooter className="gap-2">
          <ResponsiveDialogClose asChild>
            <Button variant="outline">Close</Button>
          </ResponsiveDialogClose>
          <Button variant="default" onClick={onSend} disabled={sendPending}>
            Import
          </Button>
        </ResponsiveDialogFooter>
      </ResponsiveDialogContent>
    </ResponsiveDialog>
  );
}
