import { api } from "@/api/client";
import type { AuthResponse, LoginCredentials, RegisterData } from "../types";

export const authApi = {
  login: async (credentials: LoginCredentials): Promise<AuthResponse> => {
    const response = await api.post<AuthResponse>("/auth/login", {
      email: credentials.email,
      password: credentials.password || credentials.senha,
    });
    return response.data;
  },

  register: async (data: RegisterData): Promise<unknown> => {
    const response = await api.post("/users", {
      fullName: data.fullName,
      email: data.email,
      password: data.password || data.senha,
    });
    return response.data;
  },

  forgotPassword: async (email: string): Promise<void> => {
    await api.post("/auth/forgot-password", { email });
  },

  resetPassword: async (data: { token: string; newPassword: string }): Promise<void> => {
    await api.post("/auth/reset-password", data);
  },
};
