/**
 * Upload provider options for file management.
 * By default, "local" (/api/v1/files/**) is used.
 * "r2" (/api/v1/r2/**) provides Cloudflare R2 multipart direct upload.
 */
export type UploadProvider = "local" | "r2";

export const DEFAULT_UPLOAD_PROVIDER: UploadProvider = "local";

export const FILE_CONSTANTS = {
  CHUNK_SIZE_LOCAL: 5 * 1000 * 1000, // 5MB for local chunking
  CHUNK_SIZE_R2: 5 * 1024 * 1024, // 5MB minimum part size for S3/R2 multipart
} as const;
