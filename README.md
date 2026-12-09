# Журнал заявок — Kotlin (Задание 1, спринты 1–2)

Учебный проект по дисциплине «Мобильная разработка»: **Задание 1 «Журнал заявок»**,
вариант **Kotlin** (нативное Android-приложение). Выполнены первый и второй спринты:
каркас с тремя экранами и навигацией, затем хранение заявок в базе Room, поиск,
фильтры и состояния экрана списка.

- Пакет: `com.example.servicejournal`
- Минимальная версия Android: 8.0 (API 24)
- Целевая версия: API 37
- Язык интерфейса: русский
- Версия приложения: `0.2.0` (`versionCode 2`)

## Что сделано по спринтам

**Спринт 1 — каркас.** Проект на Kotlin с Jetpack Compose и Material 3, три экрана
(список, карточка заявки, форма), Navigation Compose, временные данные в памяти.

**Спринт 2 — хранение в Room** (текущий результат):

| Задача спринта 2 | Где смотреть |
|------------------|--------------|
| Описать сущность заявки, DAO и базу Room | `data/local/TicketEntity.kt`, `TicketDao.kt`, `AppDatabase.kt` |
| Создать репозиторий для работы с данными | `data/repository/RoomTicketRepository.kt` |
| Подключить ViewModel и StateFlow к списку | `ui/list/TicketListViewModel.kt` |
| Добавить поиск, фильтры и экран карточки | `domain/model/TicketFilter.kt`, `ui/components/FilterSection.kt` |
| Показать состояния пустого списка и ошибки чтения | `ui/components/StatePlaceholders.kt`, `ui/list/TicketListScreen.kt` |

**Результат:** заявки сохраняются в Room и читаются из неё после перезапуска
приложения; работают поиск по названию и кабинету, фильтры по категории, приоритету
и статусу; экран различает «нет заявок», «ничего не найдено» и «ошибка чтения».

## Экраны

1. **Список заявок** — карточки с названием, кабинетом, категорией, приоритетом и статусом.
   Сверху поиск и три фильтра, кнопка «Новая заявка». Состояния: загрузка, пустой журнал,
   «ничего не найдено» с кнопкой сброса, ошибка чтения с кнопкой «Повторить».
2. **Карточка заявки** — полное описание, кабинет, категория, приоритет, статус, даты
   создания и обновления, кнопка редактирования.
3. **Форма** — название, кабинет, описание, категория и приоритет с проверкой обязательных
   полей; сохранение в базу, сообщение об ошибке сохранения.

### Скриншоты (эмулятор, Android API 37)

| Список заявок | Поиск по кабинету |
|---------------|-------------------|
| ![Список заявок](docs/screenshots/05-list-room.png) | ![Поиск](docs/screenshots/06-search.png) |

| Фильтр по категории | Ничего не найдено |
|---------------------|-------------------|
| ![Фильтр](docs/screenshots/07-filter.png) | ![Ничего не найдено](docs/screenshots/08-no-results.png) |

Скриншоты первого спринта — в `docs/screenshots/01-list.png` … `04-form-errors.png`.

## Технологический стек

| Слой | Технологии |
|------|------------|
| Язык | Kotlin 2.2 |
| UI | Jetpack Compose, Material 3 |
| Навигация | Navigation Compose |
| Состояние | ViewModel + StateFlow, `collectAsStateWithLifecycle` |
| Данные | Room 2.8 (Entity, DAO, Database, Repository), KSP |
| Тесты | JUnit 4, `kotlinx-coroutines-test`, Compose UI Test, Room in-memory |
| Сборка | Gradle 9.6, AGP 9.4, JDK 17+ |

Room и DataStore: Room подключён во втором спринте, DataStore для настроек появится
позже по плану.

## Архитектура

```
ui/            Compose-экраны, ViewModel, навигация, тема
 ├─ list/      TicketListScreen + TicketListViewModel (поиск, фильтры, состояния)
 ├─ detail/    TicketDetailScreen + TicketDetailViewModel
 ├─ form/      TicketFormScreen + TicketFormViewModel
 ├─ components/ карточка, плашки статуса и приоритета, поиск и фильтры, заглушки
 └─ navigation/ NavHost и маршруты
domain/        модель и правила, не знающие про Android
 ├─ model/     Ticket, Category, Priority, TicketStatus, TicketFilter
 └─ validation/ TicketValidator
data/          работа с данными
 ├─ local/     Room: TicketEntity, TicketDao, AppDatabase
 └─ repository/ TicketRepository, RoomTicketRepository, маппинг, исключения
di/            AppContainer (ручная сборка зависимостей) и фабрики ViewModel
util/          форматирование дат
```

Принципы:

- экраны не обращаются к Room напрямую — только к ViewModel, а ViewModel работает
  через интерфейс `TicketRepository`;
- интерфейс репозитория не менялся при переходе с памяти на базу: экраны и ViewModel
  остались прежними, поменялась только реализация;
- состояние экрана — неизменяемые data-классы, отдаются через `StateFlow`;
- ошибки чтения базы ловятся в ViewModel и превращаются в понятный текст
  (`ui/common/ErrorMessages.kt`), экран показывает состояние ошибки с кнопкой «Повторить»;
- DI ручной (`AppContainer`), без сторонних библиотек.

Поток данных:

```
Room (Flow<List<TicketEntity>>)
  → RoomTicketRepository.observeTickets()   (маппинг в доменные модели)
  → TicketListViewModel (combine с фильтром, обработка ошибок)
  → TicketListUiState
  → TicketListScreen (Compose)
```

## Модель данных и хранение

**Room, база `service_journal.db`, таблица `tickets`** (`data/local/TicketEntity.kt`):

