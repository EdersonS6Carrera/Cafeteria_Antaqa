import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ApiService } from '../../core/api.service';
import { Atencion } from '../../core/models';
import { reportError } from '../../shared/alerts';

@Component({
  selector: 'app-waiter-history',
  standalone: true,
  imports: [CurrencyPipe, DatePipe],
  templateUrl: './waiter-history.component.html',
  styleUrl: './waiter-history.component.scss',})
export class WaiterHistoryComponent implements OnInit {
  atenciones: Atencion[] = [];
  constructor(private api: ApiService) {}
  ngOnInit(): void { this.load(); }
  get pendientes(): Atencion[] { return this.atenciones.filter((a) => ['ABIERTA', 'PENDIENTE_COBRO'].includes(a.estado)); }
  get cobradas(): Atencion[] { return this.atenciones.filter((a) => ['PAGADA', 'FINALIZADA'].includes(a.estado)); }
  load(): void { this.api.historialMisAtenciones().subscribe({ next: (data) => this.atenciones = data, error: reportError }); }
  label(at: Atencion): string { return at.tipoAtencion === 'MESA' ? `Mesa ${at.mesaNumero}` : 'Para llevar'; }
}
