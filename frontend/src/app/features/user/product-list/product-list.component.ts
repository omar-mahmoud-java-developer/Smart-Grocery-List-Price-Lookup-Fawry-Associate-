import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { ProductService } from '../../../core/services/product.service';
import { ShoppingListService } from '../../../core/services/shopping-list.service';
import { Product } from '../../../shared/models/product.model';
import { Subject, debounceTime, distinctUntilChanged, finalize } from 'rxjs';

@Component({
  selector: 'app-product-list',
  standalone: true,
  imports: [
    CommonModule, FormsModule, RouterLink,
    MatFormFieldModule, MatInputModule, MatSelectModule,
    MatButtonModule, MatCardModule, MatIconModule,
    MatPaginatorModule, MatSnackBarModule, MatProgressSpinnerModule
  ],
  templateUrl: './product-list.component.html',
  styleUrl: './product-list.component.scss'
})
export class ProductListComponent implements OnInit {
  products: Product[] = [];
  totalElements = 0;
  page = 0;
  size = 10;
  loading = false;
  query = '';
  category = '';
  categories = ['Beef', 'Chicken', 'Seafood', 'Vegetarian', 'Pasta', 'Dessert', 'Breakfast', 'Lamb', 'Pork', 'Side', 'Starter'];

  private searchSubject = new Subject<string>();

  constructor(
    private productService: ProductService,
    private shoppingListService: ShoppingListService,
    private snackBar: MatSnackBar,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadProducts();
    this.searchSubject.pipe(
      debounceTime(300),
      distinctUntilChanged()
    ).subscribe(() => {
      this.page = 0;
      this.loadProducts();
    });
  }

  onSearch(value: string): void {
    this.searchSubject.next(value);
  }

  onCategoryChange(): void {
    this.page = 0;
    this.loadProducts();
  }

  loadProducts(): void {
    this.loading = true;
    const obs = (this.query || this.category)
      ? this.productService.searchProducts(this.query, this.category, this.page, this.size)
      : this.productService.getProducts(this.page, this.size);

    obs.pipe(finalize(() => {
      this.loading = false;
      this.cdr.detectChanges();
    })).subscribe({
      next: (res) => {
        this.products = res.content;
        this.totalElements = res.totalElements;
        this.cdr.detectChanges();
      },
      error: () => {
        this.cdr.detectChanges();
      }
    });
  }

  onPageChange(event: PageEvent): void {
    this.page = event.pageIndex;
    this.size = event.pageSize;
    this.loadProducts();
  }

  addToList(product: Product): void {
    this.shoppingListService.addItem(product.id).subscribe({
      next: () => {
        this.snackBar.open(`${product.name} added to list!`, 'Close', { duration: 2000 });
        this.cdr.detectChanges();
      },
      error: () => {
        this.snackBar.open('Failed to add item', 'Close', { duration: 3000 });
        this.cdr.detectChanges();
      }
    });
  }
}
