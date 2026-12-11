# HotelHub – Nablus Grand Hotel

Advanced Software Engineering final project (An-Najah National University).

## Build and run

Run all commands **from this folder** (the one with `pom.xml`), because `rooms.txt` and
`hotelhub.properties` are read from the current folder (a copy is also packed in the jar).

```bash
mvn clean package
java -jar target/hotelhub-1.0.jar
```

or, without building a jar:

```bash
mvn compile exec:java
```

then run `app.Main`.