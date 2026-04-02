import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, ParamMap, Router } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatChipsModule } from '@angular/material/chips';
import { of, switchMap } from 'rxjs';
import { ProductService } from '../../../core/services/product.service';
import { ShoppingListService } from '../../../core/services/shopping-list.service';
import { Product } from '../../../shared/models/product.model';

@Component({
  selector: 'app-product-detail',
  standalone: true,
  imports: [
    CommonModule, MatCardModule, MatButtonModule,
    MatIconModule, MatSnackBarModule, MatProgressSpinnerModule, MatChipsModule
  ],
  templateUrl: './product-detail.component.html',
  styleUrl: './product-detail.component.scss'
})
export class ProductDetailComponent implements OnInit {
  product: Product | null = null;
  loading = true;
  notFound = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private productService: ProductService,
    private shoppingListService: ShoppingListService,
    private snackBar: MatSnackBar,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.route.paramMap
      .pipe(
        switchMap((params: ParamMap) => {
          const id = Number(params.get('id'));
          this.loading = true;
          this.notFound = false;
          this.product = null;

          if (!id) {
            return of(null);
          }

          return this.productService.getProductById(id);
        })
      )
      .subscribe({
        next: (product) => {
          this.product = product;
          this.notFound = !product;
          this.loading = false;
          this.cdr.detectChanges();
        },
        error: () => {
          this.loading = false;
          this.notFound = true;
          this.cdr.detectChanges();
        }
      });
  }

  addToList(): void {
    if (!this.product) return;
    this.shoppingListService.addItem(this.product.id).subscribe({
      next: () => {
        this.snackBar.open(`${this.product!.name} added to list!`, 'Close', { duration: 2000 });
        this.cdr.detectChanges();
      },
      error: () => {
        this.snackBar.open('Failed to add item', 'Close', { duration: 3000 });
        this.cdr.detectChanges();
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/user/products']);
  }
}
