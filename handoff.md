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
- Выполнен PR-1 (скелет UI):
  - добавлена навигация между 3 экранами-заготовками: `Home`, `Settings`, `CheckAnySiteOrIp`
  - добавлен базовый каркас темы/типографики под крупные шрифты
  - добавлен unit-test skeleton
  - подтвержден manual smoke test на эмуляторе (экраны открываются, навигация работает)
- Выполнен PR-2 (базовая логика проверки сайта):
  - добавлена модель результата `CheckResult` и статусы `AVAILABLE / BLOCKED / TIMEOUT`
  - реализована функция `checkSite(urlOrIp, timeoutSec)` c OkHttp-движком
  - добавлены unit-тесты без реальной сети (fake probe engine) на 2xx/302/timeout/ioexception
- Созданы и запушены ветки:
  - `pr-1-navigation-skeleton`
  - `pr-2-checksite-core`
- Базовые проверки успешно выполнялись в текущей итерации:
  - `./gradlew :app:compileDebugKotlin`
  - `./gradlew test`
  - `./gradlew lintDebug` (для UI-изменений)

## Текущее состояние
- Dev setup базово готов к разработке.
- PR-1 и PR-2 реализованы на уровне baseline.
- Приложение запускается на эмуляторе; базовая навигация и экраны работают.
- CI в GitHub пока не настраивался (осознанно отложено на более поздний этап).

## Что дальше (next actions)
1) Перейти к PR-3: расчет итогового verdict (Green/Yellow/Red) по порогам из `README.md`.
2) Добавить unit-тесты на пороговые значения (65/88/84/85 и правило ключевых экспресс-white).
3) Обновить `evals/acceptance.md` пунктами приемки под PR-3.
4) После стабилизации логики — вернуться к вопросу настройки CI (GitHub Actions).

## Открытые вопросы (нужны ответы перед тем как писать код)
- Подтвердить целевой контракт для PR-3: отдельный `VerdictCalculator` с чистыми входами (проценты + ключевые сайты), чтобы легко тестировать.
- Уточнить желаемое поведение для raw IP без схемы в `checkSite` (оставляем авто-нормализацию в `https://` или добавляем fallback на `http://`).

