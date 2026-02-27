import { useQuery } from "@tanstack/react-query";
import { api } from "./client";
import { useAuthStore } from "../store/useAuthStore";

export interface UserProfile {
  id: string;
  fullName: string;
  role: "ADMIN" | "MEMBER";
  profileImageKey: string | null;
}

export function useUserProfile() {
  const accessToken = useAuthStore.getState().accessToken;

  return useQuery({
    queryKey: ["user-profile"],
    queryFn: async () => {
      if (!accessToken) return null;
      const response = await api.get("/users/me", {
        headers: {
          Authorization: `Bearer ${accessToken}`,
        },
      });
      return response.data;
    },
    enabled: !!accessToken,
  });
}
