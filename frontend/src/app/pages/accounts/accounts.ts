import { Component, inject, signal, OnInit, computed } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../services/authService';
import { StatusRequest } from '../../models/status-request';

import { HttpErrorResponse } from '@angular/common/http';
import { AccountService } from '../../services/accountService';
import { AccountResponse } from '../../models/account-response';
import { AccountUpdateRequest } from '../../models/account-update-request';
import { AccountType } from '../../models/account-type';

@Component({
  imports: [CurrencyPipe, FormsModule],
  selector: 'app-accounts',
  styleUrl: './accounts.css',
  templateUrl: './accounts.html',
})
export class Accounts implements OnInit {

  
  private accountService = inject(AccountService);
  private authService = inject(AuthService);

  isAdmin = this.authService.isAdmin;

  accounts = signal<AccountResponse[]>([]);
  errorMessage = signal<string>('');
  successMessage = signal<string>('');
  isLoading = signal<boolean>(true);
  isProcessing = signal<boolean>(false);

  depositAmounts = signal<Record<number, number | null>>({});
  withdrawAmounts = signal<Record<number, number | null>>({});

  totalAccounts = computed(() => this.accounts().length);

  ngOnInit(): void {
    this.loadAccounts();
  }

  private loadAccounts(): void {
    this.accountService.getAccounts().subscribe({
      next: (response) => {
        this.accounts.set(response);
        this.isLoading.set(false);
      },
      error: (error) => {
        this.errorMessage.set(
          error.error?.message ?? 'Unable to load accounts'
        );

        this.isLoading.set(false);
        console.error('Failed to load accounts:', error);
      }
    });
  }

  setDepositAmount(accountId: number, amount: number | null): void {
    this.depositAmounts.update(values => ({
      ...values,
      [accountId]: amount
    }));
  }

  setWithdrawAmount(accountId: number, amount: number | null): void {
    this.withdrawAmounts.update(values => ({
      ...values,
      [accountId]: amount
    }));
  }

  deposit(accountId: number): void {

    const amount = this.depositAmounts()[accountId];

    if (amount == null || !Number.isFinite(amount) || amount <= 0) {
      this.errorMessage.set('Enter a valid deposit amount');
      return;
    }

    this.errorMessage.set('');
    this.successMessage.set('');
    this.isProcessing.set(true);

    this.accountService.deposit(accountId, { amount }).subscribe({
      next: (updatedAccount) => {
        this.updateAccount(updatedAccount);

        this.depositAmounts.update(values => ({
          ...values,
          [accountId]: null
        }));

        this.successMessage.set('Deposit completed successfully');
        this.isProcessing.set(false);
      },
      error: (error) => {
        this.errorMessage.set(
          error.error?.message ?? 'Unable to complete deposit'
        );

        this.isProcessing.set(false);
        console.error('Deposit failed:', error);
      }
    });
  }

  withdraw(accountId: number): void {

    const amount = this.withdrawAmounts()[accountId];

    if (amount == null || !Number.isFinite(amount) || amount <= 0) {
      this.errorMessage.set('Enter a valid withdrawal amount');
      return;
    }

    this.errorMessage.set('');
    this.successMessage.set('');
    this.isProcessing.set(true);

    this.accountService.withdraw(accountId, { amount }).subscribe({
      next: (updatedAccount) => {
        this.updateAccount(updatedAccount);

        this.withdrawAmounts.update(values => ({
          ...values,
          [accountId]: null
        }));

        this.successMessage.set('Withdrawal completed successfully');
        this.isProcessing.set(false);
      },
      error: (error) => {
        this.errorMessage.set(
          error.error?.message ?? 'Unable to complete withdrawal'
        );

        this.isProcessing.set(false);
        console.error('Withdrawal failed:', error);
      }
    });
  }

  toggleStatus(account: AccountResponse): void {

    const newStatus: StatusRequest['status'] =
      account.status === 'ACTIVE' ? 'BLOCKED' : 'ACTIVE';

    this.errorMessage.set('');
    this.successMessage.set('');
    this.isProcessing.set(true);

    this.accountService.updateStatus(account.id, {
      status: newStatus
    }).subscribe({
      next: (updatedAccount) => {

        this.updateAccount(updatedAccount);

        this.successMessage.set(
          newStatus === 'BLOCKED'
            ? 'Account blocked successfully'
            : 'Account unblocked successfully'
        );

        this.isProcessing.set(false);
      },

      error: (error) => {
        this.errorMessage.set(
          error.error?.message ?? 'Unable to update account status'
        );

        this.isProcessing.set(false);

        console.error('Account status update failed:', error);
      }
    }); 
  }

  toggleType(account: AccountResponse):void{
    const newType: AccountUpdateRequest['accountType'] =
    account.accountType === AccountType.CHECKING ?AccountType.SAVINGS: AccountType.CHECKING;

    this.errorMessage.set('');
    this.successMessage.set('');
    this.isProcessing.set(true);

    this.accountService.updateType(account.id,{ accountType: newType})
    .subscribe({
      next: (response) => {
        this.updateAccount(response);
        this.successMessage.set(newType=== AccountType.SAVINGS ? 
        'Account type is now Saving': 'Account type is now Cheking');
        this.isProcessing.set(false);
      },
      error: (error)=>{
        this.errorMessage.set(
          error.error?.message??'Unable to update account type'
        );
        this.isProcessing.set(false);
        console.error('Account type update failed', error)
      }
    })

  }
  
    deleteAccount(id: number): void {

      if (!confirm(`Are you sure you want to delete account ${id}?`)) {
    return;
}
    this.errorMessage.set('');
    this.successMessage.set('');
    this.isProcessing.set(true);

    this.accountService.deleteAccount(id).subscribe({

      next: () => {

        this.accounts.update(accounts =>
          accounts.filter(account => account.id !== id)
        );

        this.successMessage.set('Account deleted successfully');
        this.isProcessing.set(false);
      },

      error: (error: HttpErrorResponse) => {

        this.errorMessage.set(
          error.error?.message ?? 'Unable to delete account'
        );

        this.isProcessing.set(false);
        console.error('Account deletion failed:', error);
      }

    });
  }


  private updateAccount(updatedAccount: AccountResponse): void {
    this.accounts.update(accounts =>
      accounts.map(account =>
        account.id === updatedAccount.id ? updatedAccount : account
      )
    );
  }

}