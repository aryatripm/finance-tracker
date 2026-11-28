import httpClient from "@/lib/helpers/http-client";
import { WebResponse } from "@/lib/types/web-response";
import {
  FileUploadResponse,
  InitUploadRequest,
  InitUploadResponse,
  UploadChunkResponse,
} from "../models/file-model";

export interface FileRepository {
  initUpload(req: InitUploadRequest): Promise<WebResponse<InitUploadResponse>>;
  uploadChunk(
    uploadId: string,
    index: number,
    formData: FormData,
  ): Promise<WebResponse<UploadChunkResponse>>;
  getUploadStatus(uploadId: string): Promise<WebResponse<UploadChunkResponse>>;
  getDownloadUrl(uploadId: string): string;
  getPreviewUrl(uploadId: string): string;
  delete(uploadId: string): Promise<WebResponse<string>>;
  get(uploadId: string): Promise<WebResponse<FileUploadResponse>>;
}

export default function fileRepository(): FileRepository {
  const initUpload = async (req: InitUploadRequest): Promise<WebResponse<InitUploadResponse>> => {
    const response = await httpClient.post<WebResponse<InitUploadResponse>>(`files/init`, req);
    return response;
  };

  const uploadChunk = async (
    uploadId: string,
    index: number,
    formData: FormData,
  ): Promise<WebResponse<UploadChunkResponse>> => {
    const response = await httpClient.postMultiPart<WebResponse<UploadChunkResponse>>(
      `files/${uploadId}/chunk?index=${index}`,
      formData,
    );
    return response;
  };

  const getUploadStatus = async (uploadId: string): Promise<WebResponse<UploadChunkResponse>> => {
    const response = await httpClient.get<WebResponse<UploadChunkResponse>>(
      `files/${uploadId}/status`,
    );
    return response;
  };

  const getDownloadUrl = (uploadId: string): string => {
    return `${httpClient.baseUrl}files/download/${uploadId}`;
  };

  const getPreviewUrl = (uploadId: string): string => {
    return `${httpClient.baseUrl}files/preview/${uploadId}`;
  };

  const deleteUpload = async (uploadId: string): Promise<WebResponse<string>> => {
    const response = await httpClient.delete<WebResponse<string>>(`files/${uploadId}`);
    return response;
  };

  const get = async (uploadId: string): Promise<WebResponse<FileUploadResponse>> => {
    const response = await httpClient.get<WebResponse<FileUploadResponse>>(`files/${uploadId}`);
    return response;
  };

  return {
    initUpload,
    uploadChunk,
    getUploadStatus,
    getDownloadUrl,
    getPreviewUrl,
    delete: deleteUpload,
    get,
  };
}

export { default as r2FileRepository, type R2FileRepository } from "./r2-file-repository";

