import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { useMenus } from "./menu-provider";
import { Form } from "@/components/ui/form";
import FormInput from "@/components/common/form-input";
import { Button } from "@/components/ui/button";
import { MenuResponse } from "@/lib/features/menu/models/menu-model";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { startTransition, useActionState, useEffect, useMemo } from "react";
import { toast } from "sonner";
import {
  MenuForm,
  MenuFormInput,
  menuSchema,
} from "@/lib/features/menu/validations/menu-validation";
import { useQuery } from "@tanstack/react-query";
import {
  createMenuAction,
  deleteMenuAction,
  getAllForDialog,
  getAllModules,
  updateMenuAction,
} from "../_actions/menu-action";
import { Table } from "@tanstack/react-table";
import { ConfirmDialog } from "@/components/common/confirm-dialog";

export function MenuDialog<TData>({
  table,
  refetch,
}: {
  table: Table<TData>;
  refetch: () => void;
}) {
  const { open, setOpen, currentRow, setCurrentRow } = useMenus();
  return (
    <>
      <MenuActionDialog
        key="menu-add"
        open={open === "create"}
        onOpenChange={() => setOpen("create")}
        table={table}
        refetch={refetch}
      />

      {currentRow && (
        <>
          <MenuActionDialog
            key={`menu-update-${currentRow.id}`}
            currentRow={currentRow}
            open={open === "update"}
            onOpenChange={() => setOpen("update")}
            table={table}
            refetch={refetch}
          />
          <ConfirmDialog
            key="menu-delete"
            title="Delete Menu"
            destructive
            desc="Are you sure you want to delete this menu? This action cannot be undone."
            open={open === "delete"}
            onOpenChange={() => {
              setOpen("delete");
              setTimeout(() => {
                setCurrentRow(null);
              }, 500);
            }}
            handleConfirm={() => {
              deleteMenuAction(currentRow.id)
                .then(() => {
                  setOpen(null);
                  setTimeout(() => {
                    setCurrentRow(null);
                  }, 500);

                  toast.success("Menu Deleted", {
                    description: `Menu ${currentRow?.name} has been deleted.`,
                  });
                  refetch();
                })
                .catch((error) => {
                  toast.error("Menu Delete Failed", {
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

export function MenuActionDialog<TData>({
  currentRow,
  open,
  onOpenChange,
  refetch,
  table,
}: {
  currentRow?: MenuResponse;
  open: boolean;
  onOpenChange: (open: boolean) => void;
  refetch: () => void;
  table: Table<TData>;
}) {
  const isEdit = !!currentRow;
  const form = useForm<MenuFormInput, unknown, MenuForm>({
    resolver: zodResolver(menuSchema),
    defaultValues: isEdit
      ? {
          name: currentRow?.name || "",
          path: currentRow?.path || "",
          icon: currentRow?.icon || "",
          order: currentRow?.order ?? 1,
          parentId: currentRow?.parent?.id ? currentRow.parent.id.toString() : null,
          moduleId:
            currentRow?.module?.id !== undefined && currentRow?.module?.id !== null
              ? currentRow.module.id.toString()
              : "null",
          isEdit,
        }
      : {
          name: "",
          path: "",
          icon: "",
          order: 1,
          parentId: null,
          moduleId: "null",
          isEdit,
        },
  });

  const [submitState, menuFormAction, submitPending] = useActionState(
    isEdit ? updateMenuAction : createMenuAction,
    null
  );

  const watchedParentId = form.watch("parentId");

  const { data: siblingData } = useQuery({
    queryKey: ["menusByParent", watchedParentId],
    queryFn: async () => {
      const filter = watchedParentId
        ? `parent.id eq ${watchedParentId}`
        : "parent.id eq null";
      const res = await getAllForDialog(0, 100, filter);
      if (res.status === "error") {
        toast.error("Get sibling data failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const onSubmit = form.handleSubmit(async (data) => {
    // Custom order validation based on parent
    const currentSiblings = siblingData?.data || [];
    const isSameParentAsBefore =
      isEdit &&
      (currentRow?.parent?.id?.toString() || null) ===
        (data.parentId?.toString() || null);

    let maxAllowedOrder = currentSiblings.length;
    if (!isSameParentAsBefore) {
      maxAllowedOrder += 1;
    }

    if (maxAllowedOrder === 0) maxAllowedOrder = 1;

    if (data.order > maxAllowedOrder) {
      form.setError("order", {
        message: `Order must not exceed ${maxAllowedOrder}`,
      });
      return;
    }

    const formData = new FormData();

    formData.append("id", currentRow?.id.toString() || "");
    Object.entries(data).forEach(([key, value]) => {
      if (Array.isArray(value)) {
        value.forEach((val) => formData.append(key, String(val)));
        return;
      }
      if (value === null || value === undefined || value === "null") {
        formData.append(key, "");
        return;
      }
      formData.append(key, String(value));
    });

    startTransition(() => {
      menuFormAction(formData);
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
      toast.error("Menu Error", {
        description: submitState?.errors,
      });
    }

    if (submitState?.status === "success") {
      refetch();
      toast.success(`Menu ${isEdit ? "updated" : "created"} successfully`);
    }
  }, [submitState, isEdit, refetch]);

  const { data: parentMenus } = useQuery({
    queryKey: ["parentMenus"],
    queryFn: async () => {
      const res = await getAllForDialog(0, 100, "parent.id eq null");
      if (res.status === "error") {
        toast.error("Get data failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const parentMenuOptions = useMemo(() => {
    return (
      parentMenus?.data?.map((menu) => ({
        value: menu.id.toString(),
        label: menu.name,
      })) || []
    );
  }, [parentMenus]);

  const { data: modules } = useQuery({
    queryKey: ["moduleList"],
    queryFn: async () => {
      const res = await getAllModules();
      if (res.status === "error") {
        toast.error("Get modules failed", {
          description: res.message,
        });
      }
      return res;
    },
  });

  const moduleOptions = useMemo(() => {
    const list =
      modules?.data?.map((mod) => ({
        value: mod.id.toString(),
        label: mod.name,
      })) || [];
    return [
      {
        value: "null",
        label: "— Menu Umum (Semua User Login) —",
      },
      ...list,
    ];
  }, [modules]);

  return (
    <Dialog
      open={open}
      onOpenChange={(state) => {
        form.reset();
        onOpenChange(state);
      }}
    >
      <DialogContent className="sm:max-w-lg">
        <DialogHeader className="text-start">
          <DialogTitle>{isEdit ? "Edit Menu" : "Add New Menu"}</DialogTitle>
          <DialogDescription>
            {isEdit ? "Update the menu here. " : "Create new menu here. "}
            Click save when you&apos;re done.
          </DialogDescription>
        </DialogHeader>
        <div className="w-[calc(100%+0.75rem)] overflow-y-auto py-1 pe-3">
          <Form {...form}>
            <form id="menu-form" onSubmit={onSubmit} className="space-y-4 px-0.5">
              <FormInput
                form={form}
                name="name"
                label="Name"
                placeholder="Insert menu name"
                type="text"
              />
              <FormInput
                form={form}
                name="path"
                label="Path"
                placeholder="Insert menu path"
                type="textgroup"
                textGroupProps={{ prefix: "/" }}
              />
              <FormInput
                form={form}
                name="icon"
                label="Icon"
                placeholder="Insert menu icon"
                type="icon-picker"
              />
              <FormInput
                form={form}
                name="order"
                label="Order"
                placeholder="Insert menu order"
                type="number"
              />
              <FormInput
                form={form}
                name="parentId"
                label="Parent"
                placeholder="Select parent menu"
                type="select"
                selectOptions={parentMenuOptions}
              />
              <FormInput
                form={form}
                name="moduleId"
                label="Module"
                placeholder="Select module"
                type="select"
                selectOptions={moduleOptions}
              />
            </form>
          </Form>
        </div>
        <DialogFooter>
          <Button type="submit" form="menu-form" disabled={submitPending}>
            Save changes
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
