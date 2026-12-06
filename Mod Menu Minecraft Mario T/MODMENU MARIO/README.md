# MODMENUMARIETE

A **Minecraft 1.20.1** mod built with **Fabric** that adds a custom interactive item (`modmenu`, rendered as an arrow) to select online players through a GUI and trigger targeted actions from a double-chest-style menu.

## Background & Development Approach

When I was around 10 years old, I used to watch YouTubers playing with mod menus and couldn't get them because they either weren't publicly released or were paid—something completely out of reach for me as a kid. Years later, I built the core of this in roughly **3 to 4 hours** as a personal portfolio experiment to see what is possible when human ideation meets AI code generation.

- **Ideation & testing:** The concept, direction, in-game testing, and iteration are mine.
- **Workflow with Gemini:** My approach with Gemini is straightforward: I give the idea, it clearly lays out what needs to be done step by step, and I execute and test until the result is working.
- **Scope & learning:** Built around a small set of working features to test the workflow, while reading and understanding the core structure and behavior at a high level rather than treating it as hand-written production code.

## Tech Stack & Environment

- **Game & Mod Loader:** Minecraft `1.20.1`, Fabric Loader `0.20.1`, Fabric API, Fabric Loom (Mojang mappings), Mixins & MixinExtras
- **Language & Runtime:** Java (JDK 25 configured via `org.gradle.java.home` in `gradle.properties`)
- **Build Tool:** Gradle (`.\gradlew.bat`, including `runClient`, `compileJava`, and `compileClientJava`)
- **IDE & OS:** Visual Studio Code on Windows 11

## Mod Metadata & Project Structure

- **Mod ID:** `modmenumariete`
- **Version:** `1.0.0`
- **Packages:** `marietemenu` (common/server) and `marietemenu.client` (client)
- **Source Sets:** Uses `splitEnvironmentSourceSets()` to separate `src/main` and `src/client`:
  - `src/main`: Item registration (`MODMENUMARIETE`, `SelectorWandItem`), server-side state and audio/movement managers (`FreezeManager`, `CowDisguiseManager`), commands (`/mm_freeze`, `/mm_cow`), client bridge (`ClientModBridge`), and resource files (`lang`, `models/item`)
  - `src/client`: Client entrypoint (`MODMENUMARIETEClient`), GUI screens (`PlayerSelectScreen`, `TrollMenuScreen`), custom world rendering (`ClientCowRenderer`), and client mixins (`PlayerTranslucentMixin`, `modmenumariete.client.mixins.json`)

## Features

- **Custom Selector Item (`modmenu`):** Registered as `modmenumariete:selector_wand`, styled with an arrow item model and localization entry. Right-clicking opens the player selection menu.
- **Player Selection Screen:** Displays online players in a chest-styled GUI with current player heads/skins, hover tooltips showing player names, and click handling to open the action menu for the selected target.
- **Double-Chest Action Menu:** Provides slot-based actions with item icons and tooltips for the selected player:
  - **Freeze Player:** Toggles movement lock on the server each tick so the target stays in place until unfrozen.
  - **Cow Disguise:** Plays cow sounds/footsteps in the world, renders a smoothed cow entity following the player with a subtle delay and step animation cadence, and applies a client-side translucency mixin to the local player model in third-person view.
```[cite: 1, 6]
