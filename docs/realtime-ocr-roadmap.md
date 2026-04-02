# Realtime OCR Roadmap（状态版）

## Snapshot

Status snapshot date: 2026-04-02

Overall summary:
- Phase 0 - Foundations: 进行中（接近完成）
- Phase 1 - Live OCR MVP: 进行中
- Phase 2 - Translation Overlay: 未开始
- Phase 3 - Stability and UX: 未开始
- Phase 4 - Advanced Capabilities: 未开始

## Goal

Build a live camera mode that recognizes text directly from the preview stream and renders OCR results near the source text, without requiring the user to capture a photo first.

The original long-term goal still includes translated overlays, but the current implementation focus should remain on shipping a stable Phase 1 OCR-only mode first.

## Current Reality

The repository is no longer at a pure planning stage.

Already implemented in codebase or partially implemented:
- OCR result models have started exposing block / line / word geometry
- Realtime frame scheduling and throttling skeleton exists
- Overlay item models and overlay view exist
- `LiveOcrActivity` and `LiveOcrViewModel` skeletons exist
- `CameraFrameSource` based on CameraX APIs has been drafted

Still missing for a working feature:
- CameraX dependencies in Gradle
- manifest permission and activity wiring
- live OCR layout/resources/strings
- main-entry navigation into live OCR
- live-mode settings fields
- end-to-end validation and regression coverage

## Target Architecture

Recommended new packages remain valid:
- `camera/`: preview session, frame source, camera controls
- `realtime/`: realtime use case, frame scheduler, text stabilization
- `overlay/`: coordinate mapper, overlay renderer, overlay item models
- `translation/`: translation engine, cache, repository, target-language config

Existing reusable modules remain the right base:
- `ocr/`: OCR engine access
- `model/`: trained-data management
- `settings/`: OCR / translation / live-mode settings
- `flow/`: screen-level state and effects

## Roadmap With Status

### Phase 0 - Foundations
Status: 进行中（接近完成）

Done or mostly done:
- [x] Extend OCR result models to return block / line / word text plus bounding boxes
- [x] Add reusable domain models for OCR geometry and overlay rendering
- [x] Separate single-image OCR and future live OCR use cases
- [x] Add a performance-safe execution skeleton with throttling / stale-work dropping

Still remaining:
- [ ] Compile the whole app successfully with the new live OCR code wired in
- [ ] Add focused tests for OCR parsing, frame scheduling, and state transitions
- [ ] Run regression checks against the existing static-image OCR flow

### Phase 1 - Live OCR MVP
Status: 进行中
Goal: show live OCR text boxes on the camera preview.

Already started:
- [x] Add `LiveOcrActivity` skeleton
- [x] Add `LiveOcrViewModel`, `LiveOcrState`, and `LiveOcrEffect`
- [x] Add CameraX-based `CameraFrameSource` draft
- [x] Add `RealtimeOcrScheduler`
- [x] Add `OcrOverlayView`
- [x] Add basic pause / overlay-toggle interaction in activity code

