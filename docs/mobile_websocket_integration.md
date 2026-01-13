
### Документация для Агента: Интеграция WebSockets в Мобильное Приложение

**Цель:** Интегрировать функциональность WebSockets (STOMP) в мобильное приложение для обеспечения обмена сообщениями в реальном времени (чат) и потенциально для получения уведомлений.

---
#### 1. Обзор Бэкенда WebSockets (для мобильного агента)

Бэкенд `TrassaKgSpring` использует Spring WebSockets со STOMP для реализации функционала чата в реальном времени.

*   **Конечная точка WebSocket:**
    *   `ws://<ВАШ_БЭКЕНД_URL>/ws` (в production использовать `wss://` для безопасности).
    *   Поддерживает SockJS для обратной совместимости, если прямое WebSocket-соединение невозможно.

*   **Префиксы Адресов (Destinations):**
    *   **`config.setApplicationDestinationPrefixes("/app")`**: Мобильное приложение должно отправлять сообщения на адреса, начинающиеся с `/app` для их обработки бэкенд-контроллерами (например, `/app/chat.sendMessage`).
    *   **`config.enableSimpleBroker("/topic", "/user")`**:
        *   `/topic`: Для широковещательной рассылки сообщений (например, всем участникам чат-комнаты). Мобильное приложение должно подписываться на `/topic/chat/room/{roomId}` для получения сообщений из конкретного чата.
        *   `/user`: Для отправки сообщений конкретному пользователю. Мобильное приложение должно подписываться на `/user/queue/messages` для получения личных сообщений.
    *   **`config.setUserDestinationPrefix("/user")`**: Этот префикс используется брокером для маршрутизации сообщений конкретным пользователям.

*   **Аутентификация:**
    *   Используется **JWT-токен**.
    *   Мобильное приложение должно получить действительный `accessToken` и `refreshToken` через обычные HTTP-эндпоинты аутентификации (`/api/auth/login` или `/api/auth/refresh`).
    *   При установлении WebSocket-соединения (`CONNECT` фрейм STOMP) JWT должен быть передан в заголовке `Authorization` в формате `Bearer <YOUR_JWT_TOKEN>`.
    *   Пример заголовков `CONNECT` фрейма:
        ```
        CONNECT
        accept-version:1.1,1.0
        heart-beat:10000,10000
        Authorization:Bearer <ВАШ_JWT_ТОКЕН>

        ^@
        ```

---
#### 2. Задачи для Мобильного Агента: Пошаговая Интеграция

Мобильный агент должен выполнить следующие шаги для интеграции WebSockets:

1.  **Выбор Клиентской Библиотеки STOMP:**
    *   Для выбранной мобильной платформы (iOS, Android, Flutter, React Native) необходимо выбрать соответствующую клиентскую библиотеку STOMP. Примеры: `OkHttp` (Android) + STOMP-клиент, `URLSessionWebSocketTask` (iOS) + STOMP-клиент, `stomp_dart_client` (Flutter), `WebSocket` (React Native) + STOMP-клиент.
    *   **Важно:** Убедиться, что выбранная библиотека поддерживает отправку пользовательских заголовков (`Authorization`) в `CONNECT` фрейме STOMP.

2.  **Установление Соединения и Аутентификация:**
    *   **Получение Токена:** Прежде чем устанавливать WebSocket-соединение, мобильное приложение должно успешно пройти аутентификацию через REST API (`/api/auth/login`) или обновить токен (`/api/auth/refresh`) для получения актуальных `accessToken` и `refreshToken`.
    *   **Подключение к WebSocket:** Использовать выбранную STOMP-клиентскую библиотеку для подключения к конечной точке бэкенда (`ws(s)://<backend_url>/ws`).
    *   **Передача JWT:** Включить полученный `accessToken` в заголовок `Authorization: Bearer <accessToken>` при отправке `CONNECT` фрейма STOMP.

