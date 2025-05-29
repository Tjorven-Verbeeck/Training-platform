import { ApplicationConfig, provideZoneChangeDetection } from '@angular/core';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { TranslateLoader, TranslateModule, TranslateService } from '@ngx-translate/core';
import { routes } from './app.routes';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { forkJoin, map, Observable, switchMap } from 'rxjs';
import { AuthInterceptor } from './auth/auth.interceptor'; 


export class MultiFileTranslateLoader implements TranslateLoader {
  constructor(private http: HttpClient, private files: string[]) {}

  getTranslation(lang: string): Observable<any> {
    return forkJoin(this.files.map(file => this.http.get(`/assets/i18n/${lang}/${file}.json`))).pipe(
      map(responses => responses.reduce((acc, data) => ({ ...acc, ...data }), {}))
    );
  }
}

export function HttpLoaderFactory(http: HttpClient) {
  return new MultiFileTranslateLoader(http, ['dashboard', 'training', 'module', 'component','login', 'skipper','certificate','exam','ticket']);
}

export const appConfig: ApplicationConfig = {
  providers: [
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideRouter(routes,withComponentInputBinding()),
    provideHttpClient(withInterceptors([AuthInterceptor])),
    TranslateModule.forRoot({
      loader: {
        provide: TranslateLoader,
        useFactory: HttpLoaderFactory,
        deps: [HttpClient]
      }
    }).providers || [],
    TranslateService
  ]
};
