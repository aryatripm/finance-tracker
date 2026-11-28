import { NextRequest, NextResponse } from "next/server";
import httpClient from "@/lib/helpers/http-client";

/**
 * Route handler for R2 file preview.
 * Backend endpoint GET /api/v1/r2/preview/{uploadId} is public (No Auth)
 * and returns a HTTP 302 redirect to the CDN public URL.
 */
export async function GET(
  request: NextRequest,
  { params }: { params: Promise<{ id: string }> }
) {
  const { id } = await params;
  const backendUrl = httpClient.baseUrl;

  try {
    const previewUrl = `${backendUrl}r2/preview/${id}`;

    // Redirect directly to backend's preview redirect or fetch stream
    const response = await fetch(previewUrl, {
      redirect: "manual",
    });

    // If backend returns a 302/301 redirect to CDN
    const location = response.headers.get("location");
    if (location) {
      return NextResponse.redirect(location, { status: 302 });
    }

    if (!response.ok) {
      return new NextResponse("Error fetching file preview", {
        status: response.status,
      });
    }

    const blob = await response.blob();
    const contentType =
      response.headers.get("content-type") || "application/octet-stream";
    const cacheControl =
      response.headers.get("cache-control") || "public, max-age=3600";

    return new NextResponse(blob, {
      headers: {
        "Content-Type": contentType,
        "Cache-Control": cacheControl,
      },
    });
  } catch (error) {
    console.error("Error in R2 preview:", error);
    return new NextResponse("Internal Server Error", { status: 500 });
  }
}
