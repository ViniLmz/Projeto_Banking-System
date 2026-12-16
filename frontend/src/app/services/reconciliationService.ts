import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import { ReconciliationResponse } from '../models/reconciliation-response';

@Injectable({
  providedIn: 'root',
})
export class ReconciliationService {

  private http = inject(HttpClient);

  private apiUrl = `${environment.apiUrl}/api/reconciliation`;

  reconcile(accountId: number): Observable<ReconciliationResponse> {
    return this.http.get<ReconciliationResponse>(
      `${this.apiUrl}/${accountId}`
    );
  }
}