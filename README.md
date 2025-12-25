
# Проект TrassaKG Spring

Это бэкенд-сервис для приложения по управлению поездками, разработанный с использованием Spring Boot. Он обеспечивает обработку бизнес-логики, управление данными и безопасность через аутентификацию на основе JWT.

## Технологии

- **Java 17**: Основной язык программирования.
- **Spring Boot**: Основной фреймворк для создания приложения.
- **Spring Security**: Для обеспечения аутентификации и авторизации.
- **JWT (JSON Web Token)**: Для безопасной передачи информации между клиентом и сервером.
- **Spring Data JPA**: Для работы с базой данных.
- **PostgreSQL (предполагается)**: Система управления реляционными базами данных.
- **Gradle**: Система автоматической сборки.

## Структура проекта

Проект имеет стандартную для Spring Boot приложений структуру, разделенную на логические слои:

- `src/main/java/org/agn/trassakg`
  - `TrassaKgApplication.java`: Главный класс для запуска приложения.
  - `controller`: REST-контроллеры для обработки HTTP-запросов (`AuthController`, `TripController`).
  - `domain`: Сущности JPA, представляющие таблицы в базе данных (`User`, `Trip`, `Role`).
  - `dto`: Объекты для передачи данных (Data Transfer Objects) между клиентом и сервером.
  - `repository`: Репозитории Spring Data JPA для взаимодействия с базой данных (`UserRepository`, `TripRepository`).
  - `security`: Конфигурация безопасности, фильтры и сервисы для работы с JWT.
  - `service`: Сервисный слой, содержащий основную бизнес-логику (`AuthenticationService`, `TripService`).
- `src/main/resources`
  - `application.properties`: Файл конфигурации приложения (настройки базы данных, JWT-ключа и др.).

## API Endpoints

### Аутентификация (`/api/v1/auth`)

- `POST /register`: Регистрация нового пользователя.
  - **Тело запроса**: `RegisterRequest` (`firstName`, `lastName`, `email`, `password`)
- `POST /authenticate`: Аутентификация пользователя и получение JWT.
  - **Тело запроса**: `AuthenticationRequest` (`email`, `password`)
  - **Ответ**: `AuthenticationResponse` (`token`)

### Поездки (`/api/v1/trips`)

*Требуется аутентификация (Bearer Token)*

- `POST /`: Создание новой поездки.
  - **Тело запроса**: `TripRequest` (детали поездки)
- `GET /`: Получение списка всех поездок.
- `GET /{id}`: Получение поездки по её ID.
- `PUT /{id}`: Обновление данных поездки.
- `DELETE /{id}`: Удаление поездки.

## Настройка и запуск

### Предварительные требования

- JDK 17 или выше.
- Gradle.
- Установленный и запущенный PostgreSQL.

### Шаги по запуску

1. **Клонируйте репозиторий:**
   ```bash
   git clone <URL_вашего_репозитория>
   cd TrassaKgSpring
   ```

2. **Настройте базу данных:**
   - Создайте новую базу данных в PostgreSQL.
   - Откройте файл `src/main/resources/application.properties` и укажите ваши настройки для подключения к базе данных:
     ```properties
     spring.datasource.url=jdbc:postgresql://localhost:5432/<имя_вашей_бд>
     spring.datasource.username=<ваш_пользователь>
     spring.datasource.password=<ваш_пароль>
     spring.jpa.hibernate.ddl-auto=update
     ```

3. **Настройте JWT-ключ:**
   - В том же файле `application.properties` добавьте секретный ключ для генерации JWT:
     ```properties
     application.security.jwt.secret-key=<ваш_супер_секретный_ключ>
     ```

4. **Соберите проект:**
   ```bash
   ./gradlew build
   ```

5. **Запустите приложение:**
   ```bash
   ./gradlew bootRun
   ```

После запуска приложение будет доступно по адресу `http://localhost:8080`.
