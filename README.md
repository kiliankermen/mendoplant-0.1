# MendoPlant / Plant Finder

Marketplace de plantas, macetas, soportes y sustratos para Mendoza. Prototipo funcional
multiplataforma construido como aplicación web responsive: una sola base de código se consume
desde computadora, tablet y teléfono sin instalar binarios nativos.

## Stack real

- Java 17, Spring Boot 3.3.4, Maven 3.9+.
- Spring MVC + Thymeleaf 3 (renderizado del lado del servidor, 46 plantillas).
- Spring Security 6: form login, sesión, BCrypt, roles y CSRF.
- Spring Data JPA + Hibernate, MySQL 8/XAMPP y Flyway (V1 a V26).
- Bootstrap 5.3.3, Bootstrap Icons y CSS propio con capa mobile-first.
- Lombok, manejo global de excepciones y validación con Bean Validation.
- PWA básica: `manifest.webmanifest` + `sw.js` para contenido estático; instalable desde el navegador.
- Mercado Pago Checkout Pro con webhook y modo simulado; SMTP opcional (sin host, el correo se imprime en consola).

## Arquitectura

Cliente web (navegador) → Controladores MVC → Servicios → Repositorios JPA → MySQL.
Es una arquitectura cliente/servidor con MVC del lado del servidor: Spring naturaliza el
patrón y mantiene delgados los controladores, centraliza reglas en servicios y aísla la
persistencia detrás de interfaces. La vista se compone con fragmentos Thymeleaf y Bootstrap.

Paquetes principales: `config`, `security`, `model`, `dto`, `repository`, `service`,
`service.impl`, `controller`, `exception`. Los secretos se leen de variables de entorno.

## Cómo ejecutar

Requisitos: JDK 17+, Maven 3.9+ y MySQL 8/XAMPP en `127.0.0.1:3306`.

```bash
git clone https://github.com/kiliankermen/mendoplant-0.1.git
cd mendoplant-0.1
copy .env.example .env
mvn spring-boot:run
```

Abrir `http://localhost:8080`. El esquema `mendoplant_01` se crea automáticamente y Flyway
aplica las migraciones V1 a V26 desde `src/main/resources/db/migration/`.

Empaquetado:

```bash
mvn -DskipTests clean package
java -jar target/mendo-plant.jar
```

## Variables de entorno

| Variable | Uso |
|---|---|
| `MYSQL_USER` / `MYSQL_PASSWORD` | Conexión a MySQL. |
| `MAIL_HOST` / `MAIL_PORT` / `MAIL_USER` / `MAIL_PASSWORD` / `MAIL_FROM` | SMTP; sin `MAIL_HOST` se usa consola. |
| `URL_PUBLICA` | URL alcanzable para el webhook de Mercado Pago. |
| `MP_ACCESS_TOKEN` / `MP_SANDBOX` | Checkout Pro; sin token se usa pago simulado. |
| `ENVIO_TARIFA_PLANA` / `ENVIO_GRATIS_DESDE` | Cálculo de envío. |
| `FACTURACION_*` | Punto de venta, letra, CUIT y datos del emisor. |

## Usuarios de prueba

Los datos se cargan con las migraciones `V2__datos_iniciales.sql` y
`V4__roles_vendedor_admin.sql`, no con `data.sql`.

| Rol | Email | Password |
|---|---|---|
| Admin | admin@mendoplant.com | Admin123! |
| Vendedor | usuario@mendoplant.com | Usuario123! |

## Funcionalidades

- Catálogo con búsqueda y filtros combinables (categoría, precio, luz, ambiente, clima, tamaño, cuidado).
- Fichas con galería, stock, cuidados y compra.
- Registro, login, logout, perfil, avatar, cambio de contraseña y recuperación por token.
- Carrito persistente para invitados y usuarios, con respeto de stock.
- Checkout con envío, pago simulado o Mercado Pago, orden, factura imprimible e historial.
- Favoritos, notificaciones, blog, guías de cuidado y contenido editable.
- Panel del vendedor (publicación, edición, retiro, combos y rebajas) y panel de administración.
- Diseño responsive mobile-first, menú inferior móvil y PWA instalable.

## Interfaces y evidencia académica

- Informe final: `C:\Users\kilia\Downloads\ADI\FINAL DE ADI - Kilian Kermen.pdf`.
- Capturas, kanban y trazabilidad: `docs/GESTION-ADI.md`.
- Métodos de testing UX: `docs/TESTING-UX-ADI.md`.

## Notas de diseño

- La baja de usuarios y plantas es lógica para preservar órdenes históricas.
- `Item` congela `precio_unitario`; la factura es única por orden.
- `TipoMaceta` y `TipoSustrato` son enums; `Category` es entidad administrable.
- `SiteConfig` permite editar Home y Términos desde `/admin/contenido`.

## Mercado Pago

La orden nace `PENDIENTE`, reserva stock y crea la preferencia. El cobro se confirma por webhook
(`POST /api/pagos/notificaciones`) o verificación manual. Sin token se usa el flujo simulado.
Si el pago se cancela, el stock se repone.

## Migración a otra base de datos

Flyway es la fuente de verdad del esquema. Para migrar a PostgreSQL se debe reemplazar el
conector y `flyway-mysql` en `pom.xml`, ajustar `application.yml` y crear una nueva migración;
nunca editar una migración ya aplicada.
