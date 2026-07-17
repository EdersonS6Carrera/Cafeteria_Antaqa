import { Component, OnDestroy, OnInit } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Subscription } from 'rxjs';
import { ApiService } from '../../core/api.service';
import { RealtimeService } from '../../core/realtime.service';
import { Comanda } from '../../core/models';
import { reportError, toast } from '../../shared/alerts';

@Component({
  selector: 'app-kitchen',
  standalone: true,
  imports: [DatePipe],
  templateUrl: './kitchen.component.html',
  styleUrl: './kitchen.component.scss',})
export class KitchenComponent implements OnInit, OnDestroy {
  comandas: Comanda[] = [];
  states = [
    { key: 'PENDIENTE' as const, label: 'Pendientes' },
    { key: 'ACEPTADA' as const, label: 'Aceptadas' },
    { key: 'EN_PREPARACION' as const, label: 'Preparacion' },
    { key: 'LISTA' as const, label: 'Listas' }
  ];
  private sub = new Subscription();

  constructor(private api: ApiService, private realtime: RealtimeService) {}

  ngOnInit(): void {
    this.load();
    this.sub.add(this.realtime.comandas$.subscribe(() => this.load()));
  }

  ngOnDestroy(): void { this.sub.unsubscribe(); }
  load(): void { this.api.comandasActivas().subscribe({ next: (data) => this.comandas = data, error: reportError }); }
  byState(state: Comanda['estado']): Comanda[] { return this.comandas.filter((cmd) => cmd.estado === state); }

  nextLabel(state: Comanda['estado']): string {
    if (state === 'PENDIENTE') return 'Aceptar';
    if (state === 'ACEPTADA') return 'Preparar';
    if (state === 'EN_PREPARACION') return 'Lista';
    return 'Esperando entrega';
  }

  next(cmd: Comanda): void {
    const action = cmd.estado === 'PENDIENTE' ? 'aceptar' : cmd.estado === 'ACEPTADA' ? 'preparar' : cmd.estado === 'EN_PREPARACION' ? 'lista' : null;
    if (!action) return;
    this.api.cambiarComanda(cmd.idComanda, action).subscribe({ next: () => { toast('Comanda actualizada'); this.load(); }, error: reportError });
  }
}
