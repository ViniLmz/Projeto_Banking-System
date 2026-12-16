
import { Component, inject, signal, OnInit, computed } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';

import { TransferService } from '../../services/transferService';
import { AccountService } from '../../services/accountService';

import { TransferRequest } from '../../models/transfer-request';
import { TransferResponse } from '../../models/transfer-response';
import { AccountResponse } from '../../models/account-response';

@Component({
  imports: [CurrencyPipe, DatePipe, FormsModule],
  selector: 'app-transfers',
  styleUrl: './transfers.css',
  templateUrl: './transfers.html',
})
export class Transfers implements OnInit {

  private transferService = inject(TransferService);
  private accountService = inject(AccountService);

  accounts = signal<AccountResponse[]>([]);

  activeAccounts = computed(() =>
    this.accounts().filter(account => account.status === 'ACTIVE')
  );

  transfers = signal<TransferResponse[]>([]);
  totalTransfers = computed(() => this.transfers().length);

  sourceAccountId = signal<number | null>(null);
  targetAccountId = signal<number | null>(null);
  amount = signal<number | null>(null);

  errorMessage = signal<string>('');
  successMessage = signal<string>('');

  isLoadingAccounts = signal<boolean>(true);
  isLoadingTransfers = signal<boolean>(true);
  isProcessing = signal<boolean>(false);

  ngOnInit(): void {
    this.loadAccounts();
    this.loadTransfers();
  }

  submitTransfer(): void {

    this.errorMessage.set('');
    this.successMessage.set('');

    const sourceId = this.sourceAccountId();
    const targetId = this.targetAccountId();
    const transferAmount = this.amount();

    if (sourceId === null || targetId === null || transferAmount === null) {
      this.errorMessage.set('Please fill in all fields.');
      return;
    }

    if (sourceId === targetId) {
      this.errorMessage.set('Source and destination accounts must be different.');
      return;
    }

    if (transferAmount <= 0) {
      this.errorMessage.set('Transfer amount must be greater than zero.');
      return;
    }

    const request: TransferRequest = {
      sourceAccountId: sourceId,
      targetAccountId: targetId,
      amount: transferAmount
    };

    const idempotencyKey = crypto.randomUUID();

    this.isProcessing.set(true);

    this.transferService.execute(request, idempotencyKey).subscribe({

      next: () => {

        this.successMessage.set('Transfer completed successfully!');

        this.loadTransfers();
        this.loadAccounts();

        this.targetAccountId.set(null);
        this.amount.set(null);

        this.isProcessing.set(false);
      },

      error: (error: HttpErrorResponse) => {

        this.errorMessage.set(
          error.error?.message ?? 'Transfer failed.'
        );

        this.isProcessing.set(false);

        console.error('Transfer failed:', error);
      }

    });
  }

  private loadAccounts(): void {

    this.accountService.getAccounts().subscribe({
      next: (response) => {

        this.accounts.set(response);

        const firstActiveAccount = response.find(
          account => account.status === 'ACTIVE'
        );

        if (firstActiveAccount) {
          this.sourceAccountId.set(firstActiveAccount.id);
        }

        this.isLoadingAccounts.set(false);
      },

      error: (error: HttpErrorResponse) => {
        this.errorMessage.set(
          error.error?.message ?? 'Unable to load accounts'
        );

        this.isLoadingAccounts.set(false);
        console.error('Failed to load accounts:', error);
      }
    });
  }

  private loadTransfers(): void {

    this.transferService.getTransfers().subscribe({
      next: (response) => {
        this.transfers.set(response);
        this.isLoadingTransfers.set(false);
      },

      error: (error: HttpErrorResponse) => {
        this.errorMessage.set(
          error.error?.message ?? 'Unable to load transfers'
        );

        this.isLoadingTransfers.set(false);
        console.error('Failed to load transfers:', error);
      }
    });
  }

}
