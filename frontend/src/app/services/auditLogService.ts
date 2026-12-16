
import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import { AuditLog, AuditLogFilters } from '../models/auditLog';
import { PageResponse } from '../models/pageResponse';

@Injectable({
  providedIn: 'root'
})
export class AuditLogService {

  private http = inject(HttpClient);

  private apiUrl = `${environment.apiUrl}/api/audit-logs`;

  getAuditLogs(filters: AuditLogFilters): Observable<PageResponse<AuditLog>> {

    let params = new HttpParams()
      .set('page', filters.page ?? 0)
      .set('size', filters.size ?? 10);

    if (filters.actorId != null) {
      params = params.set('actorId', filters.actorId);
    }

    if (filters.action) {
      params = params.set('action', filters.action);
    }

    if (filters.resourceType) {
      params = params.set('resourceType', filters.resourceType);
    }

    if (filters.startDate) {
      params = params.set('startDate', filters.startDate);
    }

    if (filters.endDate) {
      params = params.set('endDate', filters.endDate);
    }

    return this.http.get<PageResponse<AuditLog>>(
      this.apiUrl,
      { params }
    );
  }
}
