
import { Component, inject, OnInit } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

import { AuthService } from '../../services/authService';

@Component({
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive
  ],
  selector: 'app-main-layout',
  styleUrl: './main-layout.css',
  templateUrl: './main-layout.html',
})
export class MainLayout implements OnInit {

  authService = inject(AuthService);

  private router = inject(Router);

  ngOnInit(): void {

    this.authService.getCurrentUser().subscribe({
      error: (error) => {
        console.error('Failed to load current user:', error);

        if (error.status === 401) {
          this.authService.logout();
          this.router.navigateByUrl('/login');
        }
      }
    });

  }

  logout(): void {
    this.authService.logout();
    this.router.navigateByUrl('/login');
  }

}
