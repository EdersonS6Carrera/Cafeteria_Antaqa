import { CurrencyPipe } from "@angular/common";
import { Component, OnInit } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { ApiService } from "../../core/api.service";
import { Categoria, Producto } from "../../core/models";
import { confirmAction, reportError, toast } from "../../shared/alerts";

@Component({
  selector: "app-admin-products",
  standalone: true,
  imports: [FormsModule, CurrencyPipe],
  templateUrl: './admin-products.component.html',

  styleUrl: './admin-products.component.scss',})
export class AdminProductsComponent implements OnInit {
  categorias: Categoria[] = [];
  productos: Producto[] = [];
  categoryModal = false;
  productModal = false;
  selectedCategoryId: number | "ALL" = "ALL";
  categoryForm = this.emptyCategory();
  productForm = this.emptyProduct();

  constructor(private api: ApiService) {}
  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.api.categorias().subscribe({
      next: (data) => {
        this.categorias = data;
        this.productForm.idCategoria ||= data[0]?.idCategoria ?? 1;
      },
      error: reportError,
    });
    this.api
      .productos()
      .subscribe({
        next: (data) => (this.productos = data),
        error: reportError,
      });
  }

  get filteredProducts(): Producto[] {
    return this.selectedCategoryId === "ALL"
      ? this.productos
      : this.productos.filter(
          (item) => item.idCategoria === this.selectedCategoryId,
        );
  }

  countByCategory(idCategoria: number): number {
    return this.productos.filter((item) => item.idCategoria === idCategoria)
      .length;
  }

  openCategory(item?: Categoria): void {
    this.categoryForm = item ? { ...item } : this.emptyCategory();
    this.categoryModal = true;
  }
  openProduct(item?: Producto): void {
    this.productForm = item ? { ...item } : this.emptyProduct();
    this.productModal = true;
  }
  close(): void {
    this.categoryModal = false;
    this.productModal = false;
  }
  saveCategory(): void {
    this.api.saveCategoria(this.categoryForm).subscribe({
      next: () => {
        toast("Categoria guardada");
        this.close();
        this.load();
      },
      error: reportError,
    });
  }
  saveProduct(): void {
    this.api.saveProducto(this.productForm).subscribe({
      next: () => {
        toast("Producto guardado");
        this.close();
        this.load();
      },
      error: reportError,
    });
  }
  async deleteCategory(item: Categoria) {
    if (
      (
        await confirmAction(
          "Eliminar categoria",
          "Si tiene productos asociados se deshabilitara.",
        )
      ).isConfirmed
    )
      this.api.deleteCategoria(item.idCategoria!).subscribe({
        next: () => {
          toast("Categoria actualizada");
          this.close();
          this.load();
        },
        error: reportError,
      });
  }
  async deleteProduct(item: Producto) {
    if (
      (
        await confirmAction(
          "Eliminar producto",
          "Si esta asociado a una venta se deshabilitara.",
        )
      ).isConfirmed
    )
      this.api.deleteProducto(item.idProducto!).subscribe({
        next: () => {
          toast("Producto actualizado");
          this.close();
          this.load();
        },
        error: reportError,
      });
  }
  private emptyCategory(): Categoria {
    return { nombre: "", descripcion: "", activo: true };
  }
  private emptyProduct(): Producto {
    return {
      idCategoria: this.categorias[0]?.idCategoria ?? 1,
      nombre: "",
      precio: 0,
      descripcion: "",
      disponible: true,
      activo: true,
    };
  }
}
