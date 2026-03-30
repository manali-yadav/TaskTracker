import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { RegisterRequest, Role } from '../../shared/models/user.model';
import { SUCCESS_MESSAGES, ERROR_MESSAGES } from '../../shared/constants/app.constants';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.css'
})
export class Register {

  registerData: RegisterRequest = {
    name: '',
    email: '',
    password: '',
    role: Role.EMPLOYEE
  };

  roles = [Role.ADMIN, Role.EMPLOYEE];
  errorMessage: string = '';
  successMessage: string = '';
  loading: boolean = false;

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  onRegister() {
    this.errorMessage = '';
    this.successMessage = '';
    this.loading = true;

    this.authService.register(this.registerData).subscribe({
      next: () => {
        this.successMessage = SUCCESS_MESSAGES.REGISTER_SUCCESS;
        setTimeout(() => this.router.navigate(['/login']), 1500);
      },
      error: (err) => {
        this.errorMessage = err.error?.message || ERROR_MESSAGES.REGISTER_FAILED;
        this.loading = false;
      }
    });
  }
}
