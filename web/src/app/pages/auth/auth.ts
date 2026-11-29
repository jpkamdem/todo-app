import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { firstValueFrom, Observable } from 'rxjs';
import { AuthService } from '../../services/auth';
import { extractErrorMessage } from '../../utils/http-error';
import { EMAIL_PATTERN, notBlank } from '../../validators/form-validators';

type AuthMode = 'login' | 'register';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-auth',
  styleUrl: './auth.css',
  templateUrl: './auth.html',
})

export class Auth {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly mode = signal<AuthMode>('login');
  protected readonly submitting = signal(false);
  protected readonly errorMessage = signal<string | null>(null);

  protected readonly loginForm = new FormGroup({
    email: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern(EMAIL_PATTERN)],
    }),
    password: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
  });

  protected readonly registerForm = new FormGroup({
    name: new FormControl('', {
      nonNullable: true,
      validators: [notBlank, Validators.maxLength(75)],
    }),
    email: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern(EMAIL_PATTERN)],
    }),
    password: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.minLength(8)],
    }),
  });

  protected toggleMode(): void {
    this.mode.update((mode) => (mode === 'login' ? 'register' : 'login'));
    this.errorMessage.set(null);
  }

  protected async submitLogin(): Promise<void> {
    if (this.loginForm.invalid) {
      return;
    }
    await this.authenticate(() => this.authService.login(this.loginForm.getRawValue()));
  }

  protected async submitRegister(): Promise<void> {
    if (this.registerForm.invalid) {
      return;
    }
    const { name, email, password } = this.registerForm.getRawValue();
    await this.authenticate(() =>
      this.authService.register({ name: name.trim(), email: email.trim(), password }),
    );
  }

  private async authenticate(request: () => Observable<void>): Promise<void> {
    this.submitting.set(true);
    this.errorMessage.set(null);
    try {
      await firstValueFrom(request());
      await this.router.navigateByUrl('/tasks');
    } catch (error) {
      this.errorMessage.set(extractErrorMessage(error));
    } finally {
      this.submitting.set(false);
    }
  }
}
