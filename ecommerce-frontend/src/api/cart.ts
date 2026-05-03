import apiClient from './client';
import type { AddItemRequest, Cart, CheckoutRequest, CheckoutResponse } from './types';

export const cartApi = {
  get: (username: string) => apiClient.get<Cart>('/api/carts', { params: { username } }),
  addItem: (data: AddItemRequest) => apiClient.post<Cart>('/api/carts/items', data),
  updateItem: (username: string, productId: number, quantity: number) =>
    apiClient.put<Cart>(`/api/carts/items/${productId}`, { quantity }, { params: { username } }),
  removeItem: (username: string, productId: number) =>
    apiClient.delete<Cart>(`/api/carts/items/${productId}`, { params: { username } }),
  clear: (username: string) => apiClient.delete('/api/carts', { params: { username } }),
  checkout: (data: CheckoutRequest) => apiClient.post<CheckoutResponse>('/api/carts/checkout', data),
};