3.  **Подписка на Адреса:**
    *   После успешного подключения и аутентификации, мобильное приложение должно подписаться на необходимые адреса STOMP для получения сообщений.
    *   **Для личных сообщений:** Подписаться на `/user/queue/messages`.
    *   **Для сообщений чат-комнаты:** Подписаться на `/topic/chat/room/{roomId}`, где `{roomId}` - это ID конкретной чат-комнаты.

4.  **Отправка Сообщений:**
    *   Чтобы отправить сообщение в чат, мобильное приложение должно использовать STOMP `SEND` фрейм.
    *   **Адрес назначения:** `/app/chat.sendMessage`.
    *   **Полезная нагрузка:** Должна быть JSON-строкой, соответствующей DTO `NewChatMessageRequest` бэкенда (поля: `chatRoomId`, `content`).

5.  **Обработка Входящих Сообщений:**
    *   Настроить слушателей или обработчики входящих сообщений от STOMP-клиента.
    *   Парсить полезную нагрузку сообщений (которая будет в формате JSON, соответствующем `ChatMessageDto` или аналогичной структуре).
    *   Обновлять пользовательский интерфейс в соответствии с полученными данными (например, отображать новые сообщения чата).

6.  **Управление Соединением:**
    *   **Логика Переподключения:** Реализовать надежную логику автоматического переподключения с экспоненциальной задержкой в случае разрыва соединения.
    *   **Управление Жизненным Циклом:** Управлять состоянием WebSocket-соединения в соответствии с жизненным циклом мобильного приложения (например, открывать при переходе на экран чата, закрывать при выходе).
    *   **Heartbeats:** Настроить STOMP heartbeats для поддержания активности соединения и обнаружения "мертвых" соединений.

---
#### 3. Важные Соображения для Мобильной Реализации

*   **Безопасность:** Всегда использовать `wss://` для WebSocket-соединений в производственной среде. Обеспечить безопасное хранение JWT-токенов на устройстве.
*   **Работа в Фоновом Режиме:** Учитывать ограничения операционных систем мобильных устройств на фоновые процессы. Возможно, потребуется комбинация WebSockets (когда приложение активно) и Push-уведомлений (когда приложение в фоне) для критически важных событий.
*   **Энергопотребление и Трафик:** Оптимизировать частоту сообщений и логику переподключения для минимизации расхода батареи и мобильного трафика.
*   **Обратная Связь Пользователю:** Предоставлять пользователю визуальную обратную связь о статусе соединения (подключение, подключено, отключено) и статусе отправки/получения сообщений.
*   **Обработка Ошибок:** Реализовать адекватную обработку ошибок для всех этапов: подключения, аутентификации, подписки, отправки и получения сообщений.

---
#### 4. Релевантные Компоненты Бэкенда для Справки

*   `src/main/java/org/agn/trassakg/config/WebSocketConfig.java`: Основная конфигурация WebSockets.
*   `src/main/java/org/agn/trassakg/controller/WebSocketMessageController.java`: Контроллер для обработки входящих STOMP-сообщений.
*   `src/main/java/org/agn/trassakg/security/WebSocketAuthChannelInterceptor.java`: Интерцептор для аутентификации WebSocket-соединений с использованием JWT.
*   `src/main/java/org/agn/trassakg/dto/NewChatMessageRequest.java`: DTO для входящих сообщений чата.
*   `src/main/java/org/agn/trassakg/dto/ChatMessageDto.java`: DTO для исходящих сообщений чата.
*   `src/main/java/org/agn/trassakg/security/JwtService.java`: Сервис для работы с JWT.
*   `src/main/java/org/agn/trassakg/controller/AuthController.java`: Эндпоинты для HTTP-аутентификации.
*   `src/main/java/org/agn/trassakg/service/AuthenticationService.java`: Сервис для регистрации и аутентификации.

