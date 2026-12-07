# Журнал заявок — Kotlin (Задание 1, спринт 1)

Учебный проект по дисциплине «Мобильная разработка»: **Задание 1 «Журнал заявок»**,
вариант **Kotlin** (нативное Android-приложение). Сейчас выполнен **первый спринт**:
создан Android-проект на Kotlin с Jetpack Compose, сделаны три экрана, настроена навигация
и временные данные.

- Пакет: `com.example.servicejournal`
- Минимальная версия Android: 8.0 (API 24)
- Целевая версия: API 37
- Язык интерфейса: русский
- Версия приложения: `0.1.0` (`versionCode 1`)

## Что сделано в первом спринте

По плану спринта 1 (раздел 5.2 документа):

| Задача спринта | Где смотреть |
|----------------|--------------|
| Создать проект на Kotlin с Jetpack Compose | `app/build.gradle.kts`, `gradle/libs.versions.toml` |
| Настроить запуск на Android-эмуляторе | раздел «Сборка и запуск» ниже |
| Создать экраны списка, карточки заявки и формы | `ui/list`, `ui/detail`, `ui/form` |
| Настроить Navigation Compose и временные данные | `ui/navigation/AppNavigation.kt`, `data/repository/InMemoryTicketRepository.kt` |
| Зафиксировать порядок сборки и запуска в README | этот файл |

**Результат спринта:** приложение запускается на эмуляторе и позволяет перейти между
тремя экранами — список заявок, карточка заявки, форма создания/редактирования.
Заявки во временном репозитории в памяти: при перезапуске приложения список снова
будет демонстрационным (сохранение в Room — спринт 2).

## Экраны

1. **Список заявок** — три демонстрационные заявки с разными категориями, приоритетами и
   статусами. В карточке: название, статус, кабинет, категория, приоритет и дата создания.
   Кнопка «Новая заявка» открывает форму.
2. **Карточка заявки** — полное описание, кабинет, категория, приоритет, статус, даты создания
   и обновления. Кнопка «Изменить заявку» открывает форму с заполненными полями.
3. **Форма** — название, кабинет, описание, выбор категории и приоритета, проверка обязательных
   полей. После сохранения заявка появляется в списке.

### Скриншоты (эмулятор, Android API 37)

| Список заявок | Карточка заявки |
|---------------|-----------------|
| ![Список заявок](docs/screenshots/01-list.png) | ![Карточка заявки](docs/screenshots/02-detail.png) |

| Форма создания заявки | Проверка обязательных полей |
|-----------------------|----------------------------|
| ![Форма создания](docs/screenshots/03-form.png) | ![Ошибки валидации](docs/screenshots/04-form-errors.png) |

## Технологический стек

| Слой | Технологии |
|------|------------|
| Язык | Kotlin 2.2 |
| UI | Jetpack Compose, Material 3 |
| Навигация | Navigation Compose |
| Состояние | ViewModel + StateFlow, `collectAsStateWithLifecycle` |
| Данные (пока) | репозиторий в памяти с демонстрационными заявками |
| Тесты | JUnit 4, `kotlinx-coroutines-test`, Compose UI Test |
| Сборка | Gradle 9.6, AGP 9.4, JDK 17+ |

## Архитектура

```
ui/            Compose-экраны, ViewModel, навигация, тема
 ├─ list/      TicketListScreen + TicketListViewModel
 ├─ detail/    TicketDetailScreen + TicketDetailViewModel
 ├─ form/      TicketFormScreen + TicketFormViewModel
 ├─ components/ карточка заявки, плашки статуса и приоритета, заглушки состояний
 └─ navigation/ NavHost и маршруты
domain/        модель и правила, не знающие про Android
 ├─ model/     Ticket, Category, Priority, TicketStatus
 └─ validation/ TicketValidator (проверка обязательных полей формы)
data/          данные
 └─ repository/ TicketRepository (интерфейс) и InMemoryTicketRepository (временные данные)
di/            AppContainer (ручная сборка зависимостей) и фабрики ViewModel
util/          форматирование дат
```

Принципы:

- экраны не знают про источник данных — только `TicketRepository` через ViewModel;
- состояние экрана — неизменяемые data-классы, отдаются через `StateFlow`;
- интерфейс репозитория уже отделён от реализации, поэтому на втором спринте
  `InMemoryTicketRepository` заменяется на репозиторий поверх Room без изменения экранов;
- DI ручной (`AppContainer`), без сторонних библиотек.

Поток данных:

```
TicketRepository.observeTickets(): Flow<List<Ticket>>
  → TicketListViewModel (map в TicketListUiState)
  → TicketListScreen (Compose)
```

## Сборка и запуск

