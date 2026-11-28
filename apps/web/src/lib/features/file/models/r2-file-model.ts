export const R2_MIN_CHUNK_SIZE = 5 * 1024 * 1024; // 5MB (S3 Multipart Minimum per part)

export type R2InitMultipartRequest = {
  filename: string;
  totalChunks: number;
  totalSize: number;
  contentType: string;
};

export type R2InitMultipartResponse = {
  uploadId: string;
  r2UploadId: string;
  key: string;
  chunkSize: number;
};

export type R2PresignPartRequest = {
  partNumber: number;
};

export type R2PresignPartResponse = {
  uploadId: string;
  partNumber: number;
  presignedUrl: string;
  expiresAt: string;
};

export type R2PartETag = {
  partNumber: number;
  etag: string;
};

export type R2CompleteMultipartRequest = {
  parts: R2PartETag[];
};

export type R2CompleteMultipartResponse = {
  uploadId: string;
  filename: string;
  storagePath: string;
  publicUrl: string;
  completed: boolean;
};

export type R2FileDetailResponse = {
  uploadId: string;
  filename?: string;
  storagePath?: string;
  publicUrl?: string;
  completed?: boolean;
  totalChunks?: number;
  uploadedChunks?: number;
  totalSize?: number;
  contentType?: string;
  chunkSize?: number;
  createdAt?: string;
  updatedAt?: string;
  [key: string]: unknown;
};

export type R2DownloadUrlResponse = {
  downloadUrl: string;
  expiresAt?: string;
};

export type R2UploadProgress = {
  percent: number;
  partNumber: number;
  totalChunks: number;
  uploadedBytes: number;
  totalBytes: number;
};
