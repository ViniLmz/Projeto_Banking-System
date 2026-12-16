import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';

import { LoanRequest } from '../models/loan-request';
import { LoanResponse } from '../models/loan-response';
import { LoanUpdateRequest } from '../models/loan-update-request';

@Injectable({
  providedIn: 'root'
})
export class LoanService {

  private http = inject(HttpClient);

  private apiUrl = `${environment.apiUrl}/api/loans`;

  getLoans(): Observable<LoanResponse[]>{
    return this.http.get<LoanResponse[]>(this.apiUrl);
  }

  getById(id: number, request:LoanRequest): Observable<LoanResponse>{
    return this.http.get<LoanResponse>(`${this.apiUrl}/${id}`)
  }

 createLoan(request: LoanRequest): Observable<LoanResponse> {
  return this.http.post<LoanResponse>(this.apiUrl, request);
 }

 updateLoan(id: number, request: LoanUpdateRequest): Observable<LoanResponse> {
  return this.http.put<LoanResponse>(`${this.apiUrl}/${id}`, request);
}

deleteLoan(id: number): Observable<void> {
  return this.http.delete<void>(`${this.apiUrl}/${id}`);
}

approveLoan(id: number): Observable<LoanResponse> {
  return this.http.patch<LoanResponse>(`${this.apiUrl}/${id}/approve`, {});
}

rejectLoan(id: number): Observable<LoanResponse> {
  return this.http.patch<LoanResponse>(`${this.apiUrl}/${id}/reject`, {});
}

}
