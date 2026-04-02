import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Product, PagedResponse } from '../../shared/models/product.model';

@Injectable({ providedIn: 'root' })
export class AdminService {
  private url = `${environment.apiUrl}/admin`;

  constructor(private http: HttpClient) {}

  searchMealDb(query: string): Observable<Product[]> {
    return this.http.get<Product[]>(`${this.url}/search?q=${query}`);
  }

  approveProduct(product: Product): Observable<Product> {
    return this.http.post<Product>(`${this.url}/products`, product);
  }

  bulkImport(products: Product[]): Observable<Product[]> {
    return this.http.post<Product[]>(`${this.url}/products/bulk`, products);
  }

  getAllProducts(page = 0, size = 10): Observable<PagedResponse<Product>> {
    return this.http.get<PagedResponse<Product>>(`${this.url}/products?page=${page}&size=${size}`);
  }

  deleteProduct(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/products/${id}`);
  }
}
