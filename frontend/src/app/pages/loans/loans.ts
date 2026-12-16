
import { Component, inject, signal, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';

import { AccountService } from '../../services/accountService';
import { LoanService } from '../../services/loanService';

import { AuthService } from '../../services/authService';
import { LoanRequest } from '../../models/loan-request';
import { LoanResponse } from '../../models/loan-response';
import { AccountResponse } from '../../models/account-response';

@Component({
  imports: [FormsModule, DatePipe],
  selector: 'app-loans',
  styleUrl: './loans.css',
  templateUrl: './loans.html',
})
export class Loans implements OnInit {

  
  private loanService = inject(LoanService);
  private accountService = inject(AccountService);
  private authService = inject(AuthService);
  isAdmin = this.authService.isAdmin;
  loans = signal<LoanResponse[]>([]);
  accounts = signal<AccountResponse[]>([]);

  accountId = signal<number | null>(null);
  amount = signal<number | null>(null);
  installments = signal<number | null>(null);

  isLoadingLoans = signal<boolean>(true);
  isLoadingAccounts = signal<boolean>(true);
  isProcessing = signal<boolean>(false);

  errorMessage = signal<string>('');
  successMessage = signal<string>('');

  ngOnInit(): void {
    this.loadAccounts();
    this.loadLoans();
  }

  submitLoan(): void {

    this.errorMessage.set('');
    this.successMessage.set('');

    const accountId = this.accountId();
    const amount = this.amount();
    const installments = this.installments();

    if (
      accountId === null ||
      amount === null ||
      installments === null
    ) {
      this.errorMessage.set('Please fill in all fields.');
      return;
    }

    if (
      amount <= 0 ||
      installments <= 0
    ) {
      this.errorMessage.set('All values must be greater than zero.');
      return;
    }

    const request: LoanRequest = {
      accountId,
      amount,
      installments
    };

    this.isProcessing.set(true);

    this.loanService.createLoan(request).subscribe({

      next: (response) => {

        this.successMessage.set('Loan request created successfully!');

        this.loans.update(current => [...current, response]);

        this.amount.set(null);
        this.installments.set(null);

        this.isProcessing.set(false);
      },

      error: (error: HttpErrorResponse) => {

        this.errorMessage.set(
          error.error?.message ?? 'Failed to create loan request.'
        );

        this.isProcessing.set(false);

        console.error('Loan creation failed:', error);
      }

    });
  }

  approveLoan(id: number): void {

    this.errorMessage.set('');
    this.successMessage.set('');
    this.isProcessing.set(true);

    this.loanService.approveLoan(id).subscribe({
      next:(response) =>{
      
      this.loans.update(current => current.map(loan=> loan.id ===id? response: loan));
        this.successMessage.set('Loan approved successfully!');
        this.isProcessing.set(false);
      },
      error:(error:  HttpErrorResponse) =>{
        this.errorMessage.set(
          error.error?.message?? 'Failed to approved loan'
        );
        this.isProcessing.set(false);
         console.error('Loan approval failed:', error);
      }

    });
  }

  rejectLoan(id: number): void {

    this.errorMessage.set('');
    this.successMessage.set('');
    this.isProcessing.set(true);

    this.loanService.rejectLoan(id).subscribe({

      next: (response) => {

        this.loans.update(current =>
          current.map(loan => loan.id === id ? response : loan)
        );

        this.successMessage.set('Loan rejected successfully!');
        this.isProcessing.set(false);
      },

      error: (error: HttpErrorResponse) => {

        this.errorMessage.set(
          error.error?.message ?? 'Failed to reject loan.'
        );

        this.isProcessing.set(false);

        console.error('Loan rejection failed:', error);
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
          this.accountId.set(firstActiveAccount.id);
        }

        this.isLoadingAccounts.set(false);
      },

      error: (error: HttpErrorResponse) => {

        this.errorMessage.set(
          error.error?.message ?? 'Unable to load accounts.'
        );

        this.isLoadingAccounts.set(false);

        console.error('Failed to load accounts:', error);
      }

    });
  }

  private loadLoans(): void {

    this.loanService.getLoans().subscribe({

      next: (response) => {

        this.loans.set(response);
        this.isLoadingLoans.set(false);
      },

      error: (error: HttpErrorResponse) => {

        this.errorMessage.set(
          error.error?.message ?? 'Unable to load loans.'
        );

        this.isLoadingLoans.set(false);

        console.error('Failed to load loans:', error);
      }

    });
  }

}
