"use server";

import monitoringRepository from "@/lib/features/monitoring/repositories/monitoring-repository";

export async function loadCurrentMonitoring() {
  try {
    const res = await monitoringRepository().getCurrent();

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Monitoring Current Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}

export async function loadRecentHistory(
  minutes?: number,
  bucketMinutes?: number,
) {
  try {
    const res = await monitoringRepository().getRecentHistory(
      minutes,
      bucketMinutes,
    );

    if (res.errors) {
      throw new Error(res.errors);
    }

    return {
      data: res.data,
      status: "success",
    };
  } catch (error) {
    console.error("Monitoring History Load Error:", error);
    return {
      message: error instanceof Error ? error.message : "Unknown error",
      status: "error",
    };
  }
}
