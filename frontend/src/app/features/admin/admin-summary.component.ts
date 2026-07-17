import { Component, OnInit } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { ApiService } from '../../core/api.service';
import { Dashboard } from '../../core/models';
import { reportError } from '../../shared/alerts';

@Component({
  selector: 'app-admin-summary',
  standalone: true,
  imports: [CurrencyPipe],
  templateUrl: './admin-summary.component.html',
  styleUrl: './admin-summary.component.scss',})
export class AdminSummaryComponent implements OnInit {
  dashboard: Dashboard = {
    totalVentas: 0,
    ventasHoy: 0,
    mesasActivas: 0,
    comandasPendientes: 0,
    productosMasVendidos: [],
    ventasPorMetodoPago: [],
    ventasUltimos7Dias: []
  };

  constructor(private api: ApiService) {}

  ngOnInit(): void { this.load(); }

  load(): void {
    this.api.dashboard().subscribe({ next: (data) => this.dashboard = data, error: reportError });
  }
}
