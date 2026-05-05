import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';

import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive],
  templateUrl: './navbar.component.html',
  styleUrl: './navbar.component.scss',
})
export class NavbarComponent {
  constructor(
    public readonly authService: AuthService,
    private readonly router: Router,
  ) {}

  isVisible(): boolean {
    return this.authService.isAuthenticated() && !['/login', '/register'].includes(this.router.url);
  }

  logout(): void {
    this.authService.logout();
  }
}
