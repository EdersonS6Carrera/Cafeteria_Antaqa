import { Injectable, NgZone } from '@angular/core';
import { Subject } from 'rxjs';
import { Client, IMessage } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { Atencion, Comanda } from './models';

@Injectable({ providedIn: 'root' })
export class RealtimeService {
  readonly atenciones$ = new Subject<Atencion>();
  readonly comandas$ = new Subject<Comanda>();
  private client?: Client;

  constructor(private zone: NgZone) {}

  connect(): void {
    if (this.client?.active) return;
    this.client = new Client({
      webSocketFactory: () => new SockJS('http://localhost:8080/ws-antaqa'),
      reconnectDelay: 4000,
      onConnect: () => {
        this.client?.subscribe('/topic/atenciones', (msg) => this.emit<Atencion>(msg, this.atenciones$));
        this.client?.subscribe('/topic/comandas', (msg) => this.emit<Comanda>(msg, this.comandas$));
      }
    });
    this.client.activate();
  }

  disconnect(): void {
    this.client?.deactivate();
  }

  private emit<T>(msg: IMessage, subject: Subject<T>): void {
    this.zone.run(() => subject.next(JSON.parse(msg.body) as T));
  }
}
