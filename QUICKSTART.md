# ыстрый старт

1. бедитесь что установлена Java 11+
2. апустите одним из способов:

## Самый простой способ:
```bash
.\run.bat
ли через PowerShell:
bash
.\compile-and-run.ps1
ли вручную:
bash
javac -d target/classes -cp "." src/main/java/com/urlshortener/**/*.java
java -cp "target/classes" com.urlshortener.Main
риложение запустится и будет готово к работе!
