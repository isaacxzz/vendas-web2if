import { Categoria } from './categoria';
export interface Produto { id: number; nome: string; descricao?: string; preco: number; estoque: number; ativo: boolean; categoria: Categoria; dataCadastro?: string; }
export interface NovoProduto { nome: string; descricao: string; preco: number; estoque: number; ativo: boolean; categoria: { id: number }; }
