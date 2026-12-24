# Java-Mobile

Учебный репозиторий по Java и Android: от консольных задач до Android-приложений. Финальная работа — DZ_17 «Заметки».

<div align="center">

[![Java](https://img.shields.io/badge/Java-A1121B?style=flat&logo=openjdk&logoColor=white)](https://www.java.com/)
[![Android](https://img.shields.io/badge/Android-3DDC84?style=flat&logo=android&logoColor=white)](https://developer.android.com/)
[![Material Design 3](https://img.shields.io/badge/Material%20Design%203-6750A4?style=flat&logo=materialdesign&logoColor=white)](https://m3.material.io/)
[![Gradle](https://img.shields.io/badge/Gradle-02303A?style=flat&logo=gradle&logoColor=white)](https://gradle.org/)
[![SQLite](https://img.shields.io/badge/SQLite-003B57?style=flat&logo=sqlite&logoColor=white)](https://www.sqlite.org/)
[![JSON](https://img.shields.io/badge/JSON-000000?style=flat)](https://www.json.org/)

</div>

Хранение: SQLite (DZ_15) и SharedPreferences/JSON (DZ_13–14); сеть: HTTP/JSON (DZ_7).

## Домашние задания

| ДЗ | Тема | Платформа | Что внутри |
| --- | --- | --- | --- |
| 1 | Основы Java | Console | Типы данных, условия, циклы, методы. |
| 2 | Игра «Угадай число» | Console | Случайное число, попытки, повтор игры. |
| 3 | ООП на примере животных | Console | Абстрактный класс, наследование, счётчики, ограничения. |
| 4 | Коллекции | Console | Уникальные слова и частота через `Set`/`Map`. |
| 5 | Дженерики и строки | Console | Общий `swap` для массива, шифр Цезаря. |
| 6 | Первый Android-экран | Android | Форма, переключатель, чекбокс, валидация, результат. |
| 7 | Умный дом: клиент-сервер | Android + Java | HTTP/JSON-команды приложения к консольному серверу. |
| 8 | Умный дом: авторизация | Android | Логин/пароль, сохранение состояния при повороте. |
| 9 | Умный дом: тема и landscape | Android | Своя тема, адаптивная вёрстка, карточки. |
| 12 | Умный дом: настройки | Android | Диалог температуры, сигнализация, сохранение состояния. |
| 13 | Заметки: список | Android | `RecyclerView`, диалоговое редактирование, JSON в `SharedPreferences`. |
| 14 | Заметки: отдельный редактор | Android | Activity редактора, добавление/изменение/удаление, JSON. |
| 15 | Заметки: SQLite | Android | `SQLiteOpenHelper`, CRUD, сортировка. |
| 16 | Заметки: splash | Android | Заставка, список и редактор, данные в памяти. |
| 17–20 | Финальный проект: «Заметки» | Android | Одна и та же работа в версиях: splash, MVP, поиск, уведомления; в репозитории — папка DZ_17. |

### Дополнительные ДЗ 10–11

ДЗ 10–11 не отдельные папки: это дополнительные задания поверх DZ_8 и DZ_9. Их поверхностная логика встроена в эти проекты — дополнительные экраны и навигация (`SmartHomeActivity`, `AboutActivity`, navigation drawer). Они не оформлены отдельными каталогами.

## Финальный проект: «Заметки»

DZ_17–DZ_20 — одна и та же работа, а не четыре отдельных приложения: итерации проекта «Заметки». В репозитории сохранена версия DZ_17.

Приложение сделано с расчётом на воспроизводимость; решения/подход взяты с учебного занятия (ДЗ). Уведомления реализованы как демо-функция; Kotlin не используется.

Заметки с заставкой, списком и поиском, отдельным экраном редактора и карточками. Архитектура — MVP: `MainActivity` реализует `NotesView`, `NotesPresenterImpl` содержит сценарии, `NotesRepository` хранит данные, `NoteAdapter` работает с `RecyclerView`. Есть демо-уведомление. Данные хранятся в памяти, поэтому после перезапуска список пуст.

### Требования и версии

- Java 17 / JDK 17 — язык проекта и минимум для AGP 8.5.2; Android Studio обычно подставляет свой совместимый JDK, для терминала укажите `JAVA_HOME` на JDK 17.
- Material Design 3 — через Material Components 1.12.0 (темы `Theme.Material3...`).
- Android SDK Platform 34; `minSdk 26`, `targetSdk 34`.
- Gradle 9.6.0 — фиксируется Gradle Wrapper (`gradle/wrapper/gradle-wrapper.properties`).
- Android Gradle Plugin 8.5.2 — указан в `build.gradle`.

Для воспроизводимости используйте Gradle Wrapper (`./gradlew`), а не отдельно установленный Gradle: версия Gradle берётся из wrapper, а AGP — из `build.gradle`.

### Сборка

```bash
cd src/homework/DZ_17
./gradlew assembleDebug
# Windows: gradlew.bat assembleDebug
```

APK: `build/outputs/apk/debug/DZ_17-debug.apk`.

## Запуск

### Консольные задачи (DZ_1–DZ_5)

Из `src/homework`:

```bash
javac DZ_1.java
java homework.DZ_1
```

Файлы в пакете `homework`, поэтому запуск через полное имя. Для других работ замени номер; в IDE можно просто запустить `main`.

### Android (DZ_6–DZ_9, DZ_12–DZ_17)

Открой папку проекта в Android Studio, дождись Sync и нажми `Run`. Либо из папки проекта:

```bash
./gradlew assembleDebug
# Windows: gradlew.bat assembleDebug
```

APK появится в `build/outputs/apk/debug/`.

Для DZ_7 приложению нужен консольный сервер. Подними его перед запуском:

```bash
cd src/homework/DZ_7/server
javac SmartHomeServer.java
java SmartHomeServer
```

Затем запусти приложение на эмуляторе: оно отправляет команды на `http://10.0.2.2:8080/alice` (адрес для эмулятора; `10.0.2.2` указывает на компьютер, где запущен сервер).

Это учебная имитация: приложение и консольный сервер обмениваются простыми JSON-командами по HTTP, а не подключаются к реальным устройствам умного дома. Планировалось использовать специальные библиотеки и протоколы для интеграции с устройствами, но из-за сжатых сроков обучения на эту интеграцию и более глубокую логику времени не осталось.

## Структура

```text
Java-Mobile/
├── README.md
├── LICENSE
└── src/homework/
    ├── DZ_1.java ... DZ_5.java
    ├── DZ_6/
    ├── DZ_7/
    ├── DZ_8/
    ├── DZ_9/
    ├── DZ_12/
    ├── DZ_13/
    ├── DZ_14/
    ├── DZ_15/
    ├── DZ_16/
    └── DZ_17/   # DZ_17–DZ_20 — один проект
```

DZ 10–11 — дополнительные задания внутри DZ_8/DZ_9.

## Ограничения

- DZ_13/14 хранят заметки JSON в `SharedPreferences`; DZ_15 — в SQLite; DZ_16/17 — только в памяти.
- DZ_7 требует запущенный сервер и эмулятор; адрес сервера захардкожен.
- Это учебные проекты, не production-код: без комплексных тестов и с разным уровнем зрелости.

## Спасибо

Спасибо, что заглянул(а) в репозиторий. Надеюсь, работы будут полезны как ориентир.

## Лицензия

Проект распространяется под [лицензией MIT](LICENSE).

Copyright (c) 2026 Artyomkun

Код можно свободно использовать, изменять и распространять, включая коммерческие цели, с указанием авторства и включением этого уведомления.
