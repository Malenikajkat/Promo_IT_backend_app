# OTP-Service — Защита операций с помощью одноразовых кодов

![Java](https://img.shields.io/badge/Java-17+-orange)
![PostgreSQL](https://img.shields.io/badge/Database-PostgreSQL-blue)
![Maven](https://img.shields.io/badge/Build-Maven-green)
![License](https://img.shields.io/badge/License-MIT-lightgrey)

**OTP-Service** — это backend-приложение, разработанное для компании *Promo IT*. Оно позволяет защищать пользовательские операции с помощью временных одноразовых кодов (OTP), отправляемых через SMS, Email, Telegram или сохраняемых в файл.

Проект реализует полный цикл аутентификации, генерации и валидации кодов, а также поддерживает настройку системы администратором. Приложение соответствует промышленным стандартам и может быть использовано как пример реального IT-продукта в портфолио.

---

## 🚀 Функциональность

Приложение предоставляет следующие возможности:

### 🔐 Аутентификация и авторизация
- Регистрация и вход пользователей.
- Две роли: `USER` и `ADMIN`.
- JWT-токены с временем жизни (настраивается в `application.properties`).
- Запрет регистрации второго администратора.

### 🔐 Генерация и валидация OTP-кодов
- Генерация уникального кода для подтверждения операций.
- Коды имеют статусы: `ACTIVE`, `EXPIRED`, `USED`.
- Автоматическое помечание просроченных кодов (через планировщик).

### 📡 Каналы доставки кодов
- **SMS** — через SMPP-эмулятор (например, SMPPSim).
- **Email** — через SMTP (поддержка MailHog / реальных почтовых сервисов).
- **Telegram** — через бота и Bot API.
- **Файл** — сохранение в `otp_codes.log` в корне проекта.

### ⚙️ Управление системой (для администратора)
- Изменение длины кода и времени жизни.
- Просмотр списка пользователей.
- Удаление пользователей и связанных с ними кодов.

---

## 🛠 Технологии и архитектура

- **Язык**: Java 17+
- **Сборка**: Maven
- **HTTP-сервер**: `com.sun.net.httpserver` (без фреймворков)
- **База данных**: PostgreSQL 17 + JDBC
- **Авторизация**: JWT (jjwt)
- **Логирование**: SLF4J + Logback
- **Тестирование**: JUnit 5
- **Уведомления**: Jakarta Mail, JSMP, HTTP-клиент для Telegram

### Архитектура слоёв
```
Controller → Service → DAO → Database
```

---

## 📂 Структура проекта

```
src/
├── main/
│   ├── java/org/malenikajkat/promo/
│   │   ├── controller/       # Обработчики HTTP-запросов
│   │   ├── service/          # Бизнес-логика
│   │   ├── dao/              # Работа с БД
│   │   ├── model/            # Сущности
│   │   ├── util/             # Сервисы уведомлений
│   │   ├── config/           # Настройки (БД, JWT, пропертисы)
│   │   └── scheduler/        # Планировщик проверки просроченных кодов
│   └── resources/
│       ├── application.properties     # Основные настройки
│       ├── email.properties           # SMTP
│       ├── sms.properties             # SMPP
│       ├── telegram.properties        # Telegram Bot
│       └── logback.xml                # Логирование
└── test/
    └── java/org/malenikajkat/promo/
        ├── AuthIntegrationTest.java
        └── OtpIntegrationTest.java
```

---

## 📦 Зависимости

В `pom.xml` используются следующие ключевые зависимости:

```xml
<dependencies>
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <version>42.7.3</version>
    </dependency>
    <dependency>
        <groupId>org.eclipse.angus</groupId>
        <artifactId>angus-mail</artifactId>
        <version>2.0.5</version>
    </dependency>
    <dependency>
        <groupId>org.jsmpp</groupId>
        <artifactId>jsmpp</artifactId>
        <version>3.0.1</version>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>0.11.5</version>
    </dependency>
    <dependency>
        <groupId>ch.qos.logback</groupId>
        <artifactId>logback-classic</artifactId>
        <version>1.4.14</version>
    </dependency>
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>5.10.2</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

---

## ⚙️ Настройка и запуск

### 1. База данных
Убедитесь, что установлен **PostgreSQL 17**, и выполните миграцию:

```sql
CREATE DATABASE promoit;
-- Затем примените schema.sql из репозитория
```

### 2. Конфигурация
Отредактируйте файлы в `src/main/resources/`:

#### `application.properties`
```properties
database.url=jdbc:postgresql://localhost:5432/promoit
database.user=postgres
database.password=password
server.port=8080
jwt.secret=this_is_a_strong_32_char_secret!
jwt.expiration=86400000
```

#### `email.properties` (пример для Gmail)
```properties
email.username=your_email@gmail.com
email.password=your_app_password
email.from=your_email@gmail.com
mail.smtp.host=smtp.gmail.com
mail.smtp.port=587
mail.smtp.auth=true
mail.smtp.starttls.enable=true
```

#### `sms.properties`
```properties
smpp.host=localhost
smpp.port=2775
smpp.system_id=smppclient1
smpp.password=password
smpp.system_type=OTP
smpp.source_addr=OTPService
```

#### `telegram.properties`
```properties
telegram.bot.token=YOUR_BOT_TOKEN
telegram.chat.id=YOUR_CHAT_ID
```

> 💡 Получить `chat.id`: отправьте сообщение боту и откройте `https://api.telegram.org/bot<TOKEN>/getUpdates`.

### 3. Запуск SMPPSim (для SMS)
- Скачайте [SMPPSim](http://www.seleniumsoftware.com/downloads.html).
- Запустите `startsmppsim.bat`.
- Убедитесь, что порт `2775` свободен.

### 4. Сборка и запуск
```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="org.malenikajkat.promo.Main"
```

Сервер запустится на `http://localhost:8080`.

---

## 🧪 Тестирование

Запуск всех тестов:
```bash
mvn test
```

Интеграционные тесты проверяют:
- Регистрацию и логин.
- Генерацию и валидацию OTP.
- Отправку кодов по всем каналам.
- Работу с БД.

---

## 🌐 API Endpoints

### 🔐 Авторизация
| Метод | Эндпоинт                | Описание |
|-------|-------------------------|--------|
| POST  | `/api/auth/register`    | Регистрация пользователя (`username`, `password`, `role`) |
| POST  | `/api/auth/login`       | Вход и получение JWT-токена |

Пример тела:
```
username=testuser&password=12345&role=USER
```

### 👤 Пользователь
| Метод | Эндпоинт                     | Описание |
|-------|------------------------------|--------|
| POST  | `/api/user/generate-otp`     | Генерация и отправка OTP |
| POST  | `/api/user/validate-otp`     | Валидация кода (`code=123456`) |

> Требуется заголовок: `Authorization: Bearer <token>`

### 👮 Администратор
| Метод | Эндпоинт                     | Описание |
|-------|------------------------------|--------|
| GET   | `/api/admin/users`           | Список пользователей |
| PUT   | `/api/admin/config`          | Обновление `code_length` и `expiry_seconds` |
| DELETE| `/api/admin/user/{id}`       | Удаление пользователя и его кодов |

---

## 📄 Логирование

Все запросы и ошибки логируются через **Logback**. Пример вывода:
```
2025-04-05 12:34:56 [Thread-3] INFO  org.malenikajkat.promo.controller.AuthController - User registered: testuser
2025-04-05 12:35:10 [pool-1-thread-1] WARN  org.malenikajkat.promo.scheduler.ExpiredOtpChecker - Expired 2 OTP codes
```

---

## 📎 Лицензия

Этот проект распространяется под лицензией **MIT**. Подробности — в файле `LICENSE`.

---

## 🙌 Автор

**Malenikajkat**  
Java-разработчик | Portfolio Project for Promo IT