Эта документация должна предоставить мобильному агенту всю необходимую информацию для успешной интеграции WebSockets в мобильное приложение.

---
#### 5. Примеры JSON-структур

Для того чтобы мобильный агент мог корректно взаимодействовать с бэкендом, ниже приведены конкретные примеры JSON-структур для HTTP API-запросов и ответов, а также для payloads WebSocket-сообщений.

##### 5.1. HTTP API (для аутентификации и регистрации)

*   **1. Запрос на Регистрацию Пользователя (`POST /api/auth/register`)**
    ```json
    {
      "firstName": "Иван",
      "lastName": "Иванов",
      "email": "ivan.ivanov@example.com",
      "password": "SecurePassword123",
      "phoneNumber": "+79001234567",
      "role": "PASSENGER"
    }
    ```
    *   `role` может быть `PASSENGER`, `DRIVER` или `ADMIN`.

*   **2. Запрос на Аутентификацию Пользователя (`POST /api/auth/login`)**
    ```json
    {
      "email": "ivan.ivanov@example.com",
      "password": "SecurePassword123"
    }
    ```

*   **3. Ответ Аутентификации/Регистрации (для `/api/auth/register` и `/api/auth/login`)**
    ```json
    {
      "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJpdmFuLml2YW5vdkBleGFtcGxlLmNvbSIsImlhdCI6MTY3ODg4NjQwMCwiZXhwIjoxNjc4ODg3MDAwfQ.SOME_ACCESS_TOKEN_VALUE",
      "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJpdmFuLml2YW5vdkBleGFtcGxlLmNvbSIsImlhdCI6MTY3ODg4NjQwMCwiZXhwIjoxNjc5NDkxMjAwfQ.SOME_REFRESH_TOKEN_VALUE"
    }
    ```

*   **4. Запрос на Обновление Refresh Token (`POST /api/auth/refresh`)**
    ```json
    {
      "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJpdmFuLml2YW5vdkBleGFtcGxlLmNvbSIsImlhdCI6MTY3ODg4NjQwMCwiZXhwIjoxNjc5NDkxMjAwfQ.SOME_REFRESH_TOKEN_VALUE"
    }
    ```
    *   **Ожидаемый ответ:** Такая же структура, как в пункте 3, но с новым `accessToken` и тем же `refreshToken`.

##### 5.2. WebSockets (STOMP)

*   **1. Отправка Сообщения Чата (`SEND /app/chat.sendMessage`)**
    *   Это payload для STOMP `SEND` фрейма. `content-type` заголовка STOMP фрейма должен быть `application/json`.
    ```json
    {
      "chatRoomId": 123,
      "content": "Привет, как дела?"
    }
    ```
    *   `chatRoomId`: `Long`, идентификатор чат-комнаты.
    *   `content`: `String`, текст сообщения.

*   **2. Получение Сообщения Чата (Ожидаемый формат при подписке на `/user/queue/messages` или `/topic/chat/room/{roomId}`)**
    *   Это payload, который мобильное приложение будет получать в STOMP `MESSAGE` фрейме.
    ```json
    {
      "id": 456,
      "chatRoomId": 123,
      "senderId": 789,
      "senderEmail": "driver@example.com",
      "content": "Привет, как дела?",
      "timestamp": "2026-01-12T10:30:00.123Z"
    }
    ```
    *   `id`: `Long`, уникальный идентификатор сообщения.
    *   `chatRoomId`: `Long`, идентификатор чат-комнаты, к которой принадлежит сообщение.
    *   `senderId`: `Long`, идентификатор пользователя, отправившего сообщение.
    *   `senderEmail`: `String`, email пользователя, отправившего сообщение.
    *   `content`: `String`, текст сообщения.
    *   `timestamp`: `String` (ISO 8601), временная метка отправки сообщения.

---
Эта документация должна предоставить мобильному агенту всю необходимую информацию для успешной интеграции WebSockets в мобильное приложение.

