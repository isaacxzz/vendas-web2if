import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Produto, NovoProduto } from '../models/produto';
@Injectable({ providedIn: 'root' })
export class ProdutoService {
  private http = inject(HttpClient);
  private url = '/api/produtos';
  listar() { return this.http.get<Produto[]>(this.url); }
  criar(dados: NovoProduto) { return this.http.post<Produto>(this.url, dados); }
  atualizar(id: number, dados: NovoProduto) { return this.http.put<Produto>(`${this.url}/${id}`, dados); }
  excluir(id: number) { return this.http.delete<void>(`${this.url}/${id}`); }
}
