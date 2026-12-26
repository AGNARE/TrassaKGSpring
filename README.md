# TrassaKG — Ride-Sharing Backend

TrassaKG is a Java-based backend for a ride-sharing mobile application focused on connecting drivers and passengers in Kyrgyzstan. This repository contains the server-side application and REST API; the companion mobile client is built with Flutter.

### Key features
- User profiles, trip creation and search, seat booking and reviews.
- Authentication and authorization with JWT access and refresh tokens.
- Real-time chat using WebSocket/STOMP and push notifications using Firebase.
- Persistent data storage, database migrations and OpenAPI documentation.

### Technology stack
| Layer | Technologies |
| --- | --- |
| Backend | Java 21, Spring Boot 3.3.1, Spring Data JPA |
| Security | Spring Security, JWT |
| Database | PostgreSQL, Flyway |
| Real-time & notifications | Spring WebSocket, STOMP, Firebase Admin SDK |
| API & tooling | REST, Swagger UI / OpenAPI, Gradle, Docker |

**Project status:** backend prototype. No production deployment is claimed.

---

## Detailed technical documentation (Russian)

# TrassaKG Backend (Spring Boot)

Это репозиторий бэкенда для мобильного приложения TrassaKG, платформы для поиска попутников (ridesharing) в Кыргызстане. Бэкенд разработан с использованием Spring Boot и Java, предоставляя RESTful API для взаимодействия с мобильным клиентом на Flutter.

## Обзор проекта

Проект TrassaKG объединяет водителей и пассажиров, позволяя им делить расходы на междугородние поездки. Система поддерживает следующие основные роли:
- **Водитель**: Публикует поездки, устанавливает маршрут, время и стоимость.
- **Пассажир**: Ищет поездки, бронирует места, оставляет отзывы.

## Технологический Стек

-   **Язык:** Java 21
-   **Фреймворк:** Spring Boot 3.3.1
-   **База данных:** PostgreSQL
-   **Доступ к данным:** Spring Data JPA
-   **Аутентификация/Авторизация:** Spring Security + JWT (Access & Refresh Tokens)
-   **Миграции базы данных:** Flyway
-   **API Документация:** Springdoc OpenAPI (Swagger UI)
-   **Push-уведомления:** Firebase Admin SDK
-   **Чат в реальном времени:** Spring WebSocket (STOMP)

## Завершенные Задачи (Backend Roadmap)

Следующие задачи были успешно реализованы в рамках этого этапа разработки:

1.  **Настройка: Добавлена API документация (OpenAPI/Swagger)**
    *   Интегрирован `springdoc-openapi-starter-webmvc-ui` для автоматической генерации Swagger UI. Доступно по `/swagger-ui.html`.
    *   Настроена схема безопасности JWT (Bearer Token) для тестирования авторизованных эндпоинтов.
2.  **Настройка: Внедрена система миграций БД (Flyway)**
    *   Добавлены зависимости `flyway-core` и `flyway-database-postgresql`.
    *   `spring.jpa.hibernate.ddl-auto` изменено на `validate` в `application.properties`.
    *   Созданы начальные миграционные скрипты: `V1__Initial_schema.sql` (users, trips) и `V2__Add_refresh_token_to_users.sql` (поля для refresh-токенов).
    *   Создана миграция `V3__Create_profile_and_vehicle_tables.sql` (user_profiles, vehicles).
    *   Создана миграция `V4__Create_bookings_table.sql` (bookings).
    *   Создана миграция `V5__Create_reviews_table.sql` (reviews).
    *   Создана миграция `V6__Create_device_tokens_table.sql` (device_tokens).
    *   Создана миграция `V7__Create_chat_tables.sql` (chat_rooms, chat_messages).
3.  **Настройка: Создан глобальный обработчик ошибок (`@ControllerAdvice`)**
    *   Реализован `GlobalExceptionHandler` для стандартизированных JSON-ответов при ошибках (валидация, доступ запрещен, общие исключения).
    *   Определен `ErrorResponse` DTO для унифицированного формата ответов.
