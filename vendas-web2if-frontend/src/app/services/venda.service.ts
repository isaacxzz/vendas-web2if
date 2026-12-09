import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Venda, NovaVenda } from '../models/venda';
@Injectable({ providedIn: 'root' })
export class VendaService {
  private http = inject(HttpClient);
  private url = '/api/vendas';
  listar() { return this.http.get<Venda[]>(this.url); }
  criar(dados: NovaVenda) { return this.http.post<Venda>(this.url, dados); }
}
