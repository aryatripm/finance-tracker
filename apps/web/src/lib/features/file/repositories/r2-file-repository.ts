import httpClient from "@/lib/helpers/http-client";
import { WebResponse } from "@/lib/types/web-response";
import {
  R2CompleteMultipartRequest,
  R2CompleteMultipartResponse,
  R2DownloadUrlResponse,
  R2FileDetailResponse,
  R2InitMultipartRequest,
  R2InitMultipartResponse,
  R2PresignPartRequest,
  R2PresignPartResponse,
} from "../models/r2-file-model";

export interface R2FileRepository {
  initMultipart(
    req: R2InitMultipartRequest
  ): Promise<WebResponse<R2InitMultipartResponse>>;
  presignPart(
    uploadId: string,
    req: R2PresignPartRequest
  ): Promise<WebResponse<R2PresignPartResponse>>;
  completeMultipart(
    uploadId: string,
    req: R2CompleteMultipartRequest
  ): Promise<WebResponse<R2CompleteMultipartResponse>>;
  abortMultipart(uploadId: string): Promise<WebResponse<void>>;
  get(uploadId: string): Promise<WebResponse<R2FileDetailResponse>>;
  getDownloadUrl(uploadId: string): Promise<WebResponse<R2DownloadUrlResponse>>;
  getPreviewUrl(uploadId: string): string;
  delete(uploadId: string): Promise<WebResponse<void>>;
}

export default function r2FileRepository(): R2FileRepository {
  const initMultipart = async (
    req: R2InitMultipartRequest
  ): Promise<WebResponse<R2InitMultipartResponse>> => {
    return await httpClient.post<WebResponse<R2InitMultipartResponse>>(
      `r2/init-multipart`,
      req
    );
  };

  const presignPart = async (
    uploadId: string,
    req: R2PresignPartRequest
  ): Promise<WebResponse<R2PresignPartResponse>> => {
    return await httpClient.post<WebResponse<R2PresignPartResponse>>(
      `r2/${uploadId}/presign-part`,
      req
    );
  };

  const completeMultipart = async (
    uploadId: string,
    req: R2CompleteMultipartRequest
  ): Promise<WebResponse<R2CompleteMultipartResponse>> => {
    return await httpClient.post<WebResponse<R2CompleteMultipartResponse>>(
      `r2/${uploadId}/complete`,
      req
    );
  };

  const abortMultipart = async (uploadId: string): Promise<WebResponse<void>> => {
    return await httpClient.post<WebResponse<void>>(`r2/${uploadId}/abort`);
  };

  const get = async (
    uploadId: string
  ): Promise<WebResponse<R2FileDetailResponse>> => {
    return await httpClient.get<WebResponse<R2FileDetailResponse>>(`r2/${uploadId}`);
  };

  const getDownloadUrl = async (
    uploadId: string
  ): Promise<WebResponse<R2DownloadUrlResponse>> => {
    return await httpClient.get<WebResponse<R2DownloadUrlResponse>>(
      `r2/${uploadId}/download-url`
    );
  };

  const getPreviewUrl = (uploadId: string): string => {
    return `${httpClient.baseUrl}r2/preview/${uploadId}`;
  };

  const deleteUpload = async (uploadId: string): Promise<WebResponse<void>> => {
    return await httpClient.delete<WebResponse<void>>(`r2/${uploadId}`);
  };

  return {
    initMultipart,
    presignPart,
    completeMultipart,
    abortMultipart,
    get,
    getDownloadUrl,
    getPreviewUrl,
    delete: deleteUpload,
  };
}
