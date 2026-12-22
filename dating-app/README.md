# DatingApp - Сайт знакомств

## Описание
Веб-приложение для сайта знакомств, реализованное на **Spring Boot 4.2.0** с использованием JWT-аутентификации, PostgreSQL и Gradle.

## Технологии
- **Backend:** Java 17+, Spring Boot 4.2.0
- **Framework:** Spring Framework 7.1.0
- **Security:** Spring Security 7.2.0
- **База данных:** PostgreSQL
- **ORM:** Hibernate 7.x (Jakarta EE 11)
- **Сборка:** Gradle 8.12
- **Аутентификация:** JWT (JSON Web Tokens)
- **Сервер:** Встроенный Tomcat 11 (Servlet 6.1)
- **Frontend:** HTML5, CSS3, JavaScript (SPA)

## Особенности Spring Boot 4.2.0
- Новая модульная структура стартеров (`spring-boot-starter-webmvc` вместо `spring-boot-starter-web`)
- Jakarta EE 11 (Servlet 6.1)
- Spring Framework 7.1.0
- Spring Security 7.2.0 с улучшенным API
- Hibernate 7.x с оптимизациями
- Jackson 3.x для JSON-сериализации
- Улучшенная поддержка виртуальных потоков (Virtual Threads)

## Функционал

### Для пользователей:
- Регистрация и авторизация (JWT)
- Личный кабинет с редактированием профиля
- Загрузка аватара и файлов
- Счётчик посещений
- Просмотр анкет других пользователей (новостная лента)
- Просмотр новостей

### Для модераторов:
- Всё что доступно обычным пользователям
- Создание и редактирование новостей
- Удаление новостей

### Для администраторов:
- Всё что доступно модераторам
- Просмотр всех пользователей
- Редактирование данных пользователей
- Назначение ролей (пользователь, модератор, администратор)
- Удаление пользователей

## Роли
1. **ROLE_USER** - обычный пользователь
2. **ROLE_MODERATOR** - модератор (может управлять новостями)
3. **ROLE_ADMIN** - администратор (полный доступ)

## Настройка и запуск

### 1. Требования
- Java 17 или выше (рекомендуется Java 21 LTS)
- PostgreSQL 12+
- Gradle 8.12+ (или используйте Gradle Wrapper)

### 2. Установка PostgreSQL
```bash
# Проект по умолчанию использует стандартную базу "postgres" (отдельную создавать не нужно).
# Если хотите свою базу — создайте её и укажите в DB_URL:
createdb dating_app
```

### 3. Настройка подключения к БД
Отредактируйте файл `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/postgres
    username: postgres
    password: <пароль вашей БД>
```
По умолчанию используются база `postgres` и пользователь `postgres`; пароль по умолчанию
задан в `application.yml`. В боевой среде задайте его через `DB_PASSWORD`.

Значения по умолчанию в `application.yml` можно переопределить переменными окружения
(без правки файла):

| Переменная | Назначение |
|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Подключение к PostgreSQL |
| `JWT_SECRET` | Секрет подписи JWT, не короче 32 символов. Если не задан — при каждом запуске генерируется случайный (после перезапуска все должны войти заново) |
| `ADMIN_PASSWORD` | Пароль пользователя `admin` (см. ниже) |
| `SHOW_SQL` | `true` — выводить SQL-запросы в лог (по умолчанию выключено) |

### 4. Запуск через IntelliJ IDEA Ultimate
1. Откройте проект в IntelliJ IDEA Ultimate
2. Дождитесь загрузки Gradle-зависимостей
3. Запустите `DatingApplication.java` (правый клик → Run)
4. Приложение запустится на `http://localhost:8080`

### 5. Запуск через Gradle Wrapper
```bash
# Linux/Mac
./gradlew bootRun

# Windows
gradlew.bat bootRun
```

### 6. Запуск через Gradle (если установлен глобально)
```bash
gradle bootRun
```

## Учётные данные по умолчанию

