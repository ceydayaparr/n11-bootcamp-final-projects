import apiClient from './client';
import type { Order } from './types';

export const ordersApi = {
  list: (username?: string) => apiClient.get<Order[]>('/api/orders', { params: { username } }),
  getById: (id: number) => apiClient.get<Order>(`/api/orders/${id}`),
};
