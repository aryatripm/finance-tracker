import { NextRequest, NextResponse } from "next/server";
import { getAuthTokens } from "@/app/(auth)/_actions/auth-action";

import httpClient from "@/lib/helpers/http-client";

export async function GET(
  request: NextRequest,
  { params }: { params: Promise<{ id: string }> }
) {
  const { id } = await params;
  const { accessToken } = await getAuthTokens();
  
  const backendUrl = httpClient.baseUrl;
  
  try {
    const response = await fetch(`${backendUrl}files/preview/${id}`, {
      headers: {
        Authorization: `Bearer ${accessToken}`,
      },
    });

    if (!response.ok) {
      return new NextResponse("Error fetching image", { status: response.status });
    }

    const blob = await response.blob();
    const contentType = response.headers.get("content-type") || "application/octet-stream";
    const cacheControl = response.headers.get("cache-control") || "public, max-age=3600";
    
    return new NextResponse(blob, {
      headers: {
        "Content-Type": contentType,
        "Cache-Control": cacheControl,
      },
    });
  } catch (error) {
    console.error("Error proxying image:", error);
    return new NextResponse("Internal Server Error", { status: 500 });
  }
}
