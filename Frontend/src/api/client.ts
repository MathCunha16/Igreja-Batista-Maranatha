import axios from "axios";

export class ApiError extends Error {
  status: number;
  payload: unknown;

  constructor(message: string, status: number, payload: unknown = null) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.payload = payload;
  }
}

export const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || "http://localhost:8080/api/v1",
  headers: {
    "Content-Type": "application/json",
  },
});

// Avoid circular dependency by importing the store inside the interceptor or dynamically
api.interceptors.request.use((config) => {
  const token = localStorage.getItem("auth-storage")
    ? JSON.parse(localStorage.getItem("auth-storage") || "{}")?.state
        ?.accessToken
    : null;

  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Logic for Refresh Token concurrency
let isRefreshing = false;
let failedQueue: {
  resolve: (value: string | null) => void;
  reject: (reason: unknown) => void;
}[] = [];

const processQueue = (error: unknown, token: string | null = null) => {
  failedQueue.forEach((prom) => {
    if (error) {
      prom.reject(error);
    } else {
      prom.resolve(token);
    }
  });
  failedQueue = [];
};

api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;

    if (error.response?.status === 401 && !originalRequest._retry) {
      if (isRefreshing) {
        return new Promise(function (resolve, reject) {
          failedQueue.push({ resolve, reject });
        })
          .then((token) => {
            originalRequest.headers["Authorization"] = "Bearer " + token;
            return api(originalRequest);
          })
          .catch((err) => {
            return Promise.reject(err);
          });
      }

      originalRequest._retry = true;
      isRefreshing = true;

      const authStorageStr = localStorage.getItem("auth-storage");
      const authState = authStorageStr ? JSON.parse(authStorageStr) : null;
      const refreshToken = authState?.state?.refreshToken;

      if (!refreshToken) {
        // No refresh token available, force logout
        localStorage.removeItem("auth-storage");
        isRefreshing = false;

        // If we originally sent a token, we might want to let the app know it expired.
        // However, we shouldn't force a reload because it causes infinite loops
        // when unauthenticated users hit protected endpoints by accident.
        return Promise.reject(error);
      }

      try {
        // Try to refresh token - use same base URL as the rest of the client
        const { data } = await axios.post(
          `${api.defaults.baseURL}/auth/refresh-token`,
          { refreshToken },
        );

        const newAccessToken = data.accessToken;
        const newRefreshToken = data.refreshToken;

        // Update local storage manually and sync Zustand store
        if (authState && authState.state) {
          authState.state.accessToken = newAccessToken;
          authState.state.refreshToken = newRefreshToken;
          localStorage.setItem("auth-storage", JSON.stringify(authState));

          try {
            const { useAuthStore } = await import("@/store/useAuthStore");
            useAuthStore
              .getState()
              .setAuthData(
                newAccessToken,
                newRefreshToken,
                authState.state.expiresIn || 0,
              );
          } catch {
            // Ignore if import fails
          }
        }

        processQueue(null, newAccessToken);
        isRefreshing = false;

        originalRequest.headers["Authorization"] = "Bearer " + newAccessToken;
        return api(originalRequest);
      } catch (err) {
        processQueue(err, null);
        isRefreshing = false;

        // Refresh token failed/expired! Clear auth state
        localStorage.removeItem("auth-storage");

        // Dispatch custom event if we want the app to handle logout gracefully
        window.dispatchEvent(new Event("auth-expired"));
        return Promise.reject(err);
      }
    }

    if (error.code === "ERR_NETWORK") {
      // If it's a network error on the login route, it's highly likely to be
      // a Cloudflare block (Rate Limiting) which doesn't return CORS headers.
      // In this case, we redirect to the 429 page instead of 503.
      if (originalRequest.url?.includes("/auth/login")) {
        if (
          typeof window !== "undefined" &&
          window.location.pathname !== "/429"
        ) {
          window.location.href = "/429";
        }
        return Promise.reject(error);
      }

      if (
        typeof window !== "undefined" &&
        window.location.pathname !== "/503"
      ) {
        window.location.href = "/503";
      }
      return Promise.reject(error);
    }

    if (error.response?.status === 503) {
      if (
        typeof window !== "undefined" &&
        window.location.pathname !== "/503"
      ) {
        window.location.href = "/503";
      }
      return Promise.reject(error);
    }

    if (error.response?.status === 429) {
      if (
        typeof window !== "undefined" &&
        window.location.pathname !== "/429"
      ) {
        window.location.href = "/429";
      }
      return Promise.reject(error);
    }

    if (axios.isAxiosError(error)) {
      const status = error.response?.status || 500;
      const payload = error.response?.data || null;
      let message = payload?.message || error.message || "Request failed";

      if (Array.isArray(message)) {
        message = message.join(", ");
      }

      throw new ApiError(message, status, payload);
    }
    throw new ApiError("An unexpected error occurred", 500, null);
  },
);
