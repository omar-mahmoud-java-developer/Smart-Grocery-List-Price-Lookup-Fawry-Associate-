import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { finalize } from 'rxjs';
import { AdminService } from '../../../core/services/admin.service';
import { Product } from '../../../shared/models/product.model';

@Component({
  selector: 'app-manage-products',
  standalone: true,
  imports: [
    CommonModule, MatCardModule,
    MatButtonModule, MatIconModule, MatSnackBarModule, MatProgressSpinnerModule
  ],
  templateUrl: './manage.component.html',
  styleUrl: './manage.component.scss'
})
export class ManageProductsComponent implements OnInit {
  products: Product[] = [];
  totalElements = 0;
  totalPages = 0;
  page = 0;
  size = 10;
  loading = false;

  constructor(
    private adminService: AdminService,
    private snackBar: MatSnackBar,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadProducts();
  }

  loadProducts(): void {
    this.loading = true;
    this.adminService.getAllProducts(this.page, this.size)
      .pipe(finalize(() => {
        this.loading = false;
        this.cdr.detectChanges();
      }))
      .subscribe({
        next: (res) => {
          this.products = Array.isArray(res?.content) ? res.content : [];
          this.totalElements = typeof res?.totalElements === 'number'
            ? res.totalElements
            : this.products.length;
          this.totalPages = typeof res?.totalPages === 'number'
            ? res.totalPages
            : Math.ceil(this.totalElements / this.size);
          this.cdr.detectChanges();
        },
        error: () => {
          this.products = [];
          this.totalElements = 0;
          this.totalPages = 0;
          this.cdr.detectChanges();
        }
      });
  }

  previousPage(): void {
    if (this.page === 0 || this.loading) return;
    this.page -= 1;
    this.loadProducts();
  }

  nextPage(): void {
    if (this.loading || this.page >= this.totalPages - 1) return;
    this.page += 1;
    this.loadProducts();
  }

  deleteProduct(id: number): void {
    this.adminService.deleteProduct(id).subscribe({
      next: () => {
        this.snackBar.open('Product deleted', 'Close', { duration: 3000 });

        if (this.products.length === 1 && this.page > 0) {
          this.page -= 1;
        }

        this.loadProducts();
      },
      error: () => {
        this.snackBar.open('Failed to delete product', 'Close', { duration: 3000 });
      }
    });
  }

  get rangeStart(): number {
    return this.totalElements === 0 ? 0 : this.page * this.size + 1;
  }

  get rangeEnd(): number {
    return Math.min((this.page + 1) * this.size, this.totalElements);
  }

  trackByProductId(_: number, product: Product): number {
    return product.id;
  }
}
