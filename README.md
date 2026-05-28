# 📋 Order Service

Microsserviço responsável por receber e persistir pedidos, desenvolvido com **Java 21 + Spring Boot 3.2.3**. Faz parte de uma arquitetura de microsserviços e é chamado pelo `product-service` via **OpenFeign** após a validação de estoque.

---

## 🏗️ Arquitetura

```
product-service  ──── Feign + Circuit Breaker ────▶  order-service
                                                           │
                                                           ▼
                                                   H2 (dev) / PostgreSQL (prod)
```

O `order-service` é um serviço passivo — ele não chama outros serviços. Recebe a requisição do `product-service`, persiste o pedido e retorna a confirmação.

---

## 🚀 Tecnologias

| Tecnologia | Versão | Uso |
|---|---|---|
| Java | 21 | Linguagem principal |
| Spring Boot | 3.2.3 | Framework base |
| Spring Data JPA | - | Persistência |
| Spring Validation | - | Validação de entrada |
| Lombok | - | Redução de boilerplate |
| H2 | - | Banco em memória (dev) |
| PostgreSQL | - | Banco de produção |
| Docker | - | Containerização |
| Maven | - | Build e dependências |

---

## 📦 Funcionalidades

- Recebe e persiste pedidos criados pelo `product-service`
- Consulta de pedidos por ID
- Listagem de todos os pedidos
- Tratamento global de exceções com respostas padronizadas
- Status do pedido via enum (`CONFIRMED`, `PENDING`, `CANCELLED`)

---

## ⚙️ Como rodar localmente

### Pré-requisitos

- Java 21+
- Maven 3.8+
- Docker (opcional)

> O `order-service` pode rodar de forma independente — não depende de nenhum outro serviço.

### Sem Docker

```bash
# Clone o repositório
git clone https://github.com/MauroJRamos/order-service.git
cd order-service

# Rode a aplicação
./mvnw spring-boot:run
```

A aplicação sobe em `http://localhost:8081`

Console H2 disponível em `http://localhost:8081/h2-console`
- JDBC URL: `jdbc:h2:mem:orderdb`
- User: `sa` / Password: *(vazio)*

### Com Docker

```bash
docker build -t order-service .
docker run -p 8081:8081 order-service
```

---

## 🔗 Endpoints

### Pedidos

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/orders` | Cria um novo pedido |
| GET | `/orders` | Lista todos os pedidos |
| GET | `/orders/{id}` | Busca pedido por ID |

### Monitoramento

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/actuator/health` | Status da aplicação |

---

## 📁 Estrutura do projeto

```
src/
└── main/
    ├── java/com/example/orderservice/
    │   ├── controller/      # REST controllers
    │   ├── dto/             # DTOs de entrada e saída
    │   ├── exception/       # Exception handler global
    │   ├── model/           # Entidades JPA, Repository e OrderStatus (enum)
    │   └── service/         # Regras de negócio
    └── resources/
        └── application.yml
```

---

## 🔄 Fluxo de um pedido

```
product-service
  │
  ├── 1. Valida se produto existe
  ├── 2. Valida se há estoque suficiente
  ├── 3. Chama POST /orders no order-service via Feign
  │         │
  │         └── order-service persiste o pedido → retorna CONFIRMED
  │
  └── 4. Desconta estoque no product-service
```

Se o `order-service` estiver indisponível, o Circuit Breaker do `product-service` ativa o fallback e retorna `PENDING_ORDER_SERVICE_UNAVAILABLE` sem descontar o estoque.

---

## 🗺️ Roadmap

- [x] Setup inicial do microsserviço
- [x] Persistência de pedidos com JPA
- [x] Tratamento global de exceções
- [x] Integração com product-service via Feign
- [ ] Migração para PostgreSQL com Flyway
- [ ] Containerização com Docker Compose
- [ ] Esteira de CI/CD com GitHub Actions
- [ ] Deploy na nuvem

---

## 👨‍💻 Autor

**Mauro Ramos**  
[GitHub](https://github.com/MauroJRamos)
