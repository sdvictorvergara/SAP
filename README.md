# SAP - Server Administration Panel

Proyecto interdisciplinar individual de 2º CFGS Desarrollo de Aplicaciones Multiplataforma (IES El Rincón, curso 2026-2027). Tema: homelabbing, panel para gestionar servidores.

## Sistema y funcionalidades

SAP permite gestionar servidores domésticos: consultar su estado, encenderlos o apagarlos, mantener sus datos técnicos y ver los servicios que alojan. El acceso se controla por roles: un usuario solo ve los servidores asignados a su rol, salvo el rol `ADMIN`, que los ve todos.

El sistema tiene tres partes que comparten API y base de datos:

| Parte | Carpeta | Descripción |
|---|---|---****|
| Backend | `backend/` | API REST con Spring Boot y MariaDB. |
| Frontend web | `frontend/` | Aplicación React: login, servidores, servicios y ayuda. |
| App Android | `mobile/` | Aplicación Kotlin: login, listado y formulario de servidores. |

Funcionalidades:

- Inicio de sesión con usuario o correo. Las contraseñas se guardan con hash PBKDF2-SHA256.
- CRUD de servidores: nombre, MAC, IPv4/IPv6, SO, CPU, GPU, RAM, almacenamiento y credenciales.
- Encendido y apagado de servidores.
- Filtrado por rol: el creador de un servidor concede acceso a su rol automáticamente.
- Consulta de los servicios de cada servidor (nombre, puerto, descripción y estado).
- Filtro por nombre, IP y estado en la web, y página de ayuda.

## Casos de uso

![Diagrama UC](docs/diagrams/uc_sap.png)

### Actores

| Actor | Descripción |
|-------|-------------|
| Usuario | Persona con sesión iniciada que consulta y gestiona servidores y servicios. |
| Administrador | Usuario con rol `ADMIN`. Hereda todo lo del Usuario y además gestiona qué roles acceden a cada servidor. |

### Descripción de los casos de uso

| ID | Caso de uso | Actor | Descripción | Precondición | Resultado / Errores |
|----|-------------|-------|-------------|--------------|---------------------|
| CU-01 | Iniciar sesión | Usuario | Accede con usuario o correo y contraseña. | Tener cuenta (la crea el administrador). | Se guarda la sesión en `localStorage` y se accede al panel. Error 401 si las credenciales son incorrectas. |
| CU-02 | Cerrar sesión | Usuario | Finaliza la sesión desde el icono de la cabecera. | Sesión iniciada. | Se borra la sesión y se redirige a `/login`. |
| CU-03 | Consultar panel de inicio | Usuario | Ve las tarjetas de servidores, los servicios agrupados y el resumen de estado. | Sesión iniciada. | Datos leídos de la BD (`GET /api/servers`, `GET /api/services`). |
| CU-04 | Listar servidores | Usuario | Muestra todos los servidores con nombre, IPv4 e IPv6. | Sesión iniciada. | Lista de servidores. Si falla la carga, aviso con botón «Reintentar». |
| CU-05 | Filtrar servidores | Usuario | Filtra por nombre o IP y por estado (encendido/apagado). Extiende CU-04. | Estar en la lista de servidores. | Lista filtrada. Error de validación si el texto contiene caracteres no permitidos. |
| CU-06 | Ver detalle de servidor | Usuario | Consulta red, especificaciones y credenciales de un servidor. | El servidor existe. | Ficha del servidor (`GET /api/servers/{id}`). Error 404 si no existe. |
| CU-07 | Añadir servidor | Usuario | Rellena el formulario y crea un servidor nuevo. | Sesión iniciada. | Servidor creado (`POST`, 201). Error 400 si faltan nombre o MAC; la IPv4 se valida en el formulario. |
| CU-08 | Editar servidor | Usuario | Modifica los datos de un servidor y guarda o descarta los cambios. | El servidor existe. | Servidor actualizado (`PUT`). Mismas validaciones que CU-07. |
| CU-09 | Eliminar servidor | Usuario | Elimina un servidor y sus servicios tras confirmar. | El servidor existe. | Servidor y servicios borrados (`DELETE`, 204). |
| CU-10 | Encender / apagar servidor | Usuario | Cambia el estado del servidor. Apagar pide confirmación. | El servidor existe. | Estado actualizado (`PATCH /status`). Error 400 si el valor no es `online` u `offline`. |
| CU-11 | Consultar servicios | Usuario | Ve los servicios de cada servidor con su estado y descripción. | Sesión iniciada. | Servicios agrupados por servidor (`GET /api/services`). |
| CU-12 | Consultar ayuda | Usuario | Lee la guía de uso de la aplicación. | Sesión iniciada. | Página `/help`. |
| CU-13 | Cambiar tema claro / oscuro | Usuario | Alterna el tema desde la cabecera. | Sesión iniciada. | Tema aplicado y guardado en `localStorage`. |
| CU-14 | Gestionar acceso de roles | Administrador | Concede o retira a un rol el acceso a un servidor. | Existen el servidor y el rol. | Relación N:M actualizada (`POST` / `DELETE /api/servers/{id}/roles/{rolId}`). Error 409 si ya tenía acceso; 404 si no lo tenía al retirarlo. |

