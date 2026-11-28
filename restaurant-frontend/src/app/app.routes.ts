import { Routes } from '@angular/router';
import { DashboardPage } from './pages/dashboard.page';
import { ManagementPage } from './pages/management.page';
import { ReservationsPage } from './pages/reservations.page';
export const routes: Routes = [
 {path:'',redirectTo:'dashboard',pathMatch:'full'},
 {path:'dashboard',component:DashboardPage},
 {path:'menu-categories',component:ManagementPage,data:{kind:'categories'}},
 {path:'menu-items',component:ManagementPage,data:{kind:'items'}},
 {path:'dining-tables',component:ManagementPage,data:{kind:'tables'}},
 {path:'customers',component:ManagementPage,data:{kind:'customers'}},
 {path:'reservations',component:ReservationsPage},
 {path:'**',redirectTo:'dashboard'}
];
