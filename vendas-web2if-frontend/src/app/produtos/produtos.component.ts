import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin, finalize } from 'rxjs';
import { ButtonModule } from 'primeng/button';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { InputNumberModule } from 'primeng/inputnumber';
import { SelectModule } from 'primeng/select';
import { CheckboxModule } from 'primeng/checkbox';
import { MessageService, ConfirmationService } from 'primeng/api';
import { Categoria } from '../models/categoria';
import { Produto } from '../models/produto';
import { CategoriaService } from '../services/categoria.service';
import { ProdutoService } from '../services/produto.service';
import { mensagemErro } from '../services/erro';

@Component({ selector: 'app-produtos', standalone: true,
  imports: [CommonModule, FormsModule, ButtonModule, TableModule, TagModule, DialogModule, InputTextModule, TextareaModule, InputNumberModule, SelectModule, CheckboxModule],
  templateUrl: './produtos.component.html' })
export class ProdutosComponent implements OnInit {
  private produtosApi = inject(ProdutoService);
  private categoriasApi = inject(CategoriaService);
  private msg = inject(MessageService);
  private confirmar = inject(ConfirmationService);
  produtos: Produto[] = [];
  categorias: Categoria[] = [];
  carregando = false;
  salvando = false;
  salvandoCategoria = false;
  erro = '';
  filtro = '';
  modalProduto = false;
  modalCategoria = false;
  editando: number | null = null;
  form = this.formVazio();
  categoriaForm = { nome: '', descricao: '' };

  ngOnInit() { this.carregar(); }
  formVazio() { return { nome: '', descricao: '', preco: null as number | null, estoque: 0 as number | null, ativo: true, categoriaId: null as number | null }; }
  get filtrados() { const q = this.filtro.trim().toLowerCase(); return this.produtos.filter(p => (p.nome + ' ' + p.categoria.nome).toLowerCase().includes(q)); }
  get ativos() { return this.produtos.filter(p => p.ativo).length; }
  get semEstoque() { return this.produtos.filter(p => p.estoque === 0).length; }
  carregar() {
    this.carregando = true; this.erro = '';
    forkJoin({ produtos: this.produtosApi.listar(), categorias: this.categoriasApi.listar() }).pipe(finalize(() => this.carregando = false)).subscribe({
      next: r => { this.produtos = r.produtos; this.categorias = r.categorias; },
      error: e => { this.erro = mensagemErro(e, 'Erro ao carregar produtos e categorias.'); this.msg.add({ severity: 'error', summary: 'Erro', detail: this.erro }); }
    });
  }
  abrirProduto(p?: Produto) {
    this.editando = p?.id ?? null;
    this.form = p ? { nome: p.nome, descricao: p.descricao ?? '', preco: p.preco, estoque: p.estoque, ativo: p.ativo, categoriaId: p.categoria.id } : this.formVazio();
    this.modalProduto = true;
  }
  abrirCategoria() { this.categoriaForm = { nome: '', descricao: '' }; this.modalCategoria = true; }
  get produtoValido() {
    const f = this.form;
    return f.nome.trim().length >= 2 && f.nome.trim().length <= 150 && f.descricao.length <= 500 && f.preco !== null && Number.isFinite(f.preco) && f.preco >= 0.01 && f.preco <= 99999999.99 && f.estoque !== null && Number.isInteger(f.estoque) && f.estoque >= 0 && f.estoque <= 2147483647 && f.categoriaId !== null;
  }
  salvarProduto() {
    const f = this.form;
    if (!this.produtoValido || f.preco === null || f.estoque === null || f.categoriaId === null || this.salvando) return;
    const dados = { nome: f.nome.trim(), descricao: f.descricao.trim(), preco: f.preco, estoque: f.estoque, ativo: f.ativo, categoria: { id: f.categoriaId } };
    const req = this.editando === null ? this.produtosApi.criar(dados) : this.produtosApi.atualizar(this.editando, dados);
    this.salvando = true;
    req.pipe(finalize(() => this.salvando = false)).subscribe({ next: () => { this.modalProduto = false; this.msg.add({ severity: 'success', summary: 'Sucesso', detail: 'Produto salvo.' }); this.carregar(); }, error: e => this.msg.add({ severity: 'error', summary: 'Erro', detail: mensagemErro(e, 'Não foi possível salvar o produto.') }) });
  }
  get categoriaValida() { const f = this.categoriaForm; return f.nome.trim().length >= 2 && f.nome.trim().length <= 100 && f.descricao.length <= 255; }
  salvarCategoria() {
    if (!this.categoriaValida || this.salvandoCategoria) return;
    const nome = this.categoriaForm.nome.trim();
    if (this.categorias.some(c => c.nome.toLowerCase() === nome.toLowerCase())) { this.msg.add({ severity: 'warn', summary: 'Atenção', detail: 'Categoria já cadastrada.' }); return; }
    this.salvandoCategoria = true;
    this.categoriasApi.criar({ nome, descricao: this.categoriaForm.descricao.trim() }).pipe(finalize(() => this.salvandoCategoria = false)).subscribe({
      next: c => { this.categorias = [...this.categorias, c]; if (this.modalProduto) this.form.categoriaId = c.id; this.modalCategoria = false; this.msg.add({ severity: 'success', summary: 'Sucesso', detail: 'Categoria cadastrada.' }); },
      error: e => this.msg.add({ severity: 'error', summary: 'Erro', detail: mensagemErro(e, 'Não foi possível cadastrar a categoria.') })
    });
  }
  excluir(p: Produto) {
    this.confirmar.confirm({ header: 'Excluir produto', message: `Deseja excluir ${p.nome}?`, icon: 'pi pi-exclamation-triangle', acceptLabel: 'Excluir', rejectLabel: 'Cancelar', accept: () => {
      this.produtosApi.excluir(p.id).subscribe({ next: () => { this.msg.add({ severity: 'success', summary: 'Sucesso', detail: 'Produto excluído.' }); this.carregar(); }, error: e => this.msg.add({ severity: 'error', summary: 'Erro', detail: mensagemErro(e, 'Não foi possível excluir. Produtos vinculados a vendas devem ser desativados.') }) });
    }});
  }
}
