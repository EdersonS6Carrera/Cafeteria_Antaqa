import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Atencion, Categoria, Comanda, Comprobante, Dashboard, Mesa, MetodoPago, Pedido, PedidoDetalle, Producto, Rol, TurnoCaja, Usuario } from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly api = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  dashboard() { return this.http.get<Dashboard>(`${this.api}/reports/dashboard`); }
  salesReport() { return this.http.get<Array<Record<string, any>>>(`${this.api}/reports/sales`); }

  roles() { return this.http.get<Rol[]>(`${this.api}/usuarios/roles`); }
  usuarios() { return this.http.get<Usuario[]>(`${this.api}/usuarios`); }
  saveUsuario(data: Usuario) { return data.idUsuario ? this.http.put<Usuario>(`${this.api}/usuarios/${data.idUsuario}`, data) : this.http.post<Usuario>(`${this.api}/usuarios`, data); }
  deleteUsuario(id: number) { return this.http.delete<void>(`${this.api}/usuarios/${id}`); }
  perfil() { return this.http.get<Usuario>(`${this.api}/perfil`); }
  savePerfil(data: Usuario) { return this.http.put<Usuario>(`${this.api}/perfil`, data); }

  mesas() { return this.http.get<Mesa[]>(`${this.api}/mesas`); }
  mesasActivas() { return this.http.get<Mesa[]>(`${this.api}/mesas/activas`); }
  saveMesa(data: Mesa) { return data.idMesa ? this.http.put<Mesa>(`${this.api}/mesas/${data.idMesa}`, data) : this.http.post<Mesa>(`${this.api}/mesas`, data); }
  deleteMesa(id: number) { return this.http.delete<void>(`${this.api}/mesas/${id}`); }

  categorias() { return this.http.get<Categoria[]>(`${this.api}/categorias`); }
  categoriasActivas() { return this.http.get<Categoria[]>(`${this.api}/categorias/activas`); }
  saveCategoria(data: Categoria) { return data.idCategoria ? this.http.put<Categoria>(`${this.api}/categorias/${data.idCategoria}`, data) : this.http.post<Categoria>(`${this.api}/categorias`, data); }
  deleteCategoria(id: number) { return this.http.delete<void>(`${this.api}/categorias/${id}`); }

  productos() { return this.http.get<Producto[]>(`${this.api}/productos`); }
  productosActivos() { return this.http.get<Producto[]>(`${this.api}/productos/activos`); }
  saveProducto(data: Producto) { return data.idProducto ? this.http.put<Producto>(`${this.api}/productos/${data.idProducto}`, data) : this.http.post<Producto>(`${this.api}/productos`, data); }
  deleteProducto(id: number) { return this.http.delete<void>(`${this.api}/productos/${id}`); }

  atencionesActivas() { return this.http.get<Atencion[]>(`${this.api}/atenciones/activas`); }
  misAtenciones() { return this.http.get<Atencion[]>(`${this.api}/atenciones/mis-atenciones`); }
  historialMisAtenciones() { return this.http.get<Atencion[]>(`${this.api}/atenciones/mis-atenciones/historial`); }
  abrirAtencion(idMesa: number | null, tipoAtencion: 'MESA' | 'PARA_LLEVAR') { return this.http.post<Atencion>(`${this.api}/atenciones`, { idMesa, tipoAtencion }); }
  solicitarCobro(id: number) { return this.http.put<Atencion>(`${this.api}/atenciones/${id}/solicitar-cobro`, {}); }
  anularAtencion(id: number) { return this.http.put<Atencion>(`${this.api}/atenciones/${id}/anular`, {}); }

  crearPedido(idAtencion: number, detalles: PedidoDetalle[]) { return this.http.post<Pedido>(`${this.api}/pedidos`, { idAtencion, detalles }); }
  confirmarPedido(idPedido: number) { return this.http.put<Pedido>(`${this.api}/pedidos/${idPedido}/confirmar`, {}); }
  pedidosPorAtencion(idAtencion: number) { return this.http.get<Pedido[]>(`${this.api}/pedidos/atencion/${idAtencion}`); }

  comandasActivas() { return this.http.get<Comanda[]>(`${this.api}/comandas/activas`); }
  misComandasCompletadas() { return this.http.get<Comanda[]>(`${this.api}/comandas/mis-completadas`); }
  todasComandas() { return this.http.get<Comanda[]>(`${this.api}/comandas`); }
  cambiarComanda(id: number, accion: 'aceptar' | 'preparar' | 'lista' | 'entregar') { return this.http.put<Comanda>(`${this.api}/comandas/${id}/${accion}`, {}); }

  metodosPago() { return this.http.get<MetodoPago[]>(`${this.api}/pagos/metodos`); }
  misCobros() { return this.http.get<any[]>(`${this.api}/pagos/mis-cobros`); }
  registrarPago(data: { idAtencion: number; idMetodoPago: number; monto: number; montoRecibido?: number; referencia?: string }) { return this.http.post(`${this.api}/pagos`, data); }
  abrirTurno(montoApertura: number) { return this.http.post<TurnoCaja>(`${this.api}/turno-caja/abrir`, null, { params: new HttpParams().set('montoApertura', montoApertura) }); }
  turnoActivo() { return this.http.get<TurnoCaja>(`${this.api}/turno-caja/activo`); }
  cerrarTurno(id: number, montoCierre: number) { return this.http.post<TurnoCaja>(`${this.api}/turno-caja/${id}/cerrar`, null, { params: new HttpParams().set('montoCierre', montoCierre) }); }

  generarComprobante(data: { idAtencion: number; tipoComprobante: 'BOLETA' | 'FACTURA'; numeroDocumentoCliente?: string; nombreRazonSocial?: string }) {
    return this.http.post<Comprobante>(`${this.api}/comprobantes`, data);
  }
}
