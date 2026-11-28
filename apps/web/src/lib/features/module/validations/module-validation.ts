import z from "zod";

export const moduleSchema = z
  .object({
    name: z.string().min(1, "Module name is required"),
    moduleGroupId: z.preprocess(
      (value) => {
        if (value === "" || value === null || value === undefined) {
          return undefined;
        }
        const parsed = Number(value);
        return Number.isNaN(parsed) ? undefined : parsed;
      },
      z.number({ message: "Module Group is required" }).min(1, "Module Group is required")
    ),
  })
  .extend({
    isEdit: z.boolean(),
  });

export type ModuleFormInput = z.input<typeof moduleSchema>;
export type ModuleForm = z.output<typeof moduleSchema>;
