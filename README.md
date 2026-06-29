# Módulo de Catálogo General de Cuentas Contables (Backend)

Este repositorio contiene el backend del módulo de **Catálogo General de Cuentas Contables**, diseñado como parte del sistema ERP Gubernamental de Ecuador. Su propósito principal es gestionar la estructura de cuentas contables de forma jerárquica, además de configurar los niveles permitidos y registrar los movimientos contables (Debe/Haber).

## 🚀 Tecnologías Principales
*   **Java 17** (Microsoft JDK)
*   **Spring Boot 3.1.5**
    *   Spring Web (REST APIs)
    *   Spring Data JPA (Acceso a Datos)
    *   Spring Validation (Validaciones de negocio a nivel API)
*   **PostgreSQL 16** (Motor de Base de Datos)
*   **Docker & Docker Compose** (Orquestación del entorno local de base de datos)
*   **MapStruct 1.5.5** (Mapeo eficiente entre Entidades y DTOs)
*   **Lombok** (Generación automática de código)
*   **Springdoc OpenAPI v2** (Documentación Swagger para APIs)

---

## 🛠️ Arquitectura y Diseño de Base de Datos

El sistema implementa una estructura jerárquica para las cuentas contables basada en **Ruta Materializada (Materialized Path)** mediante códigos formateados (por ejemplo: `1`, `1.1`, `1.1.01`, etc.).

### Entidades Clave
1.  **Nivel de Catálogo (`NivelCatalogo`)**: Configura las reglas de estructura por nivel, especificando el número de dígitos y si se requiere o no separador.
2.  **Cuenta Contable (`CuentaContable`)**: Define las cuentas contables del catálogo. Pueden ser:
    *   **Agrupadoras (`A`)**: Acumulan saldos y pueden poseer subcuentas. No se les puede registrar transacciones directamente.
    *   **Movimiento (`M`)**: Cuentas terminales sobre las cuales se aplican transacciones contables directas.
3.  **Movimiento de Cuenta (`MovimientoCuenta`)**: Registra las transacciones asociadas (Débito/Crédito) asociadas a cuentas tipo `M`.

---

## 📦 Prerrequisitos
Asegúrate de contar con los siguientes elementos instalados en tu máquina:
*   [Docker Desktop](https://www.docker.com/products/docker-desktop/) (u otro motor compatible con Compose)
*   [Java 17 JDK](https://learn.microsoft.com/en-us/java/openjdk/download)
*   [Apache Maven 3.6+](https://maven.apache.org/)

---

## ⚙️ Configuración y Despliegue Local

Sigue estos pasos para levantar el entorno de desarrollo backend de manera local:

### 1. Levantar la Base de Datos (PostgreSQL)
El proyecto incluye un entorno preconfigurado con Docker Compose. Ejecuta el siguiente comando en la raíz del proyecto para iniciar la base de datos:

```bash
docker compose up -d
```

Este servicio levantará una instancia de PostgreSQL en `localhost:5432` con las siguientes credenciales:
*   **Base de datos:** `erp_catalogo`
*   **Usuario:** `postgres`
*   **Contraseña:** `postgres`

### 2. Ejecutar la Aplicación Spring Boot
Con la base de datos iniciada, ejecuta el siguiente comando en la carpeta raíz del proyecto para compilar y arrancar el backend:

```bash
mvn spring-boot:run
```

El servidor backend se iniciará en el puerto **`8080`**.

---

## 📖 Documentación de la API (Swagger UI)

Una vez que la aplicación esté corriendo, podrás visualizar la documentación interactiva en formato Swagger OpenAPI en la siguiente dirección:

👉 **[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)**

Desde allí, podrás probar de manera directa todos los endpoints y verificar los esquemas de petición y respuesta (JSON).

---

## 🛣️ Endpoints Principales (v1)

### 📌 Cuentas Contables (`/api/v1/cuentas`)
*   `POST /` - Crear una nueva cuenta contable (valida la estructura según la configuración del nivel actual).
*   `GET /{id}` - Obtener el detalle de una cuenta por ID.
*   `GET /codigo/{codigo}` - Buscar una cuenta por su código contable (ej. `1.1.01`).
*   `GET /` - Listar todas las cuentas en formato plano.
*   `GET /paginado` - Listar cuentas con paginación y filtros avanzados (por descripción, código, nivel, o tipo).
*   `PUT /{id}` - Actualizar los datos de una cuenta (no permite modificar el código).
*   `DELETE /{id}` - Eliminar una cuenta (no se permite si contiene subcuentas asociadas).
*   `GET /arbol` - Retorna el catálogo estructurado en forma de **árbol jerárquico** completo.
*   `GET /arbol/{id}` - Retorna un subárbol jerárquico desde un nodo específico.

### 📌 Niveles del Catálogo (`/api/v1/niveles`)
*   `POST /` - Registrar la configuración de un nuevo nivel jerárquico.
*   `GET /` - Listar todos los niveles configurados.
*   `GET /{id}` - Consultar un nivel específico.
*   `PUT /{id}` - Actualizar la configuración de un nivel.
*   `DELETE /{id}` - Eliminar un nivel.

### 📌 Movimientos Contables (`/api/v1/movimientos`)
*   `POST /` - Registrar un movimiento (Debe/Haber). Valida que la cuenta asociada sea tipo `M` (Movimiento).
*   `GET /` - Listar todos los movimientos contables registrados.
*   `GET /{id}` - Consultar los detalles de un movimiento específico.
*   `GET /cuenta/{cuentaId}` - Listar todos los movimientos registrados en una cuenta contable específica.
*   `DELETE /{id}` - Eliminar un movimiento.
