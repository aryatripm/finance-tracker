"use server";

import r2FileRepository from "@/lib/features/file/repositories/r2-file-repository";
import {
  R2CompleteMultipartRequest,
  R2InitMultipartRequest,
  R2PartETag,
} from "@/lib/features/file/models/r2-file-model";
import {
  r2CompleteMultipartSchema,
  r2InitMultipartSchema,
  r2PresignPartSchema,
} from "@/lib/features/file/validations/r2-file-validation";

export async function initR2MultipartAction(req: R2InitMultipartRequest) {
  try {
    const validated = r2InitMultipartSchema.safeParse(req);
    if (!validated.success) {
      throw new Error(validated.error.issues[0]?.message || "Invalid init multipart request");
    }

    const res = await r2FileRepository().initMultipart(validated.data);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success" as const,
    };
  } catch (error) {
    console.error("R2 Init Multipart Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error" as const,
    };
  }
}

export async function presignR2PartAction(uploadId: string, partNumber: number) {
  try {
    if (!uploadId) throw new Error("Upload ID is required");

    const validated = r2PresignPartSchema.safeParse({ partNumber });
    if (!validated.success) {
      throw new Error(validated.error.issues[0]?.message || "Invalid part number");
    }

    const res = await r2FileRepository().presignPart(uploadId, validated.data);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success" as const,
    };
  } catch (error) {
    console.error("R2 Presign Part Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error" as const,
    };
  }
}

export async function completeR2MultipartAction(
  uploadId: string,
  parts: R2PartETag[]
) {
  try {
    if (!uploadId) throw new Error("Upload ID is required");

    const validated = r2CompleteMultipartSchema.safeParse({ parts });
    if (!validated.success) {
      throw new Error(validated.error.issues[0]?.message || "Invalid parts payload");
    }

    const res = await r2FileRepository().completeMultipart(uploadId, validated.data as R2CompleteMultipartRequest);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success" as const,
    };
  } catch (error) {
    console.error("R2 Complete Multipart Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error" as const,
    };
  }
}

export async function abortR2MultipartAction(uploadId: string) {
  try {
    if (!uploadId) throw new Error("Upload ID is required");

    const res = await r2FileRepository().abortMultipart(uploadId);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success" as const,
    };
  } catch (error) {
    console.error("R2 Abort Multipart Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error" as const,
    };
  }
}

export async function getR2UploadAction(uploadId: string) {
  try {
    if (!uploadId) throw new Error("Upload ID is required");

    const res = await r2FileRepository().get(uploadId);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success" as const,
    };
  } catch (error) {
    console.error("R2 Get Upload Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error" as const,
    };
  }
}

export async function getR2DownloadUrlAction(uploadId: string) {
  try {
    if (!uploadId) throw new Error("Upload ID is required");

    const res = await r2FileRepository().getDownloadUrl(uploadId);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success" as const,
    };
  } catch (error) {
    console.error("R2 Get Download Url Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error" as const,
    };
  }
}

export async function deleteR2Action(uploadId: string) {
  try {
    if (!uploadId) throw new Error("Upload ID is required");

    const res = await r2FileRepository().delete(uploadId);

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success" as const,
    };
  } catch (error) {
    console.error("R2 Delete Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error" as const,
    };
  }
}
