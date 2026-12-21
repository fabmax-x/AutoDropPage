# AutoDropPage

Client-side Fabric mod that repeatedly clicks the middle **DROP PAGE** button in a `Spawner Storage` menu.

The project contains the same behavior for two Minecraft targets:

- `1.21.11`: `src/client/java`
- `26.3`: `src/client26/java`

Set `minecraft_version` in `gradle.properties` to `1.21.11` or `26.3`, then run `gradlew build`.

For Minecraft 26.3, press **P** to toggle AutoDrop. The active target clicks menu slot 49, which is row 6, slot 5, every two ticks while the Spawner Storage screen is open.
