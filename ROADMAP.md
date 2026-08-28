# Roadmap — Spring Boot MVC → API REST (Java Junior)

## Objetivo
Fortalecer conocimientos de Spring Boot MVC sobre el proyecto `shop_list`, cerrar
buenas prácticas (DTOs, validación, errores, tests) y luego migrar a API REST.
Foco final: entrevistas para puesto Java Junior.

---

## Proyecto actual (punto de partida)
App de lista de compras Spring Boot MVC (Thymeleaf + PostgreSQL + JPA).

- Capas: Model → Repository → Service → Controller
- Entidades: `Product` y `HistoryEntry` (snapshot denormalizado)
- 2 controladores: `/products`, `/history`
- Sin: DTOs, validación, manejo de errores, tests reales ni seguridad
- Bug: estado de formulario en memoria en `HistoryService` (no thread-safe)

---

## Roadmap general
1. Cerrar MVC con buenas prácticas (Fases 1-4)
2. Rediseñar el dominio con 4 entidades (Fase 5)
3. Logging y profiles (Fase 6)
4. Migrar a API REST (Fase 7, la siguiente etapa)
5. Spring Security, Actuator y microservicios básicos (Fase 8, opcional)

---

## Fase 1 — DTOs + validación + mappers manuales
Objetivo: desacoplar la vista (form) de la entidad y validar lo que entra.

- [ ] Agregar dependencia `spring-boot-starter-validation` en `pom.xml`
- [ ] Crear `dto/ProductDTO` (name, price, store) con anotaciones:
      `@NotBlank`, `@PositiveOrZero`
- [ ] Crear `dto/HistoryEntryDTO` (name, price, store, purchaseDate)
- [ ] Crear paquete `mapper/` con mappers MANUALES:
      `toEntity(dto)` y `toDto(entity)` para cada par DTO/Entity
- [ ] Controllers reciben `@Valid @ModelAttribute ProductDTO` (no la entidad)
- [ ] El service usa el mapper (DTO → Entity) antes de guardar
- [ ] La vista index muestra errores de validación

Criterio de cierre: un POST con campo vacío o precio negativo muestra el
mensaje de validación, no crea registro ni rompe la app.

Conceptos de estudio:
- DTO vs Entity (por qué separarlos)
- Bean Validation (@NotBlank, @PositiveOrZero, @Size, @Email...)
- Mappers: por qué nunca usar la entidad en el controller

---

## Fase 2 — Manejo de errores centralizado
Objetivo: que ningún error rompa la app; responder con vistas de error.

- [ ] Crear excepción custom `ResourceNotFoundException`
- [ ] Reemplazar `IllegalArgumentException` en services por la custom
- [ ] Crear `controller/GlobalExceptionHandler` (@ControllerAdvice):
      - `@ExceptionHandler(ResourceNotFoundException.class)` → error.html
      - `@ExceptionHandler(MethodArgumentNotValidException.class)` → redirect + mensaje
      - `@ExceptionHandler(Exception.class)` → fallback genérico
- [ ] Template `templates/error.html` (mensaje + link de volver)

Criterio de cierre: id inexistente muestra página de error amigable, no 500 a secas.

Conceptos de estudio:
- @ControllerAdvice / @ExceptionHandler
- Códigos de estado HTTP en MVC (302 redirect, 404, 500)
- Excepciones checked vs unchecked

---

## Fase 3 — Fix estado en memoria → HttpSession
Objetivo: corregir bug multi-usuario en `HistoryService.isOpen/openId`.

- [ ] Eliminar campos `isOpen` y `openId` de `HistoryService`
- [ ] `HistoryController` recibe `HttpSession` como parámetro
- [ ] Guardar/leer `isOpen` y `openId` en sesión (atributos por usuario)
- [ ] Verificar que la apertura del form de edición no afecte a otros usuarios

Criterio de cierre: con 2 pestañas/usuarios, cada uno ve su propio form.

Conceptos de estudio:
- Singleton de Spring (un bean @Service compartido)
- Thread-safety y estado compartido
- HttpSession y su ciclo de vida

---

## Fase 4 — Tests (prioridad #1 para entrevistas)
Objetivo: cobertura de services y controllers.

- [ ] Agregar H2 (scope test) para correr sin PostgreSQL
- [ ] Crear profile `test` con H2 en memoria (`application-test.properties`)
- [ ] `ProductServiceTest` (Mockito: @Mock repo, @InjectMocks service):
      addProduct, deleteProduct, deleteAllProducts, toggleBought (ambos caminos)
- [ ] `HistoryServiceTest` (Mockito):
      addHistoryEntry, getHistoryList (filtro + sort), getHistoryEntry, update
