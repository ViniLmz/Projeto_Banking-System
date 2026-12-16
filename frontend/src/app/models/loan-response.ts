export interface LoanResponse {
  id: number;
  customerId: number;
  accountId: number;
  amount: number;
  interestRate: number;
  installments: number;
  status: string;
  createdAt: string;
}