4.  **Безопасность: Реализован эндпоинт `/refresh` и логика Refresh Token**
    *   Расширен `AuthenticationResponse` для возврата `accessToken` и `refreshToken`.
    *   В `application.properties` добавлено свойство `app.jwtRefreshExpirationMs`.
    *   `JwtService` модифицирован для генерации `refreshToken` с более длительным сроком жизни.
    *   В `User` сущность добавлены поля `refreshToken` и `refreshTokenExpiryDate`.
    *   `AuthenticationService` обновлен для генерации, сохранения и валидации `refreshToken`.
    *   В `UserRepository` добавлен метод `findByRefreshToken`.
    *   `AuthController` обновлен для предоставления эндпоинта `POST /api/auth/refresh`.
    *   Создано кастомное исключение `TokenRefreshException`.
5.  **Безопасность: Добавлена ролевая авторизация (`@PreAuthorize`)**
    *   В `SecurityConfig` добавлена аннотация `@EnableMethodSecurity`.
    *   Применены аннотации `@PreAuthorize` к методам контроллеров (например, `@PreAuthorize("hasRole('DRIVER')")` для создания поездок, `hasRole('ADMIN')` для тестовых уведомлений).
6.  **Реализация: Модуль Профиля и Автомобилей (Vehicles)**
    *   Созданы сущности `UserProfile` (OneToOne с `User`) и `Vehicle` (OneToMany с `User`).
    *   Созданы DTO: `UserProfileDto`, `VehicleDto`, `CreateVehicleRequest`, `UpdateUserProfileRequest`.
    *   Созданы репозитории: `UserProfileRepository`, `VehicleRepository`.
    *   В `User` сущность добавлена двунаправленная связь с `UserProfile` (CascadeType.ALL) и `Vehicle` (OneToMany).
    *   `AuthenticationService` обновлен для автоматического создания `UserProfile` при регистрации.
    *   `UserRepository` расширен методом `findByEmailWithProfileAndVehicles` для эффективной загрузки профиля и авто.
    *   Реализован `ProfileService` для бизнес-логики профилей и авто.
    *   Реализован `ProfileController` с эндпоинтами для управления профилем и авто.
7.  **Реализация: Модуль Бронирования (Bookings)**
    *   Создан enum `BookingStatus` (`PENDING`, `CONFIRMED`, `REJECTED`, `CANCELED`).
    *   Создана сущность `Booking` (ManyToOne с `Trip` и `User`).
    *   В `TrassaKgApplication` добавлена аннотация `@EnableJpaAuditing` для автоматического заполнения `createdAt`.
    *   Созданы DTO: `BookingDto`, `CreateBookingRequest`, `UpdateBookingStatusRequest`.
    *   Создан репозиторий `BookingRepository`.
    *   Создано кастомное исключение `BookingException`.
    *   Реализован `BookingService` для создания бронирований, обновления их статуса (с учетом доступности мест) и получения списков бронирований.
    *   Реализован `BookingController` с эндпоинтами для работы с бронированиями.
8.  **Реализация: Модуль Поиска и Истории поездок**
    *   `TripRepository` расширен для пагинированного поиска (`Page<Trip> searchTrips`) и поиска истории (`Page<Trip> findByDriverIdAndStatusIn`).
    *   `TripStatus` enum обновлен (`SCHEDULED`, `IN_PROGRESS`, `COMPLETED`, `CANCELED`).
    *   `TripService` обновлен для использования пагинации, получения истории поездок водителя и исправления статуса при создании поездки на `SCHEDULED`.
    *   `TripController` обновлен для поддержки пагинации в поиске и нового эндпоинта истории водителя.
9.  **Реализация: Модуль Отзывов и Рейтингов (Reviews)**
    *   Создана сущность `Review` (связи с `Trip`, `author`, `targetUser`, уникальный констрейнт на `trip_id`, `author_id`, `target_user_id`).
    *   Созданы DTO: `ReviewDto`, `CreateReviewRequest`.
    *   Создан репозиторий `ReviewRepository` с методами для расчета среднего рейтинга.
    *   Создано кастомное исключение `ReviewException`.
    *   Реализован `ReviewService` с логикой создания отзывов и обновления среднего рейтинга в `UserProfile`.
    *   Реализован `ReviewController` с эндпоинтом `POST /api/reviews`.
