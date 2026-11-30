import {
  Component,
  AfterViewInit
} from '@angular/core';

import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-homepage',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './homepage.component.html',
  styleUrl: './homepage.component.css'
})
export class HomepageComponent
implements AfterViewInit {

  ngAfterViewInit(): void {

    const observer =
      new IntersectionObserver(

        entries => {

          entries.forEach(entry => {

            if (entry.isIntersecting) {

              entry.target.classList.add(
                'reveal-visible'
              );

            }

          });

        },

        {
          threshold: 0.15
        }
      );

    document
      .querySelectorAll('.reveal')
      .forEach(element => {

        observer.observe(element);

      });

    window.addEventListener(
      'scroll',
      this.handleParallax
    );
  }

  private handleParallax = (): void => {

  const scrolled =
    window.scrollY;

  const heroImage =
    document.querySelector(
      '.hero-image'
    ) as HTMLElement;

  const dashboard =
    document.querySelector(
      '.hero-dashboard'
    ) as HTMLElement;

  const glow =
    document.querySelector(
      '.hero-glow'
    ) as HTMLElement;

  if (glow) {

    glow.style.transform =
      `translateY(${scrolled * -0.03}px)`;

  }

  if (heroImage) {

    heroImage.style.transform =
      `translateY(${scrolled * -0.08}px)`;

  }

  if (dashboard) {

    dashboard.style.transform =
      `translateY(${scrolled * -0.14}px)`;

  }

};


}