# Testing de UX y usabilidad

Este documento separa explícitamente dos tipos de prueba que en el Parcial 2 quedaron mezclados:

- **Testing funcional / E2E**: verifica que el sistema hace lo que debe (Playwright, orden 8,
  factura 8, wishlist(2,3), persistencia del carrito). Es necesario, pero **no es testing de UX**.
- **Testing de UX / usabilidad**: verifica cómo una persona percibe, entiende y completa la
  experiencia. Incluye HEART, entrevistas, grupo focal, mapa de empatía, recomendación (NPS),
  prueba de cinco segundos y viaje de usuario.

Estado: los datos cuantitativos disponibles provienen de una evaluación heurística y de un
recorrido guiado por el autor sobre la app real. No se entrevistaron usuarios externos; por eso
las secciones de métodos con participantes se presentan como **protocolo aplicable e hipótesis**,
nunca como resultados inventados.

## 1. HEART (Google)

| Dimensión | Métrica propuesta en MendoPlant | Fuente actual | Estado |
|---|---|---|---|
| Happiness | NPS después de completar una compra simulada y satisfacción con la claridad de la ficha. | Sin encuesta real. | Protocolo listo, pendiente de ejecutar. |
| Engagement | Frecuencia de uso de filtros, favoritos y guías por sesión. | Funcionalidad implementada; sin telemetría. | Pendiente de instrumentar. |
| Adoption | Usuarios nuevos que completan registro y primera orden. | E2E de registro y checkout (declarado). | Evidencia funcional, no UX. |
| Retention | Recompra a 7/30 días y vuelta a favoritos. | Sin datos. | Pendiente. |
| Task success | 5 tareas críticas: 100% completadas; tiempos 18 s, 22 s, 1:48, 1:12 y 35 s. | Parcial 2, sección 2.5. | Datos reales del recorrido guiado. |

Conclusión: el único resultado HEART cuantificado hoy es **Task success**. El resto queda
definido para el siguiente ciclo, con la misma matriz US/AC que ya usa el proyecto.

## 2. Entrevista semi-estructurada

Guion de 8 preguntas para 3 a 5 compradores de plantas: (1) último contexto de compra; (2) cómo
buscaría una planta para un balcón con sol; (3) qué información de la ficha necesita; (4) qué le
genera desconfianza en un marketplace; (5) luz / riego: ¿entiende los filtros?; (6) qué haría
si el checkout le pide cuenta; (7) cómo seguiría un pedido; (8) qué cambiaría del recorrido móvil.
Registro: consentimiento anónimo, transcripción, codificación de hallazgos y vinculación a US/AC.

## 3. Grupo focal

Sesión de 45 minutos con 4 a 6 participantes (principiantes, regaladores y coleccionistas).
Estímulos: home, ficha y checkout en 1440 px y 390 px. Dinámica: reacción espontánea,
claridad de categorías, confianza en precio/stock/factura y fricción del registro. Salida: matriz
de consenso/disenso por AC y priorización de mejoras.

## 4. Mapa de empatía (hipótesis)

Comprador primerizo: **piensa** «¿esta planta sobrevivirá en mi casa?»; **siente** incertidumbre
ante luz/riego y precio; **ve** fotos, ficha, guías y stock; **dice** «quiero saber cuándo llega»;
**hace** filtra, abre guía, agrega al carrito; **duele** el desvío a login justo antes de pagar y
la falta de confirmación al retirar un producto. Hipótesis derivadas de los hallazgos U-01 a U-05;
deben validarse con las entrevistas.

## 5. Prueba de recomendación / NPS

Pregunta: «¿Qué tan probable es que recomiendes MendoPlant a alguien que quiere empezar con
plantas?» (0 a 10), seguida de «¿por qué?». Momentos de medición: después de ver la ficha,
después de la orden y después de ver la factura. Segmentar por escritorio/móvil. Umbral de
seguimiento: cualquier respuesta 0–6 se convierte en issue `ux` con AC asociado.

## 6. Prueba de cinco segundos

Estímulo: home y ficha durante 5 segundos. Preguntas: ¿qué vende este sitio?, ¿qué harías
después?, ¿dónde está el botón de compra?, ¿qué información te falta? Criterio de éxito: el 80%
identifica la propuesta y el CTA sin pistas. Pendiente de ejecutar con capturas reales conservadas
en `C:\Users\kilia\Downloads\ADI\evidencia\`.

## 7. Viaje de usuario

| Etapa | Acción del usuario | Emoción esperada | Punto de dolor | AC |
|---|---|---|---|---|
| Descubrir | Entra a home, ve categorías y destacados | Curiosidad | Exceso de opciones | AC-01 |
| Elegir | Filtra, abre ficha y guía | Confianza / duda | Claridad de luz y cuidado | AC-02, AC-03, AC-17 |
| Preparar | Arma carrito y ajusta cantidad | Control | Persistencia y stock | AC-06 |
| Comprar | Login/registro, envío y pago | Expectativa | Registro tardío (U-01) | AC-04..AC-08 |
| Confirmar | Ve orden y factura | Alivio | Comprensión del comprobante | AC-09, AC-10 |
| Seguir | Estado del envío y notificaciones | Seguridad | SMTP real pendiente | AC-15, AC-19, AC-22 |
| Volver | Favoritos, blog y recompra | Habitual | Falta de telemetría | AC-11, AC-18 |

## 8. Hallazgos priorizados

| ID | Hallazgo | Severidad | Mejora |
|---|---|---|---|
| U-01 | El checkout obliga a crear cuenta justo antes de pagar. | Alta | Compra como invitado o explicar el beneficio antes del desvía. |
| U-02 | Formulario de publicación con muchos campos juntos. | Media | Dividir en datos, precio/stock e imágenes. |
| U-03 | Sin confirmación al retirar una planta. | Media | Modal con nombre del producto. |
| U-04 | Estado vacío del carrito solo con texto. | Baja | Ilustración, recomendados y CTA. |
| U-05 | Los filtros no muestran cuántos resultados darían. | Baja | Contador en vivo y botón visible de limpiar. |

Accesibilidad ya detectada: `lang`, etiquetas asociadas en login/registro/filtros, contraste del
texto secundario y targets táctiles. En el cierre del final se corrigió el tamaño de los controles
a 44 px y se documentó el resto como deuda explicitada.