10. **Реализация: Модуль Уведомлений (Push Notifications)**
    *   Добавлена зависимость `com.google.firebase:firebase-admin`.
    *   В `application.properties` добавлено свойство `app.firebase-service-account-path`.
    *   Создана `FirebaseConfig` для инициализации Firebase Admin SDK.
    *   Созданы сущность `DeviceToken`, репозиторий `DeviceTokenRepository`.
    *   Созданы DTO: `DeviceTokenRequest`, `DeviceTokenDto`.
    *   Реализован `NotificationService` для регистрации токенов и отправки уведомлений.
    *   Реализован `NotificationController` с эндпоинтами для регистрации токенов и тестовых уведомлений.
11. **Реализация: Модуль Чата (WebSocket)**
    *   Добавлена зависимость `spring-boot-starter-websocket`.
    *   Созданы сущности `ChatRoom` и `ChatMessage`.
    *   Созданы DTO: `ChatRoomDto`, `ChatMessageDto`, `NewChatMessageRequest`.
    *   Созданы репозитории: `ChatRoomRepository`, `ChatMessageRepository`.
    *   Создана `WebSocketConfig` для настройки WebSocket и STOMP-брокера.
    *   Реализованы `UserHandshakeInterceptor` и `WebSocketAuthChannelInterceptor` для обеспечения безопасности WebSocket.
    *   Реализован `ChatService` для управления чат-комнатами, сохранения сообщений и отправки через STOMP.
    *   Реализованы `WebSocketMessageController` (`@MessageMapping`) и `ChatController` (REST) для чата.
12. **Инфраструктура: Создан Dockerfile**
    *   Создан многоступенчатый `Dockerfile` для сборки и запуска Spring Boot приложения.

---

### **Новые Документы и Изменения (Recent Changes)**

Для улучшения понимания проекта и помощи в интеграции мобильного приложения были добавлены и обновлены следующие документы:

1.  **Документация по WebSockets (`docs/mobile_websocket_integration.md`):**
    *   Подробное описание причин использования WebSockets.
    *   Детали реализации бэкенда (конфигурация, поток сообщений, безопасность).
    *   Руководство по интеграции WebSockets в мобильное приложение.
    *   **Добавлены конкретные JSON-примеры** для запросов/ответов HTTP API (регистрация, аутентификация, refresh-токены) и для payloads сообщений WebSocket (отправка и получение чат-сообщений), что значительно упрощает интеграцию для мобильных разработчиков.

2.  **Детальное описание процесса Аутентификации и Регистрации (В этом README):**
    *   Подробно расписан сквозной процесс регистрации и аутентификации пользователей, включая:
        *   Поток данных от мобильного приложения к бэкенду.
        *   Обработку данных на бэкенде (валидация, хеширование паролей).
        *   Механизмы хранения данных в PostgreSQL.
        *   Генерацию и использование JWT (Access Token и Refresh Token).
        *   Работу механизма обновления токенов.

---

### **Финальный Технический Отчет для Мобильной Команды (Flutter)**

---

**Проект:** TrassaKG Backend (Spring Boot)
**Версия API:** v1
**Базовый URL:** `http://<YOUR_BACKEND_HOST>:8181/api`
**WebSocket URL:** `ws://<YOUR_BACKEND_HOST>:8181/ws`

---

### **1. AUTHENTICATION (Аутентификация)**

**Обзор:** Аутентификация происходит с использованием JWT (JSON Web Tokens). После успешного логина или регистрации сервер возвращает `accessToken` (короткоживущий) и `refreshToken` (долгоживущий). `accessToken` используется для авторизации всех последующих запросов.

#### **1.1. Регистрация пользователя**

*   **Endpoint:** `POST /api/auth/register`
*   **Headers:**
    *   `Content-Type: application/json`
