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
import { Table } from "@tanstack/react-table";
import { ConfirmDialog } from "@/components/common/confirm-dialog";
import { useAssets } from "./asset-provider";
import {
  createAssetAction,
  deleteAssetAction,
  updateAssetAction,
} from "../_actions/asset-action";
import { AssetResponse } from "@/lib/features/asset/models/asset-model";
import {
  AssetForm,
  AssetFormInput,
  assetSchema,
} from "@/lib/features/asset/validations/asset-validation";

export function AssetsDialog<TData>({
  table,
  refetch,
}: {
  table: Table<TData>;
  refetch: () => void;
}) {
  const { open, setOpen, currentRow, setCurrentRow } = useAssets();
  return (
    <>
      <AssetsActionDialog
        key="asset-add"
        open={open === "create"}
        onOpenChange={() => setOpen("create")}
        table={table}
        refetch={refetch}
      />

      {currentRow && (
        <>
          <AssetsActionDialog
            key={`asset-update-${currentRow.id}`}
            currentRow={currentRow}
            open={open === "update"}
            onOpenChange={() => setOpen("update")}
            table={table}
            refetch={refetch}
          />
          <ConfirmDialog
            key="asset-delete"
            title="Delete Asset"
            destructive
            desc="Are you sure you want to delete this asset? This action cannot be undone."
            open={open === "delete"}
            onOpenChange={() => {
              setOpen(null);
              setTimeout(() => {
                setCurrentRow(null);
              }, 500);
            }}
            handleConfirm={() => {
              deleteAssetAction(currentRow.id)
                .then(() => {
                  setOpen(null);
                  setTimeout(() => {
                    setCurrentRow(null);
                  }, 500);

                  toast.success("Asset Deleted", {
                    description: `Asset ${currentRow?.name} has been deleted.`,
                  });
                  refetch();
                })
                .catch((error) => {
                  toast.error("Asset Delete Failed", {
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

export function AssetsActionDialog<TData>({
  currentRow,
  open,
  onOpenChange,
  refetch,
  table,
}: {
  currentRow?: AssetResponse;
  open: boolean;
  onOpenChange: (open: boolean) => void;
  refetch: () => void;
  table: Table<TData>;
}) {
  const isEdit = !!currentRow;
  const form = useForm<AssetFormInput, unknown, AssetForm>({
    resolver: zodResolver(assetSchema),
    defaultValues: isEdit
      ? {
        name: currentRow?.name,
        type: currentRow?.type,
        symbol: currentRow?.symbol,
        quantity: currentRow?.quantity,
        purchasePrice: currentRow?.purchasePrice,
        currentPrice: currentRow?.currentPrice,
        currency: currentRow?.currency,
        purchaseDate: currentRow?.purchaseDate,
        notes: currentRow?.notes,
        isEdit,
      }
      : {
        name: "",
        type: "STOCK",
        symbol: "",
        quantity: "",
        purchasePrice: "",
        currentPrice: "",
        currency: "IDR",
        purchaseDate: "",
        notes: "",
        isEdit,
      },
  });

  const [submitState, assetsFormAction, submitPending] = useActionState(
    isEdit ? updateAssetAction : createAssetAction,
    null,
  );
  const handledStateRef = useRef(submitState);

  const onSubmit = form.handleSubmit(async (data) => {
    const formData = new FormData();

    formData.append("id", currentRow?.id.toString() || "");
    Object.entries(data).forEach(([key, value]) => {
      if (value !== undefined && value !== null) {
        formData.append(key, String(value));
      }
    });

    startTransition(() => {
      assetsFormAction(formData);
    });
  });

  useEffect(() => {
    if (!submitState || handledStateRef.current === submitState) {
      return;
    }
    handledStateRef.current = submitState;

    if (submitState.status === "error") {
      toast.error("Asset Error", {
        description: submitState.errors,
      });
    }

    if (submitState.status === "success") {
      toast.success(`Asset ${isEdit ? "updated" : "created"} successfully`);
      form.reset();
      onOpenChange(false);
      table.resetColumnFilters();
      table.setGlobalFilter("");
      table.resetSorting();
      table.reset();
      refetch();
    }
  }, [submitState, isEdit, refetch, form, onOpenChange, table]);

  const selectedType = form.watch("type");
  const symbolPlaceholder =
    selectedType === "FOREX"
      ? "e.g. USD/IDR"
      : selectedType === "CRYPTO"
        ? "e.g. BTC/USD"
        : selectedType === "STOCK"
          ? "e.g. AAPL (manual price default)"
          : "Optional symbol or reference";

  const assetTypeOptions = [
    { value: "STOCK", label: "Stock" },
    { value: "FOREX", label: "Forex" },
    { value: "CRYPTO", label: "Crypto" },
    { value: "PROPERTY", label: "Property (House, land, apt)" },
    { value: "VEHICLE", label: "Vehicle (Car, motorcycle)" },
    { value: "GOLD", label: "Gold" },
    { value: "CASH", label: "Cash" },
    { value: "BOND", label: "Bond" },
    { value: "MUTUAL_FUND", label: "Mutual Fund" },
    { value: "OTHER", label: "Other" },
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
      <ResponsiveDialogContent className="sm:max-w-lg max-h-[85vh] overflow-y-auto">
        <ResponsiveDialogHeader className="text-start">
          <ResponsiveDialogTitle>{isEdit ? "Edit Asset" : "Add New Asset"}</ResponsiveDialogTitle>
          <ResponsiveDialogDescription>
            {isEdit ? "Update the asset details here. " : "Create new financial asset here. "}
            Click save when you&apos;re done.
          </ResponsiveDialogDescription>
        </ResponsiveDialogHeader>
        <div className="w-[calc(100%+0.75rem)] overflow-y-auto py-1 pe-3">
          <Form {...form}>
            <form id="asset-form" onSubmit={onSubmit} className="space-y-4 px-0.5">
              <FormInput
                form={form}
                name="name"
                label="Asset Name"
                placeholder="e.g. Apple Inc. or Bitcoin"
                type="text"
              />
              <div className="grid grid-cols-2 gap-4">
                <FormInput
                  form={form}
                  name="type"
                  label="Asset Type"
                  placeholder="Select type"
                  type="select"
                  selectOptions={assetTypeOptions}
                />
                <FormInput
                  form={form}
                  name="symbol"
                  label="Ticker / Symbol"
                  placeholder={symbolPlaceholder}
                  type="text"
                />
              </div>
              <p className="text-xs text-muted-foreground">
                For FOREX or CRYPTO market price sync, use pairs like <span className="font-mono">USD/IDR</span> or <span className="font-mono">BTC/USD</span>. Stock symbols default to manual prices unless a stock provider is enabled.
              </p>
              <div className="grid grid-cols-2 gap-4">
                <FormInput
                  form={form}
                  name="quantity"
                  label="Quantity"
                  placeholder="e.g. 10.5"
                  type="text"
                />
                <FormInput
                  form={form}
                  name="currency"
                  label="Currency"
                  placeholder="e.g. USD or IDR"
                  type="text"
                />
              </div>
              <div className="grid grid-cols-2 gap-4">
                <FormInput
                  form={form}
                  name="purchasePrice"
                  label="Purchase Price"
                  placeholder="Price paid per unit"
                  type="text"
                />
                <FormInput
                  form={form}
                  name="currentPrice"
                  label="Current Price"
                  placeholder="Defaults to purchase price"
                  type="text"
                />
              </div>
              <FormInput
                form={form}
                name="purchaseDate"
                label="Purchase Date"
                placeholder="Select date"
                type="date"
              />
              <FormInput
                form={form}
                name="notes"
                label="Notes"
                placeholder="Additional notes about this asset"
                type="textarea"
              />
            </form>
          </Form>
        </div>
        <ResponsiveDialogFooter>
          <Button type="submit" form="asset-form" disabled={submitPending}>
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
