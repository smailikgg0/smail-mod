# Smail Mod (Stage 1) — Fabric 1.21.11

Requirements: JDK 21, Fabric Loader 0.18.x, Fabric API for 1.21.11.

## Build
    gradle wrapper --gradle-version 9.2.1     # once, needs Gradle installed (or open in IntelliJ IDEA)
    ./gradlew build                            # jar -> build/libs/smailmod-0.1.0.jar
    ./gradlew runClient                        # test in dev environment

## Install
Put the jar and Fabric API into `.minecraft/mods`. Press RIGHT SHIFT in-game for the menu.
Profiles are stored in `.minecraft/config/smailmod/profiles/`.
