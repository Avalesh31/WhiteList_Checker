# handoff.md — память между сессиями

## Последнее обновление
- Дата: март 2026

## Что сделано
- Подготовлена и расширена спека в корневом `README.md` под шаблон `ai-playbook/03-spec-template.md`.
- Добавлены артефакты плэйбука: `AGENTS.md`, `PLANS.md`, `evals/acceptance.md`.
- Настроена Android-среда: JDK 17, Android SDK, Android Studio.
- Android-проект `WhiteListChecker/` (Kotlin, Compose, Material 3, min SDK 26), `compileSdk = 36`.
- **PR-1 (скелет UI):** навигация `Home` / `Settings` / `CheckAnySiteOrIp`, тема/типографика, unit-test skeleton, smoke на эмуляторе. Ветка: `pr-1-navigation-skeleton`.
- **PR-2 (`checkSite`):** `CheckResult`, `CheckStatus`, OkHttp + таймауты, unit-тесты с fake engine. Ветка: `pr-2-checksite-core`.
- **PR-3 (verdict):** `VerdictCalculator` + unit-тесты на пороги из спеки (`VerdictCalculatorTest.kt`).
- **Экспресс и UI (отдельная ветка):** `feature/home-express-ui-verdict` — реальные списки `SiteLists.kt`, `INTERNET` в манифесте, улучшенный `checkSite` (User-Agent, любой HTTP-ответ как «соединение установлено»), Home: экспресс-проверка, вердикт по порогам спеки, раскрывающиеся списки, «вне белого списка» вместо «чёрный» в UI, шестерёнка → Settings, упрощённый текст для пользователя.
- Проверки: `./gradlew :app:compileDebugKotlin`, `./gradlew test`, при UI — `./gradlew lintDebug`.

## Git / PR
- Рабочий процесс: **каждый PR → своя ветка**, затем **merge в `main`** когда готово (последовательно или по одному PR).
- Актуальная фича-ветка с последними изменениями: `feature/home-express-ui-verdict` (запушена в `origin`).
- CI в GitHub пока не настроен.

## Текущее состояние
- Базовая функциональность экспресса и вердикта на месте; UI доведён до понятного для пользователя вида.
- **PR-5 (история + экспорт):** реализован через file-based storage (`TestHistoryStorage.kt`) вместо Room (KSP/kapt не подошли). Сохранение после экспресс-проверки, экспорт последнего отчёта JSON через share intent.
- Следующий шаг по плану — PR-6 (обновление списков, WorkManager) или PR-7 (оператор, edge cases).

## Что дальше (next actions)
1) Смержить ветки в `main` по мере готовности.
2) PR-6 по `PLANS.md`: WorkManager + кеширование JSON списков, автообновление.
3) При необходимости обновить `evals/acceptance.md` под текущий smoke.
4) Опционально: CI (GitHub Actions) — Gradle `compile` + `test`.

## Открытые вопросы
- `checkSite` для raw IP: оставить только `https://` или добавить fallback `http://` (см. edge cases в `README.md`).
- Источник «живых» списков сайтов (JSON + кеш) — когда подключать по плану PR-6.
- **Экспорт JSON:** нужен ли пользователю? Оставить, упростить (только «Поделиться») или убрать — пока не решено.
