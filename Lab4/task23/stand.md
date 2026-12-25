# Стенд задания №23 — ForwardedHeaderFilter и доверие к прокси

Дата основных экспериментов: 24.12.2026.

**Статус:** основные эксперименты проведены; требуется повторная фиксация с индивидуальным MARK и сбор точных версий среды. MARK — номер зачётной книжки, не номер варианта.

## Версии и состав стенда

| Компонент | Версия / состояние | Источник сведений |
|---|---|---|
| Spring Framework / Spring Web MVC | 7.0.12 | [pom.xml](../pom.xml) |
| Spring Boot | Не используется | WAR с программным WebInitializer |
| Spring Security | Не используется | pom.xml; фильтрация реализована отдельным Servlet Filter |
| Thymeleaf | 3.1.7.RELEASE | pom.xml |
| Jakarta Servlet API | 6.1.0 | pom.xml |
| Java | Целевая версия компиляции 17; точная версия JVM контейнера подлежит проверке | pom.xml |
| WildFly | 42.0.0.Final | журнал запуска контейнера |
| HAProxy | Точная версия подлежит проверке | контейнер haproxy |
| Docker / Compose | Точные версии подлежат проверке | VPS |
| ОС VPS | Точная версия подлежит проверке | VPS |
| СУБД / JDBC-драйвер | Не используются в Lab4 | хранение состояния в bean |
| Браузер | Не применялся в экспериментах допа | HTTP-клиент curl; версия подлежит проверке |

**Отличие от постановки:** вместо Boot и параметра `server.forward-headers-strategy=framework` применяется стандартный Spring `ForwardedHeaderFilter` непосредственно в приложении WAR на WildFly/Undertow. Эквивалентность относится к исследуемой обработке HTTP-заголовков, а не ко всей конфигурации Boot. Допустимость этого отличия нужно подтвердить у преподавателя.

## Топология

Собственная VPS, контейнеры в сети Docker. Эксперименты выполнялись через loopback VPS. Внешние цели не использовались.

| Порт VPS | Маршрут |
|---|---|
| 18080 | Прямой HTTP → WildFly:8080 |
| 18081 | HTTP → HAProxy → WildFly:8080 (прокси формирует forwarded-заголовки) |
| 18082 | HTTP → HAProxy → WildFly:8082 (внутренний PROXY protocol, HTTP forwarded-заголовки удалены) |

Наблюдавшиеся адреса: шлюз Docker 172.19.0.1, WildFly 172.19.0.2, HAProxy 172.19.0.3. Внутренний listener WildFly:8082 не опубликован. IP контейнеров при повторном создании необходимо проверить.

## Режимы приложения

- BASELINE: запрос не обрабатывается ForwardedHeaderFilter.
- DEMO: диагностические endpoints принимают forwarded-заголовки без проверки непосредственного отправителя.
- SECURE: заголовки принимаются только от адреса из списка LAB4_TRUSTED_PROXIES при ожидаемом формате; иначе removeOnly. На HTTP-входе HAProxy требуется удалять недоверенные заголовки и формировать собственные.

Переменные окружения сервиса wildfly в Compose: LAB4_FORWARD_MODE (BASELINE/DEMO/SECURE), LAB4_TRUSTED_PROXIES (адреса через запятую, на исследованном стенде 172.19.0.3). Режим по умолчанию SECURE. После изменения окружения требуется пересоздать контейнер, а не просто перезапустить процесс с прежним окружением.

## Сборка и запуск

Локальная сборка из Lab4:

```bash
mvn clean package
```

Полученный target/lab4.war развернут в WildFly на VPS. Рабочий каталог на VPS: ~/web-lab4-security.

```bash
cd ~/web-lab4-security
docker compose up -d
docker compose ps
docker compose logs -f --tail=50 wildfly
```

Точный способ повторного развёртывания WAR, фактический compose-файл и параметры HAProxy необходимо дополнительно сверить с VPS; файлы конфигурации в репозиторий не загружены.

## Команды для фиксации версий (выполнить на VPS)

```bash
cd ~/web-lab4-security
cat /etc/os-release
docker version
docker compose version
docker compose images
docker compose exec -T wildfly java -version
docker compose exec -T haproxy haproxy -v
curl --version
docker compose ps
```

## Артефакты

- [before/session-2026-12-24.log](before/session-2026-12-24.log) — выдержки фактического терминального вывода BASELINE и DEMO, предоставленные студентом.
- [after/session-2026-12-24.log](after/session-2026-12-24.log) — выдержки SECURE и проверки PROXY protocol.
- [summary.md](summary.md) — сводка статьи, сравнительная таблица и ограничения.
- [ai-log.md](ai-log.md) — ретроспективный журнал использования ИИ.

В первоначальных опытах MARK отсутствовал. Старые артефакты сохраняются как есть; новые логи с MARK должны быть получены реальными повторными запросами. Не публиковать экспериментальные порты наружу.
