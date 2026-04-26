export interface LoginCredentials {
  email: string;
  password?: string;
  senha?: string;
}

export interface RegisterData {
  fullName: string;
  email: string;
  password?: string;
  senha?: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  expiresIn: number;
}
