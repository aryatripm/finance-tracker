import z from "zod";

export const assetSchema = z.object({
  name: z.string().min(1, "Name is required"),
  type: z.enum(
    [
      "STOCK",
      "FOREX",
      "CRYPTO",
      "PROPERTY",
      "VEHICLE",
      "GOLD",
      "CASH",
      "BOND",
      "MUTUAL_FUND",
      "OTHER",
    ],
  ),
  symbol: z
    .string()
    .optional()
    .transform((val) => (val === "" ? undefined : val)),
  quantity: z.preprocess(
    (value) => {
      if (value === "" || value === null || value === undefined) {
        return undefined;
      }
      const parsed = Number(value);
      return Number.isNaN(parsed) ? undefined : parsed;
    },
    z.number().min(1, "Quantity must be greater than 0"),
  ),
  purchasePrice: z.preprocess(
    (value) => {
      if (value === "" || value === null || value === undefined) {
        return undefined;
      }
      const parsed = Number(value);
      return Number.isNaN(parsed) ? undefined : parsed;
    },
    z.number().min(0, "Purchase price must be greater than or equal to 0"),
  ),
  currentPrice: z.preprocess(
    (value) => {
      if (value === "" || value === null || value === undefined) {
        return undefined;
      }
      const parsed = Number(value);
      return Number.isNaN(parsed) ? undefined : parsed;
    },
    z.number().min(0, "Current price must be greater than or equal to 0").optional(),
  ),
  currency: z
    .string()
    .optional()
    .transform((val) => (val === "" ? undefined : val)),
  purchaseDate: z
    .string()
    .optional()
    .transform((val) => (val === "" ? undefined : val)),
  notes: z
    .string()
    .optional()
    .transform((val) => (val === "" ? undefined : val)),
  isEdit: z.boolean(),
});

export type AssetFormInput = z.input<typeof assetSchema>;
export type AssetForm = z.output<typeof assetSchema>;