## Modelo de datos

### Diagrama E/R

![Diagrama E/R](docs/diagrams/er_sap.png)

| Relación | Cardinalidad | Significado |
|---|---|---|
| Usuario - Rol | N:1 | Un usuario tiene un rol; un rol agrupa a varios usuarios. |
| Rol - Servidor | N:M | Un rol accede a varios servidores y un servidor es accesible por varios roles. |
| Servidor - Servicio | 1:N | Un servidor aloja varios servicios; cada servicio pertenece a un servidor. |

### Diagrama Relacional

![Diagrama Relacional](docs/diagrams/r_sap.png)

### Descripción de campos

| Tabla | Campo | Tipo | Restricciones y descripción |
|---|---|---|---|
| `rol` | id | INT | PK, auto-incremental. |
| | rol_name | VARCHAR(15) | NOT NULL. Nombre del rol. |
| `user` | id | INT | PK, auto-incremental. |
| | name | VARCHAR(50) | NOT NULL. Nombre de usuario. |
| | email | VARCHAR(255) | NOT NULL. Correo, también válido para el login. |
| | password_hash | VARCHAR(255) | NOT NULL. Formato `pbkdf2$iteraciones$sal$hash`. |
| | id_rol | INT | FK a `rol.id`. |
| `server` | id | INT | PK, auto-incremental. |
| | name | VARCHAR(50) | NOT NULL. |
| | ipv4, ipv6 | VARCHAR(15), VARCHAR(39) | Opcionales. |
| | mac | VARCHAR(17) | NOT NULL. |
| | status | BOOLEAN | NOT NULL, por defecto FALSE. TRUE si está encendido. |
| | os, cpu, gpu, ram, storage | VARCHAR | Opcionales. Características técnicas. |
| | system_user, system_password | VARCHAR | Opcionales. Credenciales del sistema. |
| | db_user, db_password | VARCHAR | Opcionales. Credenciales de la base de datos. |
| `rol_server` | id_rol | INT | PK y FK a `rol.id`, ON DELETE CASCADE. |
| | id_server | INT | PK y FK a `server.id`, ON DELETE CASCADE. |
| `service` | id | INT | PK, auto-incremental. |
| | name | VARCHAR(50) | NOT NULL. |
| | port | INT | NOT NULL. |
| | description | VARCHAR(255) | Opcional. |
| | status | BOOLEAN | NOT NULL, por defecto FALSE. |
| | id_server | INT | NOT NULL, FK a `server.id`. |

## ORM

El mapeo objeto-relacional se hace con JPA e Hibernate, mediante anotaciones `jakarta.persistence`. Cada tabla se representa con una clase de entidad en `backend/src/main/java/com/sap/backend/model`, y el acceso a datos se realiza desde los repositorios con `EntityManager` y consultas JPQL.

| Entidad | Tabla | Relación mapeada |
|---|---|---|
| `Rol` | `rol` | `@ManyToMany(mappedBy = "roles")` hacia `Server` (lado inverso). |
| `User` | `user` | `@ManyToOne` hacia `Rol`, con `id_rol`. |
| `Server` | `server` | `@ManyToMany` con `@JoinTable(rol_server)` hacia `Rol` (lado propietario). |
| `ServiceItem` | `service` | `@ManyToOne(optional = false, fetch = LAZY)` hacia `Server`, con `id_server`. |

## Tecnologías, requisitos, configuración y ejecución

### Tecnologías

| Capa | Tecnología |
|---|---|
| Base de datos | MariaDB (`SapDB.sql`) |
| Backend | Java 21, Spring Boot 4.1.2, Spring Data JPA, Maven |
| Frontend | React 19, React Router 7, Vite 8 |
| Móvil | Kotlin, Retrofit, MVVM, XML Views y Jetpack Compose |

### Requisitos

MariaDB 10 o superior, JDK 21 y Maven, Node.js 20 o superior, Android Studio y Git.

### Configuración y ejecución

1. Base de datos. Crea las tablas y un usuario inicial (contraseña `admin1234`):

   ```bash
   mariadb -u root -p < SapDB.sql
   ```

2. Backend. Ajusta la conexión en `backend/src/main/resources/application.properties` (`spring.datasource.url`, `username` y `password`) y ejecuta:

   ```bash
   cd backend
   mvn spring-boot:run
   ```

   La API queda en `http://localhost:9090` (comprobación en `/hola`).

3. Frontend:

   ```bash
   cd frontend
   npm install
   npm run dev
   ```

   Se abre en `http://localhost:5173`. Vite redirige `/api` al backend; para otra URL, define `VITE_API_URL` en `frontend/.env`.

4. App Android. Abre `mobile/` con Android Studio, cambia `BASE_URL` en `network/ApiService.kt` por la IP del backend (`http://10.0.2.2:9090/` en el emulador) y ejecuta la app.

## Manuales

- [Manual de instalación (PDF)](docs/manuals/Instalation_manual_sap.pdf)
- [Manual de usuario (PDF)](docs/manuals/User_manual_sap.pdf)