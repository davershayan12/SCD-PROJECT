# Creator Hub - Demo Guide

## Pattern map (real class names)

| Pattern | Class | Why |
|---|---|---|
| Singleton | `com.creatorhub.data.db.AppDatabase` | One database instance for the whole app (double-checked locking) |
| Repository | `ProjectRepository` + `RoomProjectRepository` (and Shot/Checklist/Asset) | Hides Room from the UI; UI codes against interfaces (Dependency Inversion) |
| Builder | `pattern.builder.ProjectBuilder`, `pattern.builder.ShotListBuilder` | Step-by-step creation of complex objects with validation in `build()` |
| Factory | `pattern.factory.TemplateFactory`, `pattern.factory.AssetFactory` | Create templates/assets without hard-coding types; open for extension |
| Observer | `LiveData` in `ProjectViewModel`, `ShotViewModel`, `AssetViewModel`, `DashboardViewModel` | UI updates automatically when the database changes |
| Composite | `pattern.strategy.LibraryItem` (`FolderNode`/`AssetLeaf`) | Folders contain folders and assets; counted the same way |
| Strategy | `pattern.strategy.FilterStrategy`, `pattern.strategy.SortStrategy` | Swap filtering and sorting rules at runtime |
| Command | `pattern.command.Command`, `ReorderCommand`, `DeleteFrameCommand`, `CommandHistory`, `StatusTransitions` | Undo/redo for the storyboard; single place for stage rules |
| Adapter | `ProjectAdapter`, `ShotAdapter`, `ChecklistAdapter`, `AssetAdapter`, `StoryboardAdapter` | Connect data to RecyclerViews; `AssetAdapter` renders two layouts |
| Iterator | `pattern.iterator.FrameIterator` | Present mode steps through frames in order |
| WorkManager | `reminder.DeadlineReminderWorker` | Background deadline checks and notifications |

## Lab topic mapping

| Lab topic | Feature that demonstrates it |
|---|---|
| Room / SQLite | All data: projects, shots, checklist, folders, assets (`data.db`, `data.model`) |
| Intents & Activity lifecycle | Preview (`AssetPreviewActivity`), share (`ShareHelper`), present mode |
| RecyclerView & adapters | Every list screen; `AssetAdapter` grid/list toggle |
| Fragments & tabs | `ProjectDetailActivity` with Script/Shots/Checklist/Assets/Storyboard tabs |
| Permissions | Camera (`AssetLibraryFragment`), notifications (Android 13+ request) |
| Files & storage | `FileUtils` copies imported files into app storage; `ZipUtils`, `FileProvider` |
| Threading | Background repository executor (`Repositories`), WorkManager |
| Unit testing | 30+ JUnit tests, Mockito ViewModel test, Robolectric Room test |

## Refactoring: before and after

### 1. Status rules out of the Activity (Single Responsibility)

**Before** (what a naive first version did inside `MainActivity`):
```java
// move to next stage, buried in the click handler
if (project.status == Status.IDEA) project.status = Status.SHOOT;
else if (project.status == Status.SHOOT) project.status = Status.EDIT;
else if (project.status == Status.EDIT) project.status = Status.PUBLISH;
viewModel.update(project); // whole entity rewritten from the UI thread
```

**After** (`pattern.command.StatusTransitions`, used by `ProjectViewModel`):
```java
if (!StatusTransitions.canMoveForward(project.status)) return;
Status next = StatusTransitions.next(project.status);
Repositories.runAsync(() -> repository.updateStatus(project.id, next.ordinal()));
```
Why: rules live in one tested class (`StatusTransitionsTest`), no business
logic in Activities, and only the status column is written.

### 2. Copy-paste filtering replaced by a Strategy

**Before**:
```java
if (filterChoice == 0) {
    result = new ArrayList<>();
    for (Asset a : assets) if (a.type == chosen) result.add(a);
} else if (filterChoice == 1) {
    result = new ArrayList<>();
    for (Asset a : assets) if (a.tag == chosen) result.add(a);
} // ... again for search, and again for each sort order
```

**After** (`pattern.strategy.FilterStrategy` + `SortStrategy`, composed):
```java
viewModel.setFilter(new FilterStrategy.All(
        new FilterStrategy.ByType(AssetType.IMAGE),
        new FilterStrategy.ByName(query)));
viewModel.setSort(new SortStrategy.ByDate());
```
Why: one interface per rule, each rule unit-tested independently
(`LibraryStrategyTest`), and new rules can be added without touching the
ViewModel.

## Demo script (about 5 minutes)

1. **Create from a template** - Tap +, choose "Short film", title "Test reel",
   set a deadline in 2 days, save. The shot list and checklist already exist.
2. **Status board** - Open the board tab, move the project from IDEA to SHOOT.
3. **Shot + camera photo** - Open the project > Shots > +, fill description,
   tap "Capture storyboard image", take a photo, save.
4. **Filter the library** - Assets tab > import a photo from the gallery >
   filter by type IMAGE, sort by size, create a folder and move it in.
5. **Storyboard with undo** - Storyboard tab > drag a frame, then undo with
   the toolbar arrow; note the total runtime; tap Present and swipe.
6. **Share** - Long-press an asset > Share; pick any app.
7. **Export / import** - Toolbar > Export project, then Import project from
   the zip; the copy appears with all data and files.

Prepare answers:
- *Why this pattern?* See the table above; each pattern isolates a change reason.
- *What would you change?* Inject repositories through Dagger/Hilt, replace
  marker Toasts with proper Snackbar error states, add Compose screens.
- *How would you add a cloud?* Add `CloudAssetRepository` implementing the
  same `AssetRepository` interface (Supabase/Appwrite), keep Room as cache.
