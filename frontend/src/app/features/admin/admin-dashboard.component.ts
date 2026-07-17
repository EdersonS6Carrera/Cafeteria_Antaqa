import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { ApiService } from '../../core/api.service';
import { Categoria, Dashboard, Mesa, Producto, Rol, Usuario } from '../../core/models';
import { confirmAction, reportError, toast } from '../../shared/alerts';

type AdminTab = 'resumen' | 'usuarios' | 'mesas' | 'categorias' | 'productos' | 'ventas';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [FormsModule, CurrencyPipe, DatePipe],
  templateUrl: './admin-dashboard.component.html',
  styleUrl: './admin-dashboard.component.scss',})
export class AdminDashboardComponent implements OnInit {
  tabs: Array<{ key: AdminTab; label: string }> = [
    { key: 'resumen', label: 'Resumen' },
    { key: 'usuarios', label: 'Personal' },
    { key: 'mesas', label: 'Mesas' },
    { key: 'categorias', label: 'Categorias' },
    { key: 'productos', label: 'Productos' },
    { key: 'ventas', label: 'Ventas' }
  ];
  activeTab: AdminTab = 'resumen';
  dashboard?: Dashboard;
  sales: Array<Record<string, any>> = [];
  roles: Rol[] = [];
  usuarios: Usuario[] = [];
  mesas: Mesa[] = [];
  categorias: Categoria[] = [];
  productos: Producto[] = [];

  usuarioForm: Usuario = this.emptyUsuario();
  mesaForm: Mesa = this.emptyMesa();
  categoriaForm: Categoria = this.emptyCategoria();
  productoForm: Producto = this.emptyProducto();

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.reload();
  }

  reload(): void {
    this.api.dashboard().subscribe({ next: (data) => this.dashboard = data, error: reportError });
    this.api.salesReport().subscribe({ next: (data) => this.sales = data, error: reportError });
    this.api.roles().subscribe({ next: (data) => { this.roles = data; this.usuarioForm.idRol ||= data[0]?.idRol ?? 1; }, error: reportError });
    this.api.usuarios().subscribe({ next: (data) => this.usuarios = data, error: reportError });
    this.api.mesas().subscribe({ next: (data) => this.mesas = data, error: reportError });
    this.api.categorias().subscribe({ next: (data) => { this.categorias = data; this.productoForm.idCategoria ||= data[0]?.idCategoria ?? 1; }, error: reportError });
    this.api.productos().subscribe({ next: (data) => this.productos = data, error: reportError });
  }

  saveUsuario(): void { this.api.saveUsuario(this.usuarioForm).subscribe({ next: () => { toast('Personal guardado'); this.usuarioForm = this.emptyUsuario(); this.reload(); }, error: reportError }); }
  editUsuario(item: Usuario): void { this.usuarioForm = { ...item, password: '' }; }
  async deleteUsuario(item: Usuario) { if ((await confirmAction('Eliminar personal', 'Si tiene ventas asociadas se deshabilitara.')).isConfirmed) this.api.deleteUsuario(item.idUsuario!).subscribe({ next: () => { toast('Personal actualizado'); this.reload(); }, error: reportError }); }

  saveMesa(): void { this.api.saveMesa(this.mesaForm).subscribe({ next: () => { toast('Mesa guardada'); this.mesaForm = this.emptyMesa(); this.reload(); }, error: reportError }); }
  editMesa(item: Mesa): void { this.mesaForm = { ...item }; }
  async deleteMesa(item: Mesa) { if ((await confirmAction('Eliminar mesa', 'Si tiene atenciones asociadas se deshabilitara.')).isConfirmed) this.api.deleteMesa(item.idMesa!).subscribe({ next: () => { toast('Mesa actualizada'); this.reload(); }, error: reportError }); }

  saveCategoria(): void { this.api.saveCategoria(this.categoriaForm).subscribe({ next: () => { toast('Categoria guardada'); this.categoriaForm = this.emptyCategoria(); this.reload(); }, error: reportError }); }
  editCategoria(item: Categoria): void { this.categoriaForm = { ...item }; }
  async deleteCategoria(item: Categoria) { if ((await confirmAction('Eliminar categoria', 'Si tiene productos asociados se deshabilitara.')).isConfirmed) this.api.deleteCategoria(item.idCategoria!).subscribe({ next: () => { toast('Categoria actualizada'); this.reload(); }, error: reportError }); }

  saveProducto(): void { this.api.saveProducto(this.productoForm).subscribe({ next: () => { toast('Producto guardado'); this.productoForm = this.emptyProducto(); this.reload(); }, error: reportError }); }
  editProducto(item: Producto): void { this.productoForm = { ...item }; }
  async deleteProducto(item: Producto) { if ((await confirmAction('Eliminar producto', 'Si esta asociado a una venta se deshabilitara.')).isConfirmed) this.api.deleteProducto(item.idProducto!).subscribe({ next: () => { toast('Producto actualizado'); this.reload(); }, error: reportError }); }

  private emptyUsuario(): Usuario { return { idRol: 1, nombres: '', apellidos: '', dni: '', correo: '', username: '', password: '', activo: true }; }
  private emptyMesa(): Mesa { return { codigo: '', numero: 1, capacidad: 2, ubicacion: '', activo: true }; }
  private emptyCategoria(): Categoria { return { nombre: '', descripcion: '', activo: true }; }
  private emptyProducto(): Producto { return { idCategoria: 1, nombre: '', descripcion: '', precio: 0, disponible: true, activo: true }; }
}
