# Desafio Full Stack - Sistema de Pagamentos

Este repositório contém a solução para o desafio de desenvolvimento de uma aplicação web completa para o recebimento e processamento de pagamentos.

## 📝 Descrição do Projeto

A aplicação consiste em uma API REST desenvolvida em Java com Spring Boot e um front-end em Angular. A comunicação entre os serviços é orquestrada utilizando Docker Compose, e a atualização de status de pagamentos é processada de forma assíncrona com Apache Kafka. O objetivo é fornecer uma interface intuitiva para a criação e visualização de pagamentos, com toda a lógica de negócio e persistência de dados a cargo do back-end.

## ✨ Tecnologias Utilizadas

O projeto foi construído utilizando as seguintes tecnologias:

**Back-end:**
* Java 17
* Spring Boot 3
* Spring Data JPA
* Spring for Apache Kafka
* Maven
* Banco de Dados MySQL (via Docker)
* Lombok
* SpringDoc OpenAPI (Swagger) para documentação da API

**Front-end:**
* Angular 20
* TypeScript
* Angular Material

**Infraestrutura e DevOps:**
* Docker
* Docker Compose
* Nginx (para servir o front-end)

## 🚀 Como Executar o Projeto

Para executar a aplicação, é necessário ter o **Docker** e o **Docker Compose** instalados na sua máquina.

**1. Clonar o Repositório**
```bash
git clone https://github.com/isabela-lima/teste-fadesp
```

**2. Navegar para a Raiz do Projeto**
```bash
cd teste-fadesp
```

**3. Subir os Contentores com Docker Compose**
Execute o seguinte comando na raiz do projeto (onde se encontra o ficheiro `docker-compose.yml`). Este comando irá construir as imagens do front-end e do back-end e iniciar todos os serviços necessários (incluindo a base de dados e o Kafka).

```bash
docker-compose up --build
```
O processo pode demorar alguns minutos na primeira execução, pois o Docker precisa de descarregar as imagens base e construir as aplicações.

## 🌐 Aceder à Aplicação

Após os contentores serem iniciados com sucesso, a aplicação estará disponível nos seguintes endereços:

* **Front-end (Aplicação Principal):**
    * [http://localhost:4200](http://localhost:4200)

* **Back-end (Documentação Swagger UI):**
    * [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

A documentação Swagger permite visualizar e testar todos os endpoints da API diretamente pelo navegador.

---
