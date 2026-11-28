"use server";

import authRepository from "@/lib/features/auth/repositories/auth-repository";
import menuRepository from "@/lib/features/menu/repositories/menu-repository";

export async function loadMenu() {
  try {
    const res = await authRepository().parent();

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Menu Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function loadUserInfo() {
  try {
    const res = await authRepository().getUser();

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("User Info Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function loadPinnedProjects() {
  try {
    // TODO: Connect to backend endpoint /api/v1/pins when ready
    // const res = await projectRepository().getPinned();
    // return { data: res.data, status: "success" };

    return {
      data: [
      ],
      status: "success",
    };
  } catch (error) {
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

