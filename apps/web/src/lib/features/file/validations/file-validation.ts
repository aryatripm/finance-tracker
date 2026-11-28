import z from "zod";

export const initUploadSchema = z.object({
  filename: z.string().min(1, { message: "Filename is required" }),
  totalSize: z.number().min(1, { message: "Total size must be greater than 0" }),
  totalChunks: z.number().min(1, { message: "Total chunks must be at least 1" }),
});

export type InitUploadForm = z.infer<typeof initUploadSchema>;

export * from "./r2-file-validation";

