import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { map, Observable, switchMap, tap } from 'rxjs';
import { API_URL } from '../config/api.config';
import { LoginPayload, RegisterPayload, TokenResponse } from '../models/auth.model';
import { User } from '../models/user.model';
import { SessionService } from './session';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly session = inject(SessionService);

  login(payload: LoginPayload): Observable<void> {
    return this.http.post<TokenResponse>(`${API_URL}/auth/login`, payload).pipe(
      tap((response) => this.session.setToken(response.accessToken)),
      map((): void => undefined),
    );
  }

  /** Creates the account, then logs in right away. */
  register(payload: RegisterPayload): Observable<void> {
    return this.http
      .post<User>(`${API_URL}/auth/register`, payload)
      .pipe(switchMap(() => this.login({ email: payload.email, password: payload.password })));
  }

  logout(): void {
    this.session.clear();
  }
}
