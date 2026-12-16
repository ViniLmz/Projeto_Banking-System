export interface TransferResponse {
  id: number;
  sourceAccountId: number;
  targetAccountId: number;
  amount: number;
  date: string;
  status: string;
}