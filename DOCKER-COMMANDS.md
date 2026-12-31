# Docker commands

Run these commands in PowerShell from the project root with Docker Desktop running.

## Docker command basics

A Docker image is a template; a container is an instance of an image.

| Command | What it does | Example |
|---|---|---|
| `docker build` | Creates an image from a Dockerfile. | `docker build -t patient-service:latest .\patient-service` |
| `docker run` | Creates and starts a new container from an image. | `docker run --name kafka ... apache/kafka:latest` |
| `docker exec` | Runs a command inside an already running container. | `docker exec patient-service-db pg_isready -U admin -d db` |
| `docker start` | Starts an existing stopped container. | `docker start kafka` |
| `docker stop` | Stops a container without deleting it. | `docker stop kafka` |
| `docker ps` | Lists running containers; `docker ps -a` also lists stopped containers. | `docker ps -a` |
| `docker logs` | Displays a container's output. | `docker logs patient-service` |

The patient and billing images are built from this project's Dockerfiles.
The PostgreSQL and Kafka commands use `postgres:latest` and
`apache/kafka:latest`; Docker uses a local copy if available or pulls it if
missing. `docker start` reuses an existing container instead of creating one.

## Start existing containers

If the containers were already created in IntelliJ, start them without creating
new ones:

```powershell
docker start patient-service-db kafka billing-service patient-service
```

## Create containers manually

The following commands create containers named `patient-service-db`, `kafka`,
`billing-service`, and `patient-service`. Existing containers with those names
or processes using the same host ports will cause conflicts. Use the existing
containers instead, or choose different names and ports.

### 1. Create a network and build application images

Skip the network command if `internal` already exists.

```powershell
docker network create internal

docker build -t billing-service:latest .\billing-service
docker build -t patient-service:latest .\patient-service
```

### 2. Create PostgreSQL

The example password is for local development only. If using an existing data
directory, use the PostgreSQL major version that created it instead of relying
on `latest`. Do not delete the data directory if you want to retain its data.
PostgreSQL initialization variables apply only to a new data directory.

```powershell
docker run -d --name patient-service-db `
  --network internal `
  -e POSTGRES_DB=db `
  -e POSTGRES_USER=admin `
  -e POSTGRES_PASSWORD=admin `
  -p 5000:5432 `
  -v "${PWD}\db-volumes\patient-service-db:/var/lib/postgresql" `
  postgres:latest
```

Wait until PostgreSQL is ready before starting the patient service:

```powershell
docker exec patient-service-db pg_isready -U admin -d db
```

### 3. Create Kafka

Containers connect to `kafka:9092`; applications running on Windows connect to
`localhost:9094`. This example does not persist Kafka data after the container
is removed.

```powershell
docker run -d --name kafka `
  --network internal `
  -p 9094:9094 `
  -e KAFKA_NODE_ID=0 `
  -e KAFKA_PROCESS_ROLES=controller,broker `
  -e KAFKA_CONTROLLER_QUORUM_VOTERS=0@kafka:9093 `
  -e KAFKA_CONTROLLER_LISTENER_NAMES=CONTROLLER `
  -e KAFKA_INTER_BROKER_LISTENER_NAME=DOCKER_KAFKA `
  -e KAFKA_LISTENERS=DOCKER_KAFKA://:9092,CONTROLLER://:9093,EXTERNAL://:9094 `
  -e KAFKA_ADVERTISED_LISTENERS=DOCKER_KAFKA://kafka:9092,EXTERNAL://localhost:9094 `
  -e KAFKA_LISTENER_SECURITY_PROTOCOL_MAP=CONTROLLER:PLAINTEXT,DOCKER_KAFKA:PLAINTEXT,EXTERNAL:PLAINTEXT `
  -e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1 `
  -e KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR=1 `
  -e KAFKA_TRANSACTION_STATE_LOG_MIN_ISR=1 `
  -e KAFKA_GROUP_INITIAL_REBALANCE_DELAY_MS=0 `
  apache/kafka:latest
```

The replication and rebalance settings are required for this single-broker setup:

- `KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1` creates the internal
  `__consumer_offsets` topic with one replica instead of the default that Kafka
  expects in a multi-broker cluster.
- `KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR=1` gives the transaction-state
  log one replica in the one-broker cluster.
- `KAFKA_TRANSACTION_STATE_LOG_MIN_ISR=1` sets the minimum in-sync replicas for
  transaction-state writes to one.
- `KAFKA_GROUP_INITIAL_REBALANCE_DELAY_MS=0` removes the initial group
  rebalance delay for faster local consumer startup.

Without the offsets setting, an existing broker configuration can log
`INVALID_REPLICATION_FACTOR` when Kafka creates `__consumer_offsets` because it
requires more replicas than the one registered broker can provide. The settings
apply when the Kafka container starts; recreate the container if its environment
was not included when it was originally created.

### 4. Create billing service

```powershell
docker run -d --name billing-service `
  --network internal `
  -p 4001:4001 -p 8080:8080 `
  billing-service:latest
```

### 5. Create patient service

Use the database credentials and database name configured for PostgreSQL.

```powershell
docker run -d --name patient-service `
  --network internal `
  -p 4000:4000 `
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://patient-service-db:5432/db `
  -e SPRING_DATASOURCE_USERNAME=admin `
  -e SPRING_DATASOURCE_PASSWORD=admin `
  -e SPRING_JPA_HIBERNATE_DDL_AUTO=update `
  -e BILLING_SERVICE_ADDRESS=billing-service `
  -e BILLING_SERVICE_GRPC_PORT=8080 `
  -e SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:9092 `
  patient-service:latest
```

## Check and manage containers

```powershell
# Show running containers, or all containers including stopped ones.
docker ps
docker ps -a

# View logs.
docker logs patient-service-db
docker logs kafka
docker logs billing-service
docker logs patient-service

# Stop or restart existing containers.
docker stop patient-service billing-service kafka patient-service-db
docker start patient-service-db kafka billing-service patient-service
```

The patient API is available at `http://localhost:4000/api/v1/patients`.
PostgreSQL is available from the host at `localhost:5000`, billing gRPC at
`localhost:8080`, and Kafka at `localhost:9094`.
