import { HttpClient } from '@angular/common/http';
import { inject, Injectable, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../config/api.config';
import { UpdateProfilePayload, User } from '../models/user.model';

@Injectable({ providedIn: 'root' })
export class ProfileService {
  private readonly http = inject(HttpClient);
  private readonly profileUrl = `${API_URL}/auth/me`;

  getProfile(): Observable<User> {
    return this.http.get<User>(this.profileUrl);
  }

  updateProfile(payload: UpdateProfilePayload): Observable<User> {
    return this.http.put<User>(this.profileUrl, payload);
  }

  deleteAccount(): Observable<void> {
    return this.http.delete<void>(this.profileUrl);
  }
}
