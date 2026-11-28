import { create } from "zustand";
import { UserResponse } from "../features/user/models/user-model";

type AuthState = {
  user: UserResponse | null;
  setUser: (user: UserResponse | null) => void;
};

export const useAuthStore = create<AuthState>((set) => ({
  user: null,
  setUser: (user) => set({ user }),
}));
