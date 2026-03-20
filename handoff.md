# handoff.md — память между сессиями

## Последнее обновление
- Дата: март 2026

## Что сделано
- Подготовлена и расширена спека в корневом `README.md` под шаблон `ai-playbook/03-spec-template.md`.
- Добавлены артефакты плэйбука:
  - `AGENTS.md`
  - `PLANS.md`
  - `evals/acceptance.md`
- Настроена Android-среда разработки:
  - установлен JDK 17
  - установлен Android SDK (cmdline-tools, platform-tools, build-tools)
  - установлен Android Studio
- Создан Android-проект `WhiteListChecker` (Kotlin + Compose + Material 3, min SDK 26).
- Проект перенесен в репозиторий: `MobileProjects/WhiteListChecker`.
- Исправлена конфигурация SDK в `app/build.gradle.kts` (стабильный `compileSdk = 36`).
- Проверка `./gradlew :app:compileDebugKotlin` проходит успешно.

## Текущее состояние
- Dev setup базово готов к разработке.
- Обновлены `PLANS.md` и `AGENTS.md` под фактический статус.
- Текущая рабочая цель: начать реализацию PR-1 (скелет приложения с навигацией и 3 экранами).

## Что дальше (next actions)
1) Реализовать PR-1:
   - навигация
   - экраны-заготовки `Home`, `Settings`, `CheckAnySiteOrIp`
   - каркас темы (тёмная тема/крупные шрифты)
   - unit-test skeleton
2) Проверки для PR-1:
   - `./gradlew :app:compileDebugKotlin`
   - `./gradlew test`
3) После PR-1 перейти к PR-2 (`checkSite()` + модели результатов + unit tests).

## Открытые вопросы (нужны ответы перед тем как писать код)
- Какой конкретно вариант списка тестов будет источником “актуального состояния” (будем использовать кеш + обновление с GitHub raw JSON)?
- Подтвердить реалистичный минимальный smoke test, который вы сможете пройти руками на вашем окружении.

