export interface RegistrationRequest {
  name: string;
  cpf: string;
  email: string;
  accountType: 'CHECKING' | 'SAVINGS';
  username: string;
  password: string;
}