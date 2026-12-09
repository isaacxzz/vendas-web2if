import { bootstrapApplication } from '@angular/platform-browser';
import { registerLocaleData } from '@angular/common';
import localePt from '@angular/common/locales/pt';
import { LOCALE_ID } from '@angular/core';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { provideAnimationsAsync } from '@angular/platform-browser/animations/async';
import { providePrimeNG } from 'primeng/config';
import Aura from '@primeng/themes/aura';
import { MessageService, ConfirmationService } from 'primeng/api';
import { AppComponent } from './app/app.component';
import { ProdutosComponent } from './app/produtos/produtos.component';
import { VendasComponent } from './app/vendas/vendas.component';

registerLocaleData(localePt);
bootstrapApplication(AppComponent, { providers: [
  provideHttpClient(), provideAnimationsAsync(),
  providePrimeNG({ theme: { preset: Aura, options: { darkModeSelector: false } } }),
  { provide: LOCALE_ID, useValue: 'pt-BR' }, MessageService, ConfirmationService,
  provideRouter([
    { path: 'produtos', component: ProdutosComponent },
    { path: 'vendas', component: VendasComponent },
    { path: '', redirectTo: 'produtos', pathMatch: 'full' },
    { path: '**', redirectTo: 'produtos' }
  ])
]}).catch(console.error);
