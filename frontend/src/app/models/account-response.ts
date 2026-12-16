
export interface AccountResponse {
  id: number;
  accountNumber: string;
  balance: number;
  accountType: string;
  status: string;
  customerId: number;
  appUserId: number | null;
}
