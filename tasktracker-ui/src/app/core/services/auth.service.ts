import { Injectable, PLATFORM_ID, Inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { isPlatformBrowser } from '@angular/common';
import { JwtResponse, LoginRequest, RegisterRequest } from '../../shared/models/user.model';
import { API_URLS } from '../../shared/constants/app.constants';
@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private baseUrl = API_URLS.AUTH_BASE;

  constructor(
    private http: HttpClient,
    @Inject(PLATFORM_ID) private platformId: Object
  ) {}

  private isBrowser(): boolean {
    return isPlatformBrowser(this.platformId);
  }

  register(request: RegisterRequest): Observable<string> {
    return this.http.post<string>(`${this.baseUrl}/register`, request,
      { responseType: 'text' as 'json' });
  }

  login(request: LoginRequest): Observable<JwtResponse> {
    return this.http.post<JwtResponse>(`${this.baseUrl}/login`, request);
  }

  saveToken(response: JwtResponse): void {
    if (this.isBrowser()) {
      localStorage.setItem('token', response.token);
      localStorage.setItem('name', response.name);
      localStorage.setItem('email', response.email);
      localStorage.setItem('role', response.role);
    }
  }

  getToken(): string | null {
    if (this.isBrowser()) {
      return localStorage.getItem('token');
    }
    return null;
  }

  getName(): string | null {
    if (this.isBrowser()) {
      return localStorage.getItem('name');
    }
    return null;
  }

  getRole(): string | null {
    if (this.isBrowser()) {
      return localStorage.getItem('role');
    }
    return null;
  }

  isLoggedIn(): boolean {
    return this.getToken() !== null;
  }

  isAdmin(): boolean {
    return this.getRole() === 'ADMIN';
  }

  logout(): void {
    if (this.isBrowser()) {
      localStorage.clear();
    }
  }
}
