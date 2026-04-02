export interface Product {
  id: number;
  externalId: string;
  name: string;
  category: string;
  brand?: string;
  calories: number;
  price: number;
  nutrients: string;
  imageUrl?: string;
  approved: boolean;
  createdAt: string;
}

export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}
