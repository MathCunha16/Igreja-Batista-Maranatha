import axios from "axios";

export class ApiError extends Error {
  status: number;
  payload: any;

  constructor(message: string, status: number, payload: any = null) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.payload = payload;
  }
}

export const api = axios.create({
  baseURL: "http://localhost:8080/api/v1",
  headers: {
    "Content-Type": "application/json",
  },
});

// Avoid circular dependency by importing the store inside the interceptor or dynamically
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('auth-storage') 
    ? JSON.parse(localStorage.getItem('auth-storage') || '{}')?.state?.accessToken 
    : null;
    
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (axios.isAxiosError(error)) {
      const status = error.response?.status || 500;
      const payload = error.response?.data || null;
      let message = payload?.message || error.message || "Request failed";

      // Flatten class-validator arrays or specific errors if needed
      if (Array.isArray(message)) {
        message = message.join(", ");
      }

      throw new ApiError(message, status, payload);
    }
    throw new ApiError("An unexpected error occurred", 500, null);
  }
);
