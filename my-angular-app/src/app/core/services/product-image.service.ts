import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class ProductImageService {

  getImage(
    imageUrl: string | null | undefined,
    categoryName: string | null | undefined
  ): string {

    if (
      imageUrl &&
      imageUrl.trim()
    ) {

      return imageUrl;

    }

    const category =
      categoryName
        ?.toLowerCase() ?? '';

    if (
      category.includes('software')
    ) {

      return 'assets/catalog/software-placeholder.jpg';

    }

    if (
      category.includes('monitor')
    ) {

      return 'assets/catalog/monitor-placeholder.jpg';

    }

    if (
      category.includes('laptop')
    ) {

      return 'assets/catalog/laptop-placeholder.jpg';

    }

    if (
      category.includes('netz')
    ) {

      return 'assets/catalog/network-placeholder.jpg';

    }

    return 'assets/catalog/default-placeholder.jpg';

  }

}