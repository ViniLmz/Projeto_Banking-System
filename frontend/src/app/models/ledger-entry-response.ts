export interface LedgerEntryResponse {
  id: number;
  accountId: number;
  accountNumber: string;
  transferId: number | null;
  type: 'CREDIT' | 'DEBIT';
  amount: number;
  createdAt: string;
}