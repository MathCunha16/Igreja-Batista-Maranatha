import { useSuspenseQuery } from "@tanstack/react-query";
import { api } from "@/api/client";
import { useAuthStore } from "@/store/useAuthStore";

export interface UserProfile {
  id: string;
  fullName: string;
  role: "ADMIN" | "MEMBER";
  profileImageUrl: string | null;
}

export function useUserProfile() {
  const accessToken = useAuthStore((state) => state.accessToken);

  return useSuspenseQuery({
    queryKey: ["user-profile", accessToken],
    queryFn: async () => {
      if (!accessToken) return null;
      const response = await api.get("/users/me");
      return response.data as UserProfile;
    },
  });
}