- [ ] `ProductControllerTest` con @WebMvcTest:
      GET /products status OK + atributos en model
      POST /products/add → 302 redirect
- [ ] `HistoryControllerTest` con @WebMvcTest

Criterio de cierre: `mvn test` verde con ~10-15 tests.

Conceptos de estudio:
- JUnit 5, Mockito (@Mock, @InjectMocks, when, verify)
- @WebMvcTest vs @SpringBootTest (cuándo usar cada uno)
- H2 y perfiles de test

---

## Fase 5 — Rediseño del dominio (4 entidades)
Objetivo: modelado realista separando lista (mutable) de historial (inmutable).

Modelo nuevo:
```
Category ──(1:N)── Product ──(1:N)── ShoppingListItem (id, product, quantity, acquired)
                          └─(1:N)── Purchase          (id, product, price, store, purchaseDate)
```

- [ ] Entidad `Category` (id, name) + repository + service + controller + vista
- [ ] `Product`: `@ManyToOne Category` (nullable), quitar price/store de compra
- [ ] Entidad `ShoppingListItem` (product, quantity, acquired) — reemplaza el flag
      `bought` del Product actual. Sin store/price (decidido)
- [ ] Entidad `Purchase` (product, price, store, purchaseDate) — historial INMUTABLE.
      Reemplaza HistoryEntry. Se crea solo al finalizar compra
- [ ] Marcar/desmarcar item → solo cambia `acquired`. NUNCA toca Purchase
- [ ] Nuevo endpoint `POST /shopping/complete`:
      formulario que pide precio por cada item adquirido → genera una Purchase
      por item con store + fecha de hoy → limpia la lista
- [ ] Vistas Thymeleaf: lista activa (index) + historial (Purchase, inmutable)
- [ ] Actualizar DTOs, mappers y tests de Fases 1-4 al nuevo modelo

Criterio de cierre: desmarcar un item de la lista NO borra compras pasadas;
"Finalizar compra" genera el historial correcto.

Conceptos de estudio (los MÁS preguntados en entrevistas):
- Relaciones JPA: @ManyToOne, @OneToMany, @JoinColumn
- Diferencia maestro/detalle (Order → OrderLine)
- Dónde vive el estado mutable vs datos inmutables
- Modelado de dominio (distinguir catálogo, lista y transacción)

---

## Fase 6 — Logging + profiles

- [ ] SLF4J: `log.info`/`log.warn`/`log.error` en services
      (nunca loguear datos sensibles)
- [ ] Profiles: `application-dev.properties` (actual con PG local),
      `application-test.properties` (H2), `application-prod.properties`
- [ ] Elegir profile con `SPRING_PROFILES_ACTIVE`

Criterio de cierre: correr la app con `dev` y tests con `test` sin tocar config.

Conceptos de estudio:
- SLF4J vs Logback, niveles de log
- Spring Profiles (@Profile, application-{profile}.properties)

---

## Fase 7 — Migración a API REST (próxima etapa)
- [ ] `@RestController` en vez de `@Controller` (Thymeleaf → JSON)
- [ ] `@RequestBody` / `ResponseEntity<>`
- [ ] Códigos HTTP correctos: 200, 201, 400, 404, 409
- [ ] `@RestControllerAdvice` (mismo GlobalExceptionHandler, formato JSON)
- [ ] Documentación con SpringDoc OpenAPI (Swagger)
- [ ] Reescribir tests con MockMvc contra JSON (status + body)

Conceptos de estudio:
- RESTful design (recursos, verbos, códigos de estado)
- Semántica GET/POST/PUT/PATCH/DELETE
- Content negotiation (JSON)

---

## Fase 8 — Para la entrevista (opcional, después de REST)
- [ ] Spring Security: login + roles usuario/admin
- [ ] Spring Boot Actuator (health, metrics)
- [ ] Docker Compose (app + PostgreSQL)
- [ ] Conceptos transversales: inyección de dependencia, ciclo de vida de beans,
      transaccionalidad (@Transactional), consultas Spring Data derivadas/named queries

---

## Temas de entrevista junior a estudiar en paralelo (teoría)
1. SOLID + inyección de dependencias
2. Concurrencia Java básica (threads, synchronized, volatile)
3. Colecciones y streams (map/filter/collect) — ya se usan en el proyecto
4. Generics, Optional, manejo de excepciones
5. Configuración: application.properties por entorno
6. Buenas prácticas: nunca loguear credenciales, properties sensibles
   por variables de entorno

## Autoevaluación por fase
- Cuando cada fase cierre con su "criterio de cierre" OK, marcarla.
- Reescribir los tests de una fase anterior con el modelo nuevo = repaso.
- Meta: poder explicar cada decisión de diseño en voz alta (típico de entrevista).