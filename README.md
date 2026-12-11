# Deskperate

**Deskperate** is a two-screen JavaFX desktop application for customizing and ordering a computer desk. It was built as coursework for an Advanced Programming module (CSC3104) in January 2025.

The app lets users choose a desk material and size, add accessories, see a live layered preview, and view an order summary with pricing in Malaysian Ringgit (RM). A landing page ("Home Page") provides entry into the configurator via a "Customize Now" button.

---

## Features

| Feature | Description |
|---------|-------------|
| **Home page** | Landing screen with a "Customize Now" button that launches the desk configurator |
| **Material selection** | Choose between **Oak** and **Walnut** desk materials |
| **Size selection** | Choose **Small**, **Medium**, or **Large** desk size |
| **Accessories** | Toggle accessories on/off: Headphone Hook, Single Monitor Arm, Dual Monitor Arm, Cup Holder, Cable Tray, PC Mount |
| **Live layered preview** | Composite PNG rendering in a `StackPane` showing background, desk variant, and selected accessory overlays |
| **Order summary** | Live RM price summary updating as selections change |
| **Add to cart** | Shows an order confirmation alert (stub — see Known Limitations) |

---

## Pricing (from code)

| Item | Price (RM) |
|------|------------|
| Small desk | 1200 |
| Medium desk | 1500 |
| Large desk | 1800 |
| Headphone Hook | 50 |
| Single Monitor Arm | 150 |
| Dual Monitor Arm | 250 |
| Cable Tray | 80 |
| PC Mount | 200 |
| Cup Holder | 50 |

**TODO: confirm** whether a separate base price for the material (Oak vs. Walnut) is intended — the code currently adds size and accessory prices but no material base price.

---

## Tech Stack

| Component | Version | Status |
|-----------|---------|--------|
| Language | Java | Source present |
| UI framework | JavaFX | SDK not installed |
| Build tool | None | No `pom.xml`, `build.gradle`, etc. |
| Module system | None | No `module-info.java` |
| JDK/JRE on audit machine | OpenJDK 25 JRE | `javac` not installed |
| JavaFX SDK on audit machine | None | No `javafx.*` modules |

**TODO: confirm** target JavaFX version and JDK version for building/running.

---

## Project Structure

```
deskperate/
├── .gitignore                 # Ignores .class, .log, .jar, BlueJ files, etc.
├── AUDIT.md                   # Full legacy audit report
├── README.md                  # This file
├── DeskperateGUI.java         # Desk configurator (JavaFX Application) — package application
├── HomePage.java              # Landing page with "Customize Now" button — package application
├── assets/                    # All image assets (relative paths, no spaces in names)
│   ├── background.png
│   ├── deskperate_logo.png
│   ├── gui_bg.png
│   ├── homepage_bg.png
│   ├── display/
│   │   ├── oak.png
│   │   ├── walnut.png
│   │   ├── headphone_holder.png
│   │   ├── dual_arm.png
│   │   ├── single_arm.png
│   │   ├── cup_holder.png
│   │   ├── cable_manager.png
│   │   └── pc_holder.png
│   ├── small/
│   │   ├── oak.png
│   │   ├── walnut.png
│   │   ├── headphone_hook.png
│   │   ├── single_arm.png
│   │   ├── dual_arm.png
│   │   ├── pc_mount.png
│   │   ├── triple_arm.png
│   │   ├── cable_tray.png
│   │   ├── cup_holder_oak.png
│   │   └── cup_holder_walnut.png
│   ├── medium/
│   │   ├── oak.png
│   │   ├── walnut.png
│   │   ├── headphone_hook.png
│   │   ├── single_arm.png
│   │   ├── dual_arm.png
│   │   ├── pc_mount.png
│   │   ├── triple_arm.png
│   │   ├── cable_tray.png
│   │   ├── cup_holder_oak.png
│   │   └── cup_holder_walnut.png
│   └── large/
│       ├── oak.png
│       ├── walnut.png
│       ├── headphone_hook.png
│       ├── single_arm.png
│       ├── dual_arm.png
│       ├── pc_mount.png
│       ├── triple_arm.png
│       ├── cable_tray.png
│       ├── cup_holder_oak.png
│       └── cup_holder_walnut.png
└── ADV PROGRAMMING /          # Original asset directory (retained, untracked)
    ├── small/, medium/, large/
    ├── checkbox accessories/
    └── ADV PROGRAMMING  (1)/
```

**Notes:**
- Only `.gitignore` is committed to git. The Java sources and all image assets are untracked.
- All image paths in the Java code use relative `assets/...` paths (previously hardcoded absolute Windows paths).
- Asset naming convention: lowercase, underscores instead of spaces, no special characters.
- `gui_bg.png`, `deskperate_logo.png`, and `homepage_bg.png` use the new artwork provided.

---

## Setup and Run Instructions

### Prerequisites
- A Java **JDK** (not just JRE) — the audit machine has OpenJDK 25 JRE only and no `javac` [TODO: confirm target JDK version]
- **JavaFX SDK** — `javafx.controls` and `javafx.graphics` modules [TODO: confirm JavaFX version]
- The code is in package `application` with no `module-info.java`, so it is intended for the **classpath** (unnamed module) rather than the module path.

### VS Code (classpath approach)
1. Install the **Extension Pack for Java** and **Debugger for Java** extensions in VS Code.
2. Download the JavaFX SDK and extract it to a known location (e.g. `/path/to/javafx-sdk`).
3. Open the deskperate folder in VS Code.
4. Create a Run Configuration (`launch.json`) with VM arguments similar to:

   ```
   --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.graphics
   ```

5. Set the main class to `application.HomePage` (landing page) or `application.DeskperateGUI` (configurator directly).
6. Run/Debug.

### Maven / Gradle
No `pom.xml` or `build.gradle` exists yet. Once configured, add the `javafx-controls` and `javafx.graphics` dependencies and use:

```bash
# Maven example (once pom.xml is created)
mvn javafx:run

# Gradle example (once build.gradle is created)
gradle run
```

**TODO: confirm** preferred build tool and JavaFX version before configuring.

---

## Screenshots

No screenshots are committed to the repository. Add them once the app builds and runs:

```markdown
![Home Page](assets/screenshots/home-page.png)
![Desk Configurator](assets/screenshots/desk-configurator.png)
```

---

## Known Limitations

- **"ADD TO CART" is a stub** — it shows a hard-coded "Added to Cart!" alert only. There is no cart, checkout, line-item persistence, or order submission.
- **No persistence** — selections are not saved between sessions.
- **Image assets were originally loaded from absolute local paths** on the author's Windows machine (`C:` and `D:` drives). These have been replaced with relative `assets/` paths.
- **Fixed 1920×1080 scene** with maximized window; not responsive to smaller screens.

---

## Project Background

This is older coursework from **January 2025**, completed for an Advanced Programming module (CSC3104). The repository contains a single git commit ("Initial commit") tracking only `.gitignore`; the Java sources and image assets were never committed. The code has been refactored to fix path issues, remove dead code, consolidate duplicate styling, and fix a bug where accessory selection clobbered the material selection state.

---

*See `AUDIT.md` for the full detailed legacy audit report.*
