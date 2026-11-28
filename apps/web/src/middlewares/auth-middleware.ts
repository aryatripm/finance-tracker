import { NextRequest, NextResponse } from "next/server";
import { AUTH_ROUTES, PUBLIC_ROUTES } from "@/lib/constants/route";
import {
  accessTokenCookieOptions,
  COOKIE_NAME,
  refreshTokenCookieOptions,
} from "@/lib/constants/cookie";
import { isTokenExpired, decodeToken } from "@/lib/helpers/jwt-utils";
import authRepository from "@/lib/features/auth/repositories/auth-repository";
import roleRepository from "@/lib/features/role/repositories/role-repository";

export function checkRoute(request: NextRequest) {
  const path = request.nextUrl.pathname;
  const isPublicRoute = PUBLIC_ROUTES.some((route) =>
    route === "/" ? path === "/" : path === route || path.startsWith(`${route}/`)
  );
  const isAuthRoute = AUTH_ROUTES.includes(path);
  const isProtectedRoute = !isPublicRoute && !isAuthRoute;

  return { isPublicRoute, isProtectedRoute, isAuthRoute };
}

type AuthStatus = 
  | { status: "authenticated"; token: string; newTokens?: { access: string; refresh: string } } 
  | { status: "unauthenticated"; clearTokens?: boolean };

export async function getAuthStatus(request: NextRequest): Promise<AuthStatus> {
  const accessToken = request.cookies.get(COOKIE_NAME.ACCESS_TOKEN)?.value;
  const refreshToken = request.cookies.get(COOKIE_NAME.REFRESH_TOKEN)?.value;

  if (accessToken && !isTokenExpired(accessToken)) {
    return { status: "authenticated", token: accessToken };
  }

  if (!refreshToken) {
    return { status: "unauthenticated" };
  }

  if (isTokenExpired(refreshToken)) {
    return { status: "unauthenticated", clearTokens: true };
  }

  try {
    const { data, errors } = await authRepository().refreshToken();

    if (errors) {
      throw new Error(errors);
    }

    return { status: "authenticated", token: data.token, newTokens: { access: data.token, refresh: data.refreshToken } };
  } catch (error) {
    console.error("Token refresh failed:", error);
    return { status: "unauthenticated", clearTokens: true };
  }
}

function getModuleKeyFromPath(path: string) {
  const parts = path.split("/").filter(Boolean);
  // If the app uses a /dashboard prefix, consider the segment after it as the module key,
  // otherwise use the first segment.
  let key = parts[0] === "dashboard" ? parts[1] ?? parts[0] : parts[0] ?? "";
  return key.toLowerCase();
}

function applyCookies(response: NextResponse, authStatus: AuthStatus) {
  if (authStatus.status === "authenticated" && authStatus.newTokens) {
    response.cookies.set(COOKIE_NAME.ACCESS_TOKEN, authStatus.newTokens.access, accessTokenCookieOptions);
    response.cookies.set(COOKIE_NAME.REFRESH_TOKEN, authStatus.newTokens.refresh, refreshTokenCookieOptions);
  } else if (authStatus.status === "unauthenticated" && authStatus.clearTokens) {
    response.cookies.delete(COOKIE_NAME.ACCESS_TOKEN);
    response.cookies.delete(COOKIE_NAME.REFRESH_TOKEN);
  }
  return response;
}

export default async function authMiddleware(request: NextRequest) {
  const { isPublicRoute, isAuthRoute, isProtectedRoute } = checkRoute(request);

  const authStatus = await getAuthStatus(request);

  if (isAuthRoute && authStatus.status === "authenticated") {
    return applyCookies(NextResponse.redirect(new URL("/", request.url)), authStatus);
  }

  if (isAuthRoute && authStatus.status === "unauthenticated") {
    return applyCookies(NextResponse.next(), authStatus);
  }

  if (isProtectedRoute && authStatus.status === "unauthenticated") {
    return applyCookies(NextResponse.redirect(new URL("/login", request.url)), authStatus);
  }

  // Authorization: check role modules for READ permission on the target module
  if (isProtectedRoute && authStatus.status === "authenticated") {
    try {
      const decoded = decodeToken<{
        roles?: Array<{ modules?: Array<{ name: string; permissions: string[] }> }>;
        role?: { modules?: Array<{ name: string; permissions: string[] }> };
      }>(authStatus.token);
      
      const rolesData = decoded.roles && decoded.roles.length > 0 
        ? decoded.roles 
        : (decoded.role ? [decoded.role] : []);

      if (rolesData.length === 0) {
        return applyCookies(NextResponse.redirect(new URL("/403", request.url)), authStatus);
      }

      let hasAnyModule = false;
      for (const roleData of rolesData) {
        if (roleData.modules && roleData.modules.length > 0) {
          hasAnyModule = true;
          break;
        }
      }

      if (!hasAnyModule) {
        return applyCookies(NextResponse.redirect(new URL("/403", request.url)), authStatus);
      }

      const path = request.nextUrl.pathname;
      const moduleKey = getModuleKeyFromPath(path);

      // General authenticated routes (moduleId = null) accessible to all logged-in users
      if (["dashboard", "account", "profile"].includes(moduleKey)) {
        return applyCookies(NextResponse.next(), authStatus);
      }

      let hasRead = false;
      let hasMatchingModule = false;

      for (const roleData of rolesData) {
        const modules = roleData.modules || [];
        const matchedModule = modules.find((m) => {
          const name = (m.name || "").toLowerCase();
          return name === moduleKey;
        });

        if (matchedModule) {
          hasMatchingModule = true;
          const matchedRead = (matchedModule.permissions || []).some(
            (p) => (p || "").toLowerCase() === "read"
          );
          
          if (matchedRead) {
            hasRead = true;
            break;
          }
        }
      }

      // If a matching module is found, ensure it has READ permission. If none found, deny access.
      if (!hasMatchingModule || !hasRead) {
        return applyCookies(NextResponse.redirect(new URL("/403", request.url)), authStatus);
      }
    } catch (err) {
      console.error("Authorization check failed:", err);
      return applyCookies(NextResponse.redirect(new URL("/login", request.url)), authStatus);
    }
  }

  return applyCookies(NextResponse.next(), authStatus);
}
