import { HttpErrorResponse } from '@angular/common/http';
export function mensagemErro(erro: unknown, alternativa: string): string {
  if (erro instanceof HttpErrorResponse) {
    if (erro.status === 0 || erro.status === 502 || erro.status === 504) return 'Não foi possível conectar à API. Verifique o backend na porta 8085.';
    if (erro.error && typeof erro.error.message === 'string' && erro.error.message !== 'No message available') return erro.error.message;
  }
  return alternativa;
}
