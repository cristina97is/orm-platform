# ORM Academy

Учебный проект по работе с базами данных с использованием ORM. В качестве предметной области выбрана образовательная платформа, на которой можно записываться на курсы, выполнять задания, проходить тесты и получать оценки.

Основная цель проекта: на практике разобраться в работе JPA и Hibernate, связях между сущностями, транзакциях и организации доступа к данным в Java приложении.

## Функциональность

- Просмотр каталога курсов и их программы: модули, уроки, материалы и расписание.
- Управление пользователями, профилями, категориями и тегами.
- Запись студентов на курсы и отмена записи.
- Отправка домашних заданий и выставление оценок преподавателем.
- Прохождение тестов с одним или несколькими вариантами ответа.
- Хранение истории попыток, отзывов и расчёт статистики студента.
- CRUD-операции через REST API и веб-интерфейс.

Интерфейс разделён на три части: каталог курсов, «Моё обучение» и «Управление данными». Основной акцент сделан на серверной части и работе с базой данных.

## Используемые технологии

| Технология | Назначение |
| --- | --- |
| Java 17 | Язык программирования |
| Spring Boot 3.4.5 | Запуск приложения и конфигурация |
| Spring MVC | REST-контроллеры |
| Spring Data JPA | Репозитории и доступ к данным |
| Hibernate ORM | Отображение Java-объектов на таблицы БД |
| PostgreSQL 16 | Основная база данных |
| H2 | База данных для локальных тестов |
| Jakarta Bean Validation | Проверка входных данных |
| Maven | Сборка и управление зависимостями |
| JUnit 5, AssertJ, MockMvc | Автоматическое тестирование |
| JaCoCo, Checkstyle | Покрытие тестами и проверка стиля кода |
| HTML, CSS, JavaScript | Веб-интерфейс без frontend-фреймворков |
| Docker, Docker Compose | Запуск приложения и базы данных |
| GitHub Actions | Автоматизация сборки и тестирования |

## Запуск проекта

### Через Docker Compose

Для запуска нужен Docker с установленным Compose. Команды выполняются из корня проекта, где находится `pom.xml`.

В PowerShell:

```powershell
# Только при первом запуске, если .env ещё не создан
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
```

В файле `.env` можно задать параметры подключения к PostgreSQL. Значения из `.env.example` предназначены для локальной демонстрации.

```powershell
docker compose up -d --build
docker compose ps
```

