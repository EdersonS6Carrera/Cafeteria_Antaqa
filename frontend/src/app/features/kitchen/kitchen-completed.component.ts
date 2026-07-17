import { DatePipe } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ApiService } from '../../core/api.service';
import { Comanda } from '../../core/models';
import { reportError } from '../../shared/alerts';

@Component({
  selector: 'app-kitchen-completed',
  standalone: true,
  imports: [DatePipe],
  templateUrl: './kitchen-completed.component.html',
  styleUrl: './kitchen-completed.component.scss',})
export class KitchenCompletedComponent implements OnInit {
  comandas: Comanda[] = [];
  constructor(private api: ApiService) {}
  ngOnInit(): void { this.load(); }
  load(): void { this.api.misComandasCompletadas().subscribe({ next: (data) => this.comandas = data, error: reportError }); }
}