*   **Request Body (JSON):**
    ```json
    {
      "firstName": "John",
      "lastName": "Doe",
      "email": "john.doe@example.com",
      "password": "password123",
      "phoneNumber": "+996777123456",
      "role": "PASSENGER" // Or "DRIVER"
    }
    ```
*   **Response Body (JSON):**
    ```json
    {
      "accessToken": "eyJhbGciOiJIUzI1Ni...",
      "refreshToken": "eyJhbGciOiJIUzI1Ni..."
    }
    ```
*   **Логика:** Создает нового пользователя и его профиль. В случае успеха возвращает JWT-токены.

#### **1.2. Вход пользователя**

*   **Endpoint:** `POST /api/auth/login`
*   **Headers:**
    *   `Content-Type: application/json`
*   **Request Body (JSON):**
    ```json
    {
      "email": "john.doe@example.com",
      "password": "password123"
    }
    ```
*   **Response Body (JSON):**
    ```json
    {
      "accessToken": "eyJhbGciOiJIUzI1Ni...",
      "refreshToken": "eyJhbGciOiJIUzI1Ni..."
    }
    ```
*   **Логика:** Аутентифицирует пользователя. В случае успеха возвращает JWT-токены.

#### **1.3. Обновление токена**

*   **Endpoint:** `POST /api/auth/refresh`
*   **Headers:**
    *   `Content-Type: application/json`
*   **Request Body (JSON):**
    ```json
    {
      "refreshToken": "eyJhbGciOiJIUzI1Ni..."
    }
    ```
*   **Response Body (JSON):**
    ```json
    {
      "accessToken": "eyJhbGciOiJIUzI1Ni...",
      "refreshToken": "eyJhbGciOiJIUzI1Ni..."
    }
    ```
*   **Логика:** Использует `refreshToken` для получения нового `accessToken` и, возможно, обновленного `refreshToken`. Если `refreshToken` истек или невалиден, вернет ошибку `403 Forbidden` (`TokenRefreshException`).

### **2. PROFILE MANAGEMENT (Управление профилем)**

**Обзор:** Эндпоинты для просмотра и редактирования профиля пользователя, а также для управления его транспортными средствами.

#### **2.1. Получить мой профиль**

*   **Endpoint:** `GET /api/profile/me`
*   **Headers:**
    *   `Authorization: Bearer <accessToken>`
*   **Response Body (JSON):**
    ```json
    {
      "id": 1,
      "email": "john.doe@example.com",
      "firstName": "John",
      "lastName": "Doe",
      "phoneNumber": "+996777123456",
      "currentRole": "PASSENGER",
      "bio": "Experienced passenger looking for comfortable rides.",
      "driverRating": 0.0,
      "passengerRating": 0.0,
      "vehicles": [
        {
          "id": 101,
          "make": "Toyota",
          "model": "Camry",
          "year": 2020,
          "color": "Black",
          "licensePlate": "B777KG"
        }
      ]
    }
    ```

#### **2.2. Обновить мой профиль**

*   **Endpoint:** `PUT /api/profile/me`
*   **Headers:**
    *   `Authorization: Bearer <accessToken>`
    *   `Content-Type: application/json`
*   **Request Body (JSON):**
    ```json
    {
      "firstName": "Jonathan",
      "lastName": "Doedoe",
      "phoneNumber": "+996555987654",
      "bio": "Updated bio for my profile.",
      "role": "DRIVER" // Optional: update user's primary role
    }
    ```
*   **Response Body (JSON):** `UserProfileDto` (как при GET запросе)

#### **2.3. Добавить транспортное средство**

*   **Endpoint:** `POST /api/profile/me/vehicles`
*   **Headers:**
    *   `Authorization: Bearer <accessToken>` (требуется роль `DRIVER`)
    *   `Content-Type: application/json`
*   **Request Body (JSON):**
    ```json
    {
      "make": "Honda",
      "model": "Civic",
      "year": 2018,
      "color": "Silver",
      "licensePlate": "A123BC"
    }
    ```
