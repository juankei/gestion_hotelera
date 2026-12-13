# Gestión hotelera

Aplicación web para gestionar hoteles, habitaciones y reservas, hecha con **Spring Boot** como práctica final del CFGS de **Desarrollo de Aplicaciones Web (DAW)**.

Hay tres roles (**cliente**, **recepcionista** y **administrador**), y cada uno ve y puede hacer cosas distintas. Toda la seguridad se controla con **Spring Security**.

![Catálogo de habitaciones](docs/catalogo.png)

**Tecnologías:** Java 25 · Spring Boot 4 · Spring Security · Thymeleaf · API REST · Bean Validation · Maven

---

## Funcionalidades

- **Catálogo público** de habitaciones con buscador y filtros (hotel, tipo, huéspedes, precio y fechas).
- **Registro e inicio de sesión**, con las contraseñas cifradas con BCrypt y cambio de contraseña desde el perfil.
- **Reservas:** crear, confirmar, cancelar, cambiar fechas y finalizar la estancia, comprobando que no se solapen con otras.
- **Gestión de hoteles y habitaciones** para recepción y administración.
- **Administración de usuarios:** crear cuentas de personal, activarlas o desactivarlas y asignar hoteles a los recepcionistas.
- **API REST** en `/api` para hoteles, habitaciones y reservas.

## Qué puede hacer cada rol

| Acción | Cliente | Recepcionista | Admin |
|---|:---:|:---:|:---:|
| Ver el catálogo | ✅ | ✅ | ✅ |
| Crear reservas | ✅ | ❌ | ❌ |
| Ver reservas | Solo las suyas | Las de sus hoteles | Todas |
| Confirmar, cancelar o cambiar fechas | Solo las suyas | ✅ | ✅ |
| Finalizar una estancia | ❌ | ✅ | ✅ |
| Gestionar hoteles y habitaciones | ❌ | Solo sus hoteles | ✅ |
| Crear hoteles | ❌ | ❌ | ✅ |
| Administrar usuarios | ❌ | ❌ | ✅ |

## Capturas

| Catálogo | Mis reservas | Panel de administración |
|---|---|---|
| ![Catálogo](docs/catalogo.png) | ![Reservas](docs/reservas.png) | ![Usuarios](docs/Usuarios.png) |

## Puesta en marcha

Solo necesitas **Java 25**. No hace falta instalar Maven ni ninguna base de datos.

```bash
git clone https://github.com/juankei/gestion_hotelera.git
cd gestion_hotelera/gestion-hotelera
./mvnw spring-boot:run          # en Windows: mvnw.cmd spring-boot:run
```

Después abre <http://localhost:8080>.

> Los datos se guardan **en memoria**: al reiniciar la aplicación se pierden los cambios y se vuelven a cargar los datos de ejemplo.

## Usuarios de prueba

Se crean automáticamente al arrancar. El login se hace **con el correo**.

| Rol | Correo | Contraseña | Notas |
|---|---|---|---|
| Admin | `admin@hotel.com` | `Admin123!` | Acceso total |
| Recepcionista | `marta@hotel.com` | `Recep123!` | Solo el hotel Mar Azul |
| Cliente | `carlos@email.com` | `Cliente123!` | |
| Cliente | `ana@email.com` | `Cliente123!` | |
| Cliente | `baja@email.com` | `Baja123!` | Cuenta desactivada (para probar el login bloqueado) |

> Son datos de prueba para ejecutar el proyecto en local.

## Arquitectura

La aplicación está organizada en capas:

```
controller/web   →  páginas Thymeleaf
controller/api   →  API REST (JSON)
        │
        ▼
services         →  todas las reglas de negocio y los permisos
        │
        ▼
repository       →  datos en memoria
model / dto      →  entidades y formularios
```

- **La web y la API usan los mismos servicios.** Así una regla solo se escribe una vez, y nadie puede hacer desde la API algo que la web no le deja hacer.
- **La seguridad funciona en dos niveles:** `SecurityConfig` decide qué rutas necesitan login o un rol concreto, y los servicios comprueban si ese usuario tiene permiso sobre *ese* dato (por ejemplo, que la habitación sea de un hotel asignado al recepcionista).

## Reglas de negocio principales

- **Disponibilidad:** solo las reservas pendientes y confirmadas bloquean fechas. El día de salida queda libre para la siguiente reserva.
- **Precio:** lo calcula siempre el servidor (precio por noche × noches) y se congela al reservar.
- **Estados de una reserva:** `PENDIENTE → CONFIRMADA → FINALIZADA`. Desde pendiente o confirmada también se puede pasar a `CANCELADA`. Las reservas no se borran, para que quede historial.

En [`RESUMEN-APLICACION.txt`](gestion-hotelera/RESUMEN-APLICACION.txt) están todas las reglas, las rutas de la web y la API completa.

## API REST

Usa la misma sesión que la web. Las peticiones `POST`, `PUT` y `DELETE` necesitan el token CSRF (lo devuelve `GET /csrf`).

| Recurso | Endpoints |
|---|---|
| Hoteles | `GET /api/hotels` · `GET /api/hotels/{id}` · `POST /api/hotels` · `PUT /api/hotels/{id}` |
| Habitaciones | `GET /api/rooms` · `GET /api/rooms/{id}` · `POST /api/rooms` · `PUT /api/rooms/{id}` · `DELETE /api/rooms/{id}` |
| Reservas | `GET /api/reservations` · `GET /api/reservations/{id}` · `POST /api/reservations` · `PUT /api/reservations/{id}` · `DELETE /api/reservations/{id}` |


## Autor

**Juan Camilo Cárdenas** · [GitHub](https://github.com/juankei)
