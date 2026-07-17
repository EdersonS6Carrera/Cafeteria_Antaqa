import { Component, OnInit } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { LucideIconService } from './shared/lucide-icon.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss',})
export class AppComponent implements OnInit {
  constructor(private lucideIcons: LucideIconService) {}

  ngOnInit(): void {
    this.lucideIcons.start();
  }
}
