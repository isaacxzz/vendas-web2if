# Frontend — Vendas Web 2 IF

Aplicação Angular 19.2 com PrimeNG 19.1.4, componentes standalone, interfaces TypeScript e serviços HttpClient.

## Execução

Com o backend disponível em `http://localhost:8085`, execute nesta pasta:

```powershell
npm ci
npm start
```

Alternativa: `npm install`. Abra <http://localhost:4200>. O script `start` utiliza o proxy `proxy.conf.json` para encaminhar as requisições `/api`.

Para a compilação de produção: `npm run build`.

## Organização

| Diretório | Responsabilidade |
| --- | --- |
| `src/app/models` | Interfaces de categoria, produto e venda |
| `src/app/services` | Serviços HTTP e tratamento de erros |
| `src/app/produtos` | Gerenciamento de produtos e categorias |
| `src/app/vendas` | Carrinho e histórico de vendas |

Em 08/12/2026, a instalação e a execução do servidor de desenvolvimento foram verificadas no laboratório com Node.js 24.13.0 e npm 11.6.2. Node.js 22 LTS é a versão recomendada para o Angular 19.2.

Consulte o [README principal](../README.md) para configuração do PostgreSQL, backend e roteiro de teste.
