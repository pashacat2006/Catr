# CatrAPI

[Запуск ядра](../README.md) · [Точка входа](../src/main/java/org/core/api/CatrAPI.java) · [Работающий пример](../src/main/java/org/core/Main.java)

## С чего начать

В Main уже есть экземпляр `CatrAPI api`. Передавайте этот экземпляр в классы, которым нужны сервер, мир или ресурсы. Вызов `Main.createAPI(config)` создаёт новый сервер со своим счётчиком слотов. Для обращения к уже созданному серверу используйте исходный экземпляр.

```java
import org.core.api.CatrAPI;
import org.core.api.pack.ResourcePack;

import java.io.IOException;

public final class MyServer {
    public static void run(CatrAPI api) throws IOException {
        var server = api.server();
        var settings = server.settings();
        var world = api.world();
        System.out.println(settings.ip() + ":" + settings.port());
        System.out.println(world.spawn());
        System.out.println(world.heightAt(-16, 32));

        if (!settings.resourcePackEnabled()) {
            server.start();
            return;
        }

        ResourcePack pack = api.resourcePack()
                .text("minecraft", "lang/ru_ru.json", """
                        {"block.minecraft.grass_block":"Дёрн Catr"}
                        """)
                .build();
        server.start(pack);
    }
}
```

Чтобы применить этот пример, вызовите `MyServer.run(api)` после создания API вместо существующего запуска. Метод start блокирует вызывающий поток на время работы сервера. Повторно запускать сервер на том же адресе и порту нельзя.

## Публичные типы

| Класс или интерфейс | Назначение |
|---|---|
| [CatrAPI](../src/main/java/org/core/api/CatrAPI.java) | Единая точка доступа. В конструктор передаются сервер и фабрика независимых сборщиков |
| [CatrServer](../src/main/java/org/core/api/server/CatrServer.java) | Запуск с паком или без него, настройки, мир и число занятых слотов, включая входящих игроков |
| [ServerSettings](../src/main/java/org/core/api/server/ServerSettings.java) | Неизменяемый снимок настроек. После изменения server.properties перезапустите сервер |
| [WorldView](../src/main/java/org/core/api/world/WorldView.java) | Сид, высота грунта по мировым координатам X и Z, точка появления. Запрос высоты не создаёт чанк и не учитывает воду или деревья |
| [SpawnPoint](../src/main/java/org/core/api/world/SpawnPoint.java) | Координаты ног игрока при входе |
| [ResourcePackBuilder](../src/main/java/org/core/api/pack/ResourcePackBuilder.java) | Сборщик пака. Один экземпляр предназначен для последовательной работы в одном потоке |
| [ResourcePack](../src/main/java/org/core/api/pack/ResourcePack.java) | Готовый ZIP, его UUID, SHA-1, размер в байтах, сохранение и локальная HTTP-раздача |

## Ресурсы

Каждый вызов `api.resourcePack()` начинает новый пак с описанием из `resource_pack_description`. Для одного пака можно задать своё описание. Входные файлы читаются при вызове file. Содержимое asset копируется при добавлении.

```java
var pack = api.resourcePack()
        .description("Летний мир")
        .file("minecraft", "textures/block/stone.png", java.nio.file.Path.of("stone.png"))
        .text("catr", "lang/ru_ru.json", "{}")
        .build();
System.out.println(pack.id());
System.out.println(pack.sha1());
System.out.println(pack.size());
pack.save(java.nio.file.Path.of("summer.zip"));
```

Вызов `api.server().start(pack)` сам управляет раздачей и отправляет предложение локальным клиентам после первой партии чанков. При `resource_pack=false` сервер не предлагает пак. Сохранение на диск необязательно. Для самостоятельной проверки ZIP можно отдельно запустить раздачу. URL действует до закрытия Host.

```java
try (var host = pack.serveLocal()) {
    var offer = host.offer();
    System.out.println(offer.url());
    System.in.read();
}
```

## Как расширять

Публичные типы в `org.core.api` зависят только от JDK и друг от друга. Реализации находятся в пакетах network, world и pack. В Main.createAPI они связываются с интерфейсами. Для подмены сборщика передайте собственную фабрику в конструктор CatrAPI. Для добавления операции над миром измените WorldView и реализующий его Terrain. Байты чанков и сокеты остаются внутри ядра.

Старый вызов `new org.core.pack.ResourcePack.Builder()` работает с описанием Catr по умолчанию. Через `api.resourcePack()` автоматически применяется значение из конфигурации. При импорте выбирайте `org.core.api.pack.ResourcePack`.

## Проверки из корня проекта

```powershell
.\gradlew.bat compileJava
java -cp build/classes/java/main Tests/ApiSmoke.java
java -cp build/classes/java/main Tests/Smoke.java
```

Первый тест проверяет настройки, мир, независимость сборщиков, описание ZIP и загрузку по HTTP. Второй проверяет прежний способ создания пака и сетевой обмен с двумя клиентами.