После запуска приложение доступно по адресу [http://localhost:8080](http://localhost:8080).

Для Linux/macOS вместо PowerShell-команды копирования можно использовать `cp -n .env.example .env`. Остальные команды Docker Compose такие же.

Просмотр логов:

```powershell
docker compose logs -f app
```

`Ctrl+C` прекращает просмотр логов, но не останавливает контейнеры, запущенные с `-d`.

При первом запуске Hibernate создаёт таблицы, после чего в пустую базу загружаются демонстрационные данные. Для первой сборки необходим доступ к Docker Hub и Maven Central.

Остановка приложения:

```powershell
docker compose down
```

Данные PostgreSQL хранятся в именованном томе `postgres-data`. При обычном `docker compose down` этот том сохраняется. Параметр `-v` удаляет том вместе с данными, поэтому использовать его нужно только при намеренном полном сбросе базы.

### Через Maven

Понадобятся JDK 17, Maven и PostgreSQL 16. Можно запустить только контейнер с базой данных. Если приложение уже работает в Docker, сначала остановите его через `docker compose stop app`, чтобы освободить порт 8080.

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
docker compose up -d db
```

Установите параметры подключения в текущем окне PowerShell. Пароль должен совпадать с паролем базы данных, указанным в `.env` при её инициализации.

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5432/orm_platform'
$env:DB_USER = 'orm_app'
$env:DB_PASSWORD = 'change-this-local-password'
$env:SPRING_PROFILES_ACTIVE = 'dev'
mvn clean spring-boot:run
```

Файл `.env` используется Docker Compose; Maven сам по себе его не загружает. При использовании отдельной PostgreSQL нужно предварительно создать базу и пользователя с правами на создание таблиц. Для Linux/macOS переменные окружения задаются через `export`.

Также можно собрать и запустить JAR-файл с теми же переменными окружения:

```powershell
mvn clean package
java -jar target/orm-platform-1.0.0.jar
```

### Настройки приложения

| Профиль | База данных | `ddl-auto` | Демо-данные |
| --- | --- | --- | --- |
| `dev` (по умолчанию) | PostgreSQL | `update` | Включены по умолчанию |
| `test` | H2 или отдельная PostgreSQL | `create-drop` | Отключены |

Для отключения демонстрационных данных используется `DEMO_ENABLED=false`. Параметр `spring.jpa.open-in-view` отключён: необходимые связанные данные загружаются в сервисном слое.

**Важно:** профиль `test` нельзя использовать с основной базой приложения, поскольку Hibernate пересоздаёт и удаляет таблицы. Для учебного проекта схема основной базы управляется Hibernate; отдельные миграции Flyway или Liquibase не реализованы.

## Структура проекта

```text
orm-platform/
├── .github/workflows/ci.yml
├── config/checkstyle.xml
├── src/
│   ├── main/
│   │   ├── java/ru/edu/orm/
│   │   │   ├── config/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   ├── web/
│   │   │   └── OrmPlatformApplication.java
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       └── static/
│   │           ├── index.html
│   │           ├── styles.css
│   │           └── app.js
│   └── test/
│       ├── java/ru/edu/orm/
│       │   ├── PlatformIntegrationTest.java
│       │   ├── QuizScorerTest.java
│       │   └── OrmReliabilityTest.java
│       └── resources/application-test.yml
├── .env.example
├── .gitignore
├── .dockerignore
├── compose.yaml
├── Dockerfile
├── pom.xml
└── README.md
```

## Архитектура

Приложение представляет собой монолит с разделением на слои. Веб-интерфейс и REST API работают в одном Spring Boot-приложении.

```mermaid
flowchart TD
    A[HTML, CSS, JavaScript] -->|HTTP / JSON| B[REST Controller]
    B --> C[Service]
    C --> D[Repository]
    D --> E[JPA / Hibernate]
    E --> F[(PostgreSQL)]
```

| Слой | Назначение |
| --- | --- |
| `entity` | JPA-сущности, поля и связи между ними |
| `repository` | Интерфейсы Spring Data JPA и запросы к БД |
| `service` | Бизнес-логика и транзакции |
| `dto` | Объекты входных запросов и ответов |
| `web` | REST-контроллеры и обработка ошибок |
| `config` | Начальное заполнение базы данных |

Логика разделена между `UsersService`, `CatalogService`, `LearningService` и `AssessmentService`. Подсчёт результата теста вынесен в отдельный класс `QuizScorer`, который можно тестировать без подключения к базе данных.

Контроллеры работают с DTO, а не возвращают JPA-сущности напрямую. Это позволяет не передавать лишние поля клиенту, избегать циклической JSON-сериализации и контролировать загрузку связанных объектов. Зависимости внедряются через конструкторы.

## Модель данных

В проекте 17 JPA-сущностей и 18 таблиц PostgreSQL. Дополнительная таблица `course_tag` используется для связи курсов и тегов.

| Сущность | Основные поля и связи |
|---|---|
| User | name, email UNIQUE, role (STUDENT / TEACHER / ADMIN) |
| Profile | user_id UNIQUE, bio, avatarUrl (1:1) |
| Category | name UNIQUE; курсы (1:N) |
| Course | title, description, category_id, teacher_id; модули, записи, отзывы и теги |
| Enrollment | course_id, student_id, enrolledAt, status; UNIQUE (course, student) |
| Module | course_id, title, orderIndex, description; UNIQUE (course, orderIndex) |
| Lesson | module_id, title, content, orderIndex; UNIQUE (module, orderIndex) |
| Assignment | lesson_id, title, description, dueDate, maxScore |
| Submission | assignment_id, student_id, content, submittedAt, score, feedback; UNIQUE (assignment, student) |
| Quiz | module_id UNIQUE, title, passingPercent |
| Question | quiz_id, text, type (SINGLE_CHOICE / MULTIPLE_CHOICE) |
| AnswerOption | question_id, text, correct |
| QuizSubmission | quiz_id, student_id, score, totalQuestions, percent, passed, takenAt |
| CourseReview | course_id, student_id, rating, comment, createdAt; UNIQUE (course, student) |
| Tag | name UNIQUE; таблица course_tag реализует M:N |
| LessonMaterial | lesson_id, title, url |
| LessonSchedule | lesson_id, startsAt, endsAt, location |

```mermaid
erDiagram
    USER ||--o| PROFILE : has
    USER ||--o{ COURSE : teaches
    CATEGORY ||--o{ COURSE : contains
    COURSE ||--o{ ENROLLMENT : enrolls
    USER ||--o{ ENROLLMENT : student
    COURSE ||--o{ MODULE : contains
    MODULE ||--o{ LESSON : contains
    LESSON ||--o{ LESSON_MATERIAL : provides
    LESSON ||--o{ LESSON_SCHEDULE : schedules
    LESSON ||--o{ ASSIGNMENT : contains
    ASSIGNMENT ||--o{ SUBMISSION : accepts
    USER ||--o{ SUBMISSION : submits
    MODULE ||--o| QUIZ : tests
    QUIZ ||--o{ QUESTION : contains
    QUESTION ||--o{ ANSWER_OPTION : offers
    QUIZ ||--o{ QUIZ_SUBMISSION : records
    USER ||--o{ QUIZ_SUBMISSION : takes
    COURSE ||--o{ COURSE_REVIEW : receives
    USER ||--o{ COURSE_REVIEW : writes
    COURSE }o--o{ TAG : tagged
```

### Связи между сущностями

| Тип связи | Пример | Реализация |
| --- | --- | --- |
| `@OneToOne` | Пользователь и профиль, модуль и тест | Уникальный внешний ключ |
| `@OneToMany` | Курс и модули, модуль и уроки | Коллекция зависимых сущностей |
| `@ManyToOne` | Модуль и курс, курс и категория | Внешний ключ на стороне дочерней записи |
| `@ManyToMany` | Курсы и теги | Промежуточная таблица `course_tag` |

Связь студентов и курсов реализована отдельной сущностью `Enrollment`, поскольку кроме идентификаторов необходимо хранить дату записи и статус обучения.

Все сущности наследуют идентификатор и поле версии от `BaseEntity`. Идентификатор генерируется базой данных через `GenerationType.IDENTITY`. Поле `version` с аннотацией `@Version` используется Hibernate для оптимистической блокировки.

В базе настроены первичные и внешние ключи, ограничения `NOT NULL` и `UNIQUE`. Например, пара `course_id` и `student_id` в таблице `enrollments` уникальна, поэтому один студент не может записаться на один курс дважды.

### Каскадные операции

Для зависимых сущностей используются каскадные операции и `orphanRemoval`. Например, при сохранении курса вместе с ним могут сохраняться модули и уроки. При удалении курса удаляются зависимые от него объекты, в том числе задания, решения, тесты и результаты. Категория, преподаватель и теги при этом остаются в базе.

Удаление категории или пользователя при наличии ограничивающих внешних ключей отклоняется. При удалении тега снимаются его связи с курсами, а сами курсы остаются.

### Ленивая загрузка

Для связей используется `FetchType.LAZY`. Это позволяет не загружать все связанные объекты при каждом запросе. Для обратной стороны `OneToOne` Hibernate в отдельных случаях может выполнять дополнительный запрос.

В `PlatformIntegrationTest` проверяются два сценария:

- `lazyCollectionFailsOutsideTransaction` — обращение к незагруженной коллекции после завершения транзакции приводит к `LazyInitializationException`.
- `fetchJoinWorksAfterTransaction` — запрос с `LEFT JOIN FETCH` заранее загружает модули курса, поэтому они доступны после завершения транзакции.

Полная программа курса формируется в сервисе внутри транзакции и возвращается в виде DTO. Для пакетной загрузки связанных объектов установлен `hibernate.default_batch_fetch_size: 32`.

### Транзакции и оптимистическая блокировка

Транзакции используются при операциях, изменяющих данные. Если во время выполнения возникает исключение, изменения могут быть отменены. В тесте `transactionRollsBackFlushedInsert` запись отправляется в БД через `flush()`, после чего намеренно вызывается исключение. Следующий SQL-запрос подтверждает отсутствие записи после отката.

При одновременном редактировании одной сущности Hibernate проверяет её версию. В тесте `optimisticLockRejectsStaleConcurrentUpdate` два независимых `EntityManager` читают одну категорию. Первое изменение сохраняется, второе отклоняется с `OptimisticLockException`, поскольку использует устаревшую версию объекта. Проверяется, что в базе осталось первое изменение.

## REST API

Базовый адрес: `http://localhost:8080/api`. Запросы и ответы передаются в JSON. Для POST и PUT используется `Content-Type: application/json`.

### CRUD

Для ресурсов из таблицы доступны следующие методы:

| Метод | Путь | Назначение |
| --- | --- | --- |
| GET | `/{resource}` | Получение списка |
| GET | `/{resource}/{id}` | Получение записи по ID |
| POST | `/{resource}` | Создание записи |
| PUT | `/{resource}/{id}` | Изменение записи |
| DELETE | `/{resource}/{id}` | Удаление записи |

| Ресурс | Поля POST/PUT | Фильтр списка (один за запрос) |
|---|---|---|
| users | name, email, role | — |
| profiles | userId, bio, avatarUrl | userId |
| categories | name | — |
| tags | name | — |
| courses | title, description, categoryId, teacherId, tagIds (массив ID) | categoryId / teacherId / tagId |
| modules | courseId, title, orderIndex, description | courseId |
| lessons | moduleId, title, content, orderIndex | moduleId |
| lesson-materials | lessonId, title, url | lessonId |
| lesson-schedules | lessonId, startsAt, endsAt, location | lessonId |
| assignments | lessonId, title, description, dueDate, maxScore, teacherId | lessonId |
| quizzes | moduleId, title, passingPercent | moduleId |
| questions | quizId, text, type | quizId |
| answer-options | questionId, text, correct | questionId |
| course-reviews | courseId, studentId, rating (1–5), comment | courseId / studentId |

При обновлении через PUT передаётся полный набор полей. Родитель зависимой записи и роль пользователя после создания не изменяются. Даты передаются в формате ISO-8601. Фильтры списка применяются по одному за запрос.

Для ресурсов `enrollments`, `submissions` и `quiz-submissions` доступны чтение и удаление; создание записей и изменение статусов или оценок выполняются через специальные операции. Фильтры соответственно: `courseId` / `studentId`, `assignmentId` / `studentId`, `quizId` / `studentId`.

### Операции обучения

Все пути в таблице указаны относительно `/api`. Идентификаторы в примерах нужно заменять на фактические значения из базы.

| Метод и URL | Назначение / тело |
|---|---|
| GET `/courses/{id}/structure` | Курс, модули, уроки, материалы, расписание, задания |
| POST `/courses/{id}/enroll` | `{"studentId":2}` |
| DELETE `/courses/{id}/enroll/{studentId}` | Отписать студента |
| PUT `/enrollments/{id}` | `{"status":"COMPLETED"}` или ACTIVE |
| GET `/courses/{id}/students` | Студенты курса |
| GET `/users/{id}/courses` | Курсы студента |
| POST `/assignments/{id}/submit` | `{"studentId":2,"content":"Моё решение"}` |
| PUT `/submissions/{id}/grade` | `{"teacherId":1,"score":90,"feedback":"Хорошо"}` |
| GET `/users/{id}/assignments` | Отправленные работы студента |
| GET `/quizzes/{id}/questions` | Вопросы и варианты без флага правильности |
| POST `/quizzes/{id}/take` | `{"studentId":2,"answers":{"1":[1],"2":[3,4]}}` (ID вопросов → массив ID вариантов) |
| GET `/courses/{id}/quiz-results` | Все результаты по курсу |
| GET `/users/{id}/stats` | Курсы, работы, средняя оценка в %, результаты викторин |

### Обработка ошибок

| HTTP-статус | Значение |
| --- | --- |
| 200 | Данные получены или обновлены |
| 201 | Запись создана |
| 204 | Запись удалена |
| 400 | Некорректные входные данные |
| 403 | Нарушение правил доступа по роли или принадлежности |
| 404 | Запись не найдена |
| 409 | Конфликт данных, например дубликат или нарушение внешнего ключа |

Входные DTO проверяются через Bean Validation. Дополнительные условия проверяются в сервисах, а ошибки обрабатываются централизованно в `ApiErrorHandler`. Ответ об ошибке содержит `timestamp`, `status`, `message`, `path` и `fields`.

### Примеры запросов (PowerShell)

Получение курсов и программы курса:

```powershell
$base = 'http://localhost:8080/api'
Invoke-RestMethod "$base/courses"
Invoke-RestMethod "$base/courses/1/structure"
```

Создание, чтение, изменение и удаление тестовой категории:

```powershell
$category = Invoke-RestMethod -Uri "$base/categories" -Method Post -ContentType 'application/json' -Body (@{name="Test-$(New-Guid)"} | ConvertTo-Json)
$id = $category.id
Invoke-RestMethod "$base/categories/$id"
Invoke-RestMethod -Uri "$base/categories/$id" -Method Put -ContentType 'application/json' -Body (@{name="Updated-$id-$(New-Guid)"} | ConvertTo-Json)
Invoke-RestMethod -Uri "$base/categories/$id" -Method Delete
```

Проверка валидации (ожидается HTTP 400):

```powershell
Invoke-RestMethod -Uri "$base/categories" -Method Post -ContentType 'application/json' -Body '{"name":""}'
```

## Правила работы приложения

Студент должен быть записан на курс, чтобы отправить решение или пройти тест. Повторная запись на курс и повторная отправка одного задания не допускаются. При отправке решения проверяется срок сдачи, а при оценивании — принадлежность преподавателя к курсу и допустимый диапазон баллов.

Тесты поддерживают вопросы `SINGLE_CHOICE` и `MULTIPLE_CHOICE`. За вопрос начисляется один балл, если выбранное множество ответов полностью совпало с правильным. За частично правильный ответ балл не начисляется. Процент рассчитывается сервером и округляется до целого, а порог прохождения сравнивается с точным результатом. Каждая попытка хранится отдельно. В ответе студенческого API ключи правильных ответов не передаются.

## Демонстрационные данные

При первом запуске с пустой базой создаются два курса — «Основы ORM и Hibernate» и «Spring Data JPA», преподаватель Анна Петрова, студенты Иван Смирнов и Мария Волкова, модули, уроки, учебный материал, расписание, домашнее задание, тест и другие связанные записи.

Для проверки основных функций можно открыть каталог, посмотреть программу курса, перейти в «Моё обучение», выбрать студента, записаться на доступный курс и отправить домашнее задание. Оценка выставляется в разделе «Управление данными». Результат появляется в личном кабинете после обновления данных. Там же можно пройти тест и посмотреть статистику.

Начальное наполнение выполняется в `DemoData` в рамках транзакции и не повторяется, если в базе уже имеются пользователи. На ранее использованной базе часть демонстрационных сценариев может быть уже выполнена.

## Тестирование

### Запуск на H2

```powershell
Remove-Item Env:TEST_DB_URL -ErrorAction SilentlyContinue
Remove-Item Env:TEST_DB_USER -ErrorAction SilentlyContinue
Remove-Item Env:TEST_DB_PASSWORD -ErrorAction SilentlyContinue
mvn clean verify
```

Всего в проекте 29 автоматических тестов:

| Класс | Количество | Назначение |
| --- | ---: | --- |
| `PlatformIntegrationTest` | 18 | ORM-связи, CRUD, каскады, LAZY, JOIN FETCH, обучение, валидация, REST API |
| `OrmReliabilityTest` | 2 | Откат транзакции и конфликт оптимистической блокировки |
| `QuizScorerTest` | 9 | Подсчёт баллов, порог прохождения и некорректные ответы |
| **Всего** | **29** | 20 интеграционных и 9 модульных |

В интеграционных тестах используются `@SpringBootTest`, тестовый профиль Spring и MockMvc для проверки HTTP-запросов.

### Запуск на PostgreSQL

Для проверки на реальной СУБД используется отдельный контейнер с тестовой базой. Основная база `orm_platform` при этом не затрагивается.

```powershell
docker run -d --name orm-platform-test-db -e POSTGRES_DB=orm_test -e POSTGRES_USER=orm_test -e POSTGRES_PASSWORD=local-test-only -p 127.0.0.1:5433:5432 postgres:16-alpine
```

Если контейнер с таким именем уже создан, вместо `docker run` достаточно выполнить `docker start orm-platform-test-db`.

Проверка готовности базы:

```powershell
docker exec orm-platform-test-db pg_isready -U orm_test -d orm_test
```

После сообщения `accepting connections`:

```powershell
$env:TEST_DB_URL = 'jdbc:postgresql://localhost:5433/orm_test'
$env:TEST_DB_USER = 'orm_test'
$env:TEST_DB_PASSWORD = 'local-test-only'
mvn clean verify
```

Пароль в примере относится только к временной локальной тестовой БД. После завершения тестов контейнер можно остановить через `docker stop orm-platform-test-db`. Перед возвращением к тестам на H2 нужно очистить переменные `TEST_DB_*`, как показано выше.

### Результаты локального тестирования

Последние проверки выполнены 30 ноября 2026 года:

| Показатель | Результат |
| --- | --- |
| Сборка Maven на PostgreSQL 16.16 | BUILD SUCCESS |
| Сборка Maven на H2 (при стандартной тестовой конфигурации) | BUILD SUCCESS |
| Автоматические тесты в каждом запуске | 29 из 29 |
| Failures / Errors / Skipped | 0 / 0 / 0 |
| Checkstyle | 0 нарушений |
| JaCoCo: покрытие инструкций | 60% |
| JaCoCo: покрытие ветвлений | 67% |

Отчёт JaCoCo отражает покрытие Java-кода автоматическими тестами, а не долю реализованных функций. Покрытие сервисного слоя составляет 64%, веб-слоя — 17%. Это направления для дальнейшего расширения тестов.

Отчёты формируются при выполнении `mvn clean verify`:

- `target/surefire-reports/` — результаты тестов;
- `target/site/jacoco/index.html` — покрытие кода.

В PowerShell открыть отчёт можно командой:

```powershell
Start-Process .\target\site\jacoco\index.html
```

### Ручное тестирование

Дополнительно проверена работа приложения через браузер с подтверждением изменений SQL-запросами к PostgreSQL.

| Сценарий | Результат |
| --- | --- |
| Создание схемы | 18 таблиц |
| Связи и ограничения целостности | Подтверждены по структуре таблиц и связанным записям |
| Запись на курс и отмена записи | Данные сохраняются и удаляются |
| Повторная запись | Запрос отклоняется, дубликат не создаётся |
| Домашнее задание | Решение сохранено, оценка и комментарий отображаются студенту |
| Прохождение теста | Сохранены отдельные попытки с результатами 0% и 100% |
| Статистика студента | 2 курса, 1 проверенная работа, 2 попытки теста, средний результат 50% |
| CRUD категории | Создание, чтение, изменение и удаление подтверждены |
| Изменение сущности | Версия записи увеличилась с 0 до 1 |
| Пустое название категории | HTTP 400 |
| Повторное название категории | Запрос отклонён, исходная запись сохранена |
| Пересоздание контейнеров | Оценки и история тестов сохранены в Docker Volume |

Пример проверки таблиц:

```powershell
docker compose exec db psql -U orm_app -d orm_platform -c "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_type = 'BASE TABLE';"
```

## GitHub Actions

В `.github/workflows/ci.yml` настроен workflow `Build and test`. Он запускается при `push` и `pull_request` на Ubuntu с Java 17 (Temurin).

В workflow предусмотрены сборка Maven, тесты на H2 и PostgreSQL, Checkstyle, формирование JaCoCo, сборка Docker-образа и загрузка отчётов в artifacts. Статус удалённого запуска можно посмотреть на вкладке Actions в репозитории. Локальная успешная сборка не заменяет проверку CI на GitHub.

Файл `.env`, директория `target/` и локальные настройки IDE исключены из Git. В репозитории остаётся `.env.example` с примером конфигурации.

## Ограничения проекта

Приложение реализовано в учебном режиме. Отдельная аутентификация и полноценная авторизация отсутствуют: пользователь выбирается в интерфейсе, а сервер проверяет роль и принадлежность объектов по переданным идентификаторам. Административный API открыт, поэтому приложение не предназначено для публичного размещения в интернете.

Для дальнейшего развития можно добавить Spring Security, миграции БД, расширить автоматические тесты контроллеров и улучшить отображение сообщений об ошибках.
