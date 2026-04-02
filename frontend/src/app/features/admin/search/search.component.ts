import { ChangeDetectorRef, Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { finalize } from 'rxjs';
import { AdminService } from '../../../core/services/admin.service';
import { Product } from '../../../shared/models/product.model';

@Component({
  selector: 'app-search-products',
  standalone: true,
  imports: [
    CommonModule, FormsModule,
    MatFormFieldModule, MatInputModule, MatButtonModule,
    MatCardModule, MatIconModule, MatSnackBarModule, MatProgressSpinnerModule
  ],
  templateUrl: './search.component.html',
  styleUrl: './search.component.scss'
})
export class SearchProductsComponent {
  query = '';
  results: Product[] = [];
  loading = false;
  searched = false;

  constructor(
    private adminService: AdminService,
    private snackBar: MatSnackBar,
    private cdr: ChangeDetectorRef
  ) {}

  search(): void {
    if (!this.query.trim()) return;
    this.loading = true;
    this.searched = true;
    this.adminService.searchMealDb(this.query)
      .pipe(finalize(() => {
        this.loading = false;
        this.cdr.detectChanges();
      }))
      .subscribe({
        next: (products) => {
          this.results = products;
          this.cdr.detectChanges();
        },
        error: () => {
          this.snackBar.open('Search failed', 'Close', { duration: 3000 });
          this.cdr.detectChanges();
        }
      });
  }

  approve(product: Product): void {
    this.adminService.approveProduct(product).subscribe({
      next: () => {
        this.snackBar.open(`${product.name} approved!`, 'Close', { duration: 3000 });
        this.results = this.results.filter(p => p.externalId !== product.externalId);
        this.cdr.detectChanges();
      },
      error: (err) => {
        const msg = err.error?.message || 'Failed to approve';
        this.snackBar.open(msg, 'Close', { duration: 3000 });
        this.cdr.detectChanges();
      }
    });
  }

  bulkImport(): void {
    this.adminService.bulkImport(this.results).subscribe({
      next: (saved) => {
        this.snackBar.open(`${saved.length} products imported!`, 'Close', { duration: 3000 });
        this.results = [];
        this.cdr.detectChanges();
      },
      error: () => {
        this.snackBar.open('Bulk import failed', 'Close', { duration: 3000 });
        this.cdr.detectChanges();
      }
    });
  }
}
