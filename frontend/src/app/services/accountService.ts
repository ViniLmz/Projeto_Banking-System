import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';

import { AccountResponse } from '../models/account-response';
import { TransactionRequest } from '../models/transaction-request';
import { StatusRequest } from '../models/status-request';
import { AccountUpdateRequest } from '../models/account-update-request';

@Injectable({
  providedIn: 'root',
})
export class AccountService {

  private http = inject(HttpClient);

  private apiUrl = `${environment.apiUrl}/api/accounts`;

  getAccounts(): Observable<AccountResponse[]> {
    return this.http.get<AccountResponse[]>(this.apiUrl);
  }

  deposit(id: number, request: TransactionRequest): Observable<AccountResponse> {
    return this.http.post<AccountResponse>(
      `${this.apiUrl}/${id}/deposit`,
      request
    );
  }

  withdraw(id: number, request: TransactionRequest): Observable<AccountResponse> {
    return this.http.post<AccountResponse>(
      `${this.apiUrl}/${id}/withdraw`,
      request
    );
  }

 updateStatus(id: number, request: StatusRequest): Observable<AccountResponse> {
  return this.http.patch<AccountResponse>(
    `${this.apiUrl}/${id}/status`,
    request
  );
}

updateType(id:number, request: AccountUpdateRequest): Observable<AccountResponse> {
 return this.http.put<AccountResponse>(
  `${this.apiUrl}/${id}`,
  request
);
}

deleteAccount(id: number):Observable<void>{
  return this.http.delete<void>( `${this.apiUrl}/${id}`)
}

}