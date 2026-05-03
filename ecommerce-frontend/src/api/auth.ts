import apiClient from './client';
import type { AuthResponse, LoginRequest, SignupRequest, User } from './types';

export const authApi = {
  signup: (data: SignupRequest) => apiClient.post<User>('/api/auth/signup', data),
  login: (data: LoginRequest) => apiClient.post<AuthResponse>('/api/auth/login', data),
};
