import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Product, PagedResponse } from '../../shared/models/product.model';

@Injectable({ providedIn: 'root' })
export class ProductService {
  private url = `${environment.apiUrl}/user/products`;

  constructor(private http: HttpClient) {}

  getProducts(page = 0, size = 10): Observable<PagedResponse<Product>> {
    return this.http.get<PagedResponse<Product>>(`${this.url}?page=${page}&size=${size}`);
  }

  getProductById(id: number): Observable<Product> {
    return this.http.get<Product>(`${this.url}/${id}`);
  }

  searchProducts(query: string, category: string, page = 0, size = 10): Observable<PagedResponse<Product>> {
    let params = `?page=${page}&size=${size}`;
    if (query) params += `&q=${query}`;
    if (category) params += `&category=${category}`;
    return this.http.get<PagedResponse<Product>>(`${this.url}/search${params}`);
  }
}
