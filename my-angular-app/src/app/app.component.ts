import {
  Component,
  OnInit
} from '@angular/core';

import {
  Router,
  RouterOutlet,
  NavigationEnd
} from '@angular/router';

import {
  filter
} from 'rxjs';

import { NavbarComponent }
from './shared/components/navbar/navbar.component';

import { FooterComponent }
from './shared/components/footer/footer.component';

import { CookieBannerComponent }
from './shared/components/cookie-banner/cookie-banner.component';

import { AuthService }
from './core/services/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    RouterOutlet,
    NavbarComponent,
    FooterComponent,
    CookieBannerComponent
  ],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent
implements OnInit {

  isPublicPage = false;

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {

    this.authService
      .loadCurrentUser()
      .subscribe({
        error: () => {}
      });

    this.router.events
      .pipe(
        filter(
          event =>
            event instanceof NavigationEnd
        )
      )
      .subscribe(() => {

        const publicRoutes = [

          '/',
          '/about',
          '/support',
          '/news',
          '/login',
          '/register',
          '/forgot-password',
          '/change-password',
          '/reset-password',
          '/cart'

        ];

        this.isPublicPage =
          publicRoutes.includes(
            this.router.url.split('?')[0]
          );

      });

  }

}