| Поле | Тип | Смысл |
|------|-----|-------|
| `id` | INTEGER, PK autoincrement | идентификатор |
| `title` | TEXT | название заявки |
| `description` | TEXT | описание неисправности |
| `room` | TEXT | кабинет |
| `category` | TEXT | имя константы `Category` |
| `priority` | TEXT | имя константы `Priority` |
| `status` | TEXT | имя константы `TicketStatus` |
| `created_at` | INTEGER | время создания, мс |
| `updated_at` | INTEGER | время последнего изменения, мс |

Перечисления хранятся строками (имя константы), поэтому добавление новых значений не
требует миграции. Даты создания и обновления проставляет репозиторий, а не экран.

Схема экспортируется в `app/schemas/` (`ksp { arg("room.schemaLocation", ...) }`) —
это понадобится для `MigrationTestHelper`, когда на четвёртой неделе изменится модель
данных (например, добавится фотография).

## Поиск и фильтры

`TicketFilter` — доменная модель: строка поиска, категория, приоритет, статус.
Поиск идёт по названию и кабинету без учёта регистра и без лишних пробелов.
Фильтры комбинируются между собой и с поиском. В состоянии списка хранится и общее
количество заявок, и отфильтрованный список — поэтому экран отличает пустой журнал
от «ничего не найдено».

## Сборка и запуск

### Требования к окружению

- Android Studio (с поддержкой AGP 9.4) или JDK 17+ и Android SDK отдельно;
- Android SDK Platform 37, Build-Tools 36;
- эмулятор или устройство с отладкой по USB;
- путь к SDK в `local.properties` (`sdk.dir=...`) или переменная `ANDROID_HOME`.

### Через Android Studio

1. `File → Open` → выбрать каталог проекта.
2. Дождаться Gradle Sync.
3. Выбрать эмулятор или устройство и нажать `Run 'app'`.

### Через командную строку (Windows)

```powershell
$env:JAVA_HOME="D:\AS\jbr"   # JDK из Android Studio (или свой JDK 17+)
cd D:\AndroidProjects\ServiceJournal

.\gradlew.bat assembleDebug          # сборка APK
.\gradlew.bat testDebugUnitTest      # JVM-тесты
.\gradlew.bat connectedDebugAndroidTest  # тесты на эмуляторе
```

APK после сборки: `app/build/outputs/apk/debug/app-debug.apk`.

### Если приложение не запускается

| Симптом | Причина и что делать |
|---------|----------------------|
| Сборка падает: `Error parsing ...AndroidManifest.xml`, в логе IDE `PI must not start with xml` | Перед `<?xml` в начале файла появились пробелы, перевод строки или BOM. Файл должен начинаться **ровно** с `<?xml version="1.0" encoding="utf-8"?>` без отступов. |
| Android Studio: `Error running 'app': Couldn't terminate previous instance of app` | Эмулятор не отвечает (мало памяти / завис). Закройте лишние окна браузера, перезапустите эмулятор холодной загрузкой: `.\tools\start-emulator.ps1`. |
| Эмулятор сразу закрывается, в логе `Idled to long, shutting down` | Быстрая загрузка из устаревшего снапшота. Для AVD включён `fastboot.forceColdBoot=yes`, сохранение снапшотов отключено. |
| `adb: device offline` | `adb kill-server` и `adb start-server`, либо переподключить эмулятор. |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | Установлено приложение с другой подписью: `adb uninstall com.example.servicejournal`. |

Быстрый запуск «под ключ»:

```powershell
.\tools\start-emulator.ps1              # AVD CyberSafe_Pixel
.\tools\start-emulator.ps1 -Avd Gradebook
```

## Проверки и тесты

JVM-тесты (`app/src/test`):

| Тест | Что проверяет |
|------|----------------|
| `TicketValidatorTest` | обязательные поля и минимальная длина текста |
| `TicketFilterTest` | поиск по названию и кабинету, фильтры и их сочетание |
| `RoomTicketRepositoryTest` | создание, обновление, сортировка, безопасный разбор неизвестных значений |

Инструментальные тесты (`app/src/androidTest`):

| Тест | Что проверяет |
|------|----------------|
| `AppDatabaseTest` | сохранение в файловую базу, чтение после переоткрытия базы, обновление записи |
| `NavigationTest` | создание заявки через форму, переход в карточку и назад — на реальной базе |
| `TicketListScreenTest` | карточку, пустой журнал, «ничего не найдено», поиск, ошибку чтения |
| `TicketDetailScreenTest` | поля заявки, кнопку редактирования, «заявка не найдена» |
| `TicketFormScreenTest` | ошибки валидации, ввод и сохранение, выбор категории |

Результаты последнего прогона: **24 модульных теста** и **20 инструментальных тестов**,
все проходят. Дополнительно проверено вручную на эмуляторе API 37: создание заявки,
поиск, фильтр, состояние «ничего не найдено» и сохранность записей после полной
остановки и повторного запуска приложения.

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat connectedDebugAndroidTest
```

Отчёты: `app/build/reports/tests/`, `app/build/reports/androidTests/`.

## Контрольная сборка и следующие спринты

- **Спринт 3 (неделя 3):** черновики, выбор фотографии через Activity Result API,
  переходы статусов, редактирование и удаление только черновика, Git-тег
  `week-3-baseline` и APK контрольной сборки.
- **Спринт 4–5:** запросы на изменение от преподавателя, миграция Room и
  `MigrationTestHelper`, итоговая сборка поверх контрольной.

Для контрольной сборки подготовлены ключ `keystore/service-journal.jks` и
`keystore.properties`; `applicationId` при этом не меняется.
