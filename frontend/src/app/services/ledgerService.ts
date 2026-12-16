import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import { LedgerEntryResponse } from '../models/ledger-entry-response';

@Injectable({
  providedIn: 'root',
})
export class LedgerService {

  private http = inject(HttpClient);

  private apiUrl = `${environment.apiUrl}/api/ledger`;

  getByAccount(accountId: number): Observable<LedgerEntryResponse[]> {
    return this.http.get<LedgerEntryResponse[]>(
      `${this.apiUrl}/accounts/${accountId}`
    );
  }
}