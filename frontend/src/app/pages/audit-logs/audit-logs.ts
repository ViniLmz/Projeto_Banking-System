
import { Component, inject, signal, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';

import { AuditLogService } from '../../services/auditLogService';
import { AuditLog, AuditLogFilters } from '../../models/auditLog';

@Component({
  selector: 'app-audit-logs',
  imports: [FormsModule, DatePipe],
  templateUrl: './audit-logs.html',
  styleUrl: './audit-logs.css'
})
export class AuditLogs implements OnInit {

  private auditLogService = inject(AuditLogService);

  auditLogs = signal<AuditLog[]>([]);

  loading = signal(false);
  errorMessage = signal('');

  currentPage = signal(0);
  totalPages = signal(0);
  totalElements = signal(0);

  pageSize = 10;

  filterForm: AuditLogFilters = {
    actorId: null,
    action: '',
    resourceType: '',
    startDate: '',
    endDate: ''
  };

  activeFilters: AuditLogFilters = {};

  ngOnInit(): void {
    this.loadAuditLogs();
  }

  loadAuditLogs(filters: AuditLogFilters = this.activeFilters): void {

    this.loading.set(true);
    this.errorMessage.set('');

    this.auditLogService.getAuditLogs({
      ...filters,
      page: this.currentPage(),
      size: this.pageSize
    }).subscribe({

      next: (response) => {

        this.auditLogs.set(response.content);
        this.currentPage.set(response.number);
        this.totalPages.set(response.totalPages);
        this.totalElements.set(response.totalElements);

        this.loading.set(false);
      },

      error: (error) => {

        console.error('Error loading audit logs:', error);

        this.errorMessage.set(
          error.error?.message ?? 'Unable to load audit logs.'
        );

        this.loading.set(false);
      }
    });
  }

  applyFilters(): void {

    this.currentPage.set(0);

    this.activeFilters = { ...this.filterForm };

    this.loadAuditLogs();
  }

  clearFilters(): void {

    this.filterForm = {
      actorId: null,
      action: '',
      resourceType: '',
      startDate: '',
      endDate: ''
    };

    this.activeFilters = {};

    this.currentPage.set(0);

    this.loadAuditLogs();
  }

  previousPage(): void {

    if (this.currentPage() > 0) {

      this.currentPage.update(page => page - 1);

      this.loadAuditLogs();
    }
  }

  nextPage(): void {

    if (this.currentPage() < this.totalPages() - 1) {

      this.currentPage.update(page => page + 1);

      this.loadAuditLogs();
    }
  }
}
