import { Produto } from './produto';
export interface ItemVenda { id: number; produto: Produto; quantidade: number; precoUnitario: number; }
export interface Venda { id: number; dataVenda: string; valorTotal: number; status: string; itens: ItemVenda[]; }
export interface NovaVenda { status: string; itens: { produto: { id: number }; quantidade: number; precoUnitario: number }[]; }
