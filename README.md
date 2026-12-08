# Gym Security — лабораторні з Web Security

REST API для спортзалу: **тренування (workouts)**, які створює тренер і переглядають клієнти.
Spring Boot 4.1 · Java 25 · Spring Security · MongoDB · JWT.

Кожна лабораторна лежить в окремій гілці; кожна наступна гілка будується на попередній.

| Лаба | Гілка | Що зроблено |
|------|-------|-------------|
| 1  | `lab1-web-app`      | CRUD для тренувань (дані в пам'яті), `index.html` |
| 2  | `lab2-basic-auth`   | Spring Security, Basic Auth з одним користувачем |
| 3  | `lab3-csrf-audit`   | MongoDB, CSRF-токен у cookie, аудит (`createdBy`, `createdDate`…) |
| 4  | `lab4-multi-user`   | Кілька користувачів і ролей, доступ за URL |
| 5  | `lab5-annotations`  | `@PreAuthorize` на методах, BCrypt |
| 6  | `lab6-junit`        | JUnit + MockMvc тести доступу |
| 7  | `lab7-jwt-settings` | Користувачі в БД, `AuthenticationManager`, endpoint логіну |
| 8  | `lab8-jwt-token`    | Генерація JWT при логіні |
| 9  | `lab9-jwt-filter`   | `JwtFilter`, stateless-доступ за Bearer-токеном |
| 10 | `lab10-jwt-audit`   | Аудит змін за користувачем з JWT |

## Запуск

```bash
./mvnw spring-boot:run
```

Застосунок: http://localhost:8080

---

## Лаба 1 — Web-застосунок (CRUD)

* `Workout` — модель тренування (`title`, `muscleGroup`, `durationMinutes`, `difficulty`).
* `WorkoutService` — зберігає тренування у списку в пам'яті.
* `WorkoutController` — REST `/api/v1/workouts`: `GET`, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}`.
* Запити для перевірки: `src/test/http/workouts.http`.

---

## Лаба 2 — Basic Auth

* Додано `spring-boot-starter-security`.
* Один користувач у `application.properties`: `coach` / `coach`.
* Без авторизації або з неправильним паролем — `401 Unauthorized`.
* `POST/PUT/DELETE` поки що повертають `403`, бо CSRF увімкнено за замовчуванням (розв'язуємо в лабі 3).
* Запити: `src/test/http/basic-auth.http`.

---

## Лаба 3 — CSRF + аудит

* Дані перенесено в **MongoDB** (`docker compose up -d`), `WorkoutRepository extends MongoRepository`.
* `DataInitializer` засіває БД трьома тренуваннями (вимикається `app.seed.enabled=false`).
* **CSRF**: `CookieCsrfTokenRepository` — токен у cookie `XSRF-TOKEN`, повертати в заголовку `X-XSRF-TOKEN`.
  Токен також можна взяти з `GET /api/v1/csrf`.
* **Аудит**: `Auditable` (`createdBy`, `createdDate`, `lastModifiedBy`, `lastModifiedDate`, `version`),
  `@EnableMongoAuditing`, `AuditorAwareImpl` бере ім'я з `SecurityContext`.
* Запити: `src/test/http/csrf-audit.http`.

---

## Лаба 4 — Кілька користувачів і ролей

Користувачі (`InMemoryUserDetailsManager`):

| Логін / пароль | Роль | Хто це |
|---|---|---|
| `coach` / `coach`   | `ADMIN`      | тренер |
| `client` / `client` | `USER`       | клієнт залу |
| `owner` / `owner`   | `SUPERADMIN` | власник залу |

Доступ налаштовано в `SecurityConfig` через `requestMatchers(...)`:

* `GET /api/v1/workouts/**` — `USER`, `ADMIN`; `POST/PUT/DELETE` — тільки `ADMIN`.
* `/api/v1/gym/hello` — всім; `/gym/client` — `USER`; `/gym/coach` — `ADMIN`; `/gym/owner` — `SUPERADMIN`; `/gym/staff` — `ADMIN`/`SUPERADMIN`.
* Запити: `src/test/http/multi-user.http`.

---

## Лаба 5 — Анотації `@PreAuthorize`

* `@EnableMethodSecurity` у `SecurityConfig`; у фільтрі лишилося тільки `permitAll` для публічних адрес і `authenticated()` для решти.
* Ролі перевіряються анотаціями на методах `WorkoutController` і `GymController`
  (`hasRole('ADMIN')`, `hasAnyRole('USER', 'ADMIN')`, …).
* Паролі користувачів зберігаються як **BCrypt**-хеші (`PasswordEncoder`).
* Запити: `src/test/http/annotations.http`.

---

## Лаба 6 — JUnit-тести доступу

* `src/test/java/ua/chnu/gym/AccessTests.java` — 15 тестів `@WebMvcTest` + `MockMvc`.
* `WorkoutService` підмінено `@MockitoBean`, тому для тестів **не потрібна MongoDB**.
* Перевіряються: 401 без логіну / з неправильним паролем, 403 для чужої ролі, 403 без CSRF-токена,
  200/201/204 для дозволених дій. Використано `httpBasic(...)`, `@WithMockUser`, `@WithAnonymousUser`.
* Залежність `spring-boot-starter-security-test` (у Spring Boot 4 саме вона підключає `@WithMockUser` до MockMvc).

```bash
./mvnw test
```

---

## Лаба 7 — Налаштування для JWT: користувачі в БД і логін

* `User` (документ MongoDB, реалізує `UserDetails`), `Role` (`ADMIN`, `USER`, `SUPERADMIN`), `UserRepository`.
* `UserDetailsServiceImpl` шукає користувача за email; `UserInitializer` створює демо-користувачів:

| Email / пароль | Роль |
|---|---|
| `coach@gym.ua` / `coach`   | `ADMIN` |
| `client@gym.ua` / `client` | `USER` |
| `owner@gym.ua` / `owner`   | `SUPERADMIN` |

* `BeansConfiguration`: `PasswordEncoder` (BCrypt), `DaoAuthenticationProvider`, `AuthenticationManager`.
* `POST /api/v1/auth/authenticate` (`{"email", "password"}`) — перевіряє логін через `AuthenticationManager`
  і повертає ім'я та ролі; неправильні дані — `401`. Токен з'явиться в лабі 8.
* Запити: `src/test/http/auth.http`.

---

## Лаба 8 — Генерація JWT

* Залежності `jjwt-api / jjwt-impl / jjwt-jackson` (0.12.6).
* `JwtService`: `generateToken(...)` (claims: `sub` = email, `fullName`, `authorities`, `iat`, `exp`),
  `extractUsername`, `extractClaim`, `isTokenValid`. Підпис HMAC-SHA512, секрет і строк дії — в `application.properties`.
* `POST /api/v1/auth/authenticate` тепер повертає `token`.
* `JwtServiceTests` — 6 unit-тестів: subject, claims, власник токена, прострочений токен, підробений підпис.
* Запити: `src/test/http/jwt-token.http`.

---

## Лаба 9 — Доступ за JWT (`JwtFilter`)

* `JwtFilter extends OncePerRequestFilter`: бере `Authorization: Bearer <jwt>`, перевіряє підпис і строк дії,
  завантажує користувача і кладе його в `SecurityContext`. Поганий / прострочений токен — запит лишається анонімним → `401`.
* `SecurityConfig`: `SessionCreationPolicy.STATELESS`, `JwtFilter` перед `UsernamePasswordAuthenticationFilter`,
  Basic Auth прибрано, без токена — `401` (`HttpStatusEntryPoint`).
* CSRF вимкнено: токен іде в заголовку, а не в cookie, тож браузер не підставить його в чужий запит.
* `AccessTests` переписано на Bearer-токени (16 тестів), разом з `JwtServiceTests` — 22 тести.
* Запити: `src/test/http/jwt-access.http`.

---

## Лаба 10 — Аудит за користувачем із JWT

* `AuditorAwareImpl` бере користувача, якого `JwtFilter` поклав у `SecurityContext`, і повертає його email
  (claim `sub` токена) → `createdBy` / `lastModifiedBy` у тренуваннях. Без автентифікації — `system`.
* `AuditLog` (колекція `audit_log`) — журнал дій `CREATE` / `UPDATE` / `DELETE`; `performedBy` і `performedAt`
  теж заповнює Spring Data Auditing. Запис про `DELETE` лишається, навіть коли тренування вже видалене.
* Нові endpoint-и:
  * `GET /api/v1/workouts/my` — тренування, створені поточним тренером (`ADMIN`);
  * `GET /api/v1/audit/workouts/{id}` — історія тренування (`ADMIN`, `SUPERADMIN`);
  * `GET /api/v1/audit[?user=email]` — весь журнал або дії одного користувача (`SUPERADMIN`).
* Тести: `AuditTests` (5) + нові кейси в `AccessTests` — разом 33 тести.
* Запити: `src/test/http/audit.http`.
