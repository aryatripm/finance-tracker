import z from "zod";

export const userUpdateSchema = z.object({
  userId: z.string().min(1, { message: "User ID is required" }),
  roleIds: z.array(z.string()).min(1, { message: "Role is required" }),
});

export type UpdateUserForm = z.infer<typeof userUpdateSchema>;
