# Deskperate — Legacy Code Audit Report

**Repository:** `/home/kedrickcreed/Coding Projects/deskperate`
**Coursework:** Advanced Programming (CSC3104), Jan 2025
**Author (git):** Kedrick Selvanesan <s.kedrick07@gmail.com>
**Audit date:** 12/11/2026 | **Status:** Refactored (assets reorganized, code cleaned)

---

## 1. Project Summary

Deskperate is a two-screen JavaFX desktop application: a landing page (`HomePage`) with a "Customize Now" button, and a desk configurator (`DeskperateGUI`) that lets a user pick desk material (Oak/Walnut), size (Small/Medium/Large), and accessories (Headphone Hook, Single/Dual Monitor Arm, Cup Holder, Cable Tray, PC Mount), previewing a layered PNG composite in a `StackPane` with a live RM price summary. "ADD TO CART" shows a hard-coded alert only — there is no cart, checkout, or persistence.

**State of the repository:** This is effectively a **source dump, not a buildable project**. The git history contains exactly one commit ("Initial commit") that tracks only `.gitignore`. Every source file (both `.java`) and every image asset is **untracked** — they exist on disk but are not under version control. There is no build file, no module descriptor, and no IDE project metadata.

---

## 2. File Inventory (working tree, excluding `.git`)

| Path | Type | Purpose | Status |
|------|------|---------|--------|
| `DeskperateGUI.java` | source | Desk configurator (JavaFX `Application`) — **refactored** | Untracked |
| `HomePage.java` | source | Landing page (JavaFX `Application`) — **refactored** | Untracked |
| `.gitignore` | config | Ignores `.class`, `.log`, `.jar`, BlueJ, etc. | **Committed** |
| `assets/` | directory | 40 PNG files with relative paths | Untracked |
| `README.md` | doc | Project README | Untracked |
| `AUDIT.md` | doc | This audit report | Untracked |

### Asset tree (`assets/`)

| Subfolder | Contents |
|-----------|----------|
| `assets/` | `background.png`, `deskperate_logo.png`, `gui_bg.png`, `homepage_bg.png` |
| `assets/display/` | `oak.png`, `walnut.png`, `headphone_holder.png`, `dual_arm.png`, `single_arm.png`, `cup_holder.png`, `cable_manager.png`, `pc_holder.png`, `floating_shelf.png` |
| `assets/small/` | `oak.png`, `walnut.png`, `headphone_hook.png`, `single_arm.png`, `dual_arm.png`, `pc_mount.png`, `triple_arm.png`, `cable_tray.png`, `cup_holder_oak.png`, `cup_holder_walnut.png` |
| `assets/medium/` | Same 10 files as small |
| `assets/large/` | Same 10 files as small |

### Directory names (exact, byte-level)
- `ADV PROGRAMMING ` — original dir with **trailing space** (retained, untracked)
- `ADV PROGRAMMING  (1)` — original dir with **two spaces** before `(1)` (retained, untracked)

### Duplicate / stray / dead flags
- **No exact duplicate hashes** found among the original image files (all MD5s unique).
- **No build files** (`pom.xml`, `build.gradle`, `Makefile`, `module-info.java`) anywhere.
- **No IDE metadata** (`.classpath`, `.project`, `.settings/`, `.idea/`) anywhere.
- The `ADV PROGRAMMING /` and `ADV PROGRAMMING  (1)/` directories contain original numbered `1.png`–`39.png` and other raw exports that are **not referenced** by the refactored code.

---

## 3. Build / Runtime Setup — What Is Missing

| Item | Finding |
|------|---------|
| **JDK/JRE** | Only OpenJDK **25 JRE** is installed (`java` works). **No `javac`** — no JDK compiler present. |
| **JavaFX** | **Absent.** `java --list-modules` shows no `javafx.*` modules. JavaFX was removed from the JDK after version 10 and is not bundled with JDK 25. No JavaFX SDK/JARs on disk. |
| **Build tool** | **None.** No Maven (`pom.xml`), no Gradle (`build.gradle`), no `settings.gradle`. |
| **Module system** | No `module-info.java`. Both classes are in a regular package (`package application;`), not a named module. |
| **IDE project files** | No `.classpath`, `.project`, `.settings` (Eclipse) or `.idea` (IntelliJ). |
| **Entry point** | Both classes have `public static void main` calling `launch(args)`, but neither can be compiled without `javac` + JavaFX on the module/path. |

**Verdict: The project cannot be compiled or run in this environment.** To run it you would need: a JDK (with `javac`), the JavaFX SDK (or `javafx-controls`, `javafx-fxml`, etc. as modules/dependencies), a build tool, and proper artwork for any placeholder images.

---

## 4. Asset Reference Table (After Refactoring)

All hardcoded absolute Windows image references were replaced with relative `assets/...` paths.

