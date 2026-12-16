import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import { AuthService } from '../../services/authService';
import { LoginRequest } from '../../models/login-request';


@Component({
  imports: [FormsModule],
  selector: 'app-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
})
export class Login{
  private router = inject(Router);
  private authService = inject (AuthService);

  formData = {
    username: '',
    password: '',
  };

  errorMessage = signal<string>('')

  login():void{      
  this.errorMessage.set('');

  const request: LoginRequest= this.formData;
  
  this.authService.login(request).subscribe({
      next:() => {
        this.router.navigateByUrl("/dashboard");
      },
      error:(error) => {
        this.errorMessage.set(error.error?.message??'Login failed');
        console.error('Login failed:', error);
      }
    })
  }
  
}