*   **Response Body (JSON):** `VehicleDto` (информация о добавленном авто)
*   **Логика:** Только пользователи с ролью `DRIVER` могут добавлять автомобили.

#### **2.4. Получить мои транспортные средства**

*   **Endpoint:** `GET /api/profile/me/vehicles`
*   **Headers:**
    *   `Authorization: Bearer <accessToken>`
*   **Response Body (JSON):** `List<VehicleDto>`

#### **2.5. Удалить транспортное средство**

*   **Endpoint:** `DELETE /api/profile/me/vehicles/{id}`
*   **Headers:**
    *   `Authorization: Bearer <accessToken>` (требуется роль `DRIVER`)
*   **Response Body:** `204 No Content`
*   **Логика:** Только пользователь-владелец с ролью `DRIVER` может удалить свое авто.

### **3. TRIP MANAGEMENT (Управление поездками)**

**Обзор:** Эндпоинты для создания, поиска и просмотра поездок.

#### **3.1. Создать поездку**

*   **Endpoint:** `POST /api/trips`
*   **Headers:**
    *   `Authorization: Bearer <accessToken>` (требуется роль `DRIVER`)
    *   `Content-Type: application/json`
*   **Request Body (JSON):**
    ```json
    {
      "fromLocation": "Бишкек",
      "toLocation": "Ош",
      "departureTime": "2025-12-31T10:00:00",
      "price": 1500.00,
      "availableSeats": 3,
      "description": "Поездка с комфортом."
    }
    ```
*   **Response Body (JSON):** `TripResponse`
*   **Логика:** Только пользователи с ролью `DRIVER` могут создавать поездки.

#### **3.2. Поиск поездок**

*   **Endpoint:** `GET /api/trips/search`
*   **Headers:**
    *   `Authorization: Bearer <accessToken>`
*   **Query Parameters:**
    *   `from`: (String) Место отправления (например, "Бишкек")
    *   `to`: (String) Место назначения (например, "Ош")
    *   `startTime`: (LocalDateTime) Время отправления (формат `yyyy-MM-ddTHH:mm:ss`)
    *   `page`: (int, default 0) Номер страницы
    *   `size`: (int, default 20) Количество элементов на странице
*   **Response Body (JSON):** `Page<TripResponse>`
    ```json
    {
      "content": [
        {
          "id": 1,
          "driverName": "Jane Doe",
          "fromLocation": "Бишкек",
          "toLocation": "Ош",
          "departureTime": "2025-12-31T10:00:00",
          "price": 1500.00,
          "availableSeats": 2,
          "description": "Поездка с комфортом.",
          "status": "SCHEDULED"
        }
      ],
      "pageable": { ... },
      "last": false,
      "totalPages": 1,
      "totalElements": 1,
      "size": 20,
      "number": 0,
      "first": true,
      "numberOfElements": 1,
      "empty": false
    }
    ```
*   **Логика:** Возвращает пагинированный список доступных поездок.

#### **3.3. Получить поездку по ID**

*   **Endpoint:** `GET /api/trips/{id}`
*   **Headers:**
    *   `Authorization: Bearer <accessToken>`
*   **Response Body (JSON):** `TripResponse`

#### **3.4. История поездок водителя**

*   **Endpoint:** `GET /api/trips/driver/history`
*   **Headers:**
    *   `Authorization: Bearer <accessToken>` (требуется роль `DRIVER`)
*   **Query Parameters:**
    *   `page`: (int, default 0)
    *   `size`: (int, default 20)
*   **Response Body (JSON):** `Page<TripResponse>`
*   **Логика:** Возвращает пагинированный список завершенных (`COMPLETED`) или отмененных (`CANCELED`) поездок, созданных текущим водителем.

### **4. BOOKING MANAGEMENT (Управление бронированием)**

**Обзор:** Эндпоинты для бронирования мест в поездках, а также для водителей по управлению запросами на бронирование.

#### **4.1. Создать бронирование**

*   **Endpoint:** `POST /api/trips/{tripId}/bookings`
*   **Headers:**
    *   `Authorization: Bearer <accessToken>` (требуется роль `PASSENGER`)
    *   `Content-Type: application/json`
