# 🛒 Vendas Web 2 IF

![Angular](https://img.shields.io/badge/Angular-19.2-DD0031?logo=angular)
![PrimeNG](https://img.shields.io/badge/PrimeNG-19.1.4-7C3AED)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.2-6DB33F?logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-4169E1?logo=postgresql)

Sistema acadêmico de gerenciamento de produtos e vendas, desenvolvido para a disciplina de **Programação Web II — IFTM**. O frontend em Angular e PrimeNG consome a API REST fornecida na atividade, com adaptações para integração e controle de estoque.

## Funcionalidades

- Cadastro e listagem de categorias.
- Cadastro, pesquisa, edição e exclusão de produtos.
- Controle de preço, estoque e situação do produto.
- Carrinho de compras com quantidade, subtotais e total calculados automaticamente.
- Finalização de vendas, baixa de estoque e histórico com detalhes.
- Validação de formulários e notificações de sucesso e erro.

Não há autenticação na interface, conforme o enunciado. Produtos vinculados a vendas devem ser desativados em vez de excluídos. Cancelamento e estorno de vendas não fazem parte do fluxo implementado.

## Arquitetura

```mermaid
flowchart LR
    A[Angular + PrimeNG :4200] -->|HTTP / proxy API| B[Spring Boot :8085]
    B -->|JPA / JDBC| C[(PostgreSQL :5432)]
```

| Camada | Tecnologias |
| --- | --- |
| Frontend | Angular 19.2, TypeScript, PrimeNG 19.1.4, PrimeIcons |
| Backend | Java, Spring Boot 4.1.2, Spring Data JPA, Maven Wrapper |
| Banco | PostgreSQL, Hibernate, Flyway |

## Estrutura do projeto

```text
vendas-web2if/
├── banco/                         # Script de criação do banco
├── vendas-web2if-backend/           # API REST e migrações
└── vendas-web2if-frontend/
    └── src/app/
        ├── models/                # Interfaces TypeScript
        ├── services/              # Integração HTTP
        ├── produtos/              # Produtos e categorias
        └── vendas/                # Carrinho e histórico
```

## Como executar (Windows)

### 1. Pré-requisitos

- Java JDK 17 ou superior (execução verificada com JDK 25.0.2).
- Node.js 22 LTS recomendado para Angular 19.2. A execução no laboratório também funcionou com Node.js 24.13.0 e npm 11.6.2.
- PostgreSQL e pgAdmin (ambiente testado: PostgreSQL 18.1).
- Internet para a instalação inicial das dependências.

Não é necessário instalar Maven ou Angular CLI globalmente.

### 2. Banco de dados

No pgAdmin, crie um banco chamado `vendas_web_2_0_ef`, com proprietário `postgres`, ou utilize o script [banco/criar-banco.sql](banco/criar-banco.sql) conectado ao banco padrão `postgres`, caso ainda não exista. O Flyway cria automaticamente as tabelas na primeira execução.

### 3. Backend

Na raiz do repositório, abra o PowerShell:

```powershell
cd vendas-web2if-backend
Copy-Item .env.example .env
notepad .env
```

Configure o arquivo `.env`:

```properties
DB_HOST=localhost
DB_PORT=5432
DB_NAME=vendas_web_2_0_ef
DB_USER=postgres
DB_PASS=SUBSTITUA_PELA_SUA_SENHA
PORT=8085
```

Substitua a senha pelo valor do seu PostgreSQL. Nunca publique o `.env`.

```powershell
.\mvnw.cmd spring-boot:run
```

Mantenha o terminal aberto. A API estará disponível em <http://localhost:8085/api/produtos>.

### 4. Frontend

Em outro terminal, partindo da raiz do repositório:

```powershell
cd vendas-web2if-frontend
npm ci
npm start
```

Também é possível instalar com `npm install`. O comando `npm start` executa `ng serve --proxy-config proxy.conf.json`, encaminhando `/api` para o backend.

Acesse **<http://localhost:4200>**.

Para gerar a compilação de produção, utilize `npm run build`.

## Endpoints utilizados

| Método | Endpoint | Operação |
| --- | --- | --- |
| GET / POST | `/api/categorias` | Listar e cadastrar categorias |
| GET / POST | `/api/produtos` | Listar e cadastrar produtos |
| PUT / DELETE | `/api/produtos/{id}` | Editar ou excluir produtos |
| GET / POST | `/api/vendas` | Consultar histórico e finalizar vendas |

## Ajustes no backend fornecido

- Configuração local por variáveis de ambiente e suporte à origem Angular no CORS.
- Carregamento dos itens no histórico de vendas.
- Validação de quantidade, preço, produto ativo e estoque disponível.
- Baixa transacional de estoque na criação de uma venda finalizada.

A estrutura original das entidades e a migração inicial foram preservadas. Os endpoints legados de edição e exclusão de vendas não realizam estorno e não devem ser utilizados para gerir estoque.

## Validação

Em 08/12/2026, no laboratório do IFTM, foram confirmadas a instalação das dependências npm, a compilação do frontend com `npm start`, a inicialização do Spring Boot, a conexão com PostgreSQL e a aplicação da migração Flyway. O funcionamento das operações principais pela interface foi verificado manualmente. Não se trata de uma suíte de testes automatizados nem de validação de produção.

### Roteiro de teste manual

1. Cadastrar a categoria Informática.
2. Cadastrar Mouse Gamer (R$ 149,90, estoque 25) e Teclado Mecânico (R$ 250,00, estoque 15).
3. Adicionar 2 mouses e 1 teclado ao carrinho e verificar o total de R$ 549,80.
4. Finalizar a venda e conferir os itens no histórico.
5. Conferir estoque de 23 mouses e 14 teclados e recarregar a página para verificar persistência.

## Autor

**Isaac Nunes** — Análise e Desenvolvimento de Sistemas · IFTM

## Demonstração do sistema

### Listagem de produtos
![Listagem de produtos](docs/screenshots/produtos.png)

### Cadastro de produtos
![Cadastro de produtos](docs/screenshots/cadastro-produto.png)

### Cadastro de categorias
![Cadastro de categorias](docs/screenshots/categorias.png)

### Carrinho de vendas
![Carrinho de vendas](docs/screenshots/carrinho.png)

### Histórico de vendas
![Histórico de vendas](docs/screenshots/historico.png)

