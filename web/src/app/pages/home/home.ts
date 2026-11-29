import { Component, inject, signal } from '@angular/core';
import { Router, RouterOutlet } from '@angular/router';
import { AuthService } from '../../services/auth';
import { SessionService } from '../../services/session';

@Component({
  imports: [RouterOutlet],
  selector: 'app-home',
  styleUrl: './home.css',
  templateUrl: './home.html',
})
export class Home {
  protected readonly session = inject(SessionService);
  protected readonly hasActivePage = signal(false);

  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  protected async logout(): Promise<void> {
    this.authService.logout();
    await this.router.navigateByUrl('/');
  }
}
