import z from "zod";

export const transactionSchema = z.object({
  description: z
    .string()
    .min(1, "Description is required"),
  amount: z
    .string()
    .min(1, "Amount is required"),
  date: z
    .string()
    .min(1, "Date is required"),
  type: z
    .string()
    .min(1, "Type is required"),
  categoryId: z.preprocess(
    (value) => {
      if (value === "" || value === null || value === undefined) {
        return undefined;
      }
      const parsed = Number(value);
      return Number.isNaN(parsed) ? undefined : parsed;
    },
    z
      .number({
        message: "Category is required",
      })
      .min(1, "Category is required")
  ),
  recurringId: z.preprocess(
    (value) => {
      if (value === "" || value === null || value === undefined) {
        return undefined;
      }
      const parsed = Number(value);
      return Number.isNaN(parsed) ? undefined : parsed;
    },
    z.number().optional()
  ),
  isEdit: z.boolean(),
});

export type TransactionFormInput =
  z.input<typeof transactionSchema>;

export type TransactionForm =
  z.output<typeof transactionSchema>;
