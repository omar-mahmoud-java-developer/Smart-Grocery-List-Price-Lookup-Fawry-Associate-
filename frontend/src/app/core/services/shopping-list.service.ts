import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ShoppingList, ShoppingListItem } from '../../shared/models/shopping-list.model';

@Injectable({ providedIn: 'root' })
export class ShoppingListService {
  private url = `${environment.apiUrl}/user/shopping-list`;

  constructor(private http: HttpClient) {}

  getList(): Observable<ShoppingList> {
    return this.http.get<ShoppingList>(this.url);
  }

  addItem(productId: number, quantity = 1): Observable<ShoppingListItem> {
    return this.http.post<ShoppingListItem>(`${this.url}/items`, { productId, quantity });
  }

  updateItem(itemId: number, quantity: number): Observable<ShoppingListItem> {
    return this.http.put<ShoppingListItem>(`${this.url}/items/${itemId}`, { quantity });
  }

  removeItem(itemId: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/items/${itemId}`);
  }
}
