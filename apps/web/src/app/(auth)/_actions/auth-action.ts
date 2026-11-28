"use server";

import { redirect } from "next/navigation";
import { cookies } from "next/headers";

import authRepository from "@/lib/features/auth/repositories/auth-repository";
import {
  accessTokenCookieOptions,
  COOKIE_NAME,
  refreshTokenCookieOptions,
} from "@/lib/constants/cookie";
import { revalidatePath } from "next/cache";

export async function getAuthTokens() {
  const cookieStore = await cookies();
  const accessToken = cookieStore.get(COOKIE_NAME.ACCESS_TOKEN)?.value ?? "";
  const refreshToken = cookieStore.get(COOKIE_NAME.REFRESH_TOKEN)?.value ?? "";

  return { accessToken, refreshToken };
}

export async function setAuthToken(accessToken: string, refreshToken: string) {
  const cookieStore = await cookies();
  cookieStore.set(
    COOKIE_NAME.ACCESS_TOKEN,
    accessToken,
    accessTokenCookieOptions
  );
  cookieStore.set(
    COOKIE_NAME.REFRESH_TOKEN,
    refreshToken,
    refreshTokenCookieOptions
  );
}

export async function loginAction(_prevState: any, formData: FormData) {
  try {
    const username = formData.get("username") as string;
    const password = formData.get("password") as string;

    if (!username || !password) {
      throw new Error("Username and password are required");
    }

    const { data, errors } = await authRepository().login({
      username,
      password,
    });

    if (errors) {
      throw new Error(errors);
    }

    const cookieStore = await cookies();

    cookieStore.set(
      COOKIE_NAME.ACCESS_TOKEN,
      data.token,
      accessTokenCookieOptions
    );
    cookieStore.set(
      COOKIE_NAME.REFRESH_TOKEN,
      data.refreshToken,
      refreshTokenCookieOptions
    );
  } catch (error) {
    console.error("JWT Login Action Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }

  redirect("/dashboard");
}

export async function registerAction(_prevState: any, formData: FormData) {
  try {
    const email = formData.get("email") as string;
    const username = formData.get("username") as string;
    const password = formData.get("password") as string;

    if (!username || !password || !email) {
      throw new Error("Email, Username and Password are required");
    }

    const { data, errors } = await authRepository().register({
      email,
      username,
      password,
    });

    if (errors) {
      throw new Error(errors);
    }

    const cookieStore = await cookies();

    cookieStore.set(
      COOKIE_NAME.ACCESS_TOKEN,
      data.token,
      accessTokenCookieOptions
    );
    cookieStore.set(
      COOKIE_NAME.REFRESH_TOKEN,
      data.refreshToken,
      refreshTokenCookieOptions
    );
  } catch (error) {
    console.error("JWT Register Action Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }

  redirect("/dashboard");
}

export async function logoutAction() {
  try {
    const cookieStore = await cookies();
    cookieStore.delete(COOKIE_NAME.ACCESS_TOKEN);
    cookieStore.delete(COOKIE_NAME.REFRESH_TOKEN);

    await authRepository().logout();

    revalidatePath("/dashboard");
  } catch (error) {
    console.error("JWT Logout Action Error:", error);
    redirect("/dashboard");
  }
  redirect("/login");
}
