import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Subscription, switchMap } from 'rxjs';
import Swal from 'sweetalert2';
import { ApiService } from '../../core/api.service';
import { RealtimeService } from '../../core/realtime.service';
import { Atencion, Comprobante, MetodoPago, Pedido, TurnoCaja } from '../../core/models';
import { confirmAction, reportError, toast } from '../../shared/alerts';

interface PaymentItem {
  key: string;
  nombre: string;
  cantidad: number;
  precioUnitario: number;
  subtotal: number;
  observaciones: string[];
}

@Component({
  selector: 'app-cashier',
  standalone: true,
  imports: [FormsModule, CurrencyPipe, DatePipe],
  templateUrl: './cashier.component.html',
  styleUrl: './cashier.component.scss',})
export class CashierComponent implements OnInit, OnDestroy {
  turno?: TurnoCaja;
  pending: Atencion[] = [];
  metodos: MetodoPago[] = [];
  selected?: Atencion;
  lastVoucher?: Comprobante;
  paymentItems: PaymentItem[] = [];
  paymentItemsLoading = false;
  paymentModal = false;
  voucherModal = false;
  payment = { idMetodoPago: 1, monto: 0, montoRecibido: 0, referencia: '' };
  voucher: { tipoComprobante: 'BOLETA' | 'FACTURA'; numeroDocumentoCliente: string; nombreRazonSocial: string } = {
    tipoComprobante: 'BOLETA',
    numeroDocumentoCliente: '',
    nombreRazonSocial: ''
  };
  private sub = new Subscription();

  constructor(private api: ApiService, private realtime: RealtimeService) {}

  ngOnInit(): void {
    this.load();
    this.sub.add(this.realtime.atenciones$.subscribe(() => this.loadAtenciones()));
  }

  ngOnDestroy(): void { this.sub.unsubscribe(); }

  load(): void {
    this.api.turnoActivo().subscribe({ next: (turno) => this.turno = turno, error: () => this.turno = undefined });
    this.api.metodosPago().subscribe({ next: (data) => { this.metodos = data; this.payment.idMetodoPago = data[0]?.idMetodoPago ?? 1; }, error: reportError });
    this.loadAtenciones();
  }

  loadAtenciones(): void {
    this.api.atencionesActivas().subscribe({
      next: (data) => this.pending = data.filter((at) => ['PENDIENTE_COBRO', 'PAGADA'].includes(at.estado)),
      error: reportError
    });
  }

  openPayment(at: Atencion): void {
    this.selected = at;
    this.lastVoucher = undefined;
    this.paymentItems = [];
    this.payment.monto = at.totalAcumulado;
    this.payment.montoRecibido = at.totalAcumulado;
    this.payment.referencia = '';
    this.setVoucherType('BOLETA');
    this.paymentModal = true;
    this.loadPaymentItems(at.idAtencion);
  }

  openVoucher(at: Atencion): void {
    this.selected = at;
    this.setVoucherType('BOLETA');
    this.voucherModal = true;
  }

  setVoucherType(type: 'BOLETA' | 'FACTURA'): void {
    this.voucher.tipoComprobante = type;
    this.voucher.numeroDocumentoCliente = '';
    this.voucher.nombreRazonSocial = '';
  }

  setPaymentMethod(idMetodoPago: number): void {
    this.payment.idMetodoPago = Number(idMetodoPago);
    this.payment.referencia = '';
    if (!this.isCashPayment()) {
      this.payment.montoRecibido = this.payment.monto;
    }
  }

  selectedPaymentMethod(): MetodoPago | undefined {
    return this.metodos.find((metodo) => metodo.idMetodoPago === this.payment.idMetodoPago);
  }

  paymentIcon(metodo: MetodoPago): string {
    const nombre = metodo.nombre.toUpperCase();
    if (nombre === 'EFECTIVO') return 'coins';
    if (nombre === 'YAPE' || nombre === 'PLIN') return 'smartphone';
    if (nombre === 'TARJETA') return 'credit-card';
    return 'wallet';
  }

  attentionLabel(at: Atencion): string {
    return at.tipoAtencion === 'MESA' ? `Mesa ${at.mesaNumero}` : 'Para llevar';
  }

  paymentSubtotal(): number {
    const total = Number(this.payment.monto) || 0;
    return Number((total / 1.18).toFixed(2));
  }

  paymentIgv(): number {
    const total = Number(this.payment.monto) || 0;
    return Number((total - this.paymentSubtotal()).toFixed(2));
  }

  isCashPayment(): boolean {
    return this.selectedPaymentMethod()?.nombre === 'EFECTIVO';
  }

  needsPaymentReference(): boolean {
    return !!this.selectedPaymentMethod()?.requiereReferencia;
  }

