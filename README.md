# spring-modulith-boundaries-demo

[![Check](https://github.com/sproshchaev/spring-modulith-boundaries-demo/actions/workflows/check.yml/badge.svg)](https://github.com/sproshchaev/spring-modulith-boundaries-demo/actions/workflows/check.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

**Сергей Прощаев**

[![Website](https://img.shields.io/badge/prosoft.pages.dev-blue?logo=googlechrome&logoColor=white)](https://prosoft.pages.dev)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-sproshchaev-0A66C2)](https://www.linkedin.com/in/sproshchaev/)
[![Habr](https://img.shields.io/badge/Habr-sproshchaev-65A3BE?logo=habr&logoColor=white)](https://habr.com/ru/users/sproshchaev/)

---

## 1. Что это

Стенд для [статьи о границах модулей](https://habr.com/ru/companies/otus/articles/1114346/).
Spring Modulith проверяет одни и те же четыре зависимости при трех настройках
`allowedDependencies`. Тесты выводят матрицу из 12 результатов и проверяют,
что `ApplicationModules.verify()` сообщает о запрещенных зависимостях.

## Оглавление

- [Что внутри](#2-что-внутри)
- [Требования](#3-требования)
- [Быстрый старт](#4-быстрый-старт)
- [Использование](#5-использование)
- [Ограничения](#6-ограничения)
- [Лицензия](#7-лицензия)
- [Полезные ссылки](#8-полезные-ссылки)

## 2. Что внутри

- `catalog` содержит интерфейс чтения `stock`, интерфейс редактирования `admin`,
  тип в корневом пакете и тип во внутреннем пакете.
- `checkoutstock`, `checkoutnamed` и `checkoutpublic` объявляют три варианта доступа.
- `BoundaryMatrixTest` проверяет состав примеров, считывает нарушения Spring Modulith
  и сверяет наблюдаемую матрицу с `expected.txt`.
- `run.sh` запускает тесты и печатает наблюдаемую матрицу.

## 3. Требования

- JDK 25.
- Maven 3.9 или новее.
- Доступ к Maven Central при первой загрузке зависимостей.
- Spring Boot 4.2.0 и Spring Modulith 2.2.0 закреплены в `pom.xml`.

## 4. Быстрый старт

```bash
./run.sh
```

Скрипт выполняет чистую сборку, запускает тесты и сравнивает результат с эталоном.
Расхождение дает ненулевой код завершения.

## 5. Использование

| Разрешенная зависимость | `StockReader` | `StockAdmin` | `CatalogStatus` | `StockRepository` |
| --- | --- | --- | --- | --- |
| `catalog :: stock` | допуск | отказ | отказ | отказ |
| `catalog :: *` | допуск | допуск | отказ | отказ |
| `catalog :: **` | допуск | допуск | допуск | отказ |

`target/access-matrix.txt` содержит результат прогона, `target/violations.txt` содержит
исходные сообщения Spring Modulith. Для проверки собственной границы добавьте
`ApplicationModules.of(YourApplication.class).verify()` в тест приложения.
Используйте в нем основной класс своего Spring Boot приложения и запускайте тест в CI.

## 6. Ограничения

Стенд проверяет статические ссылки между классами одного приложения. Он не проверяет вызовы
через рефлексию, строковые имена бинов, HTTP и прямой доступ к таблицам. Все три потребителя
содержат намеренные нарушения, чтобы каждый режим можно было проверить за один прогон.

## 7. Лицензия

[MIT](LICENSE).

## 8. Полезные ссылки

- [Статья на Хабре](https://habr.com/ru/companies/otus/articles/1114346/)
- [Именованные интерфейсы Spring Modulith](https://docs.spring.io/spring-modulith/reference/fundamentals.html#modules.named-interfaces)
- [Релиз Spring Modulith 2.2.0](https://github.com/spring-projects/spring-modulith/releases/tag/2.2.0)
