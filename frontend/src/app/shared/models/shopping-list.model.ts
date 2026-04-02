import { Product } from './product.model';

export interface ShoppingListItem {
  id: number;
  product: Product;
  quantity: number;
  subtotal: number;
}

export interface ShoppingList {
  id: number;
  items: ShoppingListItem[];
  total: number;
}
