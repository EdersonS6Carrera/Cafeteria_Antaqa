import { Injectable, computed, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { tap } from 'rxjs';
import { LoginResponse, Role } from './models';

const SESSION_KEY = 'antaqa-session';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly api = 'http://localhost:8080/api';
  private readonly sessionSignal = signal<LoginResponse | null>(this.readSession());
  readonly session = this.sessionSignal.asReadonly();
  readonly isLoggedIn = computed(() => Boolean(this.sessionSignal()?.token));

  constructor(private http: HttpClient, private router: Router) {}

  login(username: string, password: string) {
    return this.http.post<LoginResponse>(`${this.api}/auth/login`, { username, password }).pipe(
      tap((session) => {
        localStorage.setItem(SESSION_KEY, JSON.stringify(session));
        this.sessionSignal.set(session);
      })
    );
  }

  logout(): void {
    localStorage.removeItem(SESSION_KEY);
    this.sessionSignal.set(null);
    this.router.navigateByUrl('/login');
  }

  token(): string | null {
    return this.sessionSignal()?.token ?? null;
  }

  role(): Role | null {
    return this.sessionSignal()?.rol ?? null;
  }

  homeByRole(role: Role | null = this.role()): string {
    switch (role) {
      case 'ADMINISTRADOR': return '/admin/resumen';
      case 'MESERO': return '/mesero/atenciones';
      case 'COCINA': return '/cocina/comandas';
      case 'CAJERO': return '/cajero/cobros';
      default: return '/login';
    }
  }

  private readSession(): LoginResponse | null {
    const raw = localStorage.getItem(SESSION_KEY);
    if (!raw) return null;
    try {
      return JSON.parse(raw) as LoginResponse;
    } catch {
      localStorage.removeItem(SESSION_KEY);
      return null;
    }
  }
}
