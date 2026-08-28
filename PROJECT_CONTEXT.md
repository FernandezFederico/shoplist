# Contexto del proyecto — shop_list

## Qué es
Aplicación Spring Boot MVC (Java 21, Maven, Thymeleaf, PostgreSQL, JPA) de
lista de compras. Objetivo del dueño: aprender Spring Boot MVC a fondo y luego
migrar a API REST, apuntando a un puesto de Java Junior.

## Estado actual (al iniciar el plan)
- Paquete base: `com.fede_fernandez.shop_list`
- Capas: model / repository / service / controller + templates Thymeleaf
- Entidades: `Product` (id, name, price, store, bought) y
  `HistoryEntry` (id, productId, name, price, store, purchaseDate) — snapshot
- Controladores: `ProductController` (/products con add/delete/clear/toggle),
  `HistoryController` (/history con filter/sort/open/close/update/delete)
- Base: PostgreSQL con `ddl-auto=update`, credenciales por env vars
- SOLO test autogenerado de contexto (`ShopListApplicationTests`)
- Sin DTOs, sin validación, sin manejo de errores, sin seguridad
- BUG conocido: `HistoryService` guarda `isOpen`/`openId` en memoria (singleton
  compartido) → no thread-safe

## Decisiones de diseño YA acordadas con el dueño (NO revertir)
1. Mappers MANUALES (métodos toEntity/toDto), no MapStruct por ahora
2. Rediseño de dominio → 4 entidades al final, luego de Fases 1-4:
   - `Category` (id, name)
   - `Product` (id, name, `@ManyToOne Category`)
   - `ShoppingListItem` (id, product, quantity, acquired) — lista activa MUTABLE.
     NO lleva store ni price
   - `Purchase` (id, product, price, store, purchaseDate) — historial INMUTABLE
   La relación Product→Purchase es 1:N (un producto se compra muchas veces)
3. Marcar/desmarcar un item de la lista solo cambia `acquired`. NUNCA borra el
   historial. Las Purchases se generan SOLO al "Finalizar compra"
   (un formulario pide precio por cada item adquirido y crea las Purchases)
4. Precio y tienda viven SOLO en `Purchase`, no en la lista
5. Orden de ejecución: Fases 1-4 sobre el modelo actual, Fase 5 rediseña
   y re-aplica los skills (decisión tomada por el dueño)

## Plan en ejecución (fases)
1. DTOs + validación (@NotBlank, @PositiveOrZero) + mappers manuales
2. Manejo de errores: @ControllerAdvice + ResourceNotFoundException + error.html
3. Fix bug de estado en memoria → HttpSession en el controller
4. Tests: H2 (scope test) + profile `test`, unitarios Mockito de services,
   @WebMvcTest de controllers
5. Rediseño del dominio a 4 entidades + endpoint "Finalizar compra"
6. Logging SLF4J + profiles dev/test/prod
7. (Siguiente etapa) Migrar a API REST con SpringDoc OpenAPI

## Estado del proyecto en el repositorio
- Branch actual y trabajo pendiente: ver git log / git status
- Si se retoma: arrancar en la fase que quede pendiente en ROADMAP.md,
  completar sus checkboxes y cumplir el criterio de cierre de esa fase

## Notas para quien retome (IA o humano)
- Siempre correr antes `mvn test` (o los tests de la fase actual)
- Compilar/verificar con `mvn -q compile`
- La BD default requiere PostgreSQL local; usar profile `test` (H2) para tests