import z from "zod";

const MAX_UPLOAD_SIZE_BYTES = parseInt(
  process.env.NEXT_PUBLIC_MAX_UPLOAD_SIZE || process.env.MAX_UPLOAD_SIZE || "52428800",
  10,
);
const MAX_UPLOAD_SIZE_MB = Math.round(MAX_UPLOAD_SIZE_BYTES / (1024 * 1024));

export const transactionImportSchema = z
  .object({
    files: z
      .array(z.instanceof(File))
      .min(1, { message: "At least one file is required" }),
  })
  .refine(
    (data) => data.files.every((f) => ["application/pdf"].includes(f.type)),
    {
      message: "Invalid document file type",
    },
  )
  .refine(
    (data) => data.files.every((f) => f.size <= MAX_UPLOAD_SIZE_BYTES),
    {
      message: `File size should not exceed ${MAX_UPLOAD_SIZE_MB}MB`,
    },
  )
  .refine((data) => data.files.every((f) => f.size > 0), {
    message: "File is empty",
  });

export type TransactionImportForm = z.infer<typeof transactionImportSchema>;
