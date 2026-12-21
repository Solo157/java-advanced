# java-advanced

Учебное приложение: **Java-агент для подсчёта вызовов методов**.

## Что делает

Агент подключается к JVM через параметр `-javaagent` и «подмешивается» в указанные
классы: каждый вызов их методов увеличивает счётчик. Через заданное время подсчёт
останавливается, а статистика сохраняется в файл `method-statistics.txt`.

## Сборка и запуск

```bash
mvn clean package -U -Dmaven.wagon.http.ssl.insecure=true -Dmaven.wagon.http.ssl.allowall=true -Dmaven.wagon.http.ssl.ignore.validity.dates=true
java -javaagent:target/java-advanced-0.0.1-SNAPSHOT.jar -cp target/classes/ com.advanced.javaAdvanced.JavaAdvancedApplication
```

После работы в консоли появится статистика вызовов, а в файле `method-statistics.txt` —
её сохранённая копия.
