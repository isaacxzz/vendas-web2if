import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { ToolbarModule } from 'primeng/toolbar';
import { ToastModule } from 'primeng/toast';
import { ConfirmDialogModule } from 'primeng/confirmdialog';

@Component({ selector: 'app-root', standalone: true,
  imports: [RouterLink, RouterLinkActive, RouterOutlet, ToolbarModule, ToastModule, ConfirmDialogModule],
  template: `
    <p-toast></p-toast><p-confirmdialog></p-confirmdialog>
    <header><p-toolbar>
      <ng-template #start><div class="brand"><span class="brand-icon"><i class="pi pi-shop"></i></span><div><strong>Vendas Web 2 IF</strong><small>Sistema de gestão de vendas</small></div></div></ng-template>
      <ng-template #end><nav><a routerLink="/produtos" routerLinkActive="active"><i class="pi pi-box"></i> Produtos</a><a routerLink="/vendas" routerLinkActive="active"><i class="pi pi-shopping-cart"></i> Vendas</a></nav></ng-template>
    </p-toolbar></header>
    <main><router-outlet></router-outlet></main>
    <footer>Programação Web II · Sistema de vendas</footer>`
})
export class AppComponent {}
