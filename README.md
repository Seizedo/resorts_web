# Resorts Web

Навчальний сайт керування курортами, послугами, туристичними турами та бронюваннями. Виправлена версія старого проєкту зі Spring MVC і Thymeleaf.

## Запуск у Docker на Windows

Потрібні Docker Desktop у режимі Linux containers та Docker Compose. Локальний JDK і Maven для Docker-запуску не потрібні.

```powershell
git clone https://github.com/Seizedo/resorts_web.git
cd resorts_web
powershell -ExecutionPolicy Bypass -File .\setup.ps1
docker compose up -d --build
docker compose ps
```

Сайт: <http://localhost:8088>. Логін і випадково згенерований пароль збережено в `LOCAL-ACCESS.txt`. Налаштування зберігаються в `.env`; обидва файли виключено з Git і Docker build context. Повторний запуск `setup.ps1` не змінює наявні паролі.

Compose-проєкт `resorts-web` містить застосунок `app` і MySQL `db`. MySQL не публікує порт на ПК. Застосунок слухає лише `127.0.0.1:8088`. Обидва контейнери мають healthcheck і `restart: unless-stopped`.

Дані зберігаються в окремому volume `resorts-web_resorts-data` і переживають перезапуск контейнерів. Стара база не імпортується: у початковому архіві дампа не було. Початкова база порожня; додайте курорт, потім його послуги й тур, а потім бронювання.

```powershell
docker compose stop                 # зупинити, зберігши дані
docker compose start                # знову запустити
docker compose logs --tail 100 app   # журнал застосунку
docker compose down                 # прибрати контейнери, зберігши volume
```

Не використовуйте `docker compose down -v`, якщо дані потрібні: параметр `-v` видаляє volume бази.

## Резервна копія

Виконайте в каталозі проєкту. Пароль не виводиться у термінал; дамп спочатку створюється всередині контейнера, щоб Windows PowerShell не змінив кодування SQL.

```powershell
docker compose exec -T db sh -c 'MYSQL_PWD="$MYSQL_PASSWORD" mysqldump -u "$MYSQL_USER" --no-tablespaces --single-transaction resorts > /tmp/resorts-backup.sql'
docker compose cp db:/tmp/resorts-backup.sql ./resorts-backup.sql
```

Дамп містить контактні дані туристів; зберігайте його приватно.

## Збірка та тести без Docker

Потрібен JDK 21. Налаштуйте `JAVA_HOME` на JDK, а не на стару Java 8 у PATH.

```powershell
cd demo
.\mvnw.cmd clean verify
```

Maven Wrapper відновлено, Maven зафіксовано на 3.9.11. Тести використовують H2 у режимі MySQL і виконують ту саму міграцію Flyway. Запуск Dockerfile також виконує `mvn verify`; тести не пропускаються.

Для запуску на зовнішній MySQL задайте `DB_URL`, `DB_USER`, `DB_PASSWORD`, `APP_ADMIN_USER` та `APP_ADMIN_PASSWORD` і виконайте `./mvnw spring-boot:run`. Пароль адміністратора має містити щонайменше 12 символів. Приклади назв змінних є в `.env.example`; файл `.env` автоматично читає Compose, але не звичайний запуск Java.

Для локальної демонстрації без MySQL є профіль `memory`:

```powershell
$env:APP_ADMIN_PASSWORD = 'local-demo-password-123'
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=memory'
```

У цьому профілі дані живуть лише до зупинки Java. Його транзакційний менеджер не надає відкату даних; сценарії зміни сервісу синхронізовані, а перевірки виконуються перед записом. У Docker використовується справжня MySQL і JDBC-транзакції.

## Що виправлено

- Узгоджено маршрути всіх HTML-форм, параметри пошуку й шаблони.
- Бронювання переведено на HTML MVC; додано редагування зі збереженими значеннями.
- Поля туру тепер відповідають моделі та SQL: ціна, дати й курорт.
- Додано серверну валідацію, `LocalDate`, `BigDecimal` та перелік статусів.
- Рейтинг має шкалу 0–5, ціна — гривні з двома десятковими знаками; завершення туру не передує початку.
- Зв'язки перевіряються у сервісі та захищені зовнішніми ключами MySQL.
- Видалення курорту з послугами/турами та туру з бронюваннями повертає конфлікт, а не мовчки видаляє залежні дані.
- Додано сервісний шар, конструкторну ін'єкцію й однозначний вибір DAO через профілі.
- Прибрано дубльовані підключення, вбудовані паролі, неактивні JPA-властивості та невикористану фабрику.
- JDBC працює через `JdbcTemplate` і керований пул `DataSource`; схему створює Flyway.
- Виправлено повторне використання ID та конкурентні записи в `InMemoryDAO`; результати повертаються копіями.
- Додано справжні flash-повідомлення, спільне меню, кореневий маршрут і сторінки помилок.
- Додано вхід адміністратора, перевірку ролі та CSRF-захист форм.
- Spring Boot оновлено до 3.5.16, Java зафіксовано на 21; залежності керуються BOM Spring Boot.
- `target`, секрети й службові файли не входять у репозиторій/образ.

Структура: `controller → service/CatalogService → dao/IMyDAO → dao/MySQLDAO → MySQL`. Шаблони знаходяться в `demo/src/main/resources/templates`, міграція — в `db/migration`.

Для пошуку використовується GET `/<розділ>/search?keyword=...`; для зміни — POST `/<розділ>/add`, `/update`, `/delete`. Контакти бронювань доступні лише адміністратору. Це адміністративний сайт; самостійної реєстрації туристів і публічного каталогу не додано.

## Перевірка запущеної MySQL-версії

`verify-live.ps1` перевіряє вхід, CSRF, усі сторінки, CRUD кожної сутності, пошук, некоректні дані та захист зв'язків через реальний HTTP і MySQL. Він створює лише записи з унікальним тестовим префіксом і видаляє їх у кінці. Підсумок зберігає в `verification.json`.

```powershell
powershell -ExecutionPolicy Bypass -File .\verify-live.ps1
```
