# Rim and Morty (KMP: Android / iOS+TCA / CMP)

## Краткое описание

Kotlin Multiplatform — кроссплатформенная реализация приложения Rim and Morty. Общая логика (домен, репозитории, сеть) живёт в KMP-модулях и переиспользуется на **трёх точках входа**: Android, нативный iOS (SwiftUI/TCA + общий kotlin код), Compose Multiplatform на iOS.

---

## Стек технологий

| Слой | Технология | Назначение |
|---|---|---|
| Архитектура | Kotlin Multiplatform (KMP) | Общий домен и data-слой |
| UI (Android + CMP-iOS) | Compose Multiplatform | Декларативный UI |
| UI (нативный iOS) | SwiftUI + The Composable Architecture | Нативный iOS-UI |
| DI | Koin | Мультиплатформенное внедрение зависимостей |
| Сеть | Ktor | Multiplatform HTTP-клиент |
| Пагинация | PagingSource (custom per entity) | Infinite scroll |
| Хранение | multiplatform-settings | Токен fake-login |
| Генерация iOS-проекта | Tuist | Xcode-проект для обоих iOS-приложений |
| Линт | Detekt | Статический анализ |

---

## Особенности

- **Три точки входа:** Android (`androidApp`) · iOS+TCA (`iosApp` + `RimLogic`) · iOS CMP (`iosAppCmp`).
- **Модульная структура:** `domain` (pure Kotlin) · `data` (Ktor, DTO, мапперы, репозитории) · `shared-ui` (Compose Multiplatform UI) · `logic` (KMP-umbrella для `RimLogic`) · `androidApp` · `core-test`.
- **Strict dependency rules:** `domain` → ничего; `data` → `domain`; `shared-ui` → `domain` + `data`; `androidApp` → `shared-ui`; нативный iOS зависит от `logic`.
- **Fake-login** — экран входа с генерацией токена.
- **Characters / Episodes / Locations** — каталоги с infinite scroll и detail-экранами (общая логика + UI по target).
- **Локализация** — English-only (`resourceConfigurations += setOf("en")`).
- **API:** `https://alpha.syazy.com:1180/api` (контракт, совместимый с Rick and Morty API; backend линейки — [rim-backend](https://github.com/menovazin/rim-backend)).

---

## Запуск

Три точки запуска — выбери нужный вариант. JDK 21 требуется для embedded Gradle framework build.

**Android:**
```bash
./gradlew :androidApp:installDebug
```

**iOS (нативный, SwiftUI/TCA):**
```bash
cd apps/iosApp && ./run.sh
```

**iOS (Compose Multiplatform):**
```bash
cd apps/iosAppCmp && ./run.sh
```

Каждый `run.sh` генерирует Xcode-проект через Tuist, билдит соответствующий scheme и устанавливает/запускает в симуляторе.

---

## Ссылки

- Хаб: https://github.com/menovazin/rim-main
- Бэкенд: https://github.com/menovazin/rim-backend
