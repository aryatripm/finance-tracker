"use client";

import { useCallback, useRef, useState } from "react";
import {
  R2CompleteMultipartResponse,
  R2UploadProgress,
} from "@/lib/features/file/models/r2-file-model";
import {
  R2UploadOptions,
  uploadFileToR2,
} from "@/lib/features/file/services/r2-uploader";

export type R2UploadStatus =
  | "idle"
  | "initializing"
  | "uploading"
  | "completing"
  | "success"
  | "error"
  | "aborted";

export interface UseR2UploadReturn {
  status: R2UploadStatus;
  isUploading: boolean;
  progress: R2UploadProgress | null;
  error: Error | null;
  result: R2CompleteMultipartResponse | null;
  upload: (
    file: File,
    overrideOptions?: Partial<R2UploadOptions>
  ) => Promise<R2CompleteMultipartResponse>;
  abort: () => void;
  reset: () => void;
}

export function useR2Upload(
  baseOptions: Partial<R2UploadOptions> = {}
): UseR2UploadReturn {
  const [status, setStatus] = useState<R2UploadStatus>("idle");
  const [progress, setProgress] = useState<R2UploadProgress | null>(null);
  const [error, setError] = useState<Error | null>(null);
  const [result, setResult] = useState<R2CompleteMultipartResponse | null>(null);

  const abortControllerRef = useRef<AbortController | null>(null);

  const abort = useCallback(() => {
    if (abortControllerRef.current) {
      abortControllerRef.current.abort();
      abortControllerRef.current = null;
      setStatus("aborted");
    }
  }, []);

  const reset = useCallback(() => {
    if (abortControllerRef.current) {
      abortControllerRef.current.abort();
      abortControllerRef.current = null;
    }
    setStatus("idle");
    setProgress(null);
    setError(null);
    setResult(null);
  }, []);

  const upload = useCallback(
    async (
      file: File,
      overrideOptions?: Partial<R2UploadOptions>
    ): Promise<R2CompleteMultipartResponse> => {
      const controller = new AbortController();
      abortControllerRef.current = controller;

      setStatus("initializing");
      setProgress({
        percent: 0,
        partNumber: 0,
        totalChunks: 0,
        uploadedBytes: 0,
        totalBytes: file.size,
      });
      setError(null);
      setResult(null);

      try {
        const mergedOptions: R2UploadOptions = {
          ...baseOptions,
          ...overrideOptions,
          signal: controller.signal,
          onProgress: (p) => {
            setProgress(p);
            if (p.percent < 100) {
              setStatus("uploading");
            } else {
              setStatus("completing");
            }
            if (baseOptions.onProgress) {
              baseOptions.onProgress(p);
            }
            if (overrideOptions?.onProgress) {
              overrideOptions.onProgress(p);
            }
          },
        };

        const res = await uploadFileToR2(file, mergedOptions);
        setResult(res);
        setStatus("success");
        return res;
      } catch (err: unknown) {
        const errObj =
          err instanceof Error
            ? err
            : new Error(String(err) || "Upload failed");

        if (controller.signal.aborted) {
          setStatus("aborted");
        } else {
          setError(errObj);
          setStatus("error");
        }
        throw errObj;
      } finally {
        if (abortControllerRef.current === controller) {
          abortControllerRef.current = null;
        }
      }
    },
    [baseOptions]
  );

  return {
    status,
    isUploading:
      status === "initializing" ||
      status === "uploading" ||
      status === "completing",
    progress,
    error,
    result,
    upload,
    abort,
    reset,
  };
}
