import {
  Component,
  AfterViewInit,
  OnDestroy,
  Inject,
  PLATFORM_ID
} from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-homepage',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './homepage.component.html',
  styleUrl: './homepage.component.css'
})
export class HomepageComponent implements AfterViewInit, OnDestroy {
  private observer?: IntersectionObserver;

  constructor(@Inject(PLATFORM_ID) private platformId: Object) {}

  ngAfterViewInit(): void {
    if (!isPlatformBrowser(this.platformId)) {
      return;
    }

    this.observer = new IntersectionObserver(
      entries => {
        entries.forEach(entry => {
          if (entry.isIntersecting) {
            entry.target.classList.add('reveal-visible');
          }
        });
      },
      {
        threshold: 0.15
      }
    );

    document.querySelectorAll('.reveal').forEach(element => {
      this.observer?.observe(element);
    });

    window.addEventListener('scroll', this.handleParallax);
  }

  ngOnDestroy(): void {
    if (isPlatformBrowser(this.platformId)) {
      window.removeEventListener('scroll', this.handleParallax);
      this.observer?.disconnect();
    }
  }

  private handleParallax = (): void => {
    const scrolled = window.scrollY;

    const heroImage = document.querySelector('.hero-image') as HTMLElement;
    const dashboard = document.querySelector('.hero-dashboard') as HTMLElement;
    const glow = document.querySelector('.hero-glow') as HTMLElement;

    if (glow) {
      glow.style.transform = `translateY(${scrolled * -0.03}px)`;
    }

    if (heroImage) {
      heroImage.style.transform = `translateY(${scrolled * -0.08}px)`;
    }

    if (dashboard) {
      dashboard.style.transform = `translateY(${scrolled * -0.14}px)`;
    }
  };
}
