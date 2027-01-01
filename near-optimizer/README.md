# Near Optimizer

Client-side Fabric mod for Minecraft 1.21.11.

## Behavior

- When the Minecraft window loses focus, the mod caps the FPS limit at 10.
- When the window becomes active again, it restores the FPS limit that was set before the background cap.
- It does not pause the game, disconnect accounts, or intentionally change server-side game ticks.

## Build

Requires JDK 21 and Gradle.

From this directory run:

```sh
gradle build
```

The remapped mod JAR is written to `build/libs/`.

## Notes

This first version only limits rendering FPS. It does not move GPU rendering work to the CPU; doing that would usually increase CPU load and worsen stutters on a Core i5-9400F.
