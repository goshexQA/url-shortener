# URL Shortener Service

Сервис сокращения ссылок с ограничением переходов и временем жизни.

## Функциональность

- Создание уникальных коротких ссылок для каждого пользователя
- Ограничение количества переходов по ссылке  
- Автоматическое удаление ссылок через 24 часа
- UUID идентификация пользователей
- Управление через консольный интерфейс

## Технологии

- Java 11
- Maven (опционально)
- JUnit 5 (для тестов)

## Сборка и запуск

### Способ 1: через Maven (если установлен)
```
mvn clean compile
mvn exec:java
Способ 2: через Maven Wrapper
.\mvnw.cmd clean compile
.\mvnw.cmd exec:java
Способ 3: Прямая компиляция (рекомендуемый для Windows)
# Компиляция всех файлов (Windows)
javac -d target/classes -cp "." src/main/java/com/urlshortener/model/*.java src/main/java/com/urlshortener/repository/*.java src/main/java/com/urlshortener/util/*.java src/main/java/com/urlshortener/exception/*.java src/main/java/com/urlshortener/service/*.java src/main/java/com/urlshortener/*.java

# Запуск приложения  
java -cp "target/classes" com.urlshortener.Main
Способ 4: Через запускающий скрипт (самый простой)

# Запустите run.bat (Windows)
.\run.bat
Способ 5: ерез PowerShell скрипт

.\compile-and-run.ps1
Тестирование:

mvn test
# или
.\mvnw.cmd test
Использование
Доступные команды:

create <url> - создать короткую ссылку

open <code> - открыть ссылку в браузере

stats <code> - показать статистику

limit <code> <n> - установить лимит переходов

delete <code> - удалить ссылку

userid - показать ID пользователя

help - справка

exit - выход

Примеры

create https://www.example.com
→ clck.ru/AbCdEfGh

open AbCdEfGh
→ Открывает в браузере

stats AbCdEfGh
→ Показывает статистику

limit AbCdEfGh 50
→ Устанавливает лимит 50 переходов
Архитектура
model/ - модели данных (ShortUrl, User)

repository/ - хранилища данных

service/ - бизнес-логика

util/ - утилиты (валидация, хэширование)

exception/ - пользовательские исключения
