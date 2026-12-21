# Отчёт о стабилизации API- и UI-тестов NBank

| Тест / область | Проблема | Как исправила |
|---|---|---|
| API `CreateUserTest.adminCannotCreateUserWithInvalidData` | Для одного поля возвращается несколько сообщений валидации; их порядок может различаться. `hasItem` проверял только одно сообщение. | Передала ожидаемые сообщения через `List<String>`. В response specification использовала `containsInAnyOrder(errorValues.toArray())` для проверки полного состава ошибок без учёта порядка. |
| Параметры того же API-теста | Во втором и третьем наборах оставались строки, хотя метод уже ожидал `List<String>`. Возникал `ParameterResolutionException`. | Во всех наборах обернула сообщения в `List.of(...)`, включая одиночные сообщения. |
| UI `CreateUserTest.adminCanCreateUserTest` | Однократная проверка списка через `anyMatch()` не ожидала обновления UI. После добавления ожидания поиск через `getText().split(...)` также давал нестабильный результат. | Добавила `shouldContainUser()` с ожиданием Selenide. Заменила разбор текста карточки на XPath с точным сравнением непосредственного текста `li`, без захвата вложенной роли: `./li[text() = ...]`. Сохранила проверку `shouldBe(Condition.visible)`. |
| UI `CreateUserTest.adminCannotCreateUserWithInvalidDataTest` | Ожидаемый текст alert отличался от фактического: отсутствовали заголовок и оформление сообщения. | Обновила ожидаемый текст в `BankAlerts`, указав переносы строк через `\n`. Сохранила точное сравнение. |
| UI `DepositTest.userSeesErrorWhenDepositFailsViaUiTest` | Очистка мока выполнялась после закрытия браузера. `getSelenideProxy()` выбрасывал `No webdriver is bound to current thread`. | В `MockResponseExtension` заменила `AfterEachCallback` на `AfterTestExecutionCallback`: мок очищается до закрытия браузера в `@AfterEach`. |
| Настройка UI-окружения | `EnvironmentExtension` запрашивал `desktop.browserSize`, а конфиг содержал только `browserSize`. Подготовка UI-классов завершалась ошибкой. | Добавила `desktop.browserSize=1920x1080`, сохранив `browserSize` для оставшихся прямых обращений. |

| Генерация пользователей для предусловий | Генератор мог повторно выдать короткий username. В подготовке `ProfileTest.userCannotUpdateProfileNameWithInvalidCharactersViaUiTest` создание пользователя вернуло `400` вместо `201`: `Username already exists`. | Заменила правило генерации username с 3–15 символов на 15 буквенно-цифровых символов: `^[a-zA-Z0-9]{15}$`. Существенно снизила вероятность совпадений; абсолютную уникальность случайная генерация не гарантирует. |

## Дополнительно

Добавила `RetryUtils` в ветку как учебный пример общего механизма повторных попыток из видео. В тестах его не использую; ожидание появления пользователя реализовала средствами Selenide.

## Проверка результата

После исправлений выполнила 10 последовательных полных прогонов API- и UI-тестов через Maven командой `mvn clean test`. Все 10 прогонов завершились успешно (`PASSED`).

Сводку, подробные логи и копии отчётов Surefire сохранила в `stability-logs/20261221-082535/`.
