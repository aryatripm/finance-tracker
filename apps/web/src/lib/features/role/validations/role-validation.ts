import z from "zod";

export const roleSchema = z
  .object({
    id: z.string().optional(),
    name: z.string().min(1, "Role name is required"),
    modules: z
      .array(
        z.object({
          moduleId: z.number(),
          permissions: z.array(z.string()),
        })
      )
      .min(1, "At least one module with permissions is required"),
  })
  .extend({
    isEdit: z.boolean(),
  });

export type RoleForm = z.infer<typeof roleSchema>;
