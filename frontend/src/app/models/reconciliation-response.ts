export interface ReconciliationResponse {
  accountId: number;
  openingBalance: number;
  totalCredits: number;
  totalDebits: number;
  expectedBalance: number;
  actualBalance: number;
  difference: number;
  status: 'RECONCILED' | 'DISCREPANCY';
}