Not finished yet:
- [ ] Add camera permission declaration in `AndroidManifest.xml`
- [ ] Register `LiveOcrActivity` in manifest
- [ ] Add CameraX dependencies (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-view`)
- [ ] Add `activity_live_ocr.xml` and related resource IDs
- [ ] Add live OCR strings and user-facing messages in resources
- [ ] Add a user-facing entry point from the main screen
- [ ] Add live-mode refresh interval to settings model / manager
- [ ] Validate permission denied, camera unavailable, rotated text, low light, and no-text states
- [ ] Run thermal / latency checks on real devices

### Phase 2 - Translation Overlay
Status: 未开始
Goal: show translated text near the recognized text.

Planned scope:
- [ ] Introduce `TranslationEngine` abstraction
- [ ] Add target-language selection
- [ ] Translate per stable text block instead of per raw frame
- [ ] Cache recent translations
- [ ] Render original text plus translation cleanly in overlay UI
- [ ] Handle long text, multiline boxes, and untranslated fallback states

### Phase 3 - Stability and UX
Status: 未开始

Planned scope:
- [ ] Add text tracking across frames for stable overlay IDs
- [ ] Require N-frame consistency before updating overlays
- [ ] Support focus, zoom, flash, and region-of-interest scanning
- [ ] Add touch-to-freeze / tap-to-copy / tap-to-expand actions
- [ ] Add loading, low-light, and no-text guidance states

### Phase 4 - Advanced Capabilities
Status: 未开始

Planned scope:
- [ ] Offline translation option
- [ ] Mixed-language detection and routing
- [ ] On-device glossary / custom dictionary
- [ ] Export screenshot with overlay or extracted bilingual text
- [ ] Performance profiles by device tier

## Phase 1 Task List With Status

### 1. Camera and Screen Setup
Status: 进行中
- [ ] Add `android.permission.CAMERA` and runtime permission wiring end to end
- [ ] Add CameraX dependencies
- [x] Draft `LiveOcrActivity`
- [ ] Add preview layout, overlay container, action controls, and resources fully

### 2. Frame Pipeline
Status: 进行中
- [x] Draft `CameraFrameSource` using `ImageAnalysis`
- [x] Add frame throttling and stale-job cancellation skeleton
- [x] Define pause / analysis interaction in state flow
- [ ] Validate bitmap conversion cost and memory behavior on device

### 3. OCR Result Geometry
Status: 已完成（代码层）
- [x] Extend OCR layer to expose bounding boxes
- [x] Add models for block / line / word results with confidence and bounds
- [ ] Verify geometry quality across different image orientations and scripts

### 4. Overlay Rendering
Status: 进行中
- [x] Create `OcrOverlayView`
- [x] Add coordinate mapping and label drawing
- [ ] Validate rotation / aspect-ratio correctness on real preview frames
- [ ] Add optional debug toggles or visualization improvements if needed

### 5. ViewModel and State
Status: 进行中
- [x] Add `LiveOcrViewModel`, `LiveOcrState`, and `LiveOcrEffect`
- [x] Manage permission, OCR readiness, download flow, and analysis progress in state
- [ ] Complete integration with app resources and navigation
- [ ] Add unit tests for state transitions and edge cases

### 6. Settings and Model Reuse
Status: 进行中
- [x] Reuse existing language and training-data readiness flow conceptually
- [x] Reuse existing OCR initialization path
- [ ] Add explicit live-mode interval setting to `OcrSettings`
- [ ] Decide whether live mode needs separate defaults from static-image OCR

### 7. Validation
Status: 未开始
- [ ] Functional checks: permission denied, camera unavailable, no text, rotated text, low light
- [ ] Performance checks: latency, dropped frames, thermals after 3-5 minutes
- [ ] Regression checks: existing static-image OCR flow still works

## Suggested Milestones With Status

- M1: camera preview visible - 进行中
- M2: frame analyzer running with throttling - 进行中
- M3: OCR text boxes rendered live - 进行中
- M4: Phase 1 stabilization complete - 未开始
- M5: translation overlay prototype - 未开始

## Current Blockers

- Gradle dependencies for CameraX are missing
- Manifest integration for camera permission and activity is missing
- Live OCR resource files are missing
- Main navigation entry is missing
- Settings model is incomplete for live mode
- No dedicated tests cover the new realtime path yet

## Risks

- Tesseract may be too heavy for per-frame full-image OCR on some devices
- Bounding-box quality and coordinate mapping may be harder than plain text extraction
- Translation latency can easily cause visual jitter without caching and stabilization
- A partially wired implementation can drift away from docs if status is not kept updated

## Recommendation

Ship Phase 1 first as a standalone live OCR mode without translation.

Immediate priority order:
1. Make the current live OCR implementation compile
2. Wire it into manifest, resources, and navigation
3. Validate on real devices
4. Add tests and regression checks
5. Only then move to translation overlays
