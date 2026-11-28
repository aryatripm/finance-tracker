import z from "zod";

export const menuSchema = z.object({
  name: z.string().min(1, "Menu name is required"),
  path: z.string().optional(),
  icon: z.string().optional(),
  order: z.preprocess(
    (value) => {
      if (value === "" || value === null || value === undefined) {
        return 1;
      }
      const parsed = Number(value);
      return Number.isNaN(parsed) ? 1 : parsed;
    },
    z.number().min(1, "Order must be greater than 0")
  ),
  parentId: z.preprocess(
    (value) => {
      if (value === "" || value === null || value === undefined || value === "null") {
        return null;
      }
      const parsed = Number(value);
      return Number.isNaN(parsed) ? null : parsed;
    },
    z.number().nullable().optional()
  ),
  moduleId: z.preprocess(
    (value) => {
      if (value === "" || value === null || value === undefined || value === "null") {
        return null;
      }
      const parsed = Number(value);
      return Number.isNaN(parsed) ? null : parsed;
    },
    z.number().nullable().optional()
  ),
  isEdit: z.boolean().optional(),
});

export type MenuFormInput = z.input<typeof menuSchema>;
export type MenuForm = z.output<typeof menuSchema>;