  paymentChange(): number {
    if (!this.isCashPayment()) return 0;
    return Math.max((Number(this.payment.montoRecibido) || 0) - (Number(this.payment.monto) || 0), 0);
  }

  canRegisterPayment(): boolean {
    const amount = Number(this.payment.monto) || 0;
    const received = Number(this.payment.montoRecibido) || 0;
    if (!this.selected || amount <= 0) return false;
    if (this.isCashPayment() && received < amount) return false;
    if (this.needsPaymentReference() && !this.payment.referencia.trim()) return false;
    if (this.voucher.tipoComprobante === 'FACTURA') {
      return !!this.voucher.numeroDocumentoCliente.trim() && !!this.voucher.nombreRazonSocial.trim();
    }
    return true;
  }

  private loadPaymentItems(idAtencion: number): void {
    this.paymentItemsLoading = true;
    this.api.pedidosPorAtencion(idAtencion).subscribe({
      next: (pedidos) => {
        this.paymentItems = this.buildPaymentItems(pedidos);
        this.paymentItemsLoading = false;
      },
      error: (error) => {
        this.paymentItemsLoading = false;
        reportError(error);
      }
    });
  }

  private buildPaymentItems(pedidos: Pedido[]): PaymentItem[] {
    const items = new Map<string, PaymentItem>();

    pedidos
      .filter((pedido) => pedido.estado !== 'ANULADO')
      .flatMap((pedido) => pedido.detalles)
      .forEach((detalle) => {
        const precioUnitario = Number(detalle.precioUnitario) || 0;
        const subtotal = Number(detalle.subtotal) || precioUnitario * detalle.cantidad;
        const key = `${detalle.idProducto}-${detalle.nombreProducto}-${precioUnitario}`;
        const current = items.get(key);

        if (current) {
          current.cantidad += detalle.cantidad;
          current.subtotal += subtotal;
          if (detalle.observacion?.trim()) current.observaciones.push(detalle.observacion.trim());
          return;
        }

        items.set(key, {
          key,
          nombre: detalle.nombreProducto ?? 'Producto',
          cantidad: detalle.cantidad,
          precioUnitario,
          subtotal,
          observaciones: detalle.observacion?.trim() ? [detalle.observacion.trim()] : []
        });
      });

    return Array.from(items.values());
  }

  async openTurn() {
    const result = await Swal.fire({ title: 'Monto de apertura', input: 'number', inputValue: 0, confirmButtonText: 'Abrir', showCancelButton: true, confirmButtonColor: '#8b5a3c', background: '#fff8ed' });
    if (!result.isConfirmed) return;
    this.api.abrirTurno(Number(result.value)).subscribe({ next: (turno) => { this.turno = turno; toast('Turno abierto'); }, error: reportError });
  }

  async closeTurn() {
    if (!this.turno) return;
    const result = await Swal.fire({ title: 'Monto de cierre', input: 'number', inputValue: this.turno.montoApertura, confirmButtonText: 'Cerrar', showCancelButton: true, confirmButtonColor: '#8b5a3c', background: '#fff8ed' });
    if (!result.isConfirmed) return;
    this.api.cerrarTurno(this.turno.idTurnoCaja, Number(result.value)).subscribe({ next: () => { this.turno = undefined; toast('Turno cerrado'); }, error: reportError });
  }

  pay(): void {
    if (!this.selected) return;
    const voucherPayload = this.voucher.tipoComprobante === 'BOLETA'
      ? { idAtencion: this.selected.idAtencion, tipoComprobante: 'BOLETA' as const }
      : { idAtencion: this.selected.idAtencion, ...this.voucher };

    this.api.registrarPago({ idAtencion: this.selected.idAtencion, ...this.payment }).pipe(
      switchMap(() => this.api.generarComprobante(voucherPayload)),
    ).subscribe({
      next: (voucher) => {
        this.lastVoucher = voucher;
        toast('Pago registrado y comprobante emitido');
        this.paymentModal = false;
        this.loadAtenciones();
      },
      error: reportError
    });
  }

  async emitVoucher() {
    if (!this.selected) return;
    if ((await confirmAction('Emitir comprobante', 'La atencion pasara a finalizada cuando el comprobante sea emitido.')).isConfirmed) {
      const payload = this.voucher.tipoComprobante === 'BOLETA'
        ? { idAtencion: this.selected.idAtencion, tipoComprobante: 'BOLETA' as const }
        : { idAtencion: this.selected.idAtencion, ...this.voucher };
      this.api.generarComprobante(payload).subscribe({
        next: (voucher) => { this.lastVoucher = voucher; this.voucherModal = false; toast('Comprobante emitido'); this.loadAtenciones(); },
        error: reportError
      });
    }
  }

  print(): void { window.print(); }
}
