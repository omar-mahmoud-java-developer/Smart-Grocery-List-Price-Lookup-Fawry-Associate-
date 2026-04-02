import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { finalize } from 'rxjs';
import { ShoppingListService } from '../../core/services/shopping-list.service';
import { ShoppingList, ShoppingListItem } from '../../shared/models/shopping-list.model';

@Component({
  selector: 'app-shopping-list',
  standalone: true,
  imports: [
    CommonModule, MatCardModule, MatTableModule, MatButtonModule,
    MatIconModule, MatSnackBarModule, MatProgressSpinnerModule
  ],
  templateUrl: './shopping-list.component.html',
  styleUrl: './shopping-list.component.scss'
})
export class ShoppingListComponent implements OnInit {
  displayedColumns = ['image', 'name', 'price', 'quantity', 'subtotal', 'actions'];
  shoppingList: ShoppingList | null = null;
  loading = true;

  constructor(
    private shoppingListService: ShoppingListService,
    private snackBar: MatSnackBar,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadList();
  }

  loadList(): void {
    this.loading = true;
    this.shoppingListService.getList()
      .pipe(finalize(() => {
        this.loading = false;
        this.cdr.detectChanges();
      }))
      .subscribe({
        next: (list) => {
          this.shoppingList = list;
          this.cdr.detectChanges();
        },
        error: () => {
          this.cdr.detectChanges();
        }
      });
  }

  increment(item: ShoppingListItem): void {
    this.shoppingListService.updateItem(item.id, item.quantity + 1).subscribe({
      next: () => {
        this.loadList();
        this.cdr.detectChanges();
      }
    });
  }

  decrement(item: ShoppingListItem): void {
    if (item.quantity <= 1) return;
    this.shoppingListService.updateItem(item.id, item.quantity - 1).subscribe({
      next: () => {
        this.loadList();
        this.cdr.detectChanges();
      }
    });
  }

  removeItem(item: ShoppingListItem): void {
    this.shoppingListService.removeItem(item.id).subscribe({
      next: () => {
        this.snackBar.open('Item removed', 'Close', { duration: 2000 });
        this.loadList();
        this.cdr.detectChanges();
      }
    });
  }

  clearAll(): void {
    if (!this.shoppingList) return;
    const items = [...this.shoppingList.items];
    items.forEach(item => {
      this.shoppingListService.removeItem(item.id).subscribe({
        next: () => {
          if (item === items[items.length - 1]) {
            this.snackBar.open('List cleared', 'Close', { duration: 2000 });
            this.loadList();
            this.cdr.detectChanges();
          }
        }
      });
    });
  }
}
