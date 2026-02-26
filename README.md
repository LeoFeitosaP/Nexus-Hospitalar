# 📦 Desafio Microsserviços - Sistema de Gestão Hospitalar

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=java&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Kong](https://img.shields.io/badge/Kong-0033C7?style=for-the-badge&logo=kong&logoColor=white)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-FF6600?style=for-the-badge&logo=rabbitmq&logoColor=white)

API de microsserviços desenvolvida em Java para gestão de pacientes, agendamentos, centros cirúrgicos, clínicas, consultas médicas e doenças. Integrada com autenticação via Keycloak, mensageria com RabbitMQ e monitoramento com Prometheus/Grafana.

## 📋 Sobre o Projeto

O **Sistema de Gestão Hospitalar** é uma arquitetura de microsserviços que permite gerenciar pacientes, agendamentos, procedimentos cirúrgicos, consultas médicas e doenças. O sistema possui autenticação segura com Keycloak, comunicação assíncrona via RabbitMQ e monitoramento em tempo real com Prometheus e Grafana.

### 🎯 Funcionalidades Principais

- ✅ **Autenticação e autorização**: Sistema de login com Keycloak e controle de acesso baseado em roles
- ✅ **Gestão de pacientes**: Cadastro e gerenciamento de pacientes
- ✅ **Agendamentos**: Sistema de agendamento de consultas e procedimentos
- ✅ **Centro cirúrgico**: Gerenciamento de procedimentos e marcações cirúrgicas
- ✅ **Clínica**: Gestão de médicos e consultas
- ✅ **Doenças**: Cadastro de doenças e sintomas associados
- ✅ **Mensageria**: Comunicação assíncrona entre serviços via RabbitMQ
- ✅ **API Gateway**: Roteamento e gerenciamento de APIs com Kong
- ✅ **Monitoramento**: Observabilidade com Prometheus e visualização com Grafana
- ✅ **Documentação**: Documentação da API via Swagger UI para cada serviço
- ✅ **Tratamento de erros**: Respostas padronizadas para erros comuns
- ✅ **Envio de emails**: Notificações por email para eventos importantes

## 🚀 Tecnologias Utilizadas

### Core
- **Java 21**
- **Spring Boot 4**
- **Spring Cloud**
- **Maven**

### Segurança
- **Keycloak** - Gerenciamento de identidade e acesso
- **Spring Security** - Controle de autenticação e autorização
- **OAuth2 Resource Server** - Validação de tokens JWT

### Banco de Dados
- **MySQL 8.0** - Armazenamento principal com persistência dos dados
- **JPA/Hibernate** - Mapeamento objeto-relacional

### Mensageria
- **RabbitMQ** - Comunicação assíncrona entre microsserviços
- **Spring AMQP** - Integração com RabbitMQ

### Infraestrutura
- **Kong** - API Gateway
- **Docker** - Containerização dos serviços

### Monitoramento
- **Prometheus** - Coleta de métricas
- **Grafana** - Visualização de dashboards

### Documentação
- **SpringDoc OpenAPI** - Geração de documentação Swagger

### Outros
- **OpenFeign** - Cliente HTTP declarativo para comunicação entre serviços
- **Resilience4j** - Circuit breaker e resiliência
- **Lombok** - Redução de código boilerplate
- **Spring Boot Actuator** - Endpoints de monitoramento
- **Spring Boot Mail** - Envio de emails

## 🏗️ Arquitetura do Sistema 
![Diagrama da arquitetura do sistema](docs/images/Diagrama.png)


## 📁 Estrutura do Projeto

```
desafio-microsservicos/
├── gateway/
│   ├── docker-compose.yml
│   ├── keycloak-config/
│   │   └── realm-export.json
│   └── kong/
│       └── kong.yml
├── observer/
│   ├── docker-compose.yml
│   ├── grafana/
│   │   ├── dashboards-json/
│   │   └── provisioning/
│   └── prometheus/
│       └── prometheus.yml
├── services/
│   ├── ms-agendamento/
│   │   ├── docker/
│   │   │   ├── docker-compose.yml
│   │   │   └── Dockerfile
│   │   ├── mysql/
│   │   │   └── mysql_data_agendamento/
│   │   ├── pom.xml
│   │   ├── src/
│   │   │   ├── main/
│   │   │   │   ├── java/com/desafio/ms_agendamento/
│   │   │   │   │   ├── controller/    # Controllers REST
│   │   │   │   │   ├── domain/        # Entidades e DTOs
│   │   │   │   │   │   ├── dto/
│   │   │   │   │   │   └── entity/
│   │   │   │   │   ├── infrastructure/ # Configurações
│   │   │   │   │   ├── mapper/        # Mapeadores
│   │   │   │   │   ├── repository/    # Repositórios JPA
│   │   │   │   │   └── service/       # Camada de serviços
│   │   │   │   └── resources/
│   │   │   └── test/
│   │   └── target/
│   ├── ms-centro-cirurgico/
│   │   └── ... (estrutura similar)
│   ├── ms-clinica/
│   │   └── ... (estrutura similar)
│   └── ms-doenca/
│       └── ... (estrutura similar)
└── rabbitMq/
    ├── docker-compose.yml
    ├── Dockerfile
    └── rabbitmq/
        └── data/
```

## 🔧 Configuração e Instalação

### Pré-requisitos
- Java 21 ou superior
- Maven 3.6+
- Docker


### Instalação

1. **Clone o repositório**
```bash
git clone git@git.gft.com:ldpe/desafio-microsservicos.git
cd desafio-microsservicos
```

2. **Inicie a infraestrutura**
```bash
# Rede hospital-network
docker network create hospital-network

# RabbitMQ
cd rabbitMq
docker-compose up -d

# Gateway (Kong + Keycloak)
cd ../gateway
docker-compose up -d

# Observer (Prometheus + Grafana)
cd ../observer
docker-compose up -d
```

3. **Para cada serviço, compile e execute**
```bash
cd services/ms-agendamento
mvn clean install
cd docker
docker-compose up -d

# Repita para ms-centro-cirurgico, ms-clinica, ms-doenca
```
A aplicação estará disponível através do Kong Gateway na porta 8000.

Login padrão do Keycloak:
- Usuário: `admin`
- Senha: `admin`

4. **Acesse o painel do Keycloak e crie um usuario com role de admin**
```
1 -> Acessar a porta localhost:8080 
2 -> Fazer login com as credenciais acima
3 -> Selecionar o realm "hospital-realm"
4 -> No painel lateral, clicar em "Users" -> "Add User"
5 -> Preencher os dados do usuario e salvar
6 -> Clicar na aba "Credentials" e definir uma senha para o usuario
7 -> Na aba "Role Mappings", atribuir a role "ROLE_ADMIN" ao usuario criado
```

5. **Insira a client secret nos serviços**
```
1 -> No Keycloak, vá para "Clients" e selecione "hospital-client"
2 -> Copie o "Client Secret"
3 -> Em cada serviço (ms-agendamento, ms-centro-cirurgico, ms-clinica, ms-doenca), abra o arquivo docker-compose.yml localizado na pasta docker
4 -> Cole o client secret na propriedade: KEYCLOAK_CLIENT_SECRET
```

6 ** Faça o import da collection do Postman**
```
1 -> Abra o Postman
2 -> Importe a collection localizada na pasta /docs
```

## 📚 Documentação da API

### Swagger UI
Acesse a documentação de cada serviço via Swagger UI:
- **MS Agendamento**: `http://localhost:8000/docs/agendamento/swagger-ui/index.html`
- **MS Centro Cirúrgico**: `http://localhost:8000/docs/centro-cirurgico/swagger-ui/index.html`
- **MS Clínica**: `http://localhost:8000/docs/clinica/swagger-ui/index.html`
- **MS Doença**: `http://localhost:8000/docs/doenca/swagger-ui/index.html`

## 🔒 Segurança

### Autenticação Keycloak
O sistema utiliza Keycloak para gerenciamento de identidade e acesso. Os tokens JWT são validados pelos serviços.

### Roles e Permissões
- Controle de acesso baseado em roles definidos no Keycloak
- Validação de propriedade de recursos
- Proteção de endpoints com `@PreAuthorize` ou `@AuthenticationPrincipal`

### Comunicação Segura
- Comunicação entre serviços via RabbitMQ ou HTTP com tokens JWT
- API Gateway Kong gerenciando acesso externo

## 🔄 Fluxo de Funcionamento

### 1. Autenticação
1. Usuário faz login via Keycloak
2. Recebe token JWT
3. Token é incluído em requisições para os serviços

### 2. Comunicação entre Serviços
1. Serviço A publica mensagem no RabbitMQ
2. Serviço B consome a mensagem e processa
3. Comunicação assíncrona garante desacoplamento

### 3. Monitoramento
1. Serviços expõem métricas via Actuator
2. Prometheus coleta métricas
3. Grafana visualiza dashboards em tempo real

## 🛠️ Tratamento de Erros

O sistema possui tratamento global de exceções com respostas padronizadas:

- **400 Bad Request**: Dados inválidos
- **401 Unauthorized**: Token inválido ou expirado
- **403 Forbidden**: Sem permissão para acessar o recurso
- **404 Not Found**: Recurso não encontrado
- **409 Conflict**: Conflito de dados

## 📊 Monitoramento

### Prometheus
Acesse em: `http://localhost:9090`

### Grafana
Acesse em: `http://localhost:8000/grafana`
- Usuário: `admin`
- Senha: `admin`

Dashboards disponíveis:
- JVM (Micrometer) - Monitoramento de serviços
- Monitoramento RabbitMQ