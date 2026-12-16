
export interface AuditLog {
  id: number;
  actorId: number;
  actorUsername: string;
  action: string;
  resourceType: string;
  resourceId: string;
  description: string;
  createdAt: string;
}

export interface AuditLogFilters {
  actorId?: number | null;
  action?: string;
  resourceType?: string;
  startDate?: string;
  endDate?: string;
  page?: number;
  size?: number;
}
