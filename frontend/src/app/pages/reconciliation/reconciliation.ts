import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';

import { AccountService } from '../../services/accountService';
import { ReconciliationService } from '../../services/reconciliationService';

import { AccountResponse } from '../../models/account-response';
import { ReconciliationResponse } from '../../models/reconciliation-response';

@Component({
  selector: 'app-reconciliation',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './reconciliation.html',
  styleUrl: './reconciliation.css',
})
export class Reconciliation implements OnInit {

  private accountService = inject(AccountService);
  private reconciliationService = inject(ReconciliationService);

  accounts = signal<AccountResponse[]>([]);

  selectedAccountId = signal<number | null>(null);

  result = signal<ReconciliationResponse | null>(null);

  loadingAccounts = signal(false);
  reconciling = signal(false);

  errorMessage = signal('');

  ngOnInit(): void {
    this.loadAccounts();
  }

  loadAccounts(): void {
    this.loadingAccounts.set(true);
    this.errorMessage.set('');

    this.accountService.getAccounts().subscribe({
      next: (response) => {
        this.accounts.set(response);
        this.loadingAccounts.set(false);
      },
      error: () => {
        this.errorMessage.set('Unable to load accounts.');
        this.loadingAccounts.set(false);
      }
    });
  }

  onAccountChange(event: Event): void {
    const accountId = Number(
      (event.target as HTMLSelectElement).value
    );

    this.selectedAccountId.set(accountId || null);

    // Clear previous reconciliation result
    this.result.set(null);
    this.errorMessage.set('');
  }

  runReconciliation(): void {
    const accountId = this.selectedAccountId();

    if (!accountId || this.reconciling()) {
      return;
    }

    this.reconciling.set(true);
    this.errorMessage.set('');
    this.result.set(null);

    this.reconciliationService.reconcile(accountId).subscribe({
      next: (response) => {
        this.result.set(response);
        this.reconciling.set(false);
      },
      error: (error) => {
        this.errorMessage.set(
          error.error?.message ?? 'Unable to execute reconciliation.'
        );

        this.reconciling.set(false);
      }
    });
  }

  get selectedAccount(): AccountResponse | undefined {
    return this.accounts().find(
      account => account.id === this.selectedAccountId()
    );
  }
}