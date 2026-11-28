# Creator Hub

Android app (Java, Android Studio) for video creators: plan a production from
idea to publish, manage shots, storyboards, and an asset library. Everything
in the core scope is free and runs offline.

Built phase by phase from `Creator_Hub_Build_Phases.md`:

| Phase | Branch | Contents |
|---|---|---|
| 0 | `main` | Project skeleton, Gradle, package structure |
| 1 | `feature/phase-1-data-layer` | Room entities, DAOs, `AppDatabase` singleton, repositories |
| 2 | `feature/phase-2-projects-board` | Projects, status board, `ProjectBuilder`, `StatusTransitions` |
| 3 | `feature/phase-3-templates-shots` | Templates via `TemplateFactory`, shot list with `ShotListBuilder` |
| 4 | `feature/phase-4-notes-checklist` | Script auto-save, checklist, tabbed detail screen |
| 5 | `feature/phase-5-asset-library` | Library: Composite folders, `AssetFactory`, filter/sort strategies, import, previews |
| 6 | `feature/phase-6-sharing` | `ShareHelper`, `FileProvider`, ZIP export/import |
| 7 | `feature/phase-7-storyboard` | Storyboard frames, `ReorderCommand`/`DeleteFrameCommand` undo/redo, present mode with `FrameIterator` |
| 8 | `feature/phase-8-reminders-dashboard` | `DeadlineReminderWorker`, dashboard, settings |
| 9 | `feature/phase-9-testing-polish` | Mockito ViewModel test, refactoring notes (`docs/DemoGuide.md`) |

Phases 10 (bonus) and 11 demo prep are documented in `docs/DemoGuide.md`.

## Build

1. Open the project in Android Studio (JDK 17 toolchain, AGP 8.7.3).
2. Let Gradle sync (dependencies: Room, Lifecycle, Material, WorkManager, Gson).
3. Run on a device or emulator with minSdk 26 (Android 8.0+).

## Tests

- Pure unit tests: `app/src/test` - run with
  `./gradlew test` (or the Android Studio gutter icons).
  Covers builders, factories, strategies, status transitions, commands,
  iterator, ZIP transfer (Robolectric + in-memory Room) and a Mockito
  ViewModel test.

## Git habits

- `main` is stable, `develop` carries finished phases, `feature/<name>` per phase.
- Commit messages follow `feat:`, `test:`, `refactor:`.
