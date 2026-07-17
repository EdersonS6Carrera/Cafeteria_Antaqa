import { CurrencyPipe, DatePipe } from "@angular/common";
import { Component, OnDestroy, OnInit } from "@angular/core";
import { FormsModule } from "@angular/forms";
import { Subscription } from "rxjs";
import { ApiService } from "../../core/api.service";
import { RealtimeService } from "../../core/realtime.service";
import {
  Atencion,
  Mesa,
  Pedido,
  PedidoDetalle,
  Producto,
} from "../../core/models";
import { confirmAction, reportError, toast } from "../../shared/alerts";

@Component({
  selector: "app-waiter",
  standalone: true,
  imports: [FormsModule, CurrencyPipe, DatePipe],
  templateUrl: "./waiter.component.html",
  styleUrl: "./waiter.component.scss",
})
export class WaiterComponent implements OnInit, OnDestroy {
  mesas: Mesa[] = [];
  productos: Producto[] = [];
  atenciones: Atencion[] = [];
  pedidos: Pedido[] = [];
  selected?: Atencion;
  showAttentionModal = false;
  orderMode = false;
  cart: PedidoDetalle[] = [];
  private sub = new Subscription();

  constructor(
    private api: ApiService,
    private realtime: RealtimeService,
  ) {}

  ngOnInit(): void {
    this.load();
    this.sub.add(
      this.realtime.atenciones$.subscribe(() => this.loadAtenciones()),
    );
  }

  ngOnDestroy(): void {
    this.sub.unsubscribe();
  }

  load(): void {
    this.api
      .mesasActivas()
      .subscribe({ next: (data) => (this.mesas = data), error: reportError });
    this.api
      .productosActivos()
      .subscribe({
        next: (data) => (this.productos = data),
        error: reportError,
      });
    this.loadAtenciones();
  }

  loadAtenciones(): void {
    this.api
      .misAtenciones()
      .subscribe({
        next: (data) => (this.atenciones = data),
        error: reportError,
      });
  }

  async openTable(mesa: Mesa) {
    const confirmed = await confirmAction(
      "Iniciar atencion",
      `¿Deseas empezar una atencion para la mesa ${mesa.numero}?`,
    );
    if (!confirmed.isConfirmed) return;
    this.api.abrirAtencion(mesa.idMesa!, "MESA").subscribe({
      next: (at) => {
        toast("Atencion abierta");
        this.selected = at;
        this.showAttentionModal = false;
        this.orderMode = true;
        this.pedidos = [];
        this.loadAtenciones();
      },
      error: reportError,
    });
  }

  async openTakeAway() {
    const confirmed = await confirmAction(
      "Pedido para llevar",
      "¿Deseas iniciar una atencion para llevar?",
    );
    if (!confirmed.isConfirmed) return;
    this.api.abrirAtencion(null, "PARA_LLEVAR").subscribe({
      next: (at) => {
        toast("Atencion abierta");
        this.selected = at;
        this.showAttentionModal = false;
        this.orderMode = true;
        this.pedidos = [];
        this.loadAtenciones();
      },
      error: reportError,
    });
  }

  select(at: Atencion): void {
    this.selected = at;
    this.showAttentionModal = true;
    this.cart = [];
    this.orderMode = false;
    this.pedidos = [];
    this.api
      .pedidosPorAtencion(at.idAtencion)
      .subscribe({ next: (data) => (this.pedidos = data), error: reportError });
  }

  closeAttentionModal(): void {
    this.showAttentionModal = false;
  }

  startAnotherOrder(): void {
    this.showAttentionModal = false;
    this.orderMode = true;
    this.cart = [];
  }

  addProduct(product: Producto): void {
    const found = this.cart.find(
      (item) => item.idProducto === product.idProducto,
    );
    if (found) found.cantidad += 1;
    else
      this.cart.push({
        idProducto: product.idProducto!,
        cantidad: 1,
        observacion: "",
      });
  }

  remove(idProducto: number): void {
    this.cart = this.cart.filter((item) => item.idProducto !== idProducto);
  }
  productName(idProducto: number): string {
    return (
      this.productos.find((p) => p.idProducto === idProducto)?.nombre ??
      "Producto"
    );
  }
  label(at: Atencion): string {
    return at.tipoAtencion === "MESA" ? `Mesa ${at.mesaNumero}` : "Para llevar";
  }

  sendOrder(): void {
    if (!this.selected) return;
    this.api
      .crearPedido(
        this.selected.idAtencion,
        this.cart.map((item) => ({ ...item })),
      )
      .subscribe({
        next: (pedido) =>
          this.api.confirmarPedido(pedido.idPedido).subscribe({
            next: () => {
              toast("Pedido enviado a cocina");
              this.cart = [];
              this.orderMode = false;
              this.select(this.selected!);
              this.load();
            },
            error: reportError,
          }),
        error: reportError,
      });
  }

  async requestPayment() {
    if (!this.selected) return;
    if (
      (
        await confirmAction(
          "Solicitar cobro",
          "Enviar pendiente de cobro a cajero(a).",
        )
      ).isConfirmed
    ) {
      this.api.solicitarCobro(this.selected.idAtencion).subscribe({
        next: () => {
          toast("Cobro solicitado");
          this.loadAtenciones();
        },
        error: reportError,
      });
    }
  }

  async cancelAttention() {
    if (!this.selected) return;
    if (
      (
        await confirmAction(
          "Cancelar atención",
          "Usa esta opcion si el cliente se retiro antes de consumir.",
        )
      ).isConfirmed
    ) {
      this.api.anularAtencion(this.selected.idAtencion).subscribe({
        next: () => {
          toast("Atencion cancelada");
          this.selected = undefined;
          this.showAttentionModal = false;
          this.pedidos = [];
          this.loadAtenciones();
        },
        error: reportError,
      });
    }
  }
}
