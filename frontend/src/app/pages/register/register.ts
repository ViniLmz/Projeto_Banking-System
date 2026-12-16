import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AccountType } from '../../models/account-type';
import { Registration } from '../../services/registrationService';
import { RegistrationRequest } from '../../models/registration-request';
import { RouterLink } from '@angular/router';

@Component({
  imports: [FormsModule, RouterLink],
  selector: 'app-register',
  styleUrl: './register.css',
  templateUrl: './register.html',
})
export class Register {

  private registrationService = inject(Registration);

  formData = {
    name: '',
    cpf: '',
    email: '',
    accountType: AccountType.CHECKING,
    username: '',
    password: '',
  };

  successMessage = signal<string>('');
  errorMessage = signal<string>('');

  register(): void {
    this.successMessage.set('');
    this.errorMessage.set('');

    const request: RegistrationRequest = this.formData;

    this.registrationService.execute(request).subscribe({
      next: (response) => {
        this.successMessage.set(response.message);
        console.log('Registration successful:', response);
      },
      error: (error) => {
        this.errorMessage.set(
          error.error?.message ?? 'Registration failed'
        );

        console.error('Registration failed:', error);
      }
    });
  }
}