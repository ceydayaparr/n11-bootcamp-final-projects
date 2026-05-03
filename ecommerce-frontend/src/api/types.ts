export interface User {
  username: string;
  role: 'USER' | 'ADMIN';
}

export interface AuthResponse {
  token: string;
  tokenType: string;
  expiresIn: number;
  username: string;
  role: string;
}

export interface Product {
  id: number;
  name: string;
  description: string;
  price: number;
  brand: string;
  imageUrl: string;
  category: 'ELECTRONICS' | 'CLOTHING' | 'BOOKS' | 'HOME' | 'SPORTS' | 'OTHER';
  createdAt: string;
}

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
}

export interface CartItem {
  id: number;
  productId: number;
  productName: string;
  unitPrice: number;
  quantity: number;
  totalPrice: number;
}

export interface Cart {
  id: number;
  username: string;
  items: CartItem[];
  grandTotal: number;
  totalItemCount: number;
  updatedAt: string;
}

export type OrderStatus =
  | 'CREATED'
  | 'STOCK_RESERVED'
  | 'PAID'
  | 'COMPLETED'
  | 'STOCK_REJECTED'
  | 'PAYMENT_FAILED'
  | 'CANCELLED';

export interface OrderItem {
  productId: number;
  productName: string;
  quantity: number;
  unitPrice: number;
}

export interface Order {
  id: number;
  username: string;
  status: OrderStatus;
  totalAmount: number;
  items: OrderItem[];
  createdAt: string;
  failureReason?: string;
}

export interface ProductStock {
  productId: number;
  productName: string;
  availableQuantity: number;
  reservedQuantity: number;
}

export interface SignupRequest {
  username: string;
  email: string;
  password: string;
  firstName: string;
  lastName: string;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface AddItemRequest {
  username: string;
  productId: number;
  quantity: number;
}

export interface CheckoutRequest {
  username: string;
  cardNumber: string;
  cardHolder: string;
  expiryMonth: string;
  expiryYear: string;
  cvc: string;
}

export interface CheckoutResponse {
  orderId: number;
  message: string;
}