*   **Request Body (JSON):**
    ```json
    {
      "seatsBooked": 2
    }
    ```
*   **Response Body (JSON):** `BookingDto`
*   **Логика:** Пассажир запрашивает бронирование. Статус всегда `PENDING`. Сервер проверяет наличие мест и уменьшает их количество в поездке.

#### **4.2. Получить бронирования для моей поездки (для водителя)**

*   **Endpoint:** `GET /api/trips/{tripId}/bookings`
*   **Headers:**
    *   `Authorization: Bearer <accessToken>` (требуется роль `DRIVER`)
*   **Response Body (JSON):** `List<BookingDto>`
*   **Логика:** Возвращает все запросы на бронирование для указанной поездки, если текущий пользователь является водителем этой поездки.

#### **4.3. Обновить статус бронирования (для водителя)**

*   **Endpoint:** `PATCH /api/bookings/{bookingId}/status`
*   **Headers:**
    *   `Authorization: Bearer <accessToken>` (требуется роль `DRIVER`)
    *   `Content-Type: application/json`
*   **Request Body (JSON):**
    ```json
    {
      "status": "CONFIRMED" // Или "REJECTED", "CANCELED"
    }
    ```
*   **Response Body (JSON)::** `BookingDto`
*   **Логика:** Водитель подтверждает или отклоняет запрос. Если бронирование было `CONFIRMED` и меняется на `REJECTED` или `CANCELED`, занятые места возвращаются в поездку.

#### **4.4. Мои бронирования (для пассажира)**

*   **Endpoint:** `GET /api/bookings/my-bookings`
*   **Headers:**
    *   `Authorization: Bearer <accessToken>` (требуется роль `PASSENGER`)
*   **Response Body (JSON):** `List<BookingDto>`
*   **Логика:** Возвращает список всех бронирований, сделанных текущим пассажиром.

### **5. REVIEW MANAGEMENT (Управление отзывами)**

**Обзор:** Эндпоинты для создания отзывов о других пользователях после завершенной поездки.

#### **5.1. Создать отзыв**

*   **Endpoint:** `POST /api/reviews`
*   **Headers:**
    *   `Authorization: Bearer <accessToken>`
    *   `Content-Type: application/json`
*   **Request Body (JSON):**
    ```json
    {
      "tripId": 1,
      "targetUserId": 2, // ID пользователя, которому ставится оценка
      "rating": 5,       // Оценка от 1 до 5
      "comment": "Отличный водитель, приятная поездка!"
    }
    ```
*   **Response Body (JSON):** `ReviewDto`
*   **Логика:**
    *   Можно оставлять отзыв только о завершенной (`COMPLETED`) поездки.
    *   Оставить отзыв можно только о пользователе, который был участником поездки (водителем или подтвержденным пассажиром).
    *   Нельзя оценить самого себя.
    *   Нельзя оставить несколько отзывов одному и тому же пользователю по одной и той же поездке.
    *   После создания отзыва автоматически пересчитывается средний рейтинг `targetUser` в их `UserProfile`.

### **6. NOTIFICATION MANAGEMENT (Управление уведомлениями)**

**Обзор:** Эндпоинты для регистрации FCM-токенов устройств и (для админов) отправки тестовых уведомлений.

#### **6.1. Регистрация/обновление токена устройства**

*   **Endpoint:** `POST /api/notifications/token`
*   **Headers:**
    *   `Authorization: Bearer <accessToken>`
    *   `Content-Type: application/json`
*   **Request Body (JSON):**
    ```json
    {
      "token": "fcm_device_token_string_here"
    }
    ```
*   **Response Body (JSON)::** `DeviceTokenDto`
*   **Логика:** Сохраняет или обновляет FCM-токен для текущего аутентифицированного пользователя.

#### **6.2. Отправить тестовое уведомление (только для ADMIN)**

*   **Endpoint:** `POST /api/notifications/test/{userId}`
*   **Headers:**
    *   `Authorization: Bearer <accessToken>` (требуется роль `ADMIN`)
