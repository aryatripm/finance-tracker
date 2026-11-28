import z from "zod";

export const r2InitMultipartSchema = z.object({
  filename: z.string().min(1, { message: "Filename is required" }),
  totalChunks: z.number().int().min(1, { message: "Total chunks must be at least 1" }),
  totalSize: z.number().min(1, { message: "Total size must be greater than 0" }),
  contentType: z.string().min(1, { message: "Content type is required" }),
});

export type R2InitMultipartForm = z.infer<typeof r2InitMultipartSchema>;

export const r2PresignPartSchema = z.object({
  partNumber: z
    .number()
    .int()
    .min(1, { message: "Part number must be at least 1" })
    .max(10000, { message: "Part number cannot exceed 10000" }),
});

export type R2PresignPartForm = z.infer<typeof r2PresignPartSchema>;

export const r2PartETagSchema = z.object({
  partNumber: z
    .number()
    .int()
    .min(1, { message: "Part number must be at least 1" })
    .max(10000, { message: "Part number cannot exceed 10000" }),
  etag: z.string().min(1, { message: "ETag is required" }),
});

export const r2CompleteMultipartSchema = z.object({
  parts: z.array(r2PartETagSchema).min(1, { message: "At least one part is required" }),
});

export type R2CompleteMultipartForm = z.infer<typeof r2CompleteMultipartSchema>;