### Администратор:
- Логин: `admin`
- Пароль: задаётся переменной окружения `ADMIN_PASSWORD`.
  Если она не задана, при первом запуске создаётся **случайный пароль** — он один раз
  выводится в лог приложения (строка «Создан администратор ... со СЛУЧАЙНЫМ паролем»).
- Чтобы сменить пароль уже существующего администратора (например, если база была создана
  старой версией со стандартным паролем), задайте `ADMIN_PASSWORD` и перезапустите приложение.

## Адреса страниц

У каждой страницы сайта свой адрес (обычный переход, кнопка «Назад» и обновление страницы работают):

| Адрес | Страница |
|-------|----------|
| `/` | Анкеты |
| `/news` | Новости |
| `/login` | Вход |
| `/register` | Регистрация |
| `/profile` | Личный кабинет (нужен вход) |
| `/admin` | Панель администратора: пользователи и новости (ADMIN) |
| `/moderator` | Панель модератора: только новости (MODERATOR) |

Список адресов задан в `ROUTES` (`static/js/app.js`) и `WebConfig.PAGE_ROUTES`; при добавлении страницы обновите оба места.

## API Endpoints

### Аутентификация
- `POST /api/auth/register` - Регистрация
- `POST /api/auth/login` - Вход

### Пользователь (требуется JWT)
- `GET /api/user/profile` - Получить свой профиль
- `PUT /api/user/profile` - Обновить профиль
- `POST /api/user/avatar` - Загрузить аватар
- `POST /api/user/files` - Загрузить файл
- `GET /api/user/files` - Список своих файлов
- `DELETE /api/user/files/{id}` - Удалить файл

### Публичные (без авторизации)
- `GET /api/public/profiles` - Все анкеты
- `GET /api/public/profiles/{id}` - Анкета по ID
- `GET /api/news` - Все новости
- `GET /api/news/{id}` - Новость по ID

### Новости (требуется роль ADMIN или MODERATOR)
- `POST /api/news` - Создать новость
- `PUT /api/news/{id}` - Обновить новость
- `DELETE /api/news/{id}` - Удалить новость

### Администрирование (требуется роль ADMIN)
- `GET /api/admin/users` - Все пользователи
- `GET /api/admin/users/{id}` - Пользователь по ID
- `PUT /api/admin/users/{id}` - Обновить пользователя
- `DELETE /api/admin/users/{id}` - Удалить пользователя
- `PUT /api/admin/users/{id}/roles` - Назначить роли

## Структура проекта
```
dating-app/
├── build.gradle
├── settings.gradle
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties
└── src/
    └── main/
        ├── java/com/dating/
        │   ├── DatingApplication.java
        │   ├── config/
        │   │   ├── DataInitializer.java
        │   │   └── WebConfig.java
        │   ├── controller/
        │   │   ├── AuthController.java
        │   │   ├── UserController.java
        │   │   ├── AdminController.java
        │   │   ├── NewsController.java
        │   │   └── PublicController.java
        │   ├── dto/
        │   │   ├── RegistrationRequest.java
        │   │   ├── LoginRequest.java
        │   │   ├── JwtResponse.java
        │   │   ├── UserDto.java
        │   │   ├── UserUpdateRequest.java
        │   │   ├── AdminUserUpdateRequest.java
        │   │   ├── NewsRequest.java
        │   │   ├── NewsDto.java
        │   │   ├── FileDto.java
        │   │   ├── UploadResponse.java
        │   │   └── PublicProfileDto.java
        │   ├── entity/
        │   │   ├── User.java
        │   │   ├── Role.java
        │   │   ├── News.java
        │   │   └── FileEntity.java
        │   ├── exception/
        │   │   ├── GlobalExceptionHandler.java
        │   │   ├── ApiException.java
        │   │   ├── ResourceNotFoundException.java   (404)
        │   │   ├── DuplicateResourceException.java  (409)
        │   │   ├── ForbiddenException.java          (403)
        │   │   ├── TooManyRequestsException.java    (429)
        │   │   ├── BadRequestException.java         (400)
        │   │   ├── FileStorageException.java        (500)
        │   │   ├── ErrorResponse.java
        │   │   └── ValidationErrorResponse.java
        │   ├── repository/
        │   │   ├── UserRepository.java
        │   │   ├── RoleRepository.java
        │   │   ├── NewsRepository.java
        │   │   └── FileRepository.java
        │   ├── security/
        │   │   ├── SecurityConfig.java
        │   │   ├── JwtTokenProvider.java
        │   │   ├── JwtAuthenticationFilter.java
        │   │   ├── CustomUserDetailsService.java
        │   │   ├── LoginAttemptService.java
        │   │   └── ModeratorOrAdmin.java
        │   └── service/
        │       ├── AuthService.java
        │       ├── UserService.java
        │       ├── NewsService.java
        │       └── FileService.java
        └── resources/
            ├── application.yml
            ├── schema.sql
            └── static/
                ├── index.html
                ├── css/style.css
                └── js/app.js
```

