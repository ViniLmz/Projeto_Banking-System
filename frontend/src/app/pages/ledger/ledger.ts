import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';

import { AccountService } from '../../services/accountService';
import { LedgerService } from '../../services/ledgerService';

import { AccountResponse } from '../../models/account-response';
import { LedgerEntryResponse } from '../../models/ledger-entry-response';

@Component({
  selector: 'app-ledger',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './ledger.html',
  styleUrl: './ledger.css',
})
export class Ledger implements OnInit {

  private accountService = inject(AccountService);
  private ledgerService = inject(LedgerService);

  accounts = signal<AccountResponse[]>([]);
  entries = signal<LedgerEntryResponse[]>([]);

  selectedAccountId = signal<number | null>(null);

  loading = signal(false);
  errorMessage = signal('');

  ngOnInit(): void {
    this.loadAccounts();
  }

  loadAccounts(): void {
    this.accountService.getAccounts().subscribe({
      next: (response) => {
        this.accounts.set(response);

        if (response.length > 0) {
          this.selectAccount(response[0].id);
        }
      },
      error: () => {
        this.errorMessage.set('Unable to load accounts.');
      }
    });
  }

  selectAccount(accountId: number): void {
    this.selectedAccountId.set(accountId);
    this.loadLedger(accountId);
  }

  loadLedger(accountId: number): void {
    this.loading.set(true);
    this.errorMessage.set('');
    this.entries.set([]);

    this.ledgerService.getByAccount(accountId).subscribe({
      next: (response) => {
        this.entries.set(response);
        this.loading.set(false);
      },
      error: () => {
        this.errorMessage.set('Unable to load ledger entries.');
        this.loading.set(false);
      }
    });
  }

  onAccountChange(event: Event): void {
    const accountId = Number((event.target as HTMLSelectElement).value);

    if (accountId) {
      this.selectAccount(accountId);
    }
  }

  get selectedAccount(): AccountResponse | undefined {
    return this.accounts().find(
      account => account.id === this.selectedAccountId()
    );
  }
}