*   **Query Parameters:**
    *   `title`: (String) Заголовок уведомления
    *   `body`: (String) Тело уведомления
*   **Response Body:** `200 OK`
*   **Логика:** Отправляет тестовое уведомление на все зарегистрированные устройства указанного пользователя.

### **7. CHAT (Чат)**

**Обзор:** Эндпоинты для управления чат-комнатами (REST) и реального времени обмена сообщениями (WebSocket).

#### **7.1. Получить или создать чат-комнату**

*   **Endpoint:** `GET /api/chat/room/{user2Id}`
*   **Headers:**
    *   `Authorization: Bearer <accessToken>`
*   **Response Body (JSON):** `ChatRoomDto`
*   **Логика:** Возвращает существующую чат-комнату между текущим пользователем и `user2Id` или создает новую, если таковой не существует.

#### **7.2. Получить мои чат-комнаты**

*   **Endpoint:** `GET /api/chat/rooms`
*   **Headers:**
    *   `Authorization: Bearer <accessToken>`
*   **Response Body (JSON):** `List<ChatRoomDto>`
*   **Логика:** Возвращает список всех чат-комнат, в которых участвует текущий пользователь.

#### **7.3. Получить историю сообщений чат-комнаты**

*   **Endpoint:** `GET /api/chat/rooms/{chatRoomId}/messages`
*   **Headers:**
    *   `Authorization: Bearer <accessToken>`
*   **Query Parameters:**
    *   `page`: (int, default 0)
    *   `size`: (int, default 20)
*   **Response Body (JSON):** `List<ChatMessageDto>` (сообщения от старых к новым)
*   **Логика:** Возвращает пагинированную историю сообщений для указанной чат-комнаты.

#### **7.4. Обмен сообщениями в реальном времени (WebSocket)**

*   **WebSocket Endpoint:** `ws://<YOUR_BACKEND_HOST>:8181/ws`
*   **Протокол:** STOMP over WebSocket
*   **Подключение:**
    *   При подключении к `/ws` клиент должен отправить JWT в `Authorization` заголовке (например, `Authorization: Bearer <accessToken>`).
*   **Отправка сообщений:**
    *   **Destination:** `/app/chat.sendMessage`
    *   **Headers:**
        *   `Authorization: Bearer <accessToken>`
        *   `Content-Type: application/json`
    *   **Message Body (JSON):**
        ```json
        {
          "chatRoomId": 1,
          "content": "Привет! Как дела?"
        }
        ```
*   **Получение сообщений:**
    *   Клиент должен подписаться на персональную очередь: `/user/queue/messages`
    *   Каждый участник чата получает сообщения в эту очередь, когда кто-то отправляет сообщение в чат-комнату.

---

### **8. COMMON DATA MODELS (Общие модели данных)**

#### **8.1. TripResponse**

```json
{
  "id": 1,
  "driverName": "Jane Doe",
  "fromLocation": "Бишкек",
  "toLocation": "Ош",
  "departureTime": "2025-12-31T10:00:00",
  "price": 1500.00,
  "availableSeats": 2,
  "description": "Поездка с комфортом.",
  "status": "SCHEDULED" // SCHEDULED, IN_PROGRESS, COMPLETED, CANCELED
}
```

#### **8.2. BookingDto**

```json
{
  "id": 1,
  "tripId": 10,
  "passengerId": 5,
  "passengerName": "John Doe",
  "seatsBooked": 2,
  "status": "CONFIRMED", // PENDING, CONFIRMED, REJECTED, CANCELED
  "createdAt": "2025-12-26T14:30:00"
}
```

#### **8.3. ReviewDto**

```json
{
  "id": 1,
  "tripId": 10,
  "authorId": 5,
  "authorName": "John Doe",
  "targetUserId": 2,
  "targetUserName": "Jane Driver",
  "rating": 5,
  "comment": "Отличный водитель, приятная поездка!",
  "createdAt": "2025-12-26T15:00:00"
}
```

#### **8.4. ErrorResponse (Для всех ошибок 4xx/5xx)**

