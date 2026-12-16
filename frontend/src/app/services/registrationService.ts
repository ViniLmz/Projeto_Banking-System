import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import { RegistrationRequest } from '../models/registration-request'
import { RegistrationResponse } from '../models/registration-response';

@Injectable({
  providedIn: 'root',
})
export class Registration {

  private http = inject(HttpClient);

  private apiUrl = `${environment.apiUrl}/api/register`;

  
  execute(request: RegistrationRequest): Observable<RegistrationResponse> {
    return this.http.post<RegistrationResponse>(this.apiUrl, request);
  }
}