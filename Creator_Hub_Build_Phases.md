# Creator Hub: Build Phases

Android app in **Java** (Android Studio) for video creators: plan a production from idea to publish, manage shots, storyboards, and an asset library. Everything in the core scope uses free tools and runs offline.

**Rule for every phase:** work on a feature branch, commit often with clear messages, and write a unit test for any business logic before you move on.

---

## Overview

| Phase | Goal | Main patterns | Priority |
|---|---|---|---|
| 0 | Setup and planning | Git workflow | Must |
| 1 | Data layer (Room, Repository) | Singleton, Repository | Must |
| 2 | Projects and status board | Builder, Observer, MVVM | Must |
| 3 | Templates and shot list | Factory, Builder | Must |
| 4 | Script notes and asset checklist | Strategy (optional) | Must |
| 5 | Asset library | Composite, Factory, Strategy, Adapter | Must |
| 6 | Sharing | Intent, FileProvider | Must |
| 7 | Storyboard | Command, Iterator | Should |
| 8 | Reminders and dashboard | Observer | Should |
| 9 | Testing, refactoring, polish | all | Must |
| 10 | Bonus: roles and cloud | Proxy, Strategy | Bonus |
| 11 | Demo preparation | none | Must |

If time runs short, cut from the bottom up: Phase 10, then 8, then 7. Never cut Phases 0 to 6 and 9.

---

## Phase 0: Setup and planning

**Goal:** a project that builds, runs, and is under version control.

- [ ] Create the Android Studio project (Java, Empty Views Activity, minSdk 26 suggested)
- [ ] Create a GitHub repository, make the first commit, and set up `main` and `develop` branches
- [ ] Add dependencies: Room, Lifecycle (ViewModel, LiveData), RecyclerView, Material Components, WorkManager, Glide, JUnit, Mockito
- [ ] Create the package structure:

```
com.yourname.creatorhub
 ├── ui          (activities, fragments, adapters)
 ├── viewmodel
 ├── repository  (interfaces + implementations)
 ├── data
 │    ├── db     (AppDatabase, DAOs)
 │    └── model  (entities)
 ├── pattern     (builder, factory, command, strategy)
 └── util        (FileUtils, ShareHelper, DateUtils)
```

- [ ] Write down the entities and screens (use the feature list)
- [ ] Map each lab topic from your Lab Information Sheet to a feature

**Done when:** the empty app runs on your phone or emulator and the repo has a clean first commit.

---

## Phase 1: Data layer

**Goal:** all data is stored locally behind clean interfaces.

- [ ] Entities: `Project`, `Shot`, `ChecklistItem`, `Folder`, `Asset`
- [ ] DAOs for each entity
- [ ] `AppDatabase` as a **Singleton** (thread-safe, double-checked locking)
- [ ] Repository interfaces: `ProjectRepository`, `ShotRepository`, `AssetRepository`
- [ ] Room implementations (for example `RoomProjectRepository`)
- [ ] Unit tests for the DAOs or repositories (in-memory database)

**SCD concepts:** Singleton, Repository, Dependency Inversion (code against interfaces).

**Done when:** you can insert and read a project from a test without any UI.

---

## Phase 2: Projects and status board

**Goal:** create projects and move them through the pipeline.

- [ ] `ProjectBuilder` (**Builder**): title, platform, deadline, thumbnail, status
- [ ] `ProjectViewModel` exposing `LiveData<List<Project>>` (**Observer**)
- [ ] Project list screen (RecyclerView + Adapter)
- [ ] Add, edit, and delete project screen
- [ ] Status enum: `IDEA, SHOOT, EDIT, PUBLISH`
- [ ] Status board screen (four columns or tabs) and a move-to-next-stage action
- [ ] Status transition logic in its own class, with unit tests

**SCD concepts:** MVVM, Builder, Observer, Single Responsibility.

**Done when:** you can create a project, see it on the board, and move it to the next stage, with the UI updating automatically.

---

