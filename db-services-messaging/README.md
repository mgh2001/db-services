# Fraud Check Payment System

A microservices-based payment processing system [POC].

## Architecture

The system consists of three microservices and a shared library:

- **PPS Service** (Port 8080): Payment Processing Service - handles payment requests (REST JSON)
- **BS Service** (Port 8081): Broker Service - orchestrates communication between services (JMS JSON in, JMS XML out)
- **FCS Service** (Port 8082): Fraud Check Service - performs fraud validation (JMS XML)
- **Common Library**: Shared models, utilities, and configurations

### Communication Patterns

- External Client → PPS: REST (JSON)
- PPS → BS: JMS (JSON) via `jms:queue:pps.bs.queue`
- BS → FCS: JMS (XML) via `jms:queue:bs.fcs.queue`
- FCS → BS: JMS (XML) via `jms:queue:fcs.bs.queue`
- BS → PPS: JMS (JSON) via `jms:queue:bs.pps.queue`

### Services

1. **PPS (Payment Processing System)** - Port 8080
   - Receives payment requests from external clients via REST API
   - Validates payment data
   - Sends payments to BS via JMS (JSON)
   - Returns results to clients

2. **BS (Broker System)** - Port 8081
   - Receives payment requests from PPS via JMS (JSON)
   - Uses internal messaging to send payment to FCS via JMS (XML)
   - Receives fraud check results from FCS via JMS (XML)
   - Returns results to PPS via JMS (JSON)

3. **FCS (Fraud Check System)** - Port 8082
   - Receives payment requests from BS via JMS (XML)
   - Performs fraud analysis
   - Returns fraud check results to BS via JMS (XML)

## Project Structure

```
db-services-messaging/
├── common/                   # Shared library (standalone Maven artifact)
│   ├── pom.xml               # Standalone POM with all dependencies
│   └── src/main/java/        # Shared models, JAXB adapters, Camel configs
├── pps-service/              # Payment Processing Service (REST)
│   ├── pom.xml               # Depends on common library
│   └── src/main/java/        # PPS-specific code
├── bs-service/               # Broker Service (JMS)
│   ├── pom.xml               # Depends on common library
│   └── src/main/java/        # BS-specific code
├── fcs-service/              # Fraud Check Service (JMS)
│   ├── pom.xml               # Depends on common library
│   └── src/main/java/        # FCS-specific code
├── docker/                   # Docker configurations
│   ├── docker-compose.yml    # Full system orchestration
│   ├── Dockerfile.pps        # PPS service Dockerfile
│   ├── Dockerfile.bs         # BS service Dockerfile
│   └── Dockerfile.fcs        # FCS service Dockerfile
├── test-payment.sh           # Test script
└── README.md                 # This file
```

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.6+
- Docker & Docker Compose

### Build and Run

1. **Build the common library first:**
   ```bash
   cd common
   mvn clean install
   ```

2. **Run the entire system with Docker:**
   ```bash
   cd docker
   docker-compose up --build
   ```

3. **Test the system:**
   ```bash
   ./test-payment.sh
   ```

## Development

### Build Individual Services
```bash
# Build PPS Service
cd pps-service && mvn clean package

# Build BS Service  
cd bs-service && mvn clean package

# Build FCS Service
cd fcs-service && mvn clean package
```

### Run Services Locally
```bash
# Run PPS Service
cd pps-service && mvn spring-boot:run

# Run BS Service
cd bs-service && mvn spring-boot:run

# Run FCS Service
cd fcs-service && mvn spring-boot:run
```

## Benefits

### Independent Deployment
- Deploy services independently without affecting others
- Independent versioning and rollback capabilities
- Service-specific scaling and resource allocation

### Team Autonomy
- Different teams can work on different services
- Independent development cycles and testing strategies
- Technology choices per service

### Fault Isolation
- Issues in one service don't cascade to others
- Clear service boundaries
- Graceful degradation capabilities

## Testing

### Test Individual Services
```bash
cd pps-service && mvn test
cd bs-service && mvn test
cd fcs-service && mvn test
```

### Test Full System
```bash
cd docker
docker-compose up
./test-payment.sh
```

## Configuration

Each service can be configured independently through:
- Service-specific `application.yml` files

## Monitoring

### Health Checks
- PPS Service: `http://localhost:8080/actuator/health`
- BS Service: `http://localhost:8081/actuator/health`
- FCS Service: `http://localhost:8082/actuator/health`

### Metrics
- PPS Service: `http://localhost:8080/actuator/metrics`
- BS Service: `http://localhost:8081/actuator/metrics`
- FCS Service: `http://localhost:8082/actuator/metrics`

## Troubleshooting

### Common Issues

1. **Build Failures**
   - Ensure common library is built first: `cd common && mvn clean install`
   - Check Maven dependencies in each service

2. **Docker Build Issues**
   - Ensure all source code is available in build context
   - Check Dockerfile paths and context

3. **Runtime Issues**
   - Verify ActiveMQ connectivity
   - Check service logs: `docker-compose logs <service-name>`

### View Logs
```bash
# View all logs
docker-compose logs

# View specific service logs
docker-compose logs pps-service
docker-compose logs bs-service
docker-compose logs fcs-service
```

## Next Steps

To achieve full independence:

1. **Publish Common Library** to Maven Central or private repository
2. **Create separate repositories** for each microservice
3. **Set up CI/CD pipelines** for each service
4. **Publish Docker images** to container registry
