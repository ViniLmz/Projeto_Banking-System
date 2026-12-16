
import { HttpClient, HttpHeaders } from "@angular/common/http";
import { inject, Injectable } from "@angular/core";
import { environment } from "../../environments/environment";

import { TransferRequest } from "../models/transfer-request";
import { TransferResponse } from "../models/transfer-response";
import { Observable } from "rxjs";

@Injectable({ providedIn: 'root' })
export class TransferService {

  private http = inject(HttpClient);
  private apiUrl = `${environment.apiUrl}/api/transfers`;

  execute(request: TransferRequest, idempotencyKey: string): Observable<TransferResponse> {

    const headers = new HttpHeaders({
      'Idempotency-Key': idempotencyKey
    });

    return this.http.post<TransferResponse>(
      this.apiUrl,
      request,
      { headers }
    );
  }

  getTransfers(): Observable<TransferResponse[]> {
    return this.http.get<TransferResponse[]>(this.apiUrl);
  }
}
