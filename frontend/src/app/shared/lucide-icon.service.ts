import { Injectable, NgZone } from '@angular/core';
import { createIcons, icons } from 'lucide';

@Injectable({ providedIn: 'root' })
export class LucideIconService {
  private observer?: MutationObserver;
  private pending = false;

  constructor(private zone: NgZone) {}

  start(): void {
    if (this.observer || typeof document === 'undefined') return;

    this.zone.runOutsideAngular(() => {
      this.render();
      this.observer = new MutationObserver(() => this.scheduleRender());
      this.observer.observe(document.body, { childList: true, subtree: true });
    });
  }

  render(): void {
    createIcons({
      icons,
      attrs: {
        'aria-hidden': 'true',
        focusable: 'false'
      }
    });
  }

  private scheduleRender(): void {
    if (this.pending) return;
    this.pending = true;

    requestAnimationFrame(() => {
      this.pending = false;
      this.render();
    });
  }
}
