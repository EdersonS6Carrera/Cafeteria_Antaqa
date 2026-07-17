import { Routes } from '@angular/router';
import { authGuard, roleGuard } from './core/auth.guard';
import { LoginComponent } from './features/login/login.component';
import { ShellComponent } from './layout/shell.component';
import { AdminSummaryComponent } from './features/admin/admin-summary.component';
import { AdminStaffComponent } from './features/admin/admin-staff.component';
import { AdminTablesComponent } from './features/admin/admin-tables.component';
import { AdminProductsComponent } from './features/admin/admin-products.component';
import { AdminReportsComponent } from './features/admin/admin-reports.component';
import { WaiterComponent } from './features/waiter/waiter.component';
import { WaiterHistoryComponent } from './features/waiter/waiter-history.component';
import { KitchenComponent } from './features/kitchen/kitchen.component';
import { KitchenCompletedComponent } from './features/kitchen/kitchen-completed.component';
import { CashierComponent } from './features/cashier/cashier.component';
import { CashierHistoryComponent } from './features/cashier/cashier-history.component';
import { ProfileComponent } from './features/profile/profile.component';
import { WaiterDeliveriesComponent } from './features/waiter/waiter-deliveries.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  {
    path: '',
    component: ShellComponent,
    canActivate: [authGuard],
    children: [
      { path: 'admin/resumen', component: AdminSummaryComponent, canActivate: [roleGuard], data: { roles: ['ADMINISTRADOR'] } },
      { path: 'admin/personal', component: AdminStaffComponent, canActivate: [roleGuard], data: { roles: ['ADMINISTRADOR'] } },
      { path: 'admin/mesas', component: AdminTablesComponent, canActivate: [roleGuard], data: { roles: ['ADMINISTRADOR'] } },
      { path: 'admin/productos', component: AdminProductsComponent, canActivate: [roleGuard], data: { roles: ['ADMINISTRADOR'] } },
      { path: 'admin/reportes', component: AdminReportsComponent, canActivate: [roleGuard], data: { roles: ['ADMINISTRADOR'] } },
      { path: 'admin', pathMatch: 'full', redirectTo: 'admin/resumen' },
      { path: 'mesero/atenciones', component: WaiterComponent, canActivate: [roleGuard], data: { roles: ['MESERO', 'ADMINISTRADOR'] } },
      { path: 'mesero/entregas', component: WaiterDeliveriesComponent, canActivate: [roleGuard], data: { roles: ['MESERO', 'ADMINISTRADOR'] } },
      { path: 'mesero/historial', component: WaiterHistoryComponent, canActivate: [roleGuard], data: { roles: ['MESERO', 'ADMINISTRADOR'] } },
      { path: 'mesero', pathMatch: 'full', redirectTo: 'mesero/atenciones' },
      { path: 'cocina/comandas', component: KitchenComponent, canActivate: [roleGuard], data: { roles: ['COCINA', 'ADMINISTRADOR'] } },
      { path: 'cocina/completadas', component: KitchenCompletedComponent, canActivate: [roleGuard], data: { roles: ['COCINA', 'ADMINISTRADOR'] } },
      { path: 'cocina', pathMatch: 'full', redirectTo: 'cocina/comandas' },
      { path: 'cajero/cobros', component: CashierComponent, canActivate: [roleGuard], data: { roles: ['CAJERO', 'ADMINISTRADOR'] } },
      { path: 'cajero/historial', component: CashierHistoryComponent, canActivate: [roleGuard], data: { roles: ['CAJERO', 'ADMINISTRADOR'] } },
      { path: 'cajero', pathMatch: 'full', redirectTo: 'cajero/cobros' },
      { path: 'perfil', component: ProfileComponent },
      { path: '', pathMatch: 'full', redirectTo: 'admin/resumen' }
    ]
  },
  { path: '**', redirectTo: 'login' }
];