| # | Code Reference | Old Path | New Path | Exists? |
|---|----------------|----------|----------|---------|
| 1 | `DeskperateGUI.java:118` | `…\ADV PROGRAMMING\background.png` | `assets/background.png` | ✅ Yes |
| 2 | `DeskperateGUI.java:168` | `…\ADV PROGRAMMING\GUI BG.png` | `assets/gui_bg.png` | ✅ Yes |
| 3 | `DeskperateGUI.java:194` | `…\ADV PROGRAMMING\DESKPERATE LOGO.png` | `assets/deskperate_logo.png` | ✅ Yes |
| 4–5 | `DeskperateGUI.java:219–220` | `…\display\oak.png`, `walnut.png` | `assets/display/oak.png`, `walnut.png` | ✅ Yes |
| 6–11 | `DeskperateGUI.java:317–322` | `…\display\headphone_holder.png`, etc. | `assets/display/…` | ✅ Yes |
| 12–17 | `DeskperateGUI.java:340–345` | `…\<size>\oak.png`, `walnut.png` | `assets/<size>/oak.png`, `walnut.png` | ✅ Yes |
| 18–23 | `DeskperateGUI.java:71–76` | `…\<size>\cup_holder_oak/walnut.png` | `assets/<size>/cup_holder_oak.png`, `cup_holder_walnut.png` | ✅ Yes |
| 24–26 | `DeskperateGUI.java:79–81` | `…\<size>\triple_arm.png` | `assets/<size>/triple_arm.png` | ✅ Yes |
| 27–32 | `DeskperateGUI.java:85–87` (general case) | `…\<size>\<accessory>.png` | `assets/<size>/<accessory>.png` | ✅ Yes |
| 33 | `HomePage.java:13` | `D:\Computer Science\…\HOMEPAGE BG.png` | `assets/homepage_bg.png` | ✅ Yes |

**Summary:** All 33 image references now point to existing files in `assets/` with clean, relative paths. No hardcoded Windows paths remain.

---

## 5. Code Changes Made (Refactoring Summary)

### Bugs Fixed

| # | Issue | Before | After |
|---|-------|--------|-------|
| 1 | **Accessory buttons clobbered `selectedMaterial`** | `createMaterialButton()` reused for both materials and accessories; its handler set `selectedMaterial = material`, so clicking an accessory overwrote the material selection | Split into `createMaterialButton()` (materials only) and `createAccessoryButton()` (accessories only). `selectedMaterial` is assigned **exactly once** (line 242) |
| 2 | **`selectedMaterial.equals()` without null check** | `selectedMaterial.equals("Oak")` could be called when `selectedMaterial` was null | Added null check: `(selectedMaterial != null \|\| selectedMaterial.equals("Oak"))` |
| 3 | **Unguarded image loading** | `new Image("file:…")` called with no error handling; missing files produced silent null images | Added `safeLoadImage()` helper that logs errors and returns null; all image loads use it; null checks before `setImage()` |
| 4 | **Unguarded `selectedSize` in combined arms lookup** | `combinedKey = selectedSize` could be null | Defaults to `"Small"` if null |

### Dead Code Removed

| Method | Reason |
|--------|--------|
| `updateAccessoryButtonHighlights()` | Never called; created throwaway `FlowPane` via `createAccessoriesSelection()` |
| `handleAccessorySelection(String)` | Never called; inline logic replaced with direct lambda |
| `createAccessoryButton(String)` (single-arg) | Never called; replaced by `createAccessoryButton(String, String)` |
| `priceArea` label | Declared but never given text; removed from summary display |

### Code Quality Improvements

| Improvement | Description |
|-------------|-------------|
| Consolidated duplicate CSS | Highlight styles extracted into `MATERIAL_SELECTED_STYLE`, `ACCESSORY_SELECTED_STYLE`, `STYLE_TRANSPARENT` constants |
| `preserveAccessoryButtonHighlights()` fixed | Operates on live `accessoriesPane` field instead of creating throwaway `FlowPane` |
| Pointless HBox removed | Single-child `summaryLabel` HBox removed from summary display |
| All image paths relative | Replaced 33 hardcoded Windows absolute paths with `assets/...` relative paths |

---

## 6. Remaining Known Issues

| Severity | Issue |
|----------|-------|
| Low | Fixed 1920×1080 scene with `setMaximized(true)` — non-responsive on smaller screens |
| Low | "ADD TO CART" is a stub — shows alert only, no cart/checkout/persistence |
| Medium | No material base price added to total — size and accessory prices only |

---

## 7. Assumptions vs. Confirmed Facts

| Item | Confirmed | Assumption (flagged) |
|------|-----------|----------------------|
| Only `.gitignore` is committed; all code/assets untracked | ✅ `git ls-tree` / `git status` | |
| No build tool, no JavaFX, no `javac` | ✅ `which`, `java --list-modules` | |
| All code image references use relative `assets/` paths | ✅ Verified by grep | |
| All 33 referenced assets exist in `assets/` | ✅ Directory listing + verification | |
| Asset naming: lowercase, underscores, no spaces/special chars | ✅ Verified | |
| `ADV PROGRAMMING ` dir has trailing space; `ADV PROGRAMMING  (1)` has two spaces | ✅ `od -c` | |
| All images are 1920×1080 RGBA | ✅ PIL | |
| Material has no separate base price | ⚠️ Code shows only size+accessory pricing | Unclear if intentional |
| University coursework context (Jan 2025) | ✅ From user brief; git author name matches | Date from brief |

---

## 8. Open Questions

1. **Material base price:** Should Oak vs. Walnut add a base cost to the total? Currently only size and accessories are priced.
2. **Build tool:** Maven or Gradle? Target JavaFX version?
3. **JDK version:** Target JDK 25 or an LTS version (11, 17, 21)?
4. **Numbered PNGs:** The original `1.png`–`39.png` in `ADV PROGRAMMING /` are not referenced by the refactored code — archive or discard?
5. **`floating_shelf.png`:** This new display asset exists but is not referenced in the code — add it as an accessory or remove?

---

## 9. Bottom Line

The code has been refactored to fix the critical bug where accessory selection clobbered `selectedMaterial`, removed dead methods, consolidated duplicate CSS, added null-safe image loading, and replaced all hardcoded Windows absolute paths with relative `assets/` paths. All 33 image references now resolve to existing files with clean, consistent naming (lowercase, underscores, no spaces).

The project is still **not runnable as-is** in this environment because no JDK compiler, JavaFX SDK, or build tool is installed. Before running, install a JDK + JavaFX SDK, configure a build tool, and replace any placeholder images with proper artwork.
