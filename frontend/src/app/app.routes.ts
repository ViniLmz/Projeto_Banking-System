import { Routes } from '@angular/router';

import { Loans } from './pages/loans/loans';
import { Register } from './pages/register/register';
import { Login } from './pages/login/login';
import { Dashboard } from './pages/dashboard/dashboard';
import { Accounts } from './pages/accounts/accounts';
import { Transfers } from './pages/transfers/transfers';
import { MainLayout } from './layouts/main-layout/main-layout';
import { authGuard } from './guards/auth.guard';
import { AuditLogs } from './pages/audit-logs/audit-logs';
import { Ledger } from './pages/ledger/ledger';
import { Reconciliation } from './pages/reconciliation/reconciliation';


export const routes: Routes = [
  {
    path: 'register',
    component: Register,
  },
  {
    path: 'login',
    component: Login,
  },
  {
    path: '',
    redirectTo: 'register',
    pathMatch: 'full',
  },
  {
    path: '',
    component: MainLayout,
    canActivate: [authGuard],
    children: [
      {
        path: 'dashboard',
        component: Dashboard,
      },
      {
        path: 'accounts',
        component: Accounts,
      },
      {
        path: 'transfers',
        component: Transfers,
      },
      {
        path: 'loans',
        component: Loans,
      },
      {
        path: 'audit-logs',
        component: AuditLogs
      },
      {
        path: 'ledger',
        component: Ledger
      },
      {
        path: 'reconciliation',
        component: Reconciliation
      },
    ],
  },
];