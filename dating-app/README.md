# DatingApp - Сайт знакомств

## Описание
Веб-приложение для сайта знакомств, реализованное на Spring Boot 3 с использованием JWT-аутентификации, PostgreSQL и Gradle.

## Технологии
- **Backend:** Java 17, Spring Boot 3.2.5
- **База данных:** PostgreSQL
- **Сборка:** Gradle
- **Аутентификация:** JWT (JSON Web Tokens)
- **Сервер:** Встроенный Tomcat (Spring Boot)
- **Frontend:** HTML5, CSS3, JavaScript (SPA)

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

### 1. Установка PostgreSQL
```bash
# Создать базу данных
createdb dating_app
```

### 2. Настройка подключения к БД
Отредактируйте файл `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/dating_app
    username: postgres
    password: postgres
```

### 3. Запуск через IntelliJ IDEA Ultimate
1. Откройте проект в IntelliJ IDEA Ultimate
2. Дождитесь загрузки Gradle-зависимостей
3. Запустите `DatingApplication.java` (правый клик → Run)
4. Приложение запустится на `http://localhost:8080`

### 4. Запуск через Gradle Wrapper
```bash
# Linux/Mac
./gradlew bootRun

# Windows
gradlew.bat bootRun
```

### 5. Запуск через Gradle (если установлен глобально)
```bash
gradle bootRun
```

## Учётные данные по умолчанию

### Администратор:
- Логин: `admin`
- Пароль: `admin123`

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
        │   │   └── NewsRequest.java
        │   ├── entity/
        │   │   ├── User.java
        │   │   ├── Role.java
        │   │   ├── News.java
        │   │   └── FileEntity.java
        │   ├── exception/
        │   │   └── GlobalExceptionHandler.java
        │   ├── repository/
        │   │   ├── UserRepository.java
        │   │   ├── RoleRepository.java
        │   │   ├── NewsRepository.java
        │   │   └── FileRepository.java
        │   ├── security/
        │   │   ├── SecurityConfig.java
        │   │   ├── JwtTokenProvider.java
        │   │   ├── JwtAuthenticationFilter.java
        │   │   └── CustomUserDetailsService.java
        │   └── service/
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
- Валидация входных данных
