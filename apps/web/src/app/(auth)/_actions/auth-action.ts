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

export async function forgotPasswordAction(_prevState: any, formData: FormData) {
  try {
    const email = (formData.get("email") as string)?.trim();
    if (!email) {
      throw new Error("Email is required");
    }

    const { data, errors } = await authRepository().forgotPassword({ email });
    if (errors) {
      throw new Error(errors);
    }

    return {
      status: "success" as const,
      message:
        data?.message ||
        "If an account with that email exists, a password reset link has been sent.",
    };
  } catch (error) {
    console.error("Forgot Password Action Error:", error);
    return {
      status: "error" as const,
      message: error instanceof Error ? error.message : "Unknown error",
    };
  }
}

export async function resetPasswordAction(_prevState: any, formData: FormData) {
  try {
    const token = (formData.get("token") as string)?.trim();
    const newPassword = formData.get("newPassword") as string;
    const confirmPassword = formData.get("confirmPassword") as string;

    if (!token || !newPassword || !confirmPassword) {
      throw new Error("All fields are required");
    }

    const { data, errors } = await authRepository().resetPassword({
      token,
      newPassword,
      confirmPassword,
    });

    if (errors) {
      throw new Error(errors);
    }

    return {
      status: "success" as const,
      message:
        data?.message || "Password has been reset successfully. You can now log in.",
    };
  } catch (error) {
    console.error("Reset Password Action Error:", error);
    return {
      status: "error" as const,
      message: error instanceof Error ? error.message : "Unknown error",
    };
  }
}