## Безопасность
- Пароли хешируются с использованием BCrypt
- JWT токены имеют срок действия 24 часа
- Stateless сессии (без HTTP-сессий)
- CORS настроен для localhost
- Валидация входных данных (возраст 18–100, длины полей, допустимые значения пола)
- Весь пользовательский текст экранируется перед выводом на страницу (защита от XSS)
- Загрузка файлов только из белого списка расширений (изображения и документы);
  html/svg/js и т.п. отклоняются
- Файл может удалить только его владелец; аватар заменяется без «мусора»
- Публичная лента показывает только публичные поля анкеты (без email, ролей и статистики);
  в ленте видны только аккаунты с ролью USER, аккаунты только с ролью ADMIN или MODERATOR скрыты
- Защита от подбора пароля: 5 неудачных попыток входа за 15 минут с одного IP на один логин — блокировка
- Администратор не может удалить свой аккаунт и снять с себя роль администратора
- Пароль при регистрации: от 8 до 72 символов (ограничение BCrypt — 72 байта)
- Сервер не отдаёт клиенту внутренние тексты исключений (SQL, имена классов): только общее сообщение, подробности — в лог
- Заголовки безопасности: Content-Security-Policy (ресурсы только со своего сайта и Google Fonts, запрет встраивания
  во фреймы), Referrer-Policy, X-Content-Type-Options, X-Frame-Options
- Не более 100 файлов на пользователя (защита от забивания диска)
- Просроченный токен приводит к автоматическому выходу (HTTP 401), нехватка прав — HTTP 403
- Spring Security 7.2 с современным API

## Миграция с Spring Boot 3.x
Если вы мигрируете с Spring Boot 3.x, обратите внимание на следующие изменения:

1. **Новая структура стартеров:**
   - `spring-boot-starter-web` → `spring-boot-starter-webmvc`
   - Добавлен `spring-boot-starter-jackson`

2. **Jakarta EE 11:**
   - Убедитесь, что все зависимости используют `jakarta.*` namespace

3. **Hibernate 7:**
   - Проверьте совместимость ваших entity-классов
   - Некоторые устаревшие аннотации удалены

4. **Spring Security 7.2:**
   - Lambda DSL стал стандартом
   - Улучшена поддержка method security

5. **Gradle 8.12:**
   - Требуется для сборки проекта
   - Используйте Gradle Wrapper

## Производительность
Spring Boot 4.2.0 включает множество оптимизаций:
- Улучшенная поддержка виртуальных потоков (Virtual Threads)
- Оптимизированный запуск приложения
- Улучшенная работа с базой данных
- Эффективная сериализация JSON

## Дополнительные ресурсы
- [Spring Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes)
- [Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)
- [Spring Framework 7.1 Documentation](https://docs.spring.io/spring-framework/docs/7.1.x/reference/html/)
- [Spring Security 7.2 Reference](https://docs.spring.io/spring-security/reference/7.2/)
