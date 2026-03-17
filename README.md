# Family Finance API

API backend de **Family Finance**, un proyecto de portfolio orientado a centralizar la gestión financiera del hogar, el acceso compartido entre miembros de la familia y la generación de predicciones presupuestarias.

Este servicio está desarrollado con **Spring Boot 3**, **Java 21**, **Spring Security**, **JPA** y **MySQL**. Expone el dominio principal de negocio y coordina las peticiones de predicción contra un microservicio dedicado de machine learning.

## Descripción

La API es el núcleo del sistema. Se encarga de:

- Autenticación y autorización con JWT
- Registro de usuarios, login y gestión de perfil
- Gestión de familias y miembros familiares
- Registro de gastos e ingresos
- Reglas de ingresos recurrentes
- Gestión de categorías
- Flujos por email como verificación, invitaciones y recuperación de contraseña
- Solicitudes protegidas al servicio de predicción

## Capacidades principales

- API REST con separación clara por dominios
- Validación de entrada y gestión centralizada de errores
- Seguridad en endpoints mediante Spring Security
- Reglas de acceso por usuario, rol y familia
- Integración SMTP para emails transaccionales
- Integración con FastAPI para proyecciones financieras a 12 meses

## Principales áreas de la API

- `/api/auth`
- `/api/users`
- `/api/families`
- `/api/family-members`
- `/api/family-member-invitations`
- `/api/categories`
- `/api/expenses`
- `/api/income-entries`
- `/api/income-rules`
- `/api/reset-password`
- `/api/predictions`

## Stack tecnológico

- Java 21
- Spring Boot 3.5
- Spring Web
- Spring Data JPA
- Spring Security
- Spring Validation
- Spring Mail
- Spring Actuator
- MySQL 8
- JWT (`jjwt`)

## Estructura del proyecto

```text
src/main/java/com/alejandrodev/familyfinanceapi/
  controllers/         Endpoints REST
  dto/                 Modelos de petición y respuesta
  entities/            Entidades JPA
  repositories/        Capa de acceso a datos
  services/            Lógica de negocio
  security/            JWT, filtros y handlers de autenticación
  exception/           Gestión global de errores
  specification/       Soporte para filtrado y consultas
```

## Desarrollo en local

### Requisitos

- Java 21
- MySQL 8
- Maven Wrapper incluido en el repositorio

### Variables de entorno

Puedes usar como referencia los valores de `.env.example`:

```bash
SPRING_DATASOURCE_URL=jdbc:mysql://127.0.0.1:3307/family_finance_mono?serverTimezone=Europe/Madrid&useSSL=false&allowPublicKeyRetrieval=true
SPRING_DATASOURCE_USERNAME=root
SPRING_DATASOURCE_PASSWORD=

SPRING_MAIL_HOST=
SPRING_MAIL_PORT=2525
SPRING_MAIL_USERNAME=
SPRING_MAIL_PASSWORD=

APP_FRONTEND_URL=http://localhost:3000
APP_PREDICTION_BASE_URL=http://localhost:8000
APP_PREDICTION_CONNECT_TIMEOUT_MS=3000
APP_PREDICTION_READ_TIMEOUT_MS=10000
```

### Ejecutar la aplicación

```bash
chmod +x mvnw
./mvnw spring-boot:run
```

La API arrancará en `http://localhost:8080`.

### Arranque con datos demo

Si quieres cargar una familia demo reproducible al arrancar la API, usa el perfil `demo`:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

Ese perfil crea, si no existen ya:

- roles base del sistema
- una familia demo
- un usuario propietario verificado
- un segundo miembro familiar
- categorías base
- 8 meses de ingresos y gastos de ejemplo

Credenciales demo:

```text
email: demo@familyfinance.com
password: Demo123!
```

El seed es idempotente: si ese usuario ya existe, no vuelve a duplicar datos.

## Build y testing

```bash
./mvnw test
./mvnw package
```

Los tests de integración básica arrancan con el perfil `test` y una base H2 en memoria, por lo que no necesitan una instancia real de MySQL para ejecutarse.

## Docker

Este proyecto usa una build multi-stage y forma parte del entorno completo definido en Docker Compose.

Desde la raíz del repositorio:

```bash
docker compose up --build
```

Base URL de la API:

```text
http://localhost:8080/api
```

## Integración con predicciones

La API no ejecuta la lógica de machine learning internamente. En su lugar, envía peticiones autorizadas a `family-finance-model-service`, que devuelve una previsión a 12 meses de ingresos, gastos y balance. Esto permite separar correctamente la lógica de negocio, la inferencia online y el entrenamiento offline.

## Proyectos relacionados

- `family-finance-web`: frontend de usuario
- `family-finance-model-service`: servicio FastAPI de predicción
- `family-finance-ml-jobs`: jobs batch de exportación y entrenamiento
