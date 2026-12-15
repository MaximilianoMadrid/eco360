# ♻️ Eco360 — Gestión de pedidos e inventario de materiales reciclados

![Angular](https://img.shields.io/badge/Angular-19-DD0031?logo=angular)
![Java](https://img.shields.io/badge/Java-17-ED8B00)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.1-6DB33F?logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-4169E1?logo=postgresql)
![Kafka](https://img.shields.io/badge/Apache%20Kafka-Streaming-231F20?logo=apachekafka)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-AMQP-FF6600?logo=rabbitmq)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker)
![AWS](https://img.shields.io/badge/AWS-Cloud-FF9900)
![Estado](https://img.shields.io/badge/Estado-EFT%20Finalizada-success)

## 📖 Descripción del proyecto

Eco360 es una aplicación web orientada a la gestión y logística de retiro de materiales reciclados, permitiendo administrar pedidos, controlar inventarios y mantener la trazabilidad de las operaciones realizadas dentro del sistema.

El proyecto implementa una arquitectura basada en microservicios, utilizando Angular para el frontend, Spring Boot para el backend, Amazon Cognito para la autenticación y autorización, Amazon API Gateway para centralizar el acceso a los servicios, RabbitMQ para la mensajería asíncrona y Apache Kafka para el streaming de eventos.

La versión final incorpora el despliegue de cuatro microservicios en Amazon EC2, persistencia mediante PostgreSQL en Amazon RDS y clústeres multinodo de RabbitMQ y Apache Kafka.

**Contexto académico:** Proyecto desarrollado para la asignatura Desarrollo Cloud Native I (DSY1107), Duoc UC.

**Evaluación:** Evaluación Final Transversal (EFT).

**Rama de desarrollo:** `feature/examen-final`.

---

## 📑 Contenido

- [Funcionalidades](#funcionalidades)
- [Tecnologías](#tecnologías)
- [Evolución del proyecto](#evolución-del-proyecto)
- [Arquitectura](#arquitectura)
- [Estructura del repositorio](#estructura-del-repositorio)
- [Requisitos](#requisitos)
- [Ejecución local](#ejecución-local)
- [Infraestructura AWS](#infraestructura-aws)
- [Persistencia de datos](#persistencia-de-datos)
- [Seguridad y autenticación](#seguridad-y-autenticación)
- [API REST](#api-rest)
- [RabbitMQ](#rabbitmq)
- [Administración RabbitMQ](#administración-rabbitmq)
- [Apache Kafka](#apache-kafka)
- [Administración Kafka](#administración-kafka)
- [Consumer Groups](#consumer-groups)
- [Gestión de errores](#gestión-de-errores)
- [Coexistencia RabbitMQ y Kafka](#coexistencia-rabbitmq-y-kafka)
- [Pruebas de rendimiento](#pruebas-de-rendimiento)
- [Pruebas de integración](#pruebas-de-integración)
- [Solución de problemas](#solución-de-problemas)
- [Limitaciones actuales](#limitaciones-actuales)
- [Mejoras futuras](#mejoras-futuras)

---

## Funcionalidades

### 📦 Gestión de pedidos

- Creación y consulta de pedidos.
- Filtrado de pedidos por estado.
- Actualización de estados mediante transiciones validadas.
- Cancelación de pedidos.
- Reserva automática de stock.
- Liberación de stock al cancelar pedidos.
- Eliminación de pedidos cancelados o despachados.
- Publicación automática de mensajes RabbitMQ.
- Publicación de eventos Kafka asociados al ciclo de vida del pedido.

### 🗃️ Gestión de inventario

- Creación, consulta, actualización y eliminación de materiales.
- Administración de cantidades disponibles.
- Administración de unidades de medida.
- Validación de disponibilidad de stock.
- Reserva y liberación de materiales.
- Publicación de eventos asociados a modificaciones del inventario.

### 🔐 Seguridad

- Autenticación mediante Amazon Cognito.
- Integración de AWS Amplify con Angular.
- OAuth 2.0 y OpenID Connect.
- Authorization Code Grant con PKCE.
- Validación de JWT mediante Amazon API Gateway y Spring Security.
- Autorización mediante scopes personalizados.
- Protección de endpoints administrativos.
- Configuración CORS para el frontend.
- Gestión de credenciales mediante variables de entorno.
- Acceso administrativo remoto mediante túneles SSH.

### 📨 Mensajería y streaming

- Clúster RabbitMQ de tres nodos.
- Publicación y consumo de mensajes RabbitMQ.
- Confirmaciones ACK y NACK.
- Dead Letter Queues (DLQ).
- Administración de colas, exchanges y bindings.
- Clúster Kafka de tres brokers.
- Tres nodos ZooKeeper.
- Tópicos operativos con tres particiones y tres réplicas.
- Publicación y consumo de eventos Kafka.
- Eventos estructurados mediante DTO y JSON.
- Productores idempotentes.
- Consumer Groups independientes.
- Procesamiento concurrente.
- Control de offsets y lag.
- Reintentos automáticos.
- Dead Letter Topics (DLT).
- Administración de tópicos mediante API REST.
- Monitoreo mediante Kafka UI y RabbitMQ Management.

### ☁️ Infraestructura cloud

- Despliegue de cuatro microservicios en Amazon EC2.
- Centralización de endpoints mediante Amazon API Gateway.
- Persistencia mediante PostgreSQL en Amazon RDS.
- Despliegue de nueve contenedores de mensajería mediante Docker Compose.
- Configuración independiente para entornos locales y AWS.

---

## Tecnologías

| Capa | Tecnologías |
|---|---|
| Frontend | Angular 19, TypeScript, HTML, CSS |
| Autenticación frontend | AWS Amplify 6 |
| Backend | Java 17, Spring Boot 4.1.1 |
| API REST | Spring Web MVC |
| Persistencia | Spring Data JPA, H2, PostgreSQL |
| Seguridad | Spring Security, OAuth 2.0, JWT, PKCE |
| Identidad | Amazon Cognito |
| API Manager | Amazon API Gateway |
| Infraestructura | Amazon EC2 |
| Base de datos cloud | Amazon RDS |
| Mensajería | RabbitMQ, Spring AMQP |
| Streaming | Apache Kafka, Spring Kafka |
| Coordinación Kafka | Apache ZooKeeper |
| Administración Kafka | Kafka AdminClient |
| Monitoreo | Kafka UI, RabbitMQ Management |
| Contenedores | Docker, Docker Compose |
| Herramientas | Maven, npm, Git, GitHub, Postman |

---

## Evolución del proyecto

Eco360 fue desarrollado de manera incremental, incorporando nuevas tecnologías y funcionalidades durante las diferentes evaluaciones de la asignatura.

| Componente | Versión anterior | Versión final EFT |
|---|---|---|
| Backend | Microservicios locales | Cuatro microservicios en EC2 |
| Base de datos | H2 | PostgreSQL en RDS |
| RabbitMQ | Un nodo | Tres nodos |
| Kafka | Dos brokers | Tres brokers |
| ZooKeeper | Un nodo | Tres nodos |
| Particiones Kafka | Dos | Tres |
| Replicación Kafka | Dos | Tres |
| Consumer Groups | Dos consumidores por grupo | Tres consumidores por grupo |
| Autenticación | Amazon Cognito | Amazon Cognito |
| Acceso a servicios | Local o AWS | API Gateway para entorno AWS |
| Administración | APIs REST locales | APIs REST desplegadas en EC2 |
| Frontend | Angular local | Angular integrado con servicios AWS |

H2 continúa disponible como alternativa para el desarrollo y las pruebas locales.

### Ramas de desarrollo

| Rama | Propósito |
|---|---|
| `main` | Rama principal |
| `feature/rabbitmq-ep3` | Implementación de RabbitMQ |
| `feature/kafka-ep5` | Implementación inicial de Apache Kafka |
| `feature/examen-final` | Integración final y despliegue AWS |

---

## Arquitectura

### Arquitectura final de Eco360

```mermaid
flowchart TD
    U["Usuario"] --> A["Frontend Angular :4200"]

    A <-->|OAuth 2.0 / OIDC / PKCE| C["Amazon Cognito"]
    A -->|HTTPS + JWT| G["Amazon API Gateway"]
    C -.->|Validacion de identidad y scopes| G

    subgraph EC2["Amazon EC2 - t3.medium"]

        P["ms-pedidos :8888"]
        I["ms-inventario :8889"]
        RA["ms-rabbit-admin :8890"]
        KA["ms-kafka-admin :8891"]

        P <-->|Reserva y liberacion REST| I

        subgraph R["Cluster RabbitMQ"]
            R1["RabbitMQ 1"]
            R2["RabbitMQ 2"]
            R3["RabbitMQ 3"]

            R1 --- R2
            R2 --- R3
            R1 --- R3

            Q["3 colas principales"]
            DQ["3 Dead Letter Queues"]

            R1 --> Q
            Q -.-> DQ
        end

        subgraph K["Cluster Apache Kafka"]

            subgraph Z["ZooKeeper Ensemble"]
                Z1["ZooKeeper 1"]
                Z2["ZooKeeper 2"]
                Z3["ZooKeeper 3"]
            end

            B1["Broker 1"]
            B2["Broker 2"]
            B3["Broker 3"]

            Z -.-> B1
            Z -.-> B2
            Z -.-> B3

            B1 <-->|Replicacion| B2
            B2 <-->|Replicacion| B3
            B1 <-->|Replicacion| B3

            KP["Topic Pedidos"]
            KI["Topic Inventario"]
            DLT["Dead Letter Topics"]

            B1 --- KP
            B2 --- KI
            B3 --- DLT
        end

        P -->|Mensajeria AMQP| R1
        Q -->|Consumo| P

        P -->|Eventos de pedidos| KP
        KP --> I

        I -->|Eventos de inventario| KI
        KI --> P

        P -.-> DLT
        I -.-> DLT

        RA --> R1
        KA --> K
    end

    G --> P
    G --> I

    subgraph RDS["Amazon RDS - PostgreSQL"]
        DBP[("pedidosdb")]
        DBI[("inventariodb")]
    end

    P --> DBP
    I --> DBI

    UI["Kafka UI local"] -.->|Tuneles SSH| K
    RM["RabbitMQ Management"] -.->|Tunel SSH| R1
    PM["Postman administrativo"] -.->|SSH + JWT| RA
    PM -.->|SSH + JWT| KA
```

### Responsabilidades de los microservicios

| Microservicio | Puerto | Responsabilidad |
|---|---:|---|
| ms-pedidos | 8888 | Gestión de pedidos y coordinación del inventario |
| ms-inventario | 8889 | Gestión de materiales y disponibilidad de stock |
| ms-rabbit-admin | 8890 | Administración de colas, exchanges y bindings |
| ms-kafka-admin | 8891 | Administración de tópicos, particiones, configuraciones y Consumer Groups |

### Flujo de creación de un pedido

```mermaid
sequenceDiagram
    actor U as Usuario
    participant A as Angular
    participant G as API Gateway
    participant P as ms-pedidos
    participant I as ms-inventario
    participant D as PostgreSQL RDS
    participant K as Kafka
    participant R as RabbitMQ

    U->>A: Crear pedido
    A->>G: POST /api/pedidos + JWT
    G->>G: Validar token y scope
    G->>P: Solicitud autorizada
    P->>I: Solicitar reserva de stock
    I->>D: Actualizar inventario
    I-->>K: STOCK_RESERVADO
    I-->>P: Reserva exitosa
    P->>D: Guardar pedido
    P-->>R: PEDIDO_CREADO
    P-->>K: PEDIDO_CREADO
    P-->>G: HTTP 201 Created
    G-->>A: HTTP 201 Created
    K-->>I: Consumir evento de pedido
    K-->>P: Consumir evento de inventario
    R-->>P: Procesar tareas asincronas
```

### Consideraciones de arquitectura

La reserva y liberación real del stock se realiza mediante comunicación REST entre los microservicios.

Kafka permite registrar y comunicar los cambios realizados en el sistema, evitando que los consumidores ejecuten nuevamente operaciones realizadas por la lógica de negocio.

RabbitMQ continúa gestionando tareas asíncronas como notificaciones, tickets y registros de inventario.

Las publicaciones Kafka se realizan después de confirmar la transacción cuando existe una transacción activa.

Los clústeres de mensajería se encuentran desplegados dentro de una misma instancia EC2. Esta configuración permite demostrar el funcionamiento multinodo, aunque no garantiza disponibilidad ante la pérdida completa del servidor.

---

## Estructura del repositorio

```text
eco360/
├── README.md
│
├── pedidos360-backend/
│   ├── pom.xml
│   ├── docker-compose.yml
│   ├── docker-compose.kafka.yml
│   ├── docker-compose.rabbitmq.aws.yml
│   ├── rabbitmq-cluster.conf
│   │
│   ├── scripts/
│   │   ├── crear-y-verificar-topics.sh
│   │   ├── prueba-carga.sh
│   │   └── resultados/
│   │
│   ├── ms-pedidos/
│   │   ├── pom.xml
│   │   └── src/main/
│   │       ├── java/
│   │       │   └── ...
│   │       └── resources/
│   │           ├── application.properties
│   │           └── application-aws.properties
│   │
│   ├── ms-inventario/
│   │   ├── pom.xml
│   │   └── src/main/
│   │       ├── java/
│   │       │   └── ...
│   │       └── resources/
│   │           ├── application.properties
│   │           └── application-aws.properties
│   │
│   ├── ms-rabbit-admin/
│   │   ├── pom.xml
│   │   └── src/
│   │
│   └── ms-kafka-admin/
│       ├── pom.xml
│       └── src/
│
└── pedidos360-front/
    ├── angular.json
    ├── package.json
    └── src/
        ├── main.ts
        └── app/
            ├── app.ts
            ├── app.html
            ├── app.css
            ├── app.env.ts
            ├── app.config.ts
            ├── auth.interceptor.ts
            ├── pedidos.ts
            ├── pedidos-panel.ts
            ├── pedidos-panel.html
            ├── inventario.ts
            ├── inventario-panel.ts
            └── inventario-panel.html
```

La estructura representa una vista simplificada de los principales componentes del repositorio.

---

## Requisitos

Para ejecutar Eco360 se requiere:

- Java 17 o un JDK compatible con el proyecto.
- Apache Maven.
- Node.js compatible con Angular 19.
- Node.js 22 recomendado.
- npm.
- Docker Desktop o Docker Engine.
- Docker Compose.
- Git.
- Git Bash para ejecutar scripts en Windows.
- Conexión a internet para utilizar Amazon Cognito.
- User Pool y App Client de Cognito configurados.
- Postman para pruebas administrativas (opcional).
- Cliente SSH para acceder a la infraestructura AWS.

Se recomienda disponer de al menos 12 GB de memoria RAM para ejecutar el entorno local completo.

---

## Ejecución local

El entorno local permite ejecutar los microservicios utilizando H2, RabbitMQ y Kafka sin necesidad de mantener EC2 y RDS activos.

Amazon Cognito debe permanecer disponible para realizar la autenticación.

### 1. Clonar el repositorio

```bash
git clone <URL_DEL_REPOSITORIO>
cd eco360
git switch feature/examen-final
```

### 2. Configurar Angular

Editar el archivo:

```text
pedidos360-front/src/app/app.env.ts
```

Seleccionar el entorno local:

```typescript
entorno: 'local' as Entorno,
```

Verificar que los identificadores de Cognito correspondan a un User Pool y App Client disponibles.

### 3. Levantar RabbitMQ

```bash
cd pedidos360-backend

docker compose -f docker-compose.yml up -d
```

### 4. Levantar Apache Kafka

Desde la carpeta backend:

```bash
docker compose -f docker-compose.kafka.yml up -d
```

### 5. Verificar los contenedores

```bash
docker ps
```

| Componente | Cantidad | Puerto |
|---|---:|---|
| RabbitMQ local | 1 | 5672 |
| RabbitMQ Management | 1 interfaz | 15672 |
| ZooKeeper | 3 | Internos |
| Kafka Broker 1 | 1 | 9092 |
| Kafka Broker 2 | 1 | 9093 |
| Kafka Broker 3 | 1 | 9094 |
| Kafka UI | 1 | 8082 |

### 6. Crear los tópicos Kafka

```bash
bash scripts/crear-y-verificar-topics.sh
```

Verificar los tópicos:

```bash
docker exec eco360-kafka1 kafka-topics \
  --bootstrap-server kafka1:29092 --list
```

### 7. Compilar el backend

```bash
mvn clean package -DskipTests
```

Este comando compila y empaqueta los cuatro microservicios sin ejecutar las pruebas automatizadas.

### 8. Iniciar los microservicios

Ejecutar cada microservicio en una terminal independiente, comenzando por inventario.

#### ms-inventario

```bash
cd pedidos360-backend/ms-inventario
mvn spring-boot:run
```

#### ms-pedidos

```bash
cd pedidos360-backend/ms-pedidos
mvn spring-boot:run
```

#### ms-rabbit-admin

```bash
cd pedidos360-backend/ms-rabbit-admin
mvn spring-boot:run
```

#### ms-kafka-admin

```bash
cd pedidos360-backend/ms-kafka-admin
mvn spring-boot:run
```

Los comandos anteriores parten desde la raíz del repositorio.

Verificar que las credenciales RabbitMQ configuradas en los microservicios coincidan con las utilizadas por Docker Compose.

### 9. Iniciar Angular

Desde la raíz del repositorio:

```bash
cd pedidos360-front

npm ci
npm start
```

### 10. Acceder a las aplicaciones

| Servicio | Dirección |
|---|---|
| Angular | http://localhost:4200 |
| ms-pedidos | http://localhost:8888 |
| ms-inventario | http://localhost:8889 |
| ms-rabbit-admin | http://localhost:8890 |
| ms-kafka-admin | http://localhost:8891 |
| RabbitMQ Management | http://localhost:15672 |
| Kafka UI | http://localhost:8082 |

### 11. Detener la infraestructura local

Detener Angular y los microservicios mediante `Ctrl+C`.

Posteriormente:

```bash
cd pedidos360-backend

docker compose -f docker-compose.kafka.yml down

docker compose -f docker-compose.yml down
```

> No utilizar la opción `-v` si se desea conservar los datos almacenados en los volúmenes Docker.

---

## Infraestructura AWS

La versión final de Eco360 incorpora servicios AWS para el despliegue, autenticación, acceso a las APIs y persistencia de datos.

### Servicios utilizados

| Servicio | Responsabilidad |
|---|---|
| Amazon EC2 | Ejecución de microservicios y clústeres |
| Amazon RDS | Persistencia PostgreSQL |
| Amazon Cognito | Gestión de identidad y autorización |
| Amazon API Gateway | Centralización y protección de APIs REST |
| Security Groups | Control de acceso de red |

### Amazon EC2

| Parámetro | Configuración |
|---|---|
| Tipo de instancia | t3.medium |
| Sistema operativo | Amazon Linux 2023 |
| Procesadores virtuales | 2 vCPU |
| Memoria RAM | 4 GiB |
| Almacenamiento | 20 GiB |
| Memoria swap | 2 GiB |
| Java | Amazon Corretto 17 |
| Contenedores | Docker y Docker Compose |

### Componentes desplegados

| Componente | Cantidad |
|---|---:|
| Microservicios Spring Boot | 4 |
| Nodos RabbitMQ | 3 |
| Brokers Kafka | 3 |
| Nodos ZooKeeper | 3 |
| Total de contenedores Docker | 9 |

Los microservicios se ejecutan como aplicaciones Java independientes mediante archivos JAR.

Los sistemas de mensajería se ejecutan mediante contenedores Docker.

### Amazon API Gateway

Se utiliza una API REST regional con una etapa de despliegue denominada `test`.

API Gateway permite:

- Centralizar el acceso a los microservicios de negocio.
- Configurar recursos y métodos HTTP.
- Integrar endpoints mediante HTTP.
- Validar tokens emitidos por Amazon Cognito.
- Aplicar scopes de autorización.
- Configurar CORS.
- Proporcionar un punto de acceso común al frontend.

```text
https://<API_ID>.execute-api.<REGION>.amazonaws.com/test
```

### Configuración del frontend para AWS

En el archivo `app.env.ts`:

```typescript
entorno: 'aws' as Entorno,
```

Configurar la URL del API Gateway correspondiente al entorno:

```typescript
apiGatewayBaseUrl:
  'https://<API_ID>.execute-api.<REGION>.amazonaws.com/test',
```

Durante las pruebas finales, Angular se ejecutó localmente y consumió los servicios desplegados en AWS.

### Despliegue de RabbitMQ en AWS

El archivo utilizado para desplegar el clúster es:

```text
docker-compose.rabbitmq.aws.yml
```

También se utiliza:

```text
rabbitmq-cluster.conf
```

Antes del despliegue se requiere:

- Una contraseña RabbitMQ definida mediante `RABBITMQ_PASSWORD`.
- Una cookie Erlang compartida entre los tres nodos.
- El archivo `.rabbitmq-cookie` con permisos restringidos.
- Docker y Docker Compose instalados.

Una vez configurados estos requisitos:

```bash
sudo docker compose \
  -f docker-compose.rabbitmq.aws.yml up -d
```

Verificar la formación del clúster:

```bash
sudo docker exec eco360-rabbit1 \
  rabbitmqctl cluster_status
```

La pertenencia de los tres nodos al clúster debe verificarse antes de iniciar los microservicios.

### Despliegue de Kafka en AWS

```bash
sudo docker compose \
  -p eco360-kafka-aws \
  -f docker-compose.kafka.yml \
  up -d \
  zookeeper1 zookeeper2 zookeeper3 \
  kafka1 kafka2 kafka3
```

Kafka UI se ejecuta localmente y se conecta a los brokers mediante túneles SSH, reduciendo el consumo de memoria de EC2.

### Acceso administrativo remoto

Los puertos administrativos se mantienen accesibles desde localhost en EC2.

Ejemplo de túnel SSH para RabbitMQ Management y las APIs administrativas:

```bash
ssh -i <RUTA_CLAVE_PEM> \
  -N \
  -o ExitOnForwardFailure=yes \
  -L 15673:127.0.0.1:15672 \
  -L 8890:127.0.0.1:8890 \
  -L 8891:127.0.0.1:8891 \
  ec2-user@<IP_PUBLICA_EC2>
```

Se utiliza el puerto local 15673 para evitar conflictos con RabbitMQ local.

### Estado del entorno AWS

La infraestructura fue detenida después de finalizar las pruebas para controlar el consumo del presupuesto académico.

Para utilizar nuevamente el entorno se requiere:

1. Iniciar Amazon RDS.
2. Iniciar la instancia EC2.
3. Verificar la dirección IP pública.
4. Actualizar las integraciones de API Gateway si la IP cambió.
5. Iniciar los contenedores Docker.
6. Verificar los clústeres.
7. Cargar las variables de entorno.
8. Iniciar los cuatro microservicios.
9. Verificar la disponibilidad de las APIs.

La detención de EC2 y RDS no elimina los datos almacenados.

---

## Persistencia de datos

Eco360 dispone de dos configuraciones de persistencia.

| Entorno | Base de datos |
|---|---|
| Local | H2 |
| AWS | PostgreSQL mediante Amazon RDS |

### Bases de datos en AWS

| Microservicio | Base de datos |
|---|---|
| ms-pedidos | pedidosdb |
| ms-inventario | inventariodb |

Cada microservicio utiliza su propia base de datos lógica y usuario de PostgreSQL.

Ambas bases de datos se encuentran alojadas en una misma instancia Amazon RDS.

### Perfil AWS

Los microservicios de negocio incluyen el archivo:

```text
application-aws.properties
```

#### Configuración de pedidos

```properties
spring.datasource.url=${PEDIDOS_DB_URL}
spring.datasource.username=${PEDIDOS_DB_USER}
spring.datasource.password=${PEDIDOS_DB_PASSWORD}
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false
```

#### Configuración de inventario

```properties
spring.datasource.url=${INVENTARIO_DB_URL}
spring.datasource.username=${INVENTARIO_DB_USER}
spring.datasource.password=${INVENTARIO_DB_PASSWORD}
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false
```

### Variables de entorno

| Variable | Responsabilidad |
|---|---|
| PEDIDOS_DB_URL | Conexión PostgreSQL de pedidos |
| PEDIDOS_DB_USER | Usuario de pedidos |
| PEDIDOS_DB_PASSWORD | Contraseña de pedidos |
| INVENTARIO_DB_URL | Conexión PostgreSQL de inventario |
| INVENTARIO_DB_USER | Usuario de inventario |
| INVENTARIO_DB_PASSWORD | Contraseña de inventario |
| RABBITMQ_HOST | Dirección RabbitMQ |
| RABBITMQ_PORT | Puerto RabbitMQ |
| RABBITMQ_USER | Usuario RabbitMQ |
| RABBITMQ_PASSWORD | Contraseña RabbitMQ |
| KAFKA_BOOTSTRAP_SERVERS | Direcciones de los brokers Kafka |

Ejemplo de conexión PostgreSQL:

```text
jdbc:postgresql://<RDS_ENDPOINT>:5432/pedidosdb?sslmode=require
```

### Activar el perfil AWS

Una vez cargadas las variables correspondientes:

```bash
java -jar ms-inventario-0.0.1-SNAPSHOT.jar \
  --spring.profiles.active=aws
```

```bash
java -jar ms-pedidos-0.0.1-SNAPSHOT.jar \
  --spring.profiles.active=aws
```

Los microservicios deben iniciarse en procesos independientes, comenzando por inventario.

---

## Seguridad y autenticación

Eco360 utiliza Amazon Cognito como proveedor de identidad (IDaaS).

El frontend Angular utiliza AWS Amplify para gestionar el inicio de sesión y obtener los tokens correspondientes.

### Configuración de Cognito

| Parámetro | Configuración |
|---|---|
| Proveedor de identidad | Cognito User Pool |
| Tipo de aplicación | SPA |
| Protocolo de autorización | OAuth 2.0 |
| Protocolo de identidad | OpenID Connect |
| Flujo OAuth | Authorization Code Grant |
| Protección del flujo | PKCE |
| Client secret | No utilizado |
| Formato del token | JWT |

### URLs de retorno

```text
http://localhost:4200
https://oauth.pstmn.io/v1/callback
```

### OpenID Connect scopes

| Scope | Responsabilidad |
|---|---|
| openid | Identificación mediante OpenID Connect |
| email | Acceso a información del correo electrónico |
| profile | Acceso a información del perfil |

### Scopes personalizados

| Recurso | Permiso | Scope |
|---|---|---|
| Pedidos | Lectura | rs-api-pedidos/pedidos-read |
| Pedidos | Escritura | rs-api-pedidos/pedidos-write |
| Inventario | Lectura | rs-api-inventario/inventario-read |
| Inventario | Escritura | rs-api-inventario/inventario-write |
| Kafka | Administración | kafka-admin/manage |

El administrador RabbitMQ utiliza actualmente el scope de escritura de pedidos.

### Flujo de autenticación

```mermaid
sequenceDiagram
    actor U as Usuario
    participant A as Angular
    participant C as Amazon Cognito
    participant G as API Gateway
    participant M as Microservicio

    U->>A: Iniciar sesion
    A->>C: Authorization Code + PKCE
    C->>U: Solicitar autenticacion
    U->>C: Credenciales
    C-->>A: Authorization Code
    A->>C: Code + Code Verifier
    C-->>A: Access Token e ID Token
    A->>G: Solicitud REST + Access Token
    G->>G: Validar JWT y scopes
    G->>M: Solicitud autorizada
    M->>M: Validar JWT con Spring Security
    M-->>G: Respuesta
    G-->>A: Respuesta HTTP
```

### Validación JWT

El interceptor HTTP de Angular incorpora el access token en las solicitudes protegidas.

```http
Authorization: Bearer <ACCESS_TOKEN>
```

Los microservicios utilizan Spring Security como OAuth 2.0 Resource Server.

### Respuestas de seguridad esperadas

| Situación | Respuesta HTTP |
|---|---|
| Solicitud sin JWT | 401 Unauthorized |
| JWT inválido o expirado | 401 Unauthorized |
| JWT válido sin permisos suficientes | 403 Forbidden |
| JWT válido y autorizado | 200 OK o código correspondiente |

### Protección de credenciales

No se deben publicar dentro del repositorio:

- Contraseñas de bases de datos.
- Contraseñas RabbitMQ.
- Tokens JWT reales.
- Claves privadas SSH.
- Credenciales temporales de AWS.
- Cookies Erlang.
- Archivos de variables de entorno con secretos.

---

## API REST

### ms-pedidos

Puerto: `8888`

| Método | Endpoint | Descripción |
|---|---|---|
| GET | /api/pedidos | Consultar pedidos |
| GET | /api/pedidos/{id} | Consultar pedido por ID |
| POST | /api/pedidos | Crear pedido |
| PUT | /api/pedidos/{id}/estado | Actualizar estado |
| DELETE | /api/pedidos/{id} | Eliminar pedido |

#### Crear pedido

```json
{
  "producto": "Vidrio",
  "cantidad": 15
}
```

#### Actualizar estado

```json
{
  "estado": "EN_PROCESO"
}
```

### Estados de pedidos

```mermaid
flowchart LR
    A[EN_CLASIFICACION] --> B[EN_PROCESO]
    B --> C[LISTO_PARA_DESPACHO]
    C --> D[DESPACHADO]

    A --> E[CANCELADO]
    B --> E
    C --> E
```

### ms-inventario

Puerto: `8889`

| Método | Endpoint | Descripción |
|---|---|---|
| GET | /api/inventario | Consultar materiales |
| GET | /api/inventario/{id} | Consultar material |
| POST | /api/inventario | Crear material |
| PUT | /api/inventario/{id} | Actualizar material |
| DELETE | /api/inventario/{id} | Eliminar material |
| POST | /api/inventario/reservas | Reservar stock |
| POST | /api/inventario/liberaciones | Liberar stock |

Las operaciones de reserva y liberación forman parte de la comunicación REST entre los microservicios de negocio.

#### Crear material

```json
{
  "producto": "Vidrio",
  "stock": 100,
  "unidad": "kg"
}
```

#### Reservar o liberar stock

```json
{
  "producto": "Vidrio",
  "cantidad": 15
}
```

---

## RabbitMQ

RabbitMQ se utiliza para gestionar tareas asíncronas asociadas a la creación de pedidos.

### Infraestructura final

| Parámetro | Configuración |
|---|---|
| Nodos | 3 |
| Despliegue | Docker Compose en EC2 |
| Puerto AMQP | 5672 |
| Puerto Management | 15672 |
| Colas principales | 3 |
| Dead Letter Queues | 3 |
| Tipo de colas | Classic |
| Tipo de exchanges propios | Direct |

### Arquitectura RabbitMQ

```mermaid
flowchart TD
    P["ms-pedidos"] --> E["eco360.pedidos.direct"]

    subgraph R["Cluster RabbitMQ"]
        E --> N["Cola notificaciones"]
        E --> T["Cola tickets"]
        E --> I["Cola inventario"]

        N --> CN["Consumidor notificaciones"]
        T --> CT["Consumidor tickets"]
        I --> CI["Consumidor inventario"]

        CN --> A["ACK"]
        CT --> A
        CI --> A

        CN -.->|NACK sin reencolado| D["eco360.dlx"]
        CT -.->|NACK sin reencolado| D
        CI -.->|NACK sin reencolado| D

        D --> DN["Notificaciones DLQ"]
        D --> DT["Tickets DLQ"]
        D --> DI["Inventario DLQ"]
    end
```

### Nodos del clúster

| Contenedor | Nombre del nodo |
|---|---|
| eco360-rabbit1 | rabbit@rabbit1 |
| eco360-rabbit2 | rabbit@rabbit2 |
| eco360-rabbit3 | rabbit@rabbit3 |

Los nodos utilizan una cookie Erlang compartida para establecer comunicación dentro del clúster.

### Configuración del clúster

```properties
cluster_formation.peer_discovery_backend = classic_config

cluster_formation.classic_config.nodes.1 = rabbit@rabbit1
cluster_formation.classic_config.nodes.2 = rabbit@rabbit2
cluster_formation.classic_config.nodes.3 = rabbit@rabbit3

vm_memory_high_watermark.absolute = 384MiB

disk_free_limit.absolute = 1GB

cluster_partition_handling = pause_minority
```

### Exchanges

| Exchange | Tipo | Responsabilidad |
|---|---|---|
| eco360.pedidos.direct | Direct | Distribución de mensajes |
| eco360.dlx | Direct | Enrutamiento de mensajes rechazados |

### Colas principales y DLQ

| Cola principal | Dead Letter Queue |
|---|---|
| eco360.cola.notificaciones | eco360.cola.notificaciones.dlq |
| eco360.cola.tickets | eco360.cola.tickets.dlq |
| eco360.cola.inventario | eco360.cola.inventario.dlq |

### Routing keys

| Routing key | Destino |
|---|---|
| eco360.cola.notificaciones | Cola de notificaciones |
| eco360.cola.tickets | Cola de tickets |
| eco360.cola.inventario | Cola de inventario |

El exchange Direct distribuye los mensajes mediante coincidencias exactas de routing keys.

### Formato del mensaje

```text
PEDIDO_CREADO|<id>|<producto>|<cantidad>
```

Ejemplo de la prueba final:

```text
PEDIDO_CREADO|4|TEST_AWS_FINAL_001|15
```

### Confirmaciones

- ACK: confirma que el mensaje fue procesado correctamente.
- NACK: indica que el mensaje no pudo procesarse.
- Requeue: permite devolver un mensaje a la cola.
- DLX: exchange encargado de enrutar mensajes rechazados.
- DLQ: cola destinada a almacenar mensajes fallidos.

### Verificar el clúster

```bash
sudo docker exec eco360-rabbit1 \
  rabbitmqctl cluster_status
```

### Verificar las colas

```bash
sudo docker exec eco360-rabbit1 rabbitmqctl list_queues \
  name messages_ready messages_unacknowledged consumers
```

---

## Administración RabbitMQ

El microservicio `ms-rabbit-admin` permite administrar recursos RabbitMQ mediante una API REST protegida.

Puerto: `8890`

### Endpoints

| Método | Endpoint | Descripción |
|---|---|---|
| POST | /api/rabbit-admin/queues | Crear cola |
| DELETE | /api/rabbit-admin/queues/{name} | Eliminar cola |
| POST | /api/rabbit-admin/exchanges | Crear exchange |
| DELETE | /api/rabbit-admin/exchanges/{name} | Eliminar exchange |
| POST | /api/rabbit-admin/bindings | Crear binding |
| DELETE | /api/rabbit-admin/bindings | Eliminar binding |

### Restricción de recursos

Los recursos administrativos de laboratorio deben utilizar el prefijo:

```text
demo.
```

Esta restricción evita modificar accidentalmente los recursos utilizados por la lógica de negocio.

### Crear una cola

```json
{
  "name": "demo.examen-final-cola"
}
```

### Crear un exchange

```json
{
  "name": "demo.examen-final-exchange"
}
```

### Crear un binding

```json
{
  "exchange": "demo.examen-final-exchange",
  "queue": "demo.examen-final-cola",
  "routingKey": "demo.examen-final"
}
```

### Resultados de las pruebas finales

| Operación | Resultado |
|---|---|
| Crear cola | HTTP 200 OK |
| Crear exchange | HTTP 200 OK |
| Crear binding | HTTP 200 OK |
| Eliminar binding | HTTP 200 OK |
| Eliminar cola | HTTP 200 OK |
| Eliminar exchange | HTTP 200 OK |

Las seis operaciones fueron verificadas mediante Postman contra el microservicio desplegado en EC2.

---

## Apache Kafka

Apache Kafka se utiliza como plataforma de streaming de eventos, permitiendo comunicar los cambios realizados en pedidos e inventario.

### Infraestructura final

| Componente | Cantidad |
|---|---:|
| ZooKeeper | 3 |
| Brokers Kafka | 3 |
| Tópicos operativos | 2 |
| Dead Letter Topics | 2 |
| Consumer Groups | 2 |
| Consumidores por grupo | 3 |

### Arquitectura Kafka

```mermaid
flowchart TD
    subgraph Z["ZooKeeper Ensemble"]
        Z1["ZooKeeper 1"]
        Z2["ZooKeeper 2"]
        Z3["ZooKeeper 3"]

        Z1 --- Z2
        Z2 --- Z3
        Z1 --- Z3
    end

    subgraph K["Kafka Cluster"]
        B1["Broker 1"]
        B2["Broker 2"]
        B3["Broker 3"]

        B1 <-->|Replicacion| B2
        B2 <-->|Replicacion| B3
        B1 <-->|Replicacion| B3
    end

    Z -.-> K

    P["ms-pedidos"] --> TP["eco360.pedidos.eventos"]
    I["ms-inventario"] --> TI["eco360.inventario.eventos"]

    TP --- K
    TI --- K

    TP --> CG1["Consumer Group Inventario"]
    TI --> CG2["Consumer Group Pedidos"]

    CG1 --> I
    CG2 --> P

    CG1 -.-> DP["Pedidos DLT"]
    CG2 -.-> DI["Inventario DLT"]

    UI["Kafka UI"] --> K
    KA["ms-kafka-admin"] --> K
```

### Brokers

| Broker | Puerto externo | Puerto interno |
|---|---:|---:|
| kafka1 | 9092 | 29092 |
| kafka2 | 9093 | 29092 |
| kafka3 | 9094 | 29092 |

### Bootstrap servers

```text
localhost:9092,localhost:9093,localhost:9094
```

### Configuración de tópicos

| Tópico | Particiones | Réplicas | Retención |
|---|---:|---:|---|
| eco360.pedidos.eventos | 3 | 3 | 7 días |
| eco360.inventario.eventos | 3 | 3 | 3 días |
| eco360.pedidos.eventos.DLT | 3 | 3 | 14 días |
| eco360.inventario.eventos.DLT | 3 | 3 | 14 días |

Los tópicos utilizan la política de limpieza `delete`.

### Configuración de confiabilidad

| Parámetro | Valor |
|---|---|
| Particiones por tópico operativo | 3 |
| Factor de replicación | 3 |
| min.insync.replicas | 2 |
| acks | all |
| enable.idempotence | true |
| unclean.leader.election.enable | false |

La combinación de `min.insync.replicas=2` y `acks=all` exige un mínimo de dos réplicas sincronizadas y la confirmación de las réplicas pertenecientes al ISR para aceptar una escritura.

### Eventos de pedidos

| Evento | Descripción |
|---|---|
| PEDIDO_CREADO | Registro de un nuevo pedido |
| PEDIDO_ESTADO_ACTUALIZADO | Modificación del estado |
| PEDIDO_CANCELADO | Cancelación del pedido |
| PEDIDO_ELIMINADO | Eliminación del pedido |

### Eventos de inventario

| Evento | Descripción |
|---|---|
| PRODUCTO_CREADO | Registro de un material |
| PRODUCTO_ACTUALIZADO | Modificación de un material |
| PRODUCTO_ELIMINADO | Eliminación de un material |
| STOCK_RESERVADO | Disminución de stock disponible |
| STOCK_LIBERADO | Recuperación del stock reservado |

### Ejemplo de evento de pedidos

```json
{
  "eventoId": "8ca2da19-6080-4677-8002-764f4f1d6678",
  "tipoEvento": "PEDIDO_CREADO",
  "pedidoId": 4,
  "producto": "TEST_AWS_FINAL_001",
  "cantidad": 15,
  "estado": "EN_CLASIFICACION",
  "fechaEvento": "2026-12-15T12:00:00Z"
}
```

### Ejemplo de evento de inventario

```json
{
  "eventoId": "564430a5-8f0a-415f-9b30-b01c79f4c40b",
  "tipoEvento": "STOCK_RESERVADO",
  "productoId": 6,
  "producto": "TEST_AWS_FINAL_001",
  "stock": 85,
  "unidad": "kg",
  "fechaEvento": "2026-12-15T12:00:00Z"
}
```

Los identificadores de evento y fechas de los ejemplos JSON son ilustrativos.

### Productores Kafka

Los productores utilizan `KafkaTemplate` para publicar eventos JSON.

Como clave del mensaje se utiliza el identificador del pedido o producto, permitiendo conservar el orden de los eventos asociados a una misma entidad dentro de su partición.

### Consumidores Kafka

Los consumidores utilizan `@KafkaListener`.

Sus responsabilidades incluyen:

- Recepción de eventos.
- Deserialización JSON.
- Validación de DTO.
- Identificación del tipo de evento.
- Procesamiento y registro.
- Gestión de excepciones.
- Confirmación de offsets.

### Configuración Kafka en Spring Boot

```properties
spring.kafka.bootstrap-servers=${KAFKA_BOOTSTRAP_SERVERS:localhost:9092,localhost:9093,localhost:9094}

spring.kafka.producer.acks=all
spring.kafka.producer.retries=3
spring.kafka.producer.properties.enable.idempotence=true

spring.kafka.consumer.auto-offset-reset=earliest
spring.kafka.consumer.enable-auto-commit=false

spring.kafka.listener.ack-mode=record
spring.kafka.listener.concurrency=3

eco360.kafka.retry.interval-ms=1000
eco360.kafka.retry.max-attempts=2
eco360.kafka.test.failures-enabled=false
```

La idempotencia del productor ayuda a evitar duplicados asociados a determinados reintentos de publicación, pero no garantiza procesamiento exactamente una vez en todo el flujo de negocio.

---

## Administración Kafka

El microservicio `ms-kafka-admin` permite administrar la infraestructura Kafka mediante una API REST.

Utiliza `AdminClient` para comunicarse directamente con los brokers.

Puerto: `8891`

### Funcionalidades

- Listar tópicos.
- Consultar configuraciones de tópicos.
- Crear tópicos.
- Eliminar tópicos de laboratorio.
- Modificar políticas de retención.
- Modificar políticas de limpieza.
- Aumentar el número de particiones.
- Consultar factores de replicación.
- Consultar Consumer Groups.
- Consultar miembros de los grupos.
- Consultar offsets.
- Monitorear lag.

### Endpoints principales

| Método | Endpoint | Descripción |
|---|---|---|
| GET | /api/kafka/topics | Listar tópicos |
| GET | /api/kafka/topics/{nombre} | Consultar tópico |
| POST | /api/kafka/topics | Crear tópico |
| PATCH | /api/kafka/topics/{nombre}/retention | Modificar retención |
| PATCH | /api/kafka/topics/{nombre}/partitions | Aumentar particiones |
| DELETE | /api/kafka/topics/{nombre} | Eliminar tópico |
| GET | /api/kafka/groups | Consultar grupos |

Para consultar las rutas adicionales de modificación de políticas de limpieza y offsets, revisar los controladores del microservicio.

### Seguridad administrativa

```properties
eco360.kafka.admin.required-scope=kafka-admin/manage

eco360.kafka.admin.allowed-prefix=eco360-lab-
```

Las operaciones administrativas requieren un access token JWT que contenga el scope correspondiente.

La modificación y eliminación de tópicos de laboratorio se restringe mediante el prefijo:

```text
eco360-lab-
```

### Pruebas administrativas finales

Se utilizó el tópico:

```text
eco360-lab-examen-final
```

| Parámetro | Configuración inicial |
|---|---|
| Particiones | 3 |
| Factor de replicación | 2 |
| Retención | 24 horas |
| Política de limpieza | delete |

El factor de replicación utilizado en esta prueba corresponde a la validación del DTO administrativo, mientras que los tópicos operativos utilizan tres réplicas.

| Operación | Resultado |
|---|---|
| Listar tópicos | HTTP 200 OK |
| Crear tópico | HTTP 201 Created |
| Consultar tópico | HTTP 200 OK |
| Modificar retención a 48 horas | HTTP 204 No Content |
| Modificar política a compact | HTTP 204 No Content |
| Aumentar particiones a 4 | HTTP 204 No Content |
| Consultar configuración actualizada | HTTP 200 OK |
| Consultar Consumer Groups | HTTP 200 OK |
| Consultar offsets | HTTP 200 OK |
| Eliminar tópico de prueba | HTTP 204 No Content |
| Verificar eliminación | HTTP 200 OK |

### Kafka UI

Kafka UI permite visualizar:

- Brokers activos.
- Tópicos.
- Particiones.
- Factores de replicación.
- Réplicas sincronizadas.
- Mensajes publicados.
- Consumer Groups.
- Offsets.
- Lag.

Durante las pruebas finales se utilizó Kafka UI desde el equipo local, conectado al clúster AWS mediante túneles SSH.

El acceso remoto se configuró en modo de solo lectura, mientras que las operaciones de modificación se realizaron mediante el microservicio administrativo.

---

## Consumer Groups

Se implementan dos grupos de consumidores independientes.

| Consumer Group | Tópico consumido | Consumidores |
|---|---|---:|
| eco360-pedidos-group | eco360.inventario.eventos | 3 |
| eco360-inventario-group | eco360.pedidos.eventos | 3 |

Cada grupo permite distribuir el procesamiento de eventos entre las particiones disponibles.

### Consultar los grupos

```bash
docker exec eco360-kafka1 kafka-consumer-groups \
  --bootstrap-server kafka1:29092 \
  --list
```

### Consultar el grupo de pedidos

```bash
docker exec eco360-kafka1 kafka-consumer-groups \
  --bootstrap-server kafka1:29092 \
  --describe \
  --group eco360-pedidos-group
```

### Consultar el grupo de inventario

```bash
docker exec eco360-kafka1 kafka-consumer-groups \
  --bootstrap-server kafka1:29092 \
  --describe \
  --group eco360-inventario-group
```

### Métricas principales

| Métrica | Descripción |
|---|---|
| CURRENT-OFFSET | Próxima posición confirmada por el consumidor |
| LOG-END-OFFSET | Posición final del log |
| LAG | Diferencia entre ambos offsets |
| CONSUMER-ID | Identificador del consumidor |
| PARTITION | Partición asignada |

### Cálculo del lag

```text
LAG = LOG-END-OFFSET - CURRENT-OFFSET
```

Un lag igual a cero indica que el consumidor se encuentra al día respecto a los registros disponibles en la partición correspondiente.

Las particiones que todavía no poseen offsets confirmados pueden presentar valores de lag no disponibles.

---

## Gestión de errores

Eco360 implementa mecanismos de recuperación y almacenamiento de mensajes fallidos tanto en RabbitMQ como en Apache Kafka.

### Gestión de errores RabbitMQ

```mermaid
flowchart TD
    A["Mensaje recibido"] --> B{"Procesamiento correcto?"}

    B -->|Si| C["ACK"]

    B -->|No| D{"Error recuperable?"}

    D -->|Si| E["Reintento o reencolado segun consumidor"]
    E --> B

    D -->|No| F["NACK sin reencolado"]
    F --> G["Dead Letter Exchange"]
    G --> H["Dead Letter Queue"]
    H --> I["Analisis posterior"]
```

Cada cola principal dispone de su propia DLQ.

### Prueba de DLQ en AWS

Para verificar el manejo de errores se publicó un mensaje controlado:

```text
ERROR_TEST_EXAMEN_FINAL
```

El mensaje fue dirigido al consumidor de tickets, provocando una excepción de prueba.

#### Resultado de publicación

```json
{
  "routed": true
}
```

#### Registro del consumidor

```text
[TICKETS] ERROR: Error de prueba en tickets
[TICKETS] NACK enviado - mensaje dirigido a DLQ
```

#### Estado posterior de las colas

| Cola | Mensajes pendientes |
|---|---:|
| eco360.cola.tickets | 0 |
| eco360.cola.tickets.dlq | 1 |
| eco360.cola.notificaciones.dlq | 0 |
| eco360.cola.inventario.dlq | 0 |

La prueba permitió comprobar que un mensaje rechazado puede ser almacenado en la DLQ correspondiente sin permanecer en la cola principal.

### Gestión de errores Kafka

Componentes utilizados:

- DefaultErrorHandler.
- FixedBackOff.
- DeadLetterPublishingRecoverer.
- Validación de DTO.
- Logging de errores y reintentos.

```mermaid
flowchart TD
    A["Evento recibido"] --> B{"Evento valido?"}

    B -->|No| D["Dead Letter Topic"]

    B -->|Si| C{"Procesamiento correcto?"}

    C -->|Si| E["Confirmar offset"]

    C -->|Error recuperable| F["Reintentar procesamiento"]

    F --> G{"Procesamiento exitoso?"}

    G -->|Si| E
    G -->|No| D

    C -->|Error no recuperable| D

    D --> H["Analisis posterior"]
```

### Errores no recuperables

- JSON mal formado.
- DTO inválido.
- Tipo de evento desconocido.

### Errores sujetos a reintentos

Se configura un intento inicial y dos reintentos adicionales.

```text
Intento inicial
    ↓
Reintento 1
    ↓
Reintento 2
    ↓
Dead Letter Topic
```

El intervalo entre reintentos es de 1.000 milisegundos.

### Resultados históricos de EP5

| Prueba | Resultado |
|---|---|
| JSON inválido | Enviado a DLT |
| DTO inválido | Enviado a DLT |
| Evento desconocido | Enviado a DLT |
| Error simulado en ms-pedidos | Tres intentos y DLT |
| Error simulado en ms-inventario | Tres intentos y DLT |
| Eventos posteriores válidos | Procesados correctamente |

Durante las pruebas EP5 se almacenaron cinco mensajes de prueba en los DLT.

En la prueba funcional final realizada en AWS, ambos DLT permanecieron sin mensajes.

---

## Coexistencia RabbitMQ y Kafka

RabbitMQ y Apache Kafka cumplen responsabilidades complementarias dentro de Eco360.

| RabbitMQ | Apache Kafka |
|---|---|
| Gestión de tareas asíncronas | Streaming de eventos |
| Notificaciones | Historial de pedidos |
| Generación de tickets | Cambios de inventario |
| Confirmaciones ACK y NACK | Control de offsets |
| Dead Letter Queues | Dead Letter Topics |
| Enrutamiento hacia colas | Distribución mediante particiones |
| Procesamiento de tareas | Trazabilidad y recuperación de eventos |

### Flujo conjunto

```mermaid
flowchart TD
    A["Angular"] --> G["API Gateway"]
    G --> P["ms-pedidos"]

    P --> I["Reserva REST de inventario"]
    I --> D[("PostgreSQL RDS")]

    P --> R["RabbitMQ"]
    P --> K["Apache Kafka"]

    R --> N["Notificaciones"]
    R --> T["Tickets"]
    R --> V["Registro inventario"]

    N --> ACK["Confirmaciones ACK"]
    T --> ACK
    V --> ACK

    K --> E["PEDIDO_CREADO"]
    E --> C["Consumidor ms-inventario"]
```

RabbitMQ y Kafka no necesitan comunicarse directamente entre ellos.

Ambas tecnologías son utilizadas por los microservicios según las necesidades de cada operación.

La reserva real del stock se ejecuta mediante REST, mientras que Kafka permite comunicar y registrar el cambio realizado sin aplicar un segundo descuento.

---

## Pruebas de rendimiento

El proyecto incluye un script para realizar pruebas de carga sobre Apache Kafka.

```bash
cd pedidos360-backend

bash scripts/prueba-carga.sh
```

Los resultados se almacenan en:

```text
scripts/resultados/
```

### Resultados históricos de EP5

Las siguientes mediciones corresponden al entorno local anterior, compuesto por dos brokers Kafka.

| Parámetro | Valor |
|---|---|
| Tópico | eco360-lab-carga |
| Particiones | 3 |
| Réplicas | 2 |
| Mensajes por ejecución | 5.000 |
| Tamaño del mensaje | 200 bytes |
| Throughput objetivo | 1.000 mensajes/s |
| Confirmación | acks=all |

### Configuraciones comparadas

| Parámetro | Configuración A | Configuración B |
|---|---:|---:|
| batch.size | 16.384 bytes | 65.536 bytes |
| linger.ms | 0 ms | 20 ms |

### Resultados individuales

| Prueba | Throughput msg/s | Latencia promedio |
|---|---:|---:|
| A - Ejecución 1 | 981,55 | 97,57 ms |
| A - Ejecución 2 | 996,21 | 62,09 ms |
| B - Ejecución 1 | 991,67 | 19,25 ms |
| B - Ejecución 2 | 994,63 | 19,39 ms |

### Resultados consolidados

| Indicador | Configuración A | Configuración B |
|---|---:|---:|
| Mensajes publicados | 10.000 | 10.000 |
| Throughput promedio | 988,88 msg/s | 993,15 msg/s |
| Latencia promedio | 79,83 ms | 19,32 ms |

### Conclusiones

- Total de mensajes publicados: 20.000.
- Reducción de latencia promedio: 75,8%.
- Throughput cercano a 1.000 mensajes por segundo.
- La configuración alternativa presentó una menor latencia promedio.

El aumento del tamaño de los lotes y el tiempo de agrupación permitió mejorar el comportamiento del productor bajo las condiciones del laboratorio.

Estos resultados no representan la capacidad máxima del clúster ni la latencia completa de extremo a extremo.

El script fue adaptado a la infraestructura final de tres brokers, pero los resultados anteriores no corresponden a una nueva prueba de rendimiento realizada en AWS.

---

## Pruebas de integración

Se realizaron pruebas funcionales utilizando Angular, Postman, RabbitMQ Management, Kafka UI y los registros de los microservicios.

### Caso de prueba final AWS

Producto utilizado:

```text
TEST_AWS_FINAL_001
```

| Operación | Resultado |
|---|---|
| Creación de producto | Exitosa |
| ID del producto | 6 |
| Stock inicial | 100 |
| Creación de pedido | Exitosa |
| ID del pedido | 4 |
| Cantidad solicitada | 15 |
| Stock después de reserva | 85 |
| Estado del pedido | EN_CLASIFICACION |
| Persistencia | PostgreSQL en RDS |
| Acceso desde Angular | API Gateway |

### Comportamiento del inventario

```mermaid
flowchart LR
    A["Stock inicial: 100"] --> B["Pedido: 15"]
    B --> C["Reserva REST"]
    C --> D["Stock disponible: 85"]
    D --> E["Persistencia PostgreSQL"]
```

### Eventos Kafka verificados

| Evento | Tópico | Partición | Offset |
|---|---|---:|---:|
| PRODUCTO_CREADO | eco360.inventario.eventos | 1 | 0 |
| STOCK_RESERVADO | eco360.inventario.eventos | 1 | 1 |
| PEDIDO_CREADO | eco360.pedidos.eventos | 1 | 0 |

### Procesamiento RabbitMQ

```text
[TICKETS] Comprobante procesado: PEDIDO_CREADO|4|TEST_AWS_FINAL_001|15
[TICKETS] ACK enviado
```

### Estado del clúster Kafka en AWS

| Indicador | Resultado |
|---|---:|
| Brokers activos | 3 |
| Nodos ZooKeeper | 3 |
| Tópicos operativos | 2 |
| Dead Letter Topics | 2 |
| Tópicos internos observados | 1 |
| Particiones en línea | 62/62 |
| Réplicas sincronizadas | 186/186 |
| Particiones subreplicadas | 0 |
| Consumer Groups activos | 2 |
| Consumidores activos | 6 |
| Mensajes en DLT | 0 |

Las 62 particiones incluyen las 12 particiones de los cuatro tópicos de Eco360 y las 50 particiones del tópico interno `__consumer_offsets`.

Los offsets confirmados presentaron lag igual a cero en las particiones verificadas. Algunas particiones sin offsets confirmados presentaron lag no disponible.

### Estado del clúster RabbitMQ en AWS

| Indicador | Resultado |
|---|---:|
| Nodos activos | 3 |
| Colas principales | 3 |
| Dead Letter Queues | 3 |
| Consumidores activos | 3 |
| Mensajes pendientes en colas principales | 0 |
| Mensajes sin confirmar | 0 |
| Mensajes en DLQ de tickets después de la prueba | 1 |

### Pruebas históricas de integración EP5

| Operación | Resultado |
|---|---|
| Crear material | HTTP 201 Created |
| Stock inicial | 500 kg |
| Crear pedido | HTTP 201 Created |
| Cantidad solicitada | 50 kg |
| Stock después de reserva | 450 kg |
| Actualizar estado | HTTP 200 OK |
| Nuevo estado | EN_PROCESO |
| Cancelar pedido | HTTP 200 OK |
| Estado final | CANCELADO |
| Stock recuperado | 500 kg |

Estas pruebas permitieron verificar el ciclo de vida de un pedido y la recuperación de stock antes de la migración definitiva a AWS.

### Validación general del proyecto

- [x] Compilación Maven.
- [x] Compilación Angular.
- [x] Autenticación mediante Cognito.
- [x] Integración OAuth 2.0 y OpenID Connect.
- [x] Validación JWT.
- [x] Configuración de API Gateway.
- [x] Despliegue de cuatro microservicios en EC2.
- [x] Persistencia PostgreSQL mediante RDS.
- [x] Comunicación REST entre microservicios.
- [x] Creación de materiales.
- [x] Creación de pedidos.
- [x] Reserva de stock.
- [x] Actualización de estados.
- [x] Cancelación de pedidos.
- [x] Liberación de stock.
- [x] Clúster RabbitMQ de tres nodos.
- [x] Productores y consumidores RabbitMQ.
- [x] Confirmaciones ACK y NACK.
- [x] Dead Letter Queues.
- [x] Prueba controlada de DLQ en AWS.
- [x] Administración RabbitMQ mediante API REST.
- [x] Clúster Kafka de tres brokers.
- [x] Tres nodos ZooKeeper.
- [x] Tópicos operativos con tres particiones.
- [x] Factor de replicación de tres.
- [x] Productores y consumidores Kafka.
- [x] Consumer Groups.
- [x] Control de offsets.
- [x] Monitoreo de lag.
- [x] Reintentos Kafka.
- [x] Dead Letter Topics.
- [x] Administración Kafka mediante API REST.
- [x] Monitoreo mediante Kafka UI.
- [x] Pruebas de carga en entorno local EP5.
- [x] Coexistencia RabbitMQ y Kafka.
- [x] Integración funcional desde Angular.
- [x] Versionamiento mediante Git y GitHub.

---

## Solución de problemas

| Problema | Posible solución |
|---|---|
| HTTP 401 | Verificar access token y sesión Cognito |
| HTTP 403 | Revisar scopes y restricciones de recursos |
| HTTP 400 | Revisar datos enviados y disponibilidad de stock |
| HTTP 502 o 504 | Verificar EC2, microservicios e integración API Gateway |
| Error CORS | Verificar el origen localhost:4200 |
| Error de conexión RDS | Revisar endpoint, credenciales y Security Groups |
| Kafka no conecta | Revisar brokers y bootstrap servers |
| RabbitMQ no conecta | Verificar contenedores y credenciales |
| RabbitMQ ACCESS_REFUSED | Revisar usuario y contraseña AMQP |
| Consumer Group inexistente | Verificar nombre e iniciar consumidor |
| Lag no disponible | Verificar si existen offsets confirmados |
| Lag elevado | Revisar disponibilidad del consumidor |
| Mensajes en DLQ | Inspeccionar contenido y registros del consumidor |
| Mensajes en DLT | Inspeccionar eventos y excepciones |
| Angular apunta a AWS | Revisar selector de entorno en app.env.ts |
| Error al ejecutar scripts | Utilizar Git Bash |
| Error de memoria | Revisar recursos Docker y servicios activos |
| Túnel SSH no disponible | Revisar IP de EC2 y Security Groups |
| Puerto local ocupado | Utilizar un puerto alternativo para el túnel |

### Configuración adicional de RabbitMQ Admin

Si el microservicio administrativo presenta problemas de autenticación AMQP, verificar las propiedades estándar de Spring Boot.

```bash
export SPRING_RABBITMQ_HOST=localhost
export SPRING_RABBITMQ_PORT=5672
export SPRING_RABBITMQ_USERNAME=eco360
export SPRING_RABBITMQ_PASSWORD="$RABBITMQ_PASSWORD"
```

La contraseña debe cargarse previamente desde una fuente segura.

### Verificar contenedores

```bash
docker ps
```

### Verificar consumo de recursos

```bash
docker stats
```

### Verificar tópicos Kafka

```bash
docker exec eco360-kafka1 kafka-topics \
  --bootstrap-server kafka1:29092 \
  --list
```

### Verificar brokers Kafka

```bash
docker exec eco360-kafka1 kafka-broker-api-versions \
  --bootstrap-server kafka1:29092
```

### Verificar clúster RabbitMQ

```bash
docker exec eco360-rabbit1 rabbitmqctl cluster_status
```

### Verificar logs Kafka

```bash
docker logs eco360-kafka1
```

### Verificar logs RabbitMQ en AWS

```bash
docker logs eco360-rabbit1
```

### Verificar logs de los microservicios en EC2

```bash
tail -n 50 ~/logs/ms-pedidos.log
tail -n 50 ~/logs/ms-inventario.log
tail -n 50 ~/logs/ms-rabbit-admin.log
tail -n 50 ~/logs/ms-kafka-admin.log
```

### Compilar Angular

Desde la carpeta frontend:

```bash
npm run build
```

---

## Limitaciones actuales

Eco360 corresponde a una implementación académica funcional y no a una infraestructura preparada completamente para producción.

Las principales limitaciones son:

- Los clústeres RabbitMQ y Kafka se encuentran alojados en una misma instancia EC2.
- La pérdida completa de EC2 afecta a todos los componentes desplegados en ella.
- Las colas RabbitMQ son de tipo Classic y no cuentan con replicación mediante Quorum Queues.
- Los exchanges propios de RabbitMQ son de tipo Direct.
- No se ha incorporado un exchange Topic propio.
- El frontend utilizado durante las pruebas finales se ejecuta localmente.
- Kafka UI se conecta al entorno AWS mediante túneles SSH en modo de solo lectura.
- RabbitMQ Admin utiliza el scope de escritura de pedidos en lugar de un scope administrativo independiente.
- No se ha implementado Transactional Outbox.
- No se garantiza procesamiento exactamente una vez en todo el sistema.
- No se realizaron nuevas pruebas de rendimiento sobre el clúster final de AWS.
- El inicio de los microservicios en EC2 requiere cargar previamente las variables de entorno correspondientes.

Estas limitaciones representan oportunidades de mejora para futuras versiones del proyecto.

---

## Mejoras futuras

### Infraestructura

- [ ] Distribuir los nodos RabbitMQ entre diferentes servidores.
- [ ] Distribuir los brokers Kafka entre diferentes servidores.
- [ ] Distribuir ZooKeeper entre diferentes servidores.
- [ ] Desplegar el frontend mediante Amazon S3 y CloudFront.
- [ ] Implementar balanceadores de carga.
- [ ] Automatizar el inicio de microservicios.
- [ ] Automatizar despliegues mediante CI/CD.
- [ ] Implementar infraestructura como código.

### RabbitMQ

- [ ] Incorporar exchanges personalizados de tipo Topic.
- [ ] Implementar Quorum Queues.
- [ ] Configurar mecanismos de failover para los clientes.
- [ ] Incorporar un scope administrativo independiente.
- [ ] Mejorar la recuperación de mensajes almacenados en DLQ.

### Apache Kafka

- [ ] Implementar TLS y autenticación entre clientes y brokers.
- [ ] Evaluar la migración de ZooKeeper a KRaft.
- [ ] Incorporar idempotencia a nivel de consumidor.
- [ ] Implementar Transactional Outbox.
- [ ] Automatizar la recuperación de eventos almacenados en DLT.
- [ ] Realizar pruebas de rendimiento sobre el clúster final.
- [ ] Realizar pruebas controladas de tolerancia a fallos.

### Seguridad y calidad

- [ ] Implementar AWS Secrets Manager o una alternativa segura.
- [ ] Fortalecer la seguridad de las integraciones API Gateway y EC2.
- [ ] Incorporar verificación completa de certificados PostgreSQL.
- [ ] Implementar monitoreo centralizado.
- [ ] Incorporar métricas y alertas.
- [ ] Ampliar las pruebas unitarias y de integración.
- [ ] Automatizar pruebas de seguridad.

---

## Conclusión

Eco360 demuestra la integración de una aplicación web, microservicios REST seguros, persistencia de información en la nube y tecnologías de mensajería orientadas a eventos.

Durante su evolución se incorporaron Amazon Cognito, Amazon API Gateway, Amazon EC2 y Amazon RDS, permitiendo trasladar los servicios de negocio desde un entorno local hacia una infraestructura cloud.

La implementación de RabbitMQ y Apache Kafka mediante clústeres de tres nodos permitió demostrar el procesamiento asíncrono, la distribución de eventos, la replicación Kafka y el manejo controlado de mensajes fallidos.

Las pruebas funcionales realizadas permitieron comprobar la comunicación entre Angular, los microservicios, PostgreSQL y los sistemas de mensajería, manteniendo la consistencia del inventario durante las operaciones verificadas.

Asimismo, los microservicios administrativos permiten gestionar recursos RabbitMQ y Kafka mediante APIs REST protegidas, separando estas responsabilidades de la lógica principal del negocio.

El proyecto establece una base funcional para evolucionar hacia una arquitectura Cloud Native más escalable, resiliente, segura y administrable.

---

## 🎓 Contexto académico

**Proyecto:** Eco360

**Institución:** Duoc UC

**Asignatura:** Desarrollo Cloud Native I — DSY1107

**Evaluación:** Evaluación Final Transversal (EFT)

**Área:** Ingeniería en Informática — Desarrollo de Software

**Año:** 2026

---

♻️ **Eco360 — Tecnología aplicada a la gestión de materiales reciclados.**
