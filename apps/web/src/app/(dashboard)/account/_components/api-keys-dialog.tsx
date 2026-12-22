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
import { startTransition, useActionState, useEffect, useMemo, useRef } from "react";
import { Loader2 } from "lucide-react";
import { toast } from "sonner";
import { useQuery } from "@tanstack/react-query";
import { Table } from "@tanstack/react-table";
import { ConfirmDialog } from "@/components/common/confirm-dialog";
import { createAPIKeyAction, revokeAPIKey } from "../_actions/account-action";
import { useApiKeys } from "./api-keys-provider";
import { ApiKeyResponse } from "@/lib/features/user/models/apikeys-model";
import {
  apiKeySchema,
  CreateAPIKeyForm,
} from "@/lib/features/user/validations/api-keys-validation";

export function ApiKeysDialog<TData>({
  table,
  refetch,
}: {
  table: Table<TData>;
  refetch: () => void;
}) {
  const { open, setOpen, currentRow, setCurrentRow } = useApiKeys();
  return (
    <>
      <ApiKeysActionDialog
        key="api-key-add"
        open={open === "create"}
        onOpenChange={() => setOpen("create")}
        table={table}
        refetch={refetch}
      />

      {currentRow && (
        <>
          <ConfirmDialog
            key="api-key-revoke"
            title="Revoke API Key"
            destructive
            desc="Are you sure you want to revoke this API key? This action cannot be undone."
            open={open === "revoke"}
            onOpenChange={() => {
              setOpen("revoke");
              setTimeout(() => {
                setCurrentRow(null);
              }, 500);
            }}
            handleConfirm={() => {
              revokeAPIKey(currentRow.apiKey)
                .then(() => {
                  setOpen(null);
                  setTimeout(() => {
                    setCurrentRow(null);
                  }, 500);

                  toast.success("API Key Revoked", {
                    description: `API Key ${currentRow?.name} has been revoked.`,
                  });
                  refetch();
                })
                .catch((error) => {
                  toast.error("API Key Revoke Failed", {
                    description: error instanceof Error ? error.message : "Unknown error",
                  });
                });
            }}
            confirmText="Revoke"
            className="max-w-md"
          />
        </>
      )}
    </>
  );
}

export function ApiKeysActionDialog<TData>({
  currentRow,
  open,
  onOpenChange,
  refetch,
  table,
}: {
  currentRow?: ApiKeyResponse;
  open: boolean;
  onOpenChange: (open: boolean) => void;
  refetch: () => void;
  table: Table<TData>;
}) {
  const form = useForm<CreateAPIKeyForm>({
    resolver: zodResolver(apiKeySchema),
    defaultValues: {
      name: "",
    },
  });

  const [submitState, apiKeysFormAction, submitPending] = useActionState(createAPIKeyAction, null);
  const handledStateRef = useRef(submitState);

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
      apiKeysFormAction(formData);
    });
  });

  useEffect(() => {
    if (!submitState || handledStateRef.current === submitState) {
      return;
    }
    handledStateRef.current = submitState;

    if (submitState.status === "error") {
      toast.error("API Key Error", {
        description: submitState.errors,
      });
    }

    if (submitState.status === "success") {
      toast.success(`API Key created successfully`);
      form.reset();
      onOpenChange(false);
      table.resetColumnFilters();
      table.setGlobalFilter("");
      table.resetSorting();
      table.reset();
      refetch();
    }
  }, [submitState, refetch, form, onOpenChange, table]);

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
          <DialogTitle>Generate new API key</DialogTitle>
          <DialogDescription>Click save when you&apos;re done.</DialogDescription>
        </DialogHeader>
        <div className="w-[calc(100%+0.75rem)] overflow-y-auto py-1 pe-3">
          <Form {...form}>
            <form id="api-key-form" onSubmit={onSubmit} className="space-y-4 px-0.5">
              <FormInput
                form={form}
                name="name"
                label="Name"
                placeholder="Insert API key name"
                type="text"
              />
            </form>
          </Form>
        </div>
        <DialogFooter>
          <Button type="submit" form="api-key-form" disabled={submitPending}>
            {submitPending ? (
              <>
                <Loader2 className="mr-2 size-4 animate-spin" />
                Saving...
              </>
            ) : (
              "Save changes"
            )}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