```json
{
  "status": 400,
  "message": "Validation failed: make: Make is mandatory",
  "timestamp": "2025-12-26T16:00:00.123456"
}
```

### **9. LOGIC & BEHAVIOR (Логика и поведение)**

*   **Пагинация:** Все эндпоинты, возвращающие списки (`/trips/search`, `/trips/driver/history`, `/api/chat/rooms/{chatRoomId}/messages`), используют параметры `page` (0-based) и `size`.
*   **Обработка ошибок:** При любых ошибках сервер возвращает стандартизированный `ErrorResponse` с соответствующим HTTP-статусом.
    *   `400 Bad Request`: Ошибки валидации (неверные данные в запросе), бизнес-логики (например, недостаточно мест).
    *   `401 Unauthorized`: Отсутствует или невалидный `accessToken`.
    *   `403 Forbidden`: Доступ запрещен (например, у пользователя нет нужной роли или он пытается изменить чужие данные).
    *   `404 Not Found`: Ресурс не найден.
    *   `500 Internal Server Error`: Непредвиденные ошибки на сервере.
*   **Временные метки:** Даты и время передаются в формате ISO 8601 (например, `2025-12-31T10:00:00`).
*   **Роли:**
    *   `PASSENGER`: Может бронировать поездки, искать поездки, управлять своим профилем, оставлять отзывы.
    *   `DRIVER`: Может создавать поездки, управлять своими автомобилями, управлять бронированиями для своих поездок, управлять своим профилем, оставлять отзывы.
    *   `ADMIN`: (предполагается) Имеет полные права, используется для административных задач.

### **10. AUTHENTICATION INSTRUCTIONS FOR CLIENT (Инструкции по аутентификации для клиента)**

1.  **Хранение токенов:**
    *   **`accessToken`**: Хранить в памяти или в защищенном хранилище (например, `FlutterSecureStorage` в Flutter) только на короткий срок. При каждом запросе к защищенным эндпоинтам отправлять его в заголовке `Authorization: Bearer <accessToken>`.
    *   **`refreshToken`**: Хранить в защищенном хранилище (`FlutterSecureStorage`) на более длительный срок. Использовать его для получения нового `accessToken` до его истечения.
2.  **Обработка истечения `accessToken`:**
    *   Когда `accessToken` истекает (или сервер возвращает `401 Unauthorized`), клиент должен автоматически попытаться использовать `refreshToken` для получения новой пары токенов (`accessToken` и `refreshToken`).
    *   Если обновление токена прошло успешно, сохранить новые токены и повторить исходный запрос.
    *   Если `refreshToken` также истек или невалиден (сервер вернет `403 Forbidden` с `TokenRefreshException`), пользователь должен быть принудительно разлогинен и перенаправлен на экран входа.
3.  **WebSocket-аутентификация:** При подключении к WebSocket (STOMP) передавать `accessToken` в заголовке `Authorization` при `CONNECT` фрейме. Для последующих сообщений аутентификация должна поддерживаться сессией.

---

### **Critical Dependencies (Критические зависимости)**

*   **Firebase Service Account Key (`serviceAccountKey.json`):**
    *   **Описание:** Для отправки Push-уведомлений через FCM требуется файл JSON, содержащий учетные данные сервисного аккаунта Firebase. Этот файл должен быть сгенерирован в консоли Firebase вашего проекта.
    *   **Действие:** Вам необходимо сгенерировать этот файл и предоставить его. На сервере путь к этому файлу должен быть указан через переменную окружения `FIREBASE_SERVICE_ACCOUNT_PATH`. Например: `FIREBASE_SERVICE_ACCOUNT_PATH=/path/to/your/serviceAccountKey.json` или `FIREBASE_SERVICE_ACCOUNT_PATH=classpath:serviceAccountKey.json` (если файл добавлен в ресурсы JAR-файла).
*   **Настройки базы данных:**
    *   **Описание:** Подключение к PostgreSQL.
    *   **Действие:** Убедитесь, что переменные окружения `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` установлены для подключения к вашей базе данных PostgreSQL.

---
