import z from "zod";

export const transactionCategorySchema = z.object({
  name: z.string().min(1, "Name is required"),
  icon: z.string().optional().nullable(),
  parentId: z.preprocess(
    (value) => {
      if (value === "" || value === null || value === undefined) {
        return undefined;
      }
      const parsed = Number(value);
      return Number.isNaN(parsed) ? undefined : parsed;
    },
    z.number().optional(),
  ),
  budget: z.coerce
    .number()
    .min(0, "Budget must be greater than or equal to 0")
    .refine(
      (value) => Math.abs(value - Number(value.toFixed(2))) <= Number.EPSILON * 100,
      "Budget can have at most 2 decimal places",
    ),
  isEdit: z.boolean(),
});

export type TransactionCategoryFormInput =
  z.input<typeof transactionCategorySchema>;

export type TransactionCategoryForm =
  z.output<typeof transactionCategorySchema>;