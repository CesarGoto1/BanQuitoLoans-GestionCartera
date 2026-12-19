# Tarea pendiente: cancelación anticipada (RF-09)

Responsable: David Teneguzñay. Microservicio GestionCartera, módulo `pago`.

## Qué ya existe (no se toca)

- `pago/internal/CancelacionService.java`: la interfaz que hay que implementar (`consultar` y `cancelar`).
- `pago/internal/PeticionCancelarOperacion.java`, `RespuestaLiquidacion.java`, `RespuestaCancelacion.java`: los DTO.
- `pago/internal/CancelacionAnticipada.java` y `CancelacionAnticipadaRepository.java`: entidad y repositorio de la tabla `cancelacionesAnticipadas`.
- `pago/internal/RegistroPago.java`: guarda el pago y sus detalles (`guardar`) y arma la respuesta (`convertir`).
- `pago/internal/MovimientoPago.java`: `MovimientoPago.desde(aplicacion)` y `MovimientoPago.sinCuota(interes, capital)`.
- `operacion/OperacionService`: `obtenerPorNumero`, `listarCuotasVencidas`, `calcularInteresTranscurrido` y `liquidar` (paga las cuotas vencidas, cancela las pendientes, deja el saldo en 0 y la operación en CANCELADA).
- `fechanegocio/FechaNegocioService.obtenerFechaActual()`.
- `ManejadorExcepcionPago` ya traduce `PagoNoPermitidoException` a 409 y `OperacionNoEncontradaException` a 404.
- Guíate por `AbonoServiceImpl` y `AbonoController`, que hacen algo muy parecido.

## Qué falta crear

1. `pago/internal/CancelacionServiceImpl.java` (`@Service`, implementa `CancelacionService`).
2. `pago/internal/CancelacionController.java` con:
   - `GET  /api/analista/operaciones/{numeroOperacion}/cancelacion` → `RespuestaLiquidacion`
   - `POST /api/analista/operaciones/{numeroOperacion}/cancelacion` con `PeticionCancelarOperacion` → `RespuestaCancelacion` (201 nuevo, 200 repetido). El usuario de auditoría es la cabecera `X-Identificacion`.
3. `src/test/java/.../pago/internal/CancelacionServiceImplTest.java` con Mockito.

## Reglas de negocio (especificación 2.11 y RF-09)

1. **Valor de cancelación** a la fecha de negocio = saldo de capital + interés devengado desde el último vencimiento (`calcularInteresTranscurrido`) + seguro, interés y mora pendientes de las cuotas vencidas.
2. No se puede consultar ni cancelar una operación CANCELADA (409).
3. Sin penalización. Se puede cancelar aunque haya cuotas vencidas.
4. El `valorCancelacion` de la petición debe ser igual al calculado; si no, 409 con el mensaje "El valor de cancelación a la fecha es USD X; vuelva a consultar la liquidación."
5. Idempotencia (QA-02): la clave es `"CAN-" + claveIdempotencia`. Si ya existe un pago con esa clave, se devuelve ese pago con `repetido = true` y no se hace nada más.
6. Todo en una sola transacción (`@Transactional`):
   - `operacionService.liquidar(...)` con una `AplicacionCuota` por cada cuota vencida (sus rubros pendientes).
   - `registroPago.guardar(...)` con origen `CANCELACION_ANTICIPADA`, un movimiento por cuota vencida y uno `sinCuota(interesDevengado, saldoCapital − capital vencido)`. `esRecuperacion` es verdadero si la operación estaba CASTIGADA.
   - Guardar la fila de `CancelacionAnticipada` con auditoría.

## Prueba de aceptación

Con `FECHA_NEGOCIO=2026-12-15`, la operación `OP-2026-000002` (solicitud 2, alemán, USD 10.000, cuota 1 vencida el 30-nov sin pagar) debe dar:

| capitalInsoluto | interesDevengado | seguroVencido | interesVencido | moraVencida | valorCancelacion |
|---|---|---|---|---|---|
| 10000.00 | 65.02 | 6.00 | 130.03 | 0.00 | 10201.05 |

Después del POST: la operación queda CANCELADA con saldo 0, aparece en `GET /api/analista/operaciones?estado=CANCELADA` y repetir el POST con la misma clave devuelve 200. Las peticiones están en `gestion-cartera.http`.

## Lista de terminado

- [ ] `mvn test` pasa (incluido `ModularidadTest`).
- [ ] Pruebas mínimas: valor de cancelación correcto, 409 si el valor no coincide, repetido no vuelve a liquidar, 409 si ya está cancelada.
- [ ] Sin Lombok, sin comentarios, sin logging; nombres en español con sufijo en inglés.
- [ ] `@Tag` y `@Operation` en español en el controller.
