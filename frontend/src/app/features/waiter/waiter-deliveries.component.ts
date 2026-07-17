import { DatePipe } from '@angular/common';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { Subscription } from 'rxjs';
import { ApiService } from '../../core/api.service';
import { RealtimeService } from '../../core/realtime.service';
import { Comanda } from '../../core/models';
import { reportError, toast } from '../../shared/alerts';

@Component({
  selector: 'app-waiter-deliveries',
  standalone: true,
  imports: [DatePipe],
  templateUrl: './waiter-deliveries.component.html',
  styleUrl: './waiter-deliveries.component.scss',})
export class WaiterDeliveriesComponent implements OnInit, OnDestroy {
  readyComandas: Comanda[] = [];
  private sub = new Subscription();
  constructor(private api: ApiService, private realtime: RealtimeService) {}
  ngOnInit(): void { this.load(); this.sub.add(this.realtime.comandas$.subscribe(() => this.load())); }
  ngOnDestroy(): void { this.sub.unsubscribe(); }
  load(): void { this.api.comandasActivas().subscribe({ next: (data) => this.readyComandas = data.filter((c) => c.estado === 'LISTA'), error: reportError }); }
  deliver(cmd: Comanda): void { this.api.cambiarComanda(cmd.idComanda, 'entregar').subscribe({ next: () => { toast('Comanda entregada'); this.load(); }, error: reportError }); }
}
