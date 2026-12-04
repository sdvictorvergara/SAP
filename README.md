# SAP - Server Administration Panel

Proyecto interdisciplinar individual de 2º CFGS Desarrollo de Aplicaciones Multiplataforma (IES El Rincón, curso 2026-2027). Tema: homelabbing, panel para gestionar servidores.

## 1. Descripción del sistema y sus funcionalidades

SAP permite gestionar servidores domésticos: consultar su estado, encenderlos o apagarlos, mantener sus datos técnicos y ver los servicios que alojan. El acceso se controla por roles: un usuario solo ve los servidores asignados a su rol, salvo el rol `ADMIN`, que los ve todos.

El sistema tiene tres partes que comparten API y base de datos:

| Parte | Carpeta | Descripción |
|---|---|---|
| Backend | `backend/` | API REST con Spring Boot y MariaDB. |
| Frontend web | `frontend/` | Aplicación React: login, servidores, servicios y ayuda. |
| App Android | `mobile/` | Aplicación Kotlin: login, listado y formulario de servidores. |

Funcionalidades:

- Inicio de sesión con usuario o correo. Las contraseñas se guardan con hash PBKDF2-SHA256 con sal.
- CRUD de servidores: nombre, MAC, IPv4/IPv6, SO, CPU, GPU, RAM, almacenamiento y credenciales.
- Encendido y apagado de servidores.
- Filtrado por rol: el creador de un servidor concede acceso a su rol automáticamente.
- Consulta de los servicios de cada servidor (nombre, puerto, descripción y estado).
- Filtro por nombre, IP y estado en la web, y página de ayuda.

## 2. Casos de uso

| Id | Caso de uso | Actor | Descripción |
|---|---|---|---|
| CU1 | Iniciar sesión | Usuario | Accede con usuario o correo y contraseña. |
| CU2 | Listar servidores | Usuario | Ve los servidores de su rol (el administrador, todos). |
| CU3 | Ver detalle | Usuario | Consulta los datos de un servidor; sin permiso recibe 403. |
| CU4 | Añadir servidor | Usuario | Formulario con nombre y MAC obligatorios. |
| CU5 | Editar servidor | Usuario | Modifica los datos de un servidor. |
| CU6 | Encender o apagar | Usuario | Cambia el estado del servidor. |
| CU7 | Eliminar servidor | Usuario | Borra el servidor y sus servicios. |
| CU8 | Consultar servicios | Usuario | Lista los servicios de uno o todos los servidores. |
| CU9 | Gestionar acceso de roles | Administrador | Concede o revoca el acceso de un rol a un servidor (disponible en la API). |

```mermaid
flowchart LR
    U([Usuario]) --- CU1[Iniciar sesión]
    U --- CU2[Listar servidores]
    U --- CU3[Ver detalle]
    U --- CU4[Añadir servidor]
    U --- CU5[Editar servidor]
    U --- CU6[Encender o apagar]
    U --- CU7[Eliminar servidor]
    U --- CU8[Consultar servicios]
    A([Administrador]) -. hereda .-> U
    A --- CU9[Gestionar acceso de roles]
```

## 3. Modelo de datos

### Diagrama E/R

![Diagrama E/R](docs/er_sap.png)

| Relación | Cardinalidad | Significado |
|---|---|---|
| Usuario - Rol | N:1 | Un usuario tiene un rol; un rol agrupa a varios usuarios. |
| Rol - Servidor | N:M | Un rol accede a varios servidores y un servidor es accesible por varios roles. |
| Servidor - Servicio | 1:N | Un servidor aloja varios servicios; cada servicio pertenece a un servidor. |

### Diagrama UML

![Diagrama UML](docs/uml_sap.png)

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

## 4. ORM

El mapeo objeto-relacional se hace con JPA e Hibernate, mediante anotaciones `jakarta.persistence`. Cada tabla se representa con una clase de entidad en `backend/src/main/java/com/sap/backend/model`, y el acceso a datos se realiza desde los repositorios con `EntityManager` y consultas JPQL.

| Entidad | Tabla | Relación mapeada |
|---|---|---|
| `Rol` | `rol` | `@ManyToMany(mappedBy = "roles")` hacia `Server` (lado inverso). |
| `User` | `user` | `@ManyToOne` hacia `Rol`, con `id_rol`. |
| `Server` | `server` | `@ManyToMany` con `@JoinTable(rol_server)` hacia `Rol` (lado propietario). |
| `ServiceItem` | `service` | `@ManyToOne(optional = false, fetch = LAZY)` hacia `Server`, con `id_server`. |

```java
// Server.java
@ManyToMany
@JoinTable(name = "rol_server",
        joinColumns = @JoinColumn(name = "id_server"),
        inverseJoinColumns = @JoinColumn(name = "id_rol"))
private Set<Rol> roles = new HashSet<>();
```

## 5. Tecnologías, requisitos, configuración y ejecución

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

   ```sql
   USE sap;
   INSERT INTO rol (rol_name) VALUES ('ADMIN');
   INSERT INTO user (name, email, password_hash, id_rol)
   VALUES ('admin', 'admin@sap.local',
           'pbkdf2$120000$TtC5Q3uEuz/CMp56rEia+Q==$GdiVgmxRBglXpRcqZHet/bZkuW7Zz60NaONO6Q6NrME=', 1);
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

## 6. Manuales

- [Manual de instalación (PDF)](docs/manual_instalacion.pdf)
- [Manual de usuario (PDF)](docs/manual_usuario.pdf)