export type InitUploadRequest = {
  filename: string;
  totalSize: number;
  totalChunks: number;
};

export type InitUploadResponse = {
  uploadId: string;
  chunkSize: number;
};

export type UploadChunkResponse = {
  completed: boolean;
  uploadedChunks: number;
  storagePath: string;
};

export type FileUploadResponse = {
  uploadId: string;
  filename: string;
  totalSize: number;
  totalChunks: number;
  uploadedChunks: number;
  completed: boolean;
};

export * from "./r2-file-model";

