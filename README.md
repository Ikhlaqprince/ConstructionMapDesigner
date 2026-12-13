# Construction Map Designer

Phase 1 foundation for an offline-first Android 2D building and construction-site map designer.

## Stack
- Kotlin + XML
- Android Canvas custom view
- Room / SQLite
- GitHub Actions APK build

## Build
GitHub Actions builds with JDK 17 and Gradle 8.9.
The debug APK is published as `construction-map-designer-debug-apk`.

## Phase 1
- Dashboard and navigation entry points
- Building-plan and site-layout workspace entry
- Initial grid preview
- Room database foundation and project/drawing entities
- Unit conversion helpers
- CI workflow

Full editing tools, touch gestures, dimensioning, project-saving UI and export are scheduled for later phases.

## Phase 2 - Drawing Engine
- Interactive 2D canvas and grid
- Finger drawing: Pen, Line and Rectangle
- Eraser and Pan tools
- Pinch zoom and toolbar zoom controls
- Grid snapping and grid visibility toggle
- Undo/Redo history (up to 100 actions)
- Drawing is in-memory; Room save/load is Phase 5
