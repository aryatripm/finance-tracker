import {
  R2CompleteMultipartResponse,
  R2InitMultipartResponse,
  R2_MIN_CHUNK_SIZE,
  R2PartETag,
  R2PresignPartResponse,
  R2UploadProgress,
} from "../models/r2-file-model";

import {
  abortR2MultipartAction,
  completeR2MultipartAction,
  initR2MultipartAction,
  presignR2PartAction,
} from "@/app/(dashboard)/_actions/r2-action";

export interface R2UploadOptions {
  token?: string;
  baseUrl?: string;
  chunkSize?: number;
  signal?: AbortSignal;
  useServerActions?: boolean;
  onProgress?: (progress: R2UploadProgress) => void;
}

const CHUNK_SIZE = R2_MIN_CHUNK_SIZE; // 5MB (S3 Multipart Minimum per part)

function getNormalizedBaseUrl(customBaseUrl?: string): string {
  const url =
    customBaseUrl ||
    (typeof window !== "undefined"
      ? process.env.NEXT_PUBLIC_BACKEND_API_URL
      : process.env.BACKEND_API_URL) ||
    "/api/v1/";
  return url.replace(/\/+$/, "");
}

/**
 * Uploads a file directly to Cloudflare R2 using S3 Multipart Presigned URLs.
 *
 * Supports both signatures:
 * 1. `uploadFileToR2(file, token, onProgress)` - matches technical specification doc.
 * 2. `uploadFileToR2(file, options)` - enhanced options with Server Actions, cancellation, and detailed progress.
 */
export async function uploadFileToR2(
  file: File,
  token: string,
  onProgress?: (percent: number) => void
): Promise<string>;
export async function uploadFileToR2(
  file: File,
  options?: R2UploadOptions
): Promise<R2CompleteMultipartResponse>;
export async function uploadFileToR2(
  file: File,
  tokenOrOptions?: string | R2UploadOptions,
  legacyOnProgress?: (percent: number) => void
): Promise<string | R2CompleteMultipartResponse> {
  const isLegacySignature = typeof tokenOrOptions === "string";

  const token = isLegacySignature ? tokenOrOptions : tokenOrOptions?.token;
  const options: R2UploadOptions = isLegacySignature
    ? {
        token,
        onProgress: legacyOnProgress
          ? (p) => legacyOnProgress(p.percent)
          : undefined,
      }
    : tokenOrOptions || {};

  const effectiveChunkSize = options.chunkSize || CHUNK_SIZE;
  const totalChunks = Math.max(1, Math.ceil(file.size / effectiveChunkSize));
  const baseUrl = getNormalizedBaseUrl(options.baseUrl);
  const useServerActions =
    options.useServerActions ?? (!token && typeof window !== "undefined");

  let uploadId = "";
  const completedParts: R2PartETag[] = [];

  try {
    if (options.signal?.aborted) {
      throw new Error("Upload aborted before starting");
    }

    // 1. Inisialisasi Multipart Upload
    let initData: R2InitMultipartResponse;

    if (useServerActions) {
      const initResult = await initR2MultipartAction({
        filename: file.name,
        totalChunks,
        totalSize: file.size,
        contentType: file.type || "application/octet-stream",
      });

      if (initResult.status !== "success" || !initResult.data) {
        throw new Error(initResult.message || "Failed to initialize R2 multipart upload");
      }
      initData = initResult.data;
    } else {
      const initRes = await fetch(`${baseUrl}/r2/init-multipart`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          ...(token ? { Authorization: `Bearer ${token}` } : {}),
        },
        body: JSON.stringify({
          filename: file.name,
          totalChunks,
          totalSize: file.size,
          contentType: file.type || "application/octet-stream",
        }),
        signal: options.signal,
      });

      if (!initRes.ok) {
        const errorText = await initRes.text().catch(() => "");
        throw new Error(errorText || `Failed to init upload: ${initRes.status}`);
      }

      const json = await initRes.json();
      initData = json.data;
    }

    uploadId = initData.uploadId;
    const finalChunkSize = initData.chunkSize || effectiveChunkSize;

    // 2. Upload per-chunk
    for (let partNumber = 1; partNumber <= totalChunks; partNumber++) {
      if (options.signal?.aborted) {
        throw new Error("Upload aborted by user");
      }

      const start = (partNumber - 1) * finalChunkSize;
      const end = Math.min(start + finalChunkSize, file.size);
      const chunkBlob = file.slice(start, end);

      // 2a. Minta presigned URL untuk part ini
      let presignData: R2PresignPartResponse;

      if (useServerActions) {
        const presignResult = await presignR2PartAction(uploadId, partNumber);
        if (presignResult.status !== "success" || !presignResult.data) {
          throw new Error(presignResult.message || `Failed to presign part ${partNumber}`);
        }
        presignData = presignResult.data;
      } else {
        const presignRes = await fetch(`${baseUrl}/r2/${uploadId}/presign-part`, {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            ...(token ? { Authorization: `Bearer ${token}` } : {}),
          },
          body: JSON.stringify({ partNumber }),
          signal: options.signal,
        });

        if (!presignRes.ok) {
          throw new Error(`Gagal meminta presigned URL untuk part ${partNumber}`);
        }

        const json = await presignRes.json();
        presignData = json.data;
      }

      // 2b. PUT binary chunk langsung ke Cloudflare R2 (TANPA Bearer token)
      const r2UploadRes = await fetch(presignData.presignedUrl, {
        method: "PUT",
        headers: {
          "Content-Type": file.type || "application/octet-stream",
        },
        body: chunkBlob,
        signal: options.signal,
      });

      if (!r2UploadRes.ok) {
        throw new Error(`Gagal mengunggah part ${partNumber}`);
      }

      const rawEtag = r2UploadRes.headers.get("ETag");
      if (!rawEtag) {
        throw new Error(`ETag tidak ditemukan pada respons part ${partNumber}`);
      }

      completedParts.push({
        partNumber,
        etag: rawEtag.replace(/"/g, "").trim(),
      });

      if (options.onProgress) {
        options.onProgress({
          percent: Math.round((partNumber / totalChunks) * 100),
          partNumber,
          totalChunks,
          uploadedBytes: end,
          totalBytes: file.size,
        });
      }
    }

    // 3. Complete Multipart Upload
    let completeData: R2CompleteMultipartResponse;

    if (useServerActions) {
      const completeResult = await completeR2MultipartAction(uploadId, completedParts);
      if (completeResult.status !== "success" || !completeResult.data) {
        throw new Error(completeResult.message || "Failed to complete R2 multipart upload");
      }
      completeData = completeResult.data;
    } else {
      const completeRes = await fetch(`${baseUrl}/r2/${uploadId}/complete`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          ...(token ? { Authorization: `Bearer ${token}` } : {}),
        },
        body: JSON.stringify({ parts: completedParts }),
        signal: options.signal,
      });

      if (!completeRes.ok) {
        throw new Error("Gagal menyelesaikan upload multipart");
      }

      const json = await completeRes.json();
      completeData = json.data;
    }

    if (isLegacySignature) {
      return completeData.publicUrl;
    }

    return completeData;
  } catch (error) {
    // 4. Abort jika terjadi kesalahan
    if (uploadId) {
      if (useServerActions) {
        await abortR2MultipartAction(uploadId).catch(() => {});
      } else {
        await fetch(`${baseUrl}/r2/${uploadId}/abort`, {
          method: "POST",
          headers: {
            ...(token ? { Authorization: `Bearer ${token}` } : {}),
          },
        }).catch(() => {});
      }
    }
    throw error;
  }
}
