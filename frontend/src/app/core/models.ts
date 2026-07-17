export type Role = 'ADMINISTRADOR' | 'MESERO' | 'COCINA' | 'CAJERO';

export interface LoginResponse {
  token: string;
  idUsuario: number;
  username: string;
  nombres: string;
  apellidos: string;
  rol: Role;
}

export interface Mesa {
  idMesa?: number;
  codigo: string;
  numero: number;
  capacidad: number;
  ubicacion?: string;
  activo?: boolean;
}

export interface Categoria {
  idCategoria?: number;
  nombre: string;
  descripcion?: string;
  activo?: boolean;
}

export interface Producto {
  idProducto?: number;
  idCategoria: number;
  categoriaNombre?: string;
  nombre: string;
  descripcion?: string;
  precio: number;
  imagenUrl?: string;
  disponible?: boolean;
  activo?: boolean;
}

export interface Usuario {
  idUsuario?: number;
  idRol: number;
  rolNombre?: Role;
  nombres: string;
  apellidos: string;
  dni: string;
  telefono?: string;
  correo: string;
  username: string;
  password?: string;
  fotoUrl?: string;
  activo?: boolean;
}

export interface Rol {
  idRol: number;
  nombre: Role;
  descripcion?: string;
  activo: boolean;
}

export interface Dashboard {
  totalVentas: number;
  ventasHoy: number;
  mesasActivas: number;
  comandasPendientes: number;
  productosMasVendidos: Array<{ nombre: string; cantidad: number }>;
  ventasPorMetodoPago: Array<{ metodo: string; total: number }>;
  ventasUltimos7Dias: Array<{ fecha: string; total: number }>;
}

export interface Atencion {
  idAtencion: number;
  idMesa?: number;
  mesaNumero?: number;
  mesaCodigo?: string;
  idMesero: number;
  meseroNombres: string;
  tipoAtencion: 'MESA' | 'PARA_LLEVAR';
  estado: 'ABIERTA' | 'PENDIENTE_COBRO' | 'PAGADA' | 'FINALIZADA' | 'ANULADA';
  fechaApertura: string;
  totalAcumulado: number;
}

export interface PedidoDetalle {
  idProducto: number;
  cantidad: number;
  observacion?: string;
}

export interface Pedido {
  idPedido: number;
  idAtencion: number;
  estado: string;
  fechaCreacion?: string;
  fechaConfirmacion?: string;
  total: number;
  detalles: Array<PedidoDetalle & { nombreProducto?: string; precioUnitario?: number; subtotal?: number }>;
}

export interface Comanda {
  idComanda: number;
  idPedido: number;
  idAtencion: number;
  mesaCodigo?: string;
  mesaNumero?: number;
  meseroNombres?: string;
  estado: 'PENDIENTE' | 'ACEPTADA' | 'EN_PREPARACION' | 'LISTA' | 'ENTREGADA' | 'ANULADA';
  fechaGeneracion: string;
  fechaAceptacion?: string;
  fechaInicioPreparacion?: string;
  fechaLista?: string;
  fechaEntrega?: string;
  detalles?: Array<{ nombreProducto: string; cantidad: number; observacion?: string }>;
}

export interface MetodoPago {
  idMetodoPago: number;
  nombre: 'EFECTIVO' | 'TARJETA' | 'YAPE' | 'PLIN';
  requiereReferencia: boolean;
  activo: boolean;
}

export interface TurnoCaja {
  idTurnoCaja: number;
  idCajero: number;
  cajeroNombres: string;
  fechaHoraApertura: string;
  fechaHoraCierre?: string;
  montoApertura: number;
  montoCierre?: number;
  montoEsperado?: number;
  estado: 'ABIERTO' | 'CERRADO';
}

export interface Comprobante {
  idComprobante: number;
  idAtencion: number;
  tipoComprobante: 'BOLETA' | 'FACTURA';
  serie: string;
  numero: string;
  numeroDocumentoCliente?: string;
  nombreRazonSocial?: string;
  subtotal: number;
  igv: number;
  total: number;
  fechaEmision: string;
  cajeroNombres: string;
}
