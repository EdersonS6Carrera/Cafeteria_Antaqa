import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ApiService } from '../../core/api.service';
import { reportError } from '../../shared/alerts';

@Component({
  selector: 'app-cashier-history',
  standalone: true,
  imports: [CurrencyPipe, DatePipe],
  templateUrl: './cashier-history.component.html',
  styleUrl: './cashier-history.component.scss',})
export class CashierHistoryComponent implements OnInit {
  pagos: any[] = [];
  constructor(private api: ApiService) {}
  ngOnInit(): void { this.load(); }
  load(): void { this.api.misCobros().subscribe({ next: (data) => this.pagos = data, error: reportError }); }
}
