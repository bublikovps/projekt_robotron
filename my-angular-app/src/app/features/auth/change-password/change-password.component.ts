import { Component } from '@angular/core';

import { CommonModule } from '@angular/common';

import { FormsModule } from '@angular/forms';

import { Router } from '@angular/router';

import { AuthService }
from '../../../core/services/auth.service';

@Component({
  selector: 'app-change-password',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl:
    './change-password.component.html',
  styleUrls: [
    './change-password.component.css'
  ]
})
export class ChangePasswordComponent {

  model = {

    login: '',

    oldPassword: '',

    newPassword: ''

  };

  successMessage = '';

  errorMessage = '';

  constructor(

    private authService: AuthService,

    private router: Router

  ) {}

  ngOnInit(): void {

    const currentUser =
      this.authService.getCurrentUserValue();

    if (currentUser) {

      this.model.login =
        currentUser.login;

    }

  }

  changePassword(): void {

    this.successMessage = '';

    this.errorMessage = '';

    this.authService
      .changePassword(
        this.model
      )
      .subscribe({

        next: () => {

          this.successMessage =
            'Passwort erfolgreich geändert.';

          this.authService
            .loadCurrentUser()
            .subscribe({

              next: () => {

                setTimeout(() => {

                  this.router.navigate([
                    '/dashboard'
                  ]);

                }, 1500);

              }

            });

        },

        error: err => {

          this.errorMessage =
            err.error?.error ??
            'Passwortänderung fehlgeschlagen.';

        }

      });

  }

}