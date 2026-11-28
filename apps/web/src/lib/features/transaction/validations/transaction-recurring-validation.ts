import { z } from "zod";

export const transactionRecurringSchema = z
  .object({
    name: z.string().min(1, "Name is required"),
    period: z.enum(["DAILY", "WEEKLY", "MONTHLY", "YEARLY"]),
    frequency: z
      .number()
      .min(1, "Frequency is required")
      .refine((val) => !isNaN(Number(val)) && Number(val) > 0, {
        message: "Frequency must be a positive number",
      }),
    startDate: z.string().min(1, "Start date is required"),
  })
  .extend({
    isEdit: z.boolean(),
  });

export type TransactionRecurringForm = z.infer<typeof transactionRecurringSchema>;