## Phase 3: Templates and shot list

**Goal:** a new project starts from a template with a ready-made shot list and checklist.

- [ ] `ProjectTemplate` interface and implementations: `YouTubeTemplate`, `ReelsTemplate`, `ShortFilmTemplate`
- [ ] `TemplateFactory.create(type)` (**Factory**)
- [ ] `ShotListBuilder` (**Builder**) to assemble shots step by step
- [ ] Shot list screen: number, description, camera angle, location, done/not done
- [ ] Add, edit, delete, and reorder shots
- [ ] Unit tests: the factory returns the right template, and each template generates the expected shots

**SCD concepts:** Factory, Builder, Open/Closed (adding a template needs no change to existing code).

**Done when:** choosing "YouTube" creates a project that already contains its shots and checklist.

---

## Phase 4: Script notes and asset checklist

**Goal:** per-project notes and a production checklist.

- [ ] Script notes screen (simple text editor with auto-save)
- [ ] Checklist categories: Footage, Music, Fonts, Graphics, Permissions
- [ ] Tick and untick items; show progress (for example 4 of 9 done)
- [ ] Project detail screen with tabs: **Script, Shots, Checklist, Assets, Storyboard**

**Done when:** one project detail screen holds all of the project's information in tabs.

---

## Phase 5: Asset library

**Goal:** a Drive-style library inside each project.

- [ ] `LibraryItem` abstraction with `Folder` and `Asset` (**Composite**, folders can hold folders)
- [ ] `AssetFactory` (**Factory**): creates `ImageAsset`, `AudioAsset`, `VideoAsset`, `DocumentAsset` from a file type
- [ ] Import from the camera, gallery, and file picker (Storage Access Framework)
- [ ] **Copy the imported file into app storage** and save its path (do not rely on picker URIs)
- [ ] Runtime permissions handling (camera)
- [ ] Grid and list view toggle (one Adapter with two layouts)
- [ ] Tags: Footage, Music, Graphics, Fonts, References
- [ ] Filter and sort with `FilterStrategy` and `SortStrategy` (**Strategy**): by type, date, size, tag
- [ ] Search by name
- [ ] Preview screens: image viewer, audio and video player, open documents with an Intent
- [ ] Attach an asset to a shot
- [ ] Unit tests for the strategies and the factory

**SCD concepts:** Composite, Factory, Strategy, Adapter, Intents, permissions, file handling.

**Done when:** you can create folders, import a photo with the camera, find it by filter, and attach it to a shot.

---

## Phase 6: Sharing

**Goal:** share assets with others, with no server and no cost.

- [ ] Configure `FileProvider` in the manifest (`file_paths.xml`)
- [ ] `ShareHelper` class: share one asset or several through `ACTION_SEND` and `ACTION_SEND_MULTIPLE`
- [ ] Share a whole folder (zip it first or send its files)
- [ ] **ZIP export and import** of a full project (project data as JSON plus the assets folder)
- [ ] Test the transfer on two devices or two emulators

**Done when:** you can export a project on one phone and import it into the app on another.

---

## Phase 7: Storyboard

**Goal:** show shots as a visual sequence.

- [ ] Add `duration` and `caption` fields to `Shot` (Room migration or a fresh database)
- [ ] Storyboard screen: frames in a RecyclerView, each showing the shot image, number, caption, and duration
- [ ] Drag to reorder with `ItemTouchHelper`
- [ ] **Command pattern:** `ReorderCommand` and `DeleteFrameCommand` with `execute()` and `undo()`, plus a `CommandHistory` stack
- [ ] Total runtime estimate
- [ ] **Present mode** (full-screen swipe with ViewPager2), stepping through frames with an **Iterator**
- [ ] Unit tests for undo and redo

**Done when:** you can reorder frames, undo the move, and present the storyboard full screen.

---

## Phase 8: Reminders and dashboard

**Goal:** deadlines and an overview.

