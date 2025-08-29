# FADESP Pagamentos - Payment Processing System

A full-stack payment processing system built with Spring Boot, Angular, MySQL, and Apache Kafka.

## 🏗️ Architecture

This system consists of:

- **Backend API**: Spring Boot application with REST endpoints
- **Frontend**: Angular application with Material Design
- **Database**: MySQL for data persistence
- **Message Queue**: Apache Kafka for asynchronous processing
- **Containerization**: Docker and Docker Compose for easy deployment

## 🚀 Quick Start

### Prerequisites

- Docker and Docker Compose
- Java 17+ (for local development)
- Node.js 20+ (for frontend development)

### Running with Docker Compose

1. Clone the repository:
```bash
git clone <repository-url>
cd fadesp-pagamentos
```

2. Start all services:
```bash
docker-compose up --build
```

3. Access the applications:
   - **Frontend (Angular)**: http://localhost:4200
   - **Backend API**: http://localhost:8080
   - **API Documentation**: http://localhost:8080/swagger-ui.html

### Services

The application starts the following services:

| Service | Port | Description |
|---------|------|-------------|
| Frontend | 4200 | Angular application |
| Backend API | 8080 | Spring Boot REST API |
| MySQL Database | 3306 | Data persistence |
| Apache Kafka | 9092 | Message broker |
| Zookeeper | 2181 | Kafka coordination |

## 📋 API Endpoints

### Payments

- `GET /pagamentos` - List all payments
- `POST /pagamentos` - Create a new payment
- `PUT /pagamentos/status` - Update payment status
- `DELETE /pagamentos/{id}` - Deactivate a payment
- `POST /pagamentos/simular-processamento` - Simulate payment processing

### Request/Response Examples

**Create Payment:**
```json
POST /pagamentos
{
  "cpfCnpj": "12345678901",
  "metodoPagamento": "PIX",
  "valor": 100.50
}
```

**Response:**
```json
{
  "id": 1,
  "idPagamento": null,
  "cpfCnpj": "12345678901",
  "metodoPagamento": "PIX",
  "numeroCartao": null,
  "valor": 100.50,
  "status": "PENDENTE_PROCESSAMENTO",
  "ativo": true
}
```

## 🛠️ Development

### Backend (Spring Boot)

Located in `pagamentos-api/`:

- **Java 17**
- **Spring Boot 3.5.5**
- **Spring Data JPA**
- **Spring Kafka**
- **MySQL Connector**

### Frontend (Angular)

Located in `pagamentos-front/`:

- **Angular 17+**
- **Angular Material**
- **TypeScript**
- **Nginx (for production)**

### Database Schema

**Pagamento Table:**
- `id` - Primary key
- `idPagamento` - External payment ID
- `cpfCnpj` - Customer document
- `metodoPagamento` - Payment method (PIX, CARTAO_CREDITO, CARTAO_DEBITO, BOLETO)
- `numeroCartao` - Card number (for card payments)
- `valor` - Payment amount
- `status` - Payment status (PENDENTE_PROCESSAMENTO, PROCESSADO_SUCESSO, PROCESSADO_FALHA)
- `ativo` - Active flag

## 🔧 Configuration

### Environment Variables

The system uses the following environment variables (configured in docker-compose.yml):

**Database:**
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`

**Kafka:**
- `KAFKA_BOOTSTRAP_SERVERS`

### Important Configuration Files

- `docker-compose.yml` - Main orchestration file
- `pagamentos-api/src/main/resources/application.properties` - Spring Boot configuration
- `pagamentos-front/Dockerfile` - Frontend container build
- `pagamentos-api/Dockerfile` - Backend container build

## 🐛 Troubleshooting

### Common Issues

1. **Frontend shows nginx welcome page**
   - This is usually a browser cache issue
   - Try hard refresh (`Cmd+Shift+R` or `Ctrl+Shift+R`)
   - Or use an incognito window

2. **500 errors on POST requests**
   - Check if Kafka is properly connected
   - Verify `spring.kafka.bootstrap-servers=kafka:29092` in application.properties

3. **Database connection issues**
   - Ensure MySQL container is running
   - Check credentials in docker-compose.yml

### Logs

View logs for specific services:
```bash
docker-compose logs backend
docker-compose logs frontend
docker-compose logs kafka
docker-compose logs db
```

## 🚀 Production Deployment

For production deployment:

1. Update environment variables in `docker-compose.yml`
2. Configure proper database credentials
3. Set up SSL/TLS certificates
4. Configure proper Kafka cluster
5. Set up monitoring and logging

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## 📝 Notes

- The frontend source files may need to be reconstructed from the working Docker image
- Kafka topics are created automatically
- Database schema is managed by Hibernate DDL auto-update
- The system uses MySQL 8.0 with InnoDB engine

## 🔒 Security Considerations

- Update default database passwords
- Configure proper authentication for Kafka
- Implement API rate limiting
- Add input validation and sanitization
- Set up proper CORS policies

## 📄 License

[Add your license information here]
