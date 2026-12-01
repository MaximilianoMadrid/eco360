
# ♻️ Eco360 — Gestión de pedidos e inventario de materiales reciclados

![Angular](https://img.shields.io/badge/Angular-19-DD0031?logo=angular)
![Java](https://img.shields.io/badge/Java-17-ED8B00)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.1-6DB33F?logo=springboot)
![Kafka](https://img.shields.io/badge/Apache%20Kafka-Streaming-231F20?logo=apachekafka)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-AMQP-FF6600?logo=rabbitmq)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker)
![AWS](https://img.shields.io/badge/AWS-Cognito-FF9900)

## 📖 Descripción del proyecto

Eco360 es una aplicación web orientada a la gestión y logística de retiro de materiales reciclados, permitiendo administrar pedidos, controlar inventarios y mantener la trazabilidad de las operaciones realizadas dentro del sistema.

El proyecto implementa una arquitectura basada en microservicios, utilizando Angular para el frontend, Spring Boot para el backend, Amazon Cognito para la autenticación y autorización de usuarios, RabbitMQ para la mensajería asíncrona y Apache Kafka para el streaming de eventos.

**Contexto académico:** Proyecto desarrollado para la asignatura Desarrollo Cloud Native I (DSY1107), Duoc UC.

**Evaluaciones:** EP5 — Implementación y EP6 — Presentación.

**Rama de desarrollo:** `feature/kafka-ep5`.

Actualmente, Eco360 utiliza una arquitectura híbrida, manteniendo la autenticación en AWS y la ejecución local de los microservicios, bases de datos y tecnologías de mensajería.

---

## 📑 Contenido

- [Funcionalidades](#funcionalidades)
- [Tecnologías](#tecnologías)
- [Arquitectura](#arquitectura)
- [Estructura del repositorio](#estructura-del-repositorio)
- [Requisitos](#requisitos)
- [Ejecución local](#ejecución-local)
- [Seguridad y autenticación](#seguridad-y-autenticación)
- [API REST](#api-rest)
- [RabbitMQ](#rabbitmq)
- [Apache Kafka](#apache-kafka)
- [Administración Kafka](#administración-kafka)
- [Consumer Groups](#consumer-groups)
- [Gestión de errores](#gestión-de-errores)
- [Coexistencia RabbitMQ y Kafka](#coexistencia-rabbitmq-y-kafka)
- [Pruebas de rendimiento](#pruebas-de-rendimiento)
- [Pruebas de integración](#pruebas-de-integración)
- [Solución de problemas](#solución-de-problemas)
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
- Publicación automática de eventos Kafka asociados al ciclo de vida del pedido.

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
- Flujo de autorización mediante código y PKCE.
- Validación de JWT mediante Spring Security.
- Autorización mediante scopes personalizados.
- Protección de endpoints administrativos.
- Configuración CORS para el frontend.

### 📨 Mensajería y streaming

- Publicación y consumo de mensajes RabbitMQ.
- Confirmaciones ACK y NACK.
- Dead Letter Queues (DLQ).
- Publicación y consumo de eventos Apache Kafka.
- Eventos estructurados mediante DTO.
- Serialización JSON.
- Productores idempotentes.
- Consumer Groups independientes.
- Procesamiento concurrente.
- Control de offsets y lag.
- Reintentos automáticos.
- Dead Letter Topics (DLT).
- Administración de tópicos mediante API REST.
- Monitoreo mediante Kafka UI y RabbitMQ Management.

---

## Tecnologías

| Capa | Tecnologías |
|---|---|
| Frontend | Angular 19, TypeScript, HTML, CSS |
| Autenticación frontend | AWS Amplify 6 |
| Backend | Java 17, Spring Boot 4.1.1 |
| API REST | Spring Web MVC |
| Persistencia | Spring Data JPA, H2 |
| Seguridad | Spring Security, OAuth 2.0, JWT |
| Identidad | Amazon Cognito |
| Mensajería | RabbitMQ, Spring AMQP |
| Streaming | Apache Kafka, Spring Kafka |
| Coordinación Kafka | Apache ZooKeeper |
| Administración Kafka | Kafka AdminClient |
| Monitoreo | Kafka UI, RabbitMQ Management |
| Contenedores | Docker, Docker Compose |
| Cloud | Amazon Cognito, API Gateway, EC2, S3, CloudFront |
| Herramientas | Maven, npm, Git, GitHub, Postman |

---

## Arquitectura

### Arquitectura híbrida de Eco360

```mermaid
flowchart TD
    U[Usuario] --> A[Frontend Angular :4200]

    A <-->|OAuth 2.0 y JWT| C[Amazon Cognito AWS]

    A -->|REST + JWT| P[ms-pedidos :8888]
    A -->|REST + JWT| I[ms-inventario :8889]

    P <-->|Reserva y liberacion REST| I

    P --> HP[(H2 Pedidos)]
    I --> HI[(H2 Inventario)]

    P -->|Mensajeria asincrona| R[RabbitMQ]

    R --> N[Notificaciones]
    R --> T[Tickets]
    R --> V[Inventario]
    R --> DLQ[Dead Letter Queues]

    P --> KP[Topic Pedidos]
    KP --> I

    I --> KI[Topic Inventario]
    KI --> P

    subgraph K[Cluster Apache Kafka]
        Z[ZooKeeper]
        B1[Broker 1]
        B2[Broker 2]

        Z -.-> B1
        Z -.-> B2
        B1 <-->|Replicacion| B2

        KP
        KI
        DLT[Dead Letter Topics]
    end

    P -.-> DLT
    I -.-> DLT

    KA[ms-kafka-admin :8891] --> K
    RA[ms-rabbit-admin] --> R

    UI[Kafka UI :8082] --> K
    RM[RabbitMQ Management :15672] --> R
```

### Responsabilidades de los microservicios

| Microservicio | Responsabilidad |
|---|---|
| ms-pedidos | Gestión de pedidos y coordinación del inventario |
| ms-inventario | Gestión de materiales y disponibilidad de stock |
| ms-rabbit-admin | Administración de colas, exchanges y bindings RabbitMQ |
| ms-kafka-admin | Administración de tópicos, particiones, configuraciones y Consumer Groups |

### Flujo de creación de un pedido

```mermaid
sequenceDiagram
    actor U as Usuario
    participant A as Angular
    participant P as ms-pedidos
    participant I as ms-inventario
    participant K as Kafka
    participant R as RabbitMQ

    U->>A: Crear pedido
    A->>P: POST /api/pedidos + JWT
    P->>I: Solicitar reserva de stock
    I->>I: Actualizar inventario H2
    I-->>P: Reserva exitosa
    I-->>K: STOCK_RESERVADO
    P->>P: Guardar pedido en H2
    P-->>R: PEDIDO_CREADO
    P-->>K: PEDIDO_CREADO
    P-->>A: HTTP 201 Created
    K-->>I: Consumir evento de pedido
    K-->>P: Consumir evento de inventario
    R-->>P: Procesar tareas asincronas
```

### Consideraciones de arquitectura

La reserva y liberación real del stock se realiza mediante comunicación REST entre los microservicios.

Kafka permite registrar y comunicar los cambios realizados en el sistema, evitando que los consumidores ejecuten nuevamente operaciones que ya fueron realizadas por la lógica de negocio.

RabbitMQ continúa gestionando tareas asíncronas como notificaciones, tickets y registros de inventario.

Las publicaciones Kafka se realizan después de confirmar la transacción cuando existe una transacción activa.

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
│   │       │   └── kafka/
│   │       │       ├── config/
│   │       │       ├── dto/
│   │       │       ├── producer/
│   │       │       └── consumer/
│   │       └── resources/
│   │           └── application.properties
│   │
│   ├── ms-inventario/
│   │   ├── pom.xml
│   │   └── src/main/
│   │       ├── java/
│   │       │   └── kafka/
│   │       │       ├── config/
│   │       │       ├── dto/
│   │       │       ├── producer/
│   │       │       └── consumer/
│   │       └── resources/
│   │           └── application.properties
│   │
│   ├── ms-rabbit-admin/
│   └── ms-kafka-admin/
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

La estructura anterior representa una vista simplificada de los principales componentes del proyecto.

---

## Requisitos

Para ejecutar Eco360 se requiere:

- JDK compatible con el proyecto, con Java 17 como objetivo de compilación.
- Apache Maven.
- Node.js compatible con Angular 19.
- Node.js 22 recomendado.
- npm.
- Docker Desktop.
- Docker Compose.
- Git.
- Git Bash para ejecutar los scripts en Windows.
- Conexión a internet para utilizar Amazon Cognito.
- User Pool de Cognito configurado.
- Postman (opcional).

Se recomienda disponer de memoria suficiente para ejecutar los contenedores Docker, los microservicios Java y Angular de manera simultánea.

---

## Ejecución local

### 1. Clonar el repositorio

```bash
git clone <URL_DEL_REPOSITORIO>
cd eco360
git switch feature/kafka-ep5
```

### 2. Levantar RabbitMQ

```bash
cd pedidos360-backend
docker compose -f docker-compose.yml up -d
```

### 3. Levantar Apache Kafka

Desde la misma carpeta:

```bash
docker compose -f docker-compose.kafka.yml up -d
```

### 4. Verificar los contenedores

```bash
docker ps
```

Los contenedores esperados son:

| Contenedor | Función | Puerto |
|---|---|---|
| eco360-rabbitmq | Broker RabbitMQ | 5672 |
| eco360-zookeeper | Coordinación Kafka | Interno |
| eco360-kafka1 | Broker Kafka 1 | 9092 |
| eco360-kafka2 | Broker Kafka 2 | 9093 |
| eco360-kafka-ui | Administración Kafka | 8082 |

### 5. Crear los tópicos Kafka

```bash
bash scripts/crear-y-verificar-topics.sh
```

Verificar los tópicos:

```bash
docker exec eco360-kafka1 kafka-topics --bootstrap-server kafka1:29092 --list
```

### 6. Compilar el backend

Desde `pedidos360-backend`:

```bash
mvn clean package -DskipTests
```

### 7. Iniciar los microservicios

Ejecutar cada microservicio en una terminal independiente.

#### ms-inventario

```bash
cd ms-inventario
mvn spring-boot:run
```

#### ms-pedidos

Desde la carpeta backend, en otra terminal:

```bash
cd ms-pedidos
mvn spring-boot:run
```

#### ms-rabbit-admin

```bash
cd ms-rabbit-admin
mvn spring-boot:run
```

#### ms-kafka-admin

```bash
cd ms-kafka-admin
mvn spring-boot:run
```

### 8. Iniciar Angular

Desde la raíz del repositorio:

```bash
cd pedidos360-front
npm ci
npm start
```

### 9. Acceder a las aplicaciones

| Servicio | Dirección |
|---|---|
| Frontend Angular | http://localhost:4200 |
| ms-pedidos | http://localhost:8888 |
| ms-inventario | http://localhost:8889 |
| ms-kafka-admin | http://localhost:8891 |
| RabbitMQ Management | http://localhost:15672 |
| Kafka UI | http://localhost:8082 |

El puerto de `ms-rabbit-admin` debe consultarse en su archivo `application.properties`.

### 10. Detener la infraestructura

```bash
cd pedidos360-backend

docker compose -f docker-compose.kafka.yml down

docker compose -f docker-compose.yml down
```

No utilizar la opción `-v` si se desea conservar los datos almacenados en los volúmenes Docker.

---

## Seguridad y autenticación

Eco360 utiliza Amazon Cognito como proveedor de identidad.

El frontend Angular utiliza AWS Amplify para gestionar el inicio de sesión y obtener un access token JWT.

El interceptor HTTP incorpora automáticamente el token en las solicitudes:

```http
Authorization: Bearer <ACCESS_TOKEN>
```

Los microservicios validan el token mediante Spring Security y verifican los scopes correspondientes.

### Scopes OAuth 2.0

| Recurso | Permiso | Scope |
|---|---|---|
| Pedidos | Lectura | rs-api-pedidos/pedidos-read |
| Pedidos | Escritura | rs-api-pedidos/pedidos-write |
| Inventario | Lectura | rs-api-inventario/inventario-read |
| Inventario | Escritura | rs-api-inventario/inventario-write |
| Administración Kafka | Administración | Scope específico configurado en Cognito |

El nombre exacto del scope administrativo debe coincidir con la configuración de seguridad de `ms-kafka-admin`.

### Configuración de entornos Angular

El archivo de configuración se encuentra en:

```text
pedidos360-front/src/app/app.env.ts
```

El frontend permite seleccionar entre dos entornos:

```typescript
type Entorno = 'local' | 'aws';

entorno: 'local' as Entorno,
```

#### Entorno local

```typescript
pedidosLocalBaseUrl: 'http://localhost:8888',

inventarioLocalBaseUrl: 'http://localhost:8889',
```

#### Entorno AWS

```typescript
apiGatewayBaseUrl:
  'https://<API_ID>.execute-api.<REGION>.amazonaws.com/test',
```

Para trabajar localmente no es necesario mantener una instancia EC2 activa.

La autenticación mediante Cognito continúa funcionando desde AWS.

Para utilizar el entorno AWS se debe verificar la disponibilidad de API Gateway y el despliegue correspondiente de los microservicios.

### Validación de seguridad

| Situación | Respuesta HTTP |
|---|---|
| Solicitud sin JWT | 401 Unauthorized |
| JWT inválido o expirado | 401 Unauthorized |
| JWT válido sin permisos suficientes | 403 Forbidden |
| JWT válido y autorizado | 200 OK o código correspondiente |

No se deben publicar contraseñas, secretos OAuth, tokens JWT reales ni claves privadas dentro del repositorio.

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
  "producto": "Vidrio EP5",
  "cantidad": 50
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

#### Crear material

```json
{
  "producto": "Vidrio EP5",
  "stock": 500,
  "unidad": "kg"
}
```

#### Reservar o liberar stock

```json
{
  "producto": "Vidrio EP5",
  "cantidad": 50
}
```

---

## RabbitMQ

RabbitMQ se utiliza para gestionar tareas asíncronas asociadas a la creación de pedidos.

### Exchanges

| Exchange | Tipo | Responsabilidad |
|---|---|---|
| eco360.pedidos.direct | Direct | Distribución de mensajes |
| eco360.dlx | Direct | Enrutamiento de mensajes fallidos |

### Colas principales y DLQ

| Cola principal | Dead Letter Queue |
|---|---|
| eco360.cola.notificaciones | eco360.cola.notificaciones.dlq |
| eco360.cola.tickets | eco360.cola.tickets.dlq |
| eco360.cola.inventario | eco360.cola.inventario.dlq |

### Formato del mensaje

```text
PEDIDO_CREADO|<id>|<producto>|<cantidad>
```

Ejemplo:

```text
PEDIDO_CREADO|8|Vidrio EP5|50
```

### Confirmaciones

- ACK: confirma que el mensaje fue procesado correctamente.
- NACK: indica que el mensaje no pudo procesarse.
- DLQ: almacena mensajes rechazados según la configuración de dead-lettering.

### Administración RabbitMQ

El proyecto incluye un microservicio independiente para administrar:

- Colas.
- Exchanges.
- Bindings.
- Creación de recursos.
- Eliminación controlada de recursos de laboratorio.

Las operaciones administrativas requieren autenticación y permisos correspondientes.

---

## Apache Kafka

Apache Kafka se incorpora como plataforma de streaming de eventos, permitiendo comunicar los cambios realizados en pedidos e inventario.

### Infraestructura

El entorno actual utiliza:

- 1 nodo ZooKeeper.
- 2 brokers Kafka.
- Kafka UI.
- Docker Compose.
- 2 tópicos principales.
- 2 Dead Letter Topics.
- Tópicos adicionales de laboratorio.

### Configuración de tópicos

| Tópico | Particiones | Réplicas | Retención |
|---|---:|---:|---|
| eco360.pedidos.eventos | 2 | 2 | 7 días |
| eco360.inventario.eventos | 2 | 2 | 3 días |
| eco360.pedidos.eventos.DLT | 2 | 2 | 14 días |
| eco360.inventario.eventos.DLT | 2 | 2 | 14 días |
| eco360-lab-carga | 3 | 2 | 24 horas |
| eco360-lab-prueba | 2 | 2 | Según configuración |

Se utiliza la política de limpieza `delete` para eliminar registros antiguos de acuerdo con la retención configurada.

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
  "pedidoId": 8,
  "producto": "Vidrio EP5",
  "cantidad": 50,
  "estado": "EN_CLASIFICACION",
  "fechaEvento": "2026-12-01T20:37:01Z"
}
```

### Ejemplo de evento de inventario

```json
{
  "eventoId": "564430a5-8f0a-415f-9b30-b01c79f4c40b",
  "tipoEvento": "STOCK_LIBERADO",
  "productoId": 7,
  "producto": "Vidrio EP5",
  "stock": 500,
  "unidad": "kg",
  "fechaEvento": "2026-12-01T20:57:55Z"
}
```

### Diseño de eventos

| Campo | Responsabilidad |
|---|---|
| eventoId | Identificador único del evento |
| tipoEvento | Identificación de la operación |
| pedidoId / productoId | Identificador de la entidad |
| producto | Material relacionado |
| cantidad | Cantidad solicitada |
| stock | Cantidad disponible |
| unidad | Unidad de medida |
| estado | Estado actual del pedido |
| fechaEvento | Fecha y hora de la operación |

Los eventos utilizan DTO tipados y restricciones de validación para garantizar una estructura coherente.

### Productores Kafka

Los productores utilizan `KafkaTemplate` para publicar eventos JSON.

Como clave del mensaje se utiliza el identificador del pedido o producto.

Esto permite mantener el orden de los eventos asociados a una misma entidad dentro de su partición.

### Consumidores Kafka

Los consumidores utilizan `@KafkaListener` para recibir eventos desde los tópicos configurados.

Sus responsabilidades incluyen:

- Recepción de eventos.
- Deserialización JSON.
- Validación de DTO.
- Identificación del tipo de evento.
- Procesamiento y registro de eventos.
- Gestión de excepciones.
- Confirmación de offsets.

### Configuración Kafka

```properties
spring.kafka.bootstrap-servers=${KAFKA_BOOTSTRAP_SERVERS:localhost:9092,localhost:9093}

spring.kafka.producer.acks=all
spring.kafka.producer.retries=3
spring.kafka.producer.properties.enable.idempotence=true

spring.kafka.consumer.auto-offset-reset=earliest
spring.kafka.consumer.enable-auto-commit=false

spring.kafka.listener.ack-mode=record
spring.kafka.listener.concurrency=2

eco360.kafka.retry.interval-ms=1000
eco360.kafka.retry.max-attempts=2
eco360.kafka.test.failures-enabled=false
```

La idempotencia del productor ayuda a evitar duplicados asociados a determinados reintentos de publicación, pero no garantiza exactamente una vez en todo el flujo de negocio.

---

## Administración Kafka

El microservicio `ms-kafka-admin` permite administrar la infraestructura Kafka mediante una API REST.

Utiliza `AdminClient` para comunicarse directamente con los brokers.

### Funcionalidades

- Listar tópicos.
- Consultar configuraciones de tópicos.
- Crear tópicos.
- Eliminar tópicos de laboratorio.
- Modificar políticas de retención.
- Aumentar el número de particiones.
- Consultar factores de replicación.
- Consultar Consumer Groups.
- Consultar miembros de los grupos.
- Consultar offsets.
- Monitorear lag.

### Endpoints principales

Puerto: `8891`

| Método | Endpoint | Descripción |
|---|---|---|
| GET | /api/kafka/topics | Listar tópicos |
| GET | /api/kafka/topics/{nombre} | Consultar tópico |
| POST | /api/kafka/topics | Crear tópico |
| PATCH | /api/kafka/topics/{nombre}/retention | Modificar retención |
| PATCH | /api/kafka/topics/{nombre}/partitions | Aumentar particiones |
| DELETE | /api/kafka/topics/{nombre} | Eliminar tópico |
| GET | /api/kafka/groups | Consultar grupos |

Para conocer las rutas adicionales de administración, consultar los controladores del microservicio.

Las operaciones de modificación y eliminación de tópicos de laboratorio se restringen mediante el prefijo:

```text
eco360-lab-
```

Esto permite proteger los tópicos utilizados por la lógica de negocio.

---

## Consumer Groups

Se implementan dos grupos de consumidores independientes.

| Consumer Group | Tópico consumido | Consumidores |
|---|---|---:|
| eco360-pedidos-group | eco360.inventario.eventos | 2 |
| eco360-inventario-group | eco360.pedidos.eventos | 2 |

Cada grupo permite distribuir el procesamiento de eventos entre las particiones disponibles.

### Consultar los grupos

```bash
docker exec eco360-kafka1 kafka-consumer-groups --bootstrap-server kafka1:29092 --list
```

### Consultar el grupo de pedidos

```bash
docker exec eco360-kafka1 kafka-consumer-groups --bootstrap-server kafka1:29092 --describe --group eco360-pedidos-group
```

### Consultar el grupo de inventario

```bash
docker exec eco360-kafka1 kafka-consumer-groups --bootstrap-server kafka1:29092 --describe --group eco360-inventario-group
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

Un lag igual a cero indica que el grupo se encuentra al día respecto a los registros disponibles.

Durante las pruebas se comprobó la acumulación de mensajes al detener temporalmente un consumidor y su recuperación automática tras reiniciarlo.

También se verificó la reasignación de particiones al modificar la concurrencia.

---

## Gestión de errores

Apache Kafka incorpora una política centralizada de manejo de excepciones.

### Componentes utilizados

- DefaultErrorHandler.
- FixedBackOff.
- DeadLetterPublishingRecoverer.
- Validación de DTO.
- Logging de errores y reintentos.

### Estrategia de procesamiento

```mermaid
flowchart TD
    A[Evento recibido] --> B{Evento valido?}

    B -->|No| D[Dead Letter Topic]

    B -->|Si| C{Procesamiento correcto?}

    C -->|Si| E[Confirmar offset]

    C -->|Error recuperable| F[Reintentar procesamiento]

    F --> G{Procesamiento exitoso?}

    G -->|Si| E
    G -->|No| D

    C -->|Error no recuperable| D

    D --> H[Analisis posterior]
```

### Errores no recuperables

- JSON mal formado.
- DTO inválido.
- Tipo de evento desconocido.

Estos mensajes son enviados directamente al DLT correspondiente.

### Errores sujetos a reintentos

Se configura un intento inicial y dos reintentos adicionales.

```text
Intento 1
    ↓
Reintento 1
    ↓
Reintento 2
    ↓
Dead Letter Topic
```

El intervalo entre reintentos es de 1.000 milisegundos.

### Resultados de las pruebas de errores

| Prueba | Resultado |
|---|---|
| JSON inválido | Enviado a DLT |
| DTO inválido | Enviado a DLT |
| Evento desconocido | Enviado a DLT |
| Error simulado en ms-pedidos | Tres intentos y DLT |
| Error simulado en ms-inventario | Tres intentos y DLT |
| Eventos posteriores válidos | Procesados correctamente |

### Mensajes almacenados en DLT

| Tópico | Mensajes de prueba |
|---|---:|
| eco360.inventario.eventos.DLT | 3 |
| eco360.pedidos.eventos.DLT | 2 |
| Total | 5 |

Los errores simulados no corresponden a fallos reales del entorno de producción.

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
    A[Angular] --> B[ms-pedidos]

    B --> C[Reserva REST de inventario]
    C --> D[(Persistencia H2)]

    B --> R[RabbitMQ]
    B --> K[Apache Kafka]

    R --> N[Notificaciones]
    R --> T[Tickets]
    R --> I[Registro inventario]

    N --> ACK[Confirmaciones ACK]
    T --> ACK
    I --> ACK

    K --> E[PEDIDO_CREADO]
    E --> F[ms-inventario Consumer]
```

### Evidencia de funcionamiento conjunto

Durante la creación del pedido ID 8, correspondiente a 50 kg de Vidrio EP5, se comprobó el funcionamiento simultáneo de ambas tecnologías.

#### RabbitMQ

```text
[TICKETS] Comprobante procesado: PEDIDO_CREADO|8|Vidrio EP5|50

[NOTIFICACIONES] Mensaje procesado

[INVENTARIO] Evento registrado

[TICKETS] ACK enviado

[NOTIFICACIONES] ACK enviado

[INVENTARIO] ACK enviado
```

#### Kafka Producer

```text
[KAFKA-PRODUCER]
Evento=PEDIDO_CREADO
pedidoId=8
topic=eco360.pedidos.eventos
partition=1
offset=2
```

#### Kafka Consumer

```text
[KAFKA-CONSUMER]
PROCESADO
tipo=PEDIDO_CREADO
partition=1
offset=2
```

### Resultados

- RabbitMQ procesó las tres tareas asíncronas.
- Los consumidores enviaron sus confirmaciones ACK.
- Kafka publicó el evento correspondiente al mismo pedido.
- El microservicio de inventario consumió el evento Kafka.
- El inventario mantuvo la consistencia del stock.
- No se produjo un segundo descuento de materiales.

Esto demuestra que ambas tecnologías pueden coexistir dentro de la arquitectura sin interferir en las responsabilidades de la otra.

RabbitMQ y Kafka no necesitan comunicarse directamente entre ellos. Ambos son utilizados por los microservicios según las necesidades de cada operación.

---

## Pruebas de rendimiento

Se implementó un script para realizar pruebas de carga sobre Apache Kafka.

```bash
cd pedidos360-backend
bash scripts/prueba-carga.sh
```

Los resultados se almacenan en:

```text
scripts/resultados/
```

### Configuración de la prueba

| Parámetro | Valor |
|---|---|
| Tópico | eco360-lab-carga |
| Particiones | 3 |
| Réplicas | 2 |
| Mensajes por prueba | 5.000 |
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

### Conclusiones de rendimiento

- Total de mensajes publicados: 20.000.
- Reducción de latencia promedio: 75,8%.
- Throughput cercano a 1.000 mensajes por segundo.
- La configuración alternativa presentó una menor latencia promedio durante las pruebas.

El aumento del tamaño de los lotes y el tiempo de agrupación permitió mejorar el comportamiento del productor bajo las condiciones del laboratorio.

Estos resultados corresponden a pruebas controladas en un entorno local y no representan la capacidad máxima del clúster ni la latencia completa de extremo a extremo.

---

## Pruebas de integración

Se realizaron pruebas funcionales utilizando Angular, Postman, RabbitMQ Management, Kafka UI y los registros de los microservicios.

### Caso de prueba: Vidrio EP5

| Operación | Resultado |
|---|---|
| Crear material | HTTP 201 Created |
| Stock inicial | 500 kg |
| Crear pedido | HTTP 201 Created |
| Pedido generado | ID 8 |
| Cantidad solicitada | 50 kg |
| Stock después de reserva | 450 kg |
| Actualizar estado | HTTP 200 OK |
| Nuevo estado | EN_PROCESO |
| Cancelar pedido | HTTP 200 OK |
| Estado final | CANCELADO |
| Stock recuperado | 500 kg |

### Comportamiento del inventario

```mermaid
flowchart LR
    A[Stock inicial: 500 kg] --> B[Reserva: 50 kg]
    B --> C[Disponible: 450 kg]
    C --> D[Pedido EN_PROCESO]
    D --> E[Pedido CANCELADO]
    E --> F[Stock recuperado: 500 kg]
```

### Trazabilidad del pedido

| Evento | Key | Partición | Offset |
|---|---:|---:|---:|
| PEDIDO_CREADO | 8 | 1 | 2 |
| PEDIDO_ESTADO_ACTUALIZADO | 8 | 1 | 3 |
| PEDIDO_CANCELADO | 8 | 1 | 4 |

Los eventos mantienen la misma clave y partición, conservando su orden dentro del tópico.

### Estado final del clúster Kafka

| Indicador | Resultado |
|---|---:|
| Brokers activos | 2 |
| Particiones en línea | 63/63 |
| Réplicas sincronizadas | 126/126 |
| Réplicas fuera de sincronización | 0 |
| Particiones con replicación insuficiente | 0 |
| Consumer Groups activos | 2 |
| Consumidores activos | 4 |
| Lag final | 0 |
| Nuevos mensajes en DLT durante la integración | 0 |

Las 63 particiones incluyen las correspondientes a los tópicos internos de Kafka.

### Estado final de RabbitMQ

| Indicador | Resultado |
|---|---:|
| Colas principales | 3 |
| Dead Letter Queues | 3 |
| Mensajes pendientes en colas principales | 0 |
| Mensajes sin confirmar | 0 |
| Confirmaciones ACK | Correctas |

### Validación general

- [x] Compilación Maven.
- [x] Compilación Angular.
- [x] Autenticación mediante Cognito.
- [x] Validación de JWT.
- [x] Comunicación REST entre microservicios.
- [x] Creación de materiales.
- [x] Creación de pedidos.
- [x] Reserva de stock.
- [x] Actualización de estados.
- [x] Cancelación de pedidos.
- [x] Liberación de stock.
- [x] Productores Kafka.
- [x] Consumidores Kafka.
- [x] Consumer Groups.
- [x] Control de offsets.
- [x] Monitoreo de lag.
- [x] Reintentos Kafka.
- [x] Dead Letter Topics.
- [x] Administración de tópicos.
- [x] Pruebas de carga.
- [x] Coexistencia RabbitMQ y Kafka.
- [x] Integración funcional desde Angular.

---

## Solución de problemas

| Problema | Posible solución |
|---|---|
| HTTP 401 | Verificar access token y sesión Cognito |
| HTTP 403 | Revisar los scopes del usuario |
| HTTP 400 | Revisar datos enviados y disponibilidad de stock |
| Error CORS | Verificar el origen localhost:4200 |
| Kafka no conecta | Revisar contenedores y bootstrap servers |
| RabbitMQ no conecta | Verificar contenedor y credenciales |
| Consumer Group inexistente | Verificar nombre e iniciar consumidor |
| Lag elevado | Revisar disponibilidad y capacidad del consumidor |
| Mensajes en DLT | Inspeccionar contenido y excepciones |
| Angular apunta a AWS | Revisar selector de entorno en app.env.ts |
| Error al ejecutar scripts | Utilizar Git Bash |
| Error de memoria | Revisar recursos Docker y servicios activos |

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
docker exec eco360-kafka1 kafka-topics --bootstrap-server kafka1:29092 --list
```

### Verificar logs de Kafka

```bash
docker logs eco360-kafka1
```

### Verificar logs de RabbitMQ

```bash
docker logs eco360-rabbitmq
```

### Compilar Angular

```bash
npm run build
```

---

## Mejoras futuras

La versión actual de Eco360 demuestra una arquitectura funcional basada en microservicios y eventos.

Para continuar evolucionando el proyecto se consideran las siguientes mejoras:

- [ ] Ampliar ZooKeeper a tres nodos.
- [ ] Ampliar Kafka a tres brokers.
- [ ] Configurar tres particiones en cada tópico principal.
- [ ] Aumentar el factor de replicación a tres.
- [ ] Implementar un clúster RabbitMQ multinodo.
- [ ] Incorporar exchanges personalizados de tipo topic.
- [ ] Migrar las bases de datos H2 a PostgreSQL.
- [ ] Implementar Amazon RDS.
- [ ] Desplegar la infraestructura Kafka en AWS.
- [ ] Actualizar los microservicios desplegados en EC2.
- [ ] Verificar la integración completa mediante API Gateway.
- [ ] Automatizar despliegues mediante CI/CD.
- [ ] Implementar monitoreo centralizado.
- [ ] Incorporar Transactional Outbox.
- [ ] Implementar idempotencia a nivel de consumidor.
- [ ] Mejorar la recuperación de mensajes fallidos.
- [ ] Implementar TLS y autenticación en los brokers.
- [ ] Ampliar las pruebas automatizadas.

### Alcance actual y arquitectura objetivo

| Componente | Implementación actual | Objetivo futuro |
|---|---|---|
| ZooKeeper | 1 nodo | 3 nodos |
| Kafka | 2 brokers | 3 brokers |
| Particiones principales | 2 | 3 |
| Replicación principal | 2 | 3 |
| RabbitMQ | 1 nodo | Clúster multinodo |
| Base de datos | H2 | PostgreSQL / RDS |
| Infraestructura | Híbrida | Cloud integral |
| Autenticación | Amazon Cognito | Amazon Cognito |

La versión actual no representa un despliegue completo de producción. Su finalidad es demostrar las funcionalidades implementadas y establecer una base para la evolución de la arquitectura.

---

## Conclusión

Eco360 demuestra la integración de una aplicación web, microservicios REST seguros, persistencia de información y tecnologías de mensajería orientadas a eventos.

La incorporación de Apache Kafka permite mejorar la trazabilidad, el procesamiento distribuido y la recuperación de eventos, conservando las funcionalidades asíncronas previamente implementadas mediante RabbitMQ.

Las pruebas funcionales y de rendimiento permitieron comprobar el funcionamiento conjunto de Angular, Spring Boot, Amazon Cognito, RabbitMQ y Apache Kafka, manteniendo la consistencia de los datos durante las operaciones de creación, actualización y cancelación de pedidos.

El proyecto establece una base funcional para evolucionar hacia una arquitectura cloud native más escalable, resiliente y administrable.

---

## 🎓 Contexto académico

**Proyecto:** Eco360

**Institución:** Duoc UC

**Asignatura:** Desarrollo Cloud Native I — DSY1107

**Evaluaciones:** EP5 y EP6

**Área:** Ingeniería en Informática — Desarrollo de Software

---

♻️ **Eco360 — Tecnología aplicada a la gestión de materiales reciclados.**
