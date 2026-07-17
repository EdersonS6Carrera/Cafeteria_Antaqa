import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ApiService } from '../../core/api.service';
import { reportError } from '../../shared/alerts';

@Component({
  selector: 'app-admin-reports',
  standalone: true,
  imports: [CurrencyPipe, DatePipe],
  templateUrl: './admin-reports.component.html',
  styleUrl: './admin-reports.component.scss',})
export class AdminReportsComponent implements OnInit {
  sales: Array<Record<string, any>> = [];
  constructor(private api: ApiService) {}
  ngOnInit(): void { this.load(); }
  load(): void { this.api.salesReport().subscribe({ next: (data) => this.sales = data, error: reportError }); }
}
