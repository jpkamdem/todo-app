import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { API_URL } from '../config/api.config';
import { SessionService } from '../services/session';

// Spring rejects an expired token even on public routes, so never send it there.
const PUBLIC_ENDPOINTS = [`${API_URL}/auth/login`, `${API_URL}/auth/register`];

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const session = inject(SessionService);
  const router = inject(Router);

  const isProtectedApiRequest =
    request.url.startsWith(API_URL) && !PUBLIC_ENDPOINTS.includes(request.url);
  const token = session.token();

  const outgoingRequest =
    isProtectedApiRequest && token
      ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
      : request;

  return next(outgoingRequest).pipe(
    catchError((error: unknown) => {
      if (isProtectedApiRequest && error instanceof HttpErrorResponse && error.status === 401) {
        session.clear();
        void router.navigateByUrl('/auth');
      }
      return throwError(() => error);
    }),
  );
};