- [ ] Notification channel and permission (Android 13+)
- [ ] `WorkManager` job that reminds the user before a project's deadline
- [ ] Dashboard: counts per stage, upcoming deadlines, recent projects
- [ ] `SharedPreferences` for settings (reminder lead time, default view)

**Done when:** a project with a near deadline triggers a notification, and the dashboard matches the board.

---

## Phase 9: Testing, refactoring, polish

**Goal:** the part examiners look at most.

- [ ] JUnit tests for builders, factories, strategies, status transitions, and commands (aim for 15 or more meaningful tests)
- [ ] Mockito tests for ViewModels with a mocked Repository (if your lab covers it)
- [ ] Refactoring pass: remove duplicated code, split large classes, rename unclear methods
- [ ] Save **before and after** snippets of two or three refactorings for the demo
- [ ] Check SOLID: one responsibility per class, interfaces for repositories, no business logic in Activities
- [ ] UI polish: empty states, error messages, consistent colors and icons
- [ ] Handle edge cases: empty folders, deleted files, permission denied, rotating the screen

**Done when:** all tests pass and you can name the pattern and class for every item on your list.

---

## Phase 10: Bonus (only if the core is finished)

**Option A: Roles, local version (safe, free)**
- [ ] `Role` entity and a many-to-many `AssetRole` table
- [ ] When importing, ask "Who should see this?" with a multi-select of roles
- [ ] "View as role" switch that filters the library
- [ ] `AssetAccessProxy` (**Proxy**) checks the role before returning an asset

**Option B: Cloud version (risky)**
- [ ] A free backend (Supabase or Appwrite) behind `CloudAssetRepository`
- [ ] Login, join a project, role selection, and role-filtered viewing
- [ ] Keep it small, and have the local version as your fallback for the demo

---

## Phase 11: Demo preparation

- [ ] One-page table: **pattern, class name, reason** (see below)
- [ ] One-page table: **lab topic, feature that demonstrates it**
- [ ] Demo script (about 5 minutes): create from a template, add a shot with a camera photo, filter the library, reorder the storyboard with undo, share a file, export a project
- [ ] Test the demo on the exact device you will use, with the data already loaded
- [ ] Keep the APK on your phone and a copy of the project on a USB drive or in Git
- [ ] Prepare answers: "Why this pattern?", "What would you change?", "How would you add a cloud?"

### Pattern map (fill in your real class names)

| Pattern | Class | Why |
|---|---|---|
| Singleton | `AppDatabase` | One database instance for the whole app |
| Repository | `ProjectRepository` | Hides Room from the UI |
| Builder | `ProjectBuilder`, `ShotListBuilder` | Step-by-step creation of complex objects |
| Factory | `TemplateFactory`, `AssetFactory` | Create objects without hard-coding types |
| Observer | `LiveData` in ViewModels | UI updates automatically |
| Composite | `Folder`, `Asset` | Folders contain folders and assets |
| Strategy | `FilterStrategy`, `SortStrategy` | Swap filtering and sorting rules |
| Command | `ReorderCommand` | Undo and redo for the storyboard |
| Adapter | RecyclerView adapters | Connects data to the UI |
| Iterator | Present mode | Steps through frames in order |
| Proxy (bonus) | `AssetAccessProxy` | Role-based access check |

---

## Git habits to show your teacher

- Branches: `main` (stable), `develop`, and `feature/<name>` for each phase
- Commit messages in the form `feat: add TemplateFactory`, `test: cover status transitions`, `refactor: split ProjectActivity`
- One merge per finished phase, so the history reads like your plan

---

## Risks and fallbacks

| Risk | Fallback |
|---|---|
| Storyboard drag and drop takes too long | Use up and down buttons to reorder |
| Video preview is difficult | Show a thumbnail and open the file in the phone's player with an Intent |
| Notifications fail on some devices | Keep a "due soon" list on the dashboard |
| Cloud backend does not work | Use the local roles version and Share Intent |
| Running out of time | Cut Phases 10, 8, then 7, in that order |
