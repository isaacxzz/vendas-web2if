import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';
import { ButtonModule } from 'primeng/button';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { SelectModule } from 'primeng/select';
import { InputNumberModule } from 'primeng/inputnumber';
import { DialogModule } from 'primeng/dialog';
import { MessageService } from 'primeng/api';
import { Produto } from '../models/produto';
import { Venda } from '../models/venda';
import { ProdutoService } from '../services/produto.service';
import { VendaService } from '../services/venda.service';
import { mensagemErro } from '../services/erro';

interface LinhaCarrinho { produto: Produto; quantidade: number | null; }

@Component({ selector: 'app-vendas', standalone: true,
  imports: [CommonModule, FormsModule, ButtonModule, TableModule, TagModule, SelectModule, InputNumberModule, DialogModule],
  templateUrl: './vendas.component.html' })
export class VendasComponent implements OnInit {
  private produtosApi = inject(ProdutoService);
  private vendasApi = inject(VendaService);
  private msg = inject(MessageService);
  produtos: Produto[] = [];
  vendas: Venda[] = [];
  carrinho: LinhaCarrinho[] = [];
  produtoId: number | null = null;
  quantidade: number | null = 1;
  carregando = false;
  carregandoProdutos = false;
  salvando = false;
  erroProdutos = '';
  erroVendas = '';
  detalhes = false;
  vendaSelecionada: Venda | null = null;
  ngOnInit() { this.carregarProdutos(); this.carregarVendas(); }
  carregarProdutos() {
    this.carregandoProdutos = true; this.erroProdutos = '';
    this.produtosApi.listar().pipe(finalize(() => this.carregandoProdutos = false)).subscribe({ next: p => {
      this.produtos = p;
      // Atualiza o preço e o estoque dos itens após recarregar a API.
      this.carrinho = this.carrinho.flatMap(i => {
        const atual = p.find(prod => prod.id === i.produto.id && prod.ativo && prod.estoque > 0);
        return atual ? [{ ...i, produto: atual }] : [];
      });
    }, error: e => { this.erroProdutos = mensagemErro(e, 'Não foi possível carregar os produtos.'); this.msg.add({ severity: 'error', summary: 'Erro', detail: this.erroProdutos }); } });
  }
  carregarVendas() {
    this.carregando = true; this.erroVendas = '';
    this.vendasApi.listar().pipe(finalize(() => this.carregando = false)).subscribe({ next: v => this.vendas = [...v].sort((a,b) => b.id - a.id), error: e => { this.erroVendas = mensagemErro(e, 'Não foi possível carregar o histórico.'); this.msg.add({ severity: 'error', summary: 'Erro', detail: this.erroVendas }); } });
  }
  get disponiveis() { return this.produtos.filter(p => p.ativo && p.estoque > 0); }
  get selecionado() { return this.disponiveis.find(p => p.id === this.produtoId); }
  get saldo() { const p = this.selecionado; return p ? p.estoque - (this.carrinho.find(i => i.produto.id === p.id)?.quantidade ?? 0) : 0; }
  get podeAdicionar() { return !!this.selecionado && this.quantidade !== null && Number.isInteger(this.quantidade) && this.quantidade >= 1 && this.quantidade <= this.saldo && !this.salvando; }
  adicionar() {
    const p = this.selecionado; const q = this.quantidade;
    if (!p || q === null || !this.podeAdicionar) return;
    const item = this.carrinho.find(i => i.produto.id === p.id);
    if (item) item.quantidade = (item.quantidade ?? 0) + q; else this.carrinho = [...this.carrinho, { produto: p, quantidade: q }];
    this.produtoId = null; this.quantidade = 1;
  }
  remover(id: number) { this.carrinho = this.carrinho.filter(i => i.produto.id !== id); }
  limpar() { this.carrinho = []; this.produtoId = null; this.quantidade = 1; }
  subtotal(i: LinhaCarrinho) { return Math.round(i.produto.preco * 100) * (i.quantidade ?? 0) / 100; }
  get total() { return this.carrinho.reduce((s, i) => s + Math.round(i.produto.preco * 100) * (i.quantidade ?? 0), 0) / 100; }
  get unidades() { return this.carrinho.reduce((s, i) => s + (i.quantidade ?? 0), 0); }
  get podeFinalizar() { return this.carrinho.length > 0 && this.total <= 99999999.99 && this.carrinho.every(i => i.quantidade !== null && Number.isInteger(i.quantidade) && i.quantidade >= 1 && i.quantidade <= i.produto.estoque) && !this.salvando && !this.carregandoProdutos && !this.erroProdutos; }
  finalizar() {
    if (!this.podeFinalizar) return;
    this.salvando = true;
    this.vendasApi.criar({ status: 'FINALIZADA', itens: this.carrinho.map(i => ({ produto: { id: i.produto.id }, quantidade: i.quantidade!, precoUnitario: i.produto.preco })) }).pipe(finalize(() => this.salvando = false)).subscribe({
      next: v => { this.limpar(); this.msg.add({ severity: 'success', summary: 'Venda finalizada', detail: `Venda #${v.id} registrada com sucesso.` }); this.carregarProdutos(); this.carregarVendas(); },
      error: e => { this.msg.add({ severity: 'error', summary: 'Erro', detail: mensagemErro(e, 'Não foi possível finalizar a venda. Verifique o estoque e tente novamente.') }); if (e.status === 409) this.carregarProdutos(); }
    });
  }
  abrirDetalhes(v: Venda) { this.vendaSelecionada = v; this.detalhes = true; }
  severidade(status: string): 'success' | 'warn' | 'danger' | 'secondary' { return status === 'FINALIZADA' ? 'success' : status === 'ABERTA' ? 'warn' : status === 'CANCELADA' ? 'danger' : 'secondary'; }
}