### Требования к окружению

- Android Studio (с поддержкой AGP 9.4) или JDK 17+ и Android SDK отдельно;
- Android SDK Platform 37, Build-Tools 36;
- Android-эмулятор (AVD) или физическое устройство с включённой отладкой по USB;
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
.\gradlew.bat connectedDebugAndroidTest  # тесты на эмуляторе/устройстве
```

Установка и запуск на подключённом устройстве:

```powershell
& "$env:ANDROID_HOME\platform-tools\adb.exe" install -r app\build\outputs\apk\debug\app-debug.apk
& "$env:ANDROID_HOME\platform-tools\adb.exe" shell am start -n com.example.servicejournal/.MainActivity
```

APK после сборки: `app/build/outputs/apk/debug/app-debug.apk`.

### Если приложение не запускается

| Симптом | Причина и что делать |
|---------|----------------------|
| Сборка падает: `Error parsing ...AndroidManifest.xml`, в логе IDE `PI must not start with xml` | Перед `<?xml` в начале файла появились пробелы, перевод строки или BOM — так XML-парсер не принимает декларацию. Файл должен начинаться **ровно** с `<?xml version="1.0" encoding="utf-8"?>` без отступов. |
| Android Studio: `Error running 'app': Couldn't terminate previous instance of app` | Эмулятор не отвечает (мало памяти / он завис). Закройте лишние окна браузера, перезапустите эмулятор холодной загрузкой: `.\tools\start-emulator.ps1`. |
| Эмулятор сразу закрывается, в логе `Idled to long, shutting down` | Быстрая загрузка из устаревшего quick boot снапшота. Для AVD включён `fastboot.forceColdBoot=yes`, а сохранение снапшота отключено; если проблема повторится — `File → Invalidate Caches` и `Wipe Data` у AVD в Device Manager. |
| `adb: device offline` / устройство не видно | `adb kill-server` и `adb start-server`, либо переподключить эмулятор. |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | Установлено приложение с другой подписью: `adb uninstall com.example.servicejournal` и запустить снова. |
| Сборка падает в Android Studio, а из консоли проходит | Проверьте, что в `Settings → Build Tools → Gradle` выбран JDK из Android Studio (`D:\AS\jbr`), и сделайте `File → Sync Project with Gradle Files`. |

Быстрый запуск «под ключ» (холодная загрузка эмулятора, установка APK, открытие приложения):

```powershell
.\tools\start-emulator.ps1              # AVD CyberSafe_Pixel
.\tools\start-emulator.ps1 -Avd Gradebook
```

## Проверки

JVM-тесты (`app/src/test`):

| Тест | Что проверяет |
|------|----------------|
| `TicketValidatorTest` | обязательные поля, минимальная длина названия и описания, вывод всех ошибок сразу |
| `InMemoryTicketRepositoryTest` | демонстрационные заявки, сортировка, добавление и обновление заявки, поиск по id |

Инструментальные тесты (`app/src/androidTest`):

| Тест | Что проверяет |
|------|----------------|
| `NavigationTest` | запуск приложения, переходы список → карточка → назад, список → форма, сохранение новой заявки в список |
| `TicketListScreenTest` | содержимое карточки, клик по заявке, пустой список |
| `TicketDetailScreenTest` | отображение полей заявки, кнопка редактирования, «заявка не найдена» |
| `TicketFormScreenTest` | ошибки валидации, ввод и сохранение, выбор категории |

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat connectedDebugAndroidTest
```

Отчёты: `app/build/reports/tests/`, `app/build/reports/androidTests/`.

## Что дальше по спринтам

- **Спринт 2 (неделя 2):** Room (Entity, DAO, Database), репозиторий поверх Room вместо
  репозитория в памяти, `ViewModel` + `StateFlow` для списка, поиск, фильтры и состояния
  «пусто/ошибка чтения».
- **Спринт 3 (неделя 3):** форма с полной проверкой, черновики, выбор изображения через
  Activity Result API, редактирование и удаление только черновика, переходы статусов,
  Git-тег `week-3-baseline` и APK контрольной сборки.
- **Спринт 4–5:** запросы на изменение от преподавателя, миграция Room и
  `MigrationTestHelper`, итоговая сборка поверх контрольной.

В репозитории есть отдельная ветка `full-task-1` с полной реализацией задания 1
(Room, фотографии, статусы, тесты) — она служит заготовкой для следующих недель
и не входит в сдачу первого спринта.

## Подпись APK

Ключ `keystore/service-journal.jks` и `keystore.properties` подготовлены заранее для
контрольной сборки третьей недели. Для отладочной сборки они не нужны. В настоящем
проекте ключ и пароли не хранят в репозитории.
