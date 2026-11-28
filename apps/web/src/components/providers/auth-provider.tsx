"use client";

import { loadUserInfo } from "@/app/(dashboard)/_actions/sidebar-action";
import { useAuthStore } from "@/lib/stores/auth-store";
import { useQuery } from "@tanstack/react-query";
import { ReactNode, useEffect } from "react";

export default function AuthStoreProvider({
  children,
}: {
  children: ReactNode;
}) {
  const { data: users } = useQuery({
    queryKey: ["users"],
    queryFn: async () => {
      try {
        const { data, status } = await loadUserInfo();

        if (status !== "success") {
          return null;
        }

        return data;
      } catch (err) {
        return null;
      }
    },
  });
  useEffect(() => {
    useAuthStore.getState().setUser(users);
  }, [users]);
  return <>{children}</>;
}
