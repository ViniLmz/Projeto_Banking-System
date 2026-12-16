import { Component, inject, OnInit, signal, computed } from '@angular/core';
import { AccountService } from '../../services/accountService';
import { AccountResponse } from '../../models/account-response';
import { CurrencyPipe } from '@angular/common';

@Component({
  imports: [CurrencyPipe],
  selector: 'app-dashboard',
  styleUrl: './dashboard.css',
  templateUrl: './dashboard.html',
})
export class Dashboard implements OnInit {

  private accountService = inject(AccountService)
  
  accounts = signal<AccountResponse[]>([]);
  errorMessage = signal<string>('');
  isLoading = signal<boolean>(true);

  totalAccount = computed(()=> this.accounts().length);

  totalBalance = computed (()=> {
    const totalCents = this.accounts().reduce(
      (total, account) => total + Math.round(account.balance*100),0
    );
    return totalCents/100;
  })
  ngOnInit(): void {
     this.loadAccounts();
  }


  private loadAccounts(): void {
    this.accountService.getAccounts().subscribe({
      next:(response) => {
        this.accounts.set(response);
        this.isLoading.set(false);
      },
      error: (error) => {
        this.errorMessage.set(
          error.error?.message ?? 'Unable to load accounts'
        );
        this.isLoading.set(false);
        console.error('Failed to load content', error)
      }
    });
  }
}
