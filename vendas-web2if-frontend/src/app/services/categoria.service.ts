import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Categoria, NovaCategoria } from '../models/categoria';
@Injectable({ providedIn: 'root' })
export class CategoriaService {
  private http = inject(HttpClient);
  private url = '/api/categorias';
  listar() { return this.http.get<Categoria[]>(this.url); }
  criar(dados: NovaCategoria) { return this.http.post<Categoria>(this.url, dados); }
}
