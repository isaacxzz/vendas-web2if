export interface Categoria { id: number; nome: string; descricao?: string; }
export type NovaCategoria = Omit<Categoria, 'id'>;
