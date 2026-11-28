"use client";

import { useAuthStore } from "@/lib/stores/auth-store";

export default function Dashboard() {
  const user = useAuthStore((state) => state.user);
  const isAdmin = user?.role?.name?.toLowerCase() === "admin";

  if (!user) {
    return (
      <div className="flex flex-1 items-center justify-center p-4 min-h-[400px]">
        <p className="text-muted-foreground animate-pulse text-sm">
          Loading dashboard...
        </p>
      </div>
    );
  }

  return (
    <div className="flex flex-1 p-6">
      <div className="space-y-2">
        <h1 className="text-3xl font-bold tracking-tight sm:text-4xl">
          Hi {user.username}
        </h1>
        <p className="text-muted-foreground text-sm">
          Welcome back to your dashboard.
        </p>
      </div>
    </div>
  );

}
