import z from "zod";

export const moduleGroupSchema = z
  .object({
    name: z.string().min(1, "Module Group name is required"),
    icon: z.string().min(1, "Icon is required"),
    dashboardUrl: z.string().min(1, "Dashboard URL is required"),
  })
  .extend({
    isEdit: z.boolean(),
  });

export type ModuleGroupFormInput = z.input<typeof moduleGroupSchema>;
export type ModuleGroupForm = z.output<typeof moduleGroupSchema>;
