import { Routes } from '@angular/router';
import { LoginComponent } from './components/login/login.component';
import { RecordsComponent } from './components/records/records.component';
import { authGuard } from './guards/auth.guard';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'records', component: RecordsComponent, canActivate: [authGuard] },
  { path: '', redirectTo: '/records', pathMatch: 'full' },
  { path: '**', redirectTo: '/records' }
];
