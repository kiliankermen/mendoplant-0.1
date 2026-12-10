# Gestión del proyecto y trazabilidad (reconstrucción documental)

Estado verificado en el repositorio público `https://github.com/kiliankermen/mendoplant-0.1`:
rama `main`, commit `5fe1c9e Initial commit`, sin Issues ni Projects publicados durante el
desarrollo. Por lo tanto, el tablero siguiente **no es evidencia histórica de GitHub**: es una
reconstrucción a partir del PDF del Parcial 2 y del estado actual del código, incorporada para
acreditar la satisfacción de criterios de aceptación con la transparencia debida.

## Kanban retrospectivo

| Columna | Iteración 1 | Iteración 2 |
|---|---|---|
| Hecho | US-01 a US-11, AC-01 a AC-11 | US-12 a US-20, AC-12 a AC-20 |
| En revisión | AC-20 (responsive/accesibilidad) | US-21/US-22 (dependencia de SMTP real) |
| En curso | — | — |
| Backlog | Recuperación de contraseña, email real | Split de pagos, app nativa, reseñas, IA |

Acción pendiente: migrar este tablero a GitHub Projects con labels `epic`, `us`, `bug`, `ux` y
vincular cada cierre a su evidencia. Mientras tanto, esta tabla y la matriz siguiente constituyen
la evidencia documental adicional solicitada en la corrección.

## Matriz historia → criterio → evidencia

Leyenda: `Captura` = imagen real extraída del PDF de entrega y conservada en
`C:\Users\kilia\Downloads\ADI\evidencia\`; `Declarado` = resultado informado en el Parcial 2 sin
artefacto local; `Código/DB` = verificable en el repositorio.

| US | Épica | Historia resumida | AC | Evidencia |
|---|---|---|---|---|
| US-01 | E1 | Ver home con destacados y categorías | AC-01 | Captura 01 / E2E declarado |
| US-02 | E1 | Buscar y filtrar por categoría y precio | AC-02 | Captura 21 / E2E declarado |
| US-03 | E1 | Ver ficha con precio, stock y cuidados | AC-03 | Captura 03 / revisión de plantilla |
| US-04 | E2 | Registrarse con datos válidos | AC-04 | Captura 07 / E2E declarado |
| US-05 | E2 | Iniciar y cerrar sesión | AC-05 | Captura 06 / E2E declarado |
| US-06 | E3 | Armar carrito y ajustar cantidades | AC-06 | Captura 09b / E2E declarado |
| US-07 | E3 | Completar envío y confirmar orden | AC-07 | Captura 22 / orden 8 |
| US-08 | E3 | Pagar con Mercado Pago o simulación | AC-08 | Captura 22b / factura 8 |
| US-09 | E4 | Ver historial y estado de órdenes | AC-09 | Captura 13 / E2E declarado |
| US-10 | E4 | Descargar o imprimir factura | AC-10 | Captura 23 / factura 8 |
| US-11 | E1 | Guardar y quitar favoritos | AC-11 | Captura 10b / DB wishlist(2,3) |
| US-12 | E5 | Publicar una planta como vendedor | AC-12 | Captura 18 / E2E declarado |
| US-13 | E5 | Editar o retirar publicación propia | AC-13 | Captura 11 / prueba de autorización |
| US-14 | E6 | Moderar usuarios y plantas | AC-14 | Captura 15 / panel admin |
| US-15 | E6 | Gestionar órdenes, estados y tracking | AC-15 | Captura 16b / orden 8 |
| US-16 | E6 | Administrar categorías y promociones | AC-16 | Capturas 17 y 19 |
| US-17 | E7 | Leer guías de cuidado | AC-17 | Captura 05 |
| US-18 | E7 | Leer blog y detalle de posts | AC-18 | Captura 04 |
| US-19 | E7 | Ver y marcar notificaciones | AC-19 | Captura 08 |
| US-20 | E8 | Navegar sin overflow a 390 px | AC-20 | Capturas m01–m05 / auditoría declarada |
| US-21 | E2 | Recuperar contraseña por token | AC-21 | Código/DB; PARCIAL sin SMTP real |
| US-22 | E3 | Recibir email de confirmación | AC-22 | Log del servidor; PARCIAL sin SMTP real |

## Issues propuestos (equivalencia al tablero)

- `MP-01..MP-11` — iteración 1: catálogo, búsqueda, ficha, identidad, carrito, checkout, pago,
  orden, factura y favoritos. Labels: `epic:E1..E4`, `us`, `ac`, `hecho`.
- `MP-12..MP-20` — iteración 2: vendedor, administración, contenido, notificaciones y móvil.
  Labels: `epic:E5..E8`, `us`, `ac`, `hecho`.
- `MP-21`, `MP-22` — recuperación y email transaccional. Labels: `us`, `parcial`, `smtp`, `backlog`.
- `MP-23` — accesibilidad: `lang`, `label`, contraste y targets táctiles. Label: `ux`, `mejora`.
- `MP-24` — PWA/manifest/service worker. Label: `multiplataforma`, `hecho`.
- `MP-25` — limpieza de imports y código muerto. Label: `deuda-tecnica`, `hecho`.

Nota: los IDs `MP-xx` son una numeración documental de esta reconstrucción; no existen como
issues públicos en GitHub al momento de esta entrega.
