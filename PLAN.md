# Deskperate — Engineering Plan

**Status:** Approved decisions implemented; final verification recorded below.  
**Evidence checked:** Current worktree, current Java sources/resources, the deleted-but-committed `AUDIT.md` as historical input, and official provider/runtime documentation reviewed on 2026-12-11.

## 1. Verified Baseline and Assumptions

### Verified before implementation (approval baseline)

- The active application had one JavaFX `Application` entry point and switched one `Scene` between home and configurator views; the audit's old `new Page().start(stage)` description was not the active navigation pattern.
- Images were already classpath resources loaded through `ImageCatalog`; no absolute image paths were found in active Java sources.
- Maven, the JavaFX Maven plugin, JUnit 5, a stylesheet, and a focused configuration test existed. The baseline targeted Java 17 and JavaFX 21.0.6.
- The cart action was an alert, with no cart model, checkout flow, persistence, or payment integration.
- The preview and panels used fixed sizing; configuration state, pricing, and asset keys were spread across existing classes.
- The accessory catalog included Floating Shelf, outside the brief's accessory list.
- Material was displayed as included, while price used the selected size and accessory prices. A Walnut premium was a business decision, not a confirmed defect.
- The current worktree contains pre-existing uncommitted changes, including deletion of `AUDIT.md`, legacy Java files, and numerous archive assets. Those unrelated changes are preserved.

### Implemented outcome and verification

- The application now targets Java 25/JavaFX 25, uses the `io.github.kedrick07.deskperate` package, classpath resources, a shared resource loader, typed catalog/configuration and pricing services, and scene-based navigation.
- The cleaned background copies have been visually inspected and the source backgrounds are preserved in `images/archive/backgrounds/`. The original baked-text measurements below remain a record of the artwork before cleanup; OCR was unavailable, so glyph edges, font family, and color values are estimates.
- The cart, local persistence, preview snapshots, mock checkout, and illustrative financing estimate are implemented. No real payment requests or credentials are used.
- `mvn test` passed with 12 tests. A `mvn javafx:run` startup smoke test succeeded; layout behavior at multiple window aspect ratios has not been manually verified.
- Payment-provider documentation confirms published integration surfaces and payment-method support, not merchant approval, account eligibility, pricing, or future availability. Those must be reconfirmed before any real integration.

## 2. Background Artwork Audit

The inventory covers every image currently used as a background under `src/main/resources/images/backgrounds/`. Bounds use the image's native pixels; fractional values are `(x/W, y/H, w/W, h/H)`. Bounding boxes are approximate glyph/icon extents (not clickable hit areas). Colors and font descriptors are visual estimates.

| Image (native size) | Baked-in element / visible content | Pixel bbox `(x,y,w,h)` | Fractional bbox `(x,y,w,h)` | Approx. color and type | Radius / confidence |
|---|---|---:|---:|---|---|
| `homepage_bg.png` (1195 × 673) | Wordmark `DESKPERATE` | `(18,17,192,24)` | `(0.0151,0.0253,0.1607,0.0357)` | White; uppercase, narrow/condensed sans, bold, tracked | No button shape. Bounds medium confidence; font family uncertain. |
| `homepage_bg.png` | `PRODUCT` | `(717,21,83,12)` | `(0.6000,0.0312,0.0695,0.0178)` | White; uppercase sans, semibold/bold | No button shape. Bounds medium confidence. |
| `homepage_bg.png` | `ABOUT` | `(841,21,60,12)` | `(0.7038,0.0312,0.0502,0.0178)` | White; uppercase sans, semibold/bold | No button shape. Bounds medium confidence. |
| `homepage_bg.png` | `REACH US` | `(942,21,86,12)` | `(0.7883,0.0312,0.0720,0.0178)` | White; uppercase sans, semibold/bold | No button shape. Bounds medium confidence. |
| `homepage_bg.png` | Profile/account outline icon | `(1068,12,30,31)` | `(0.8937,0.0178,0.0251,0.0461)` | Thin white line art | Circular outline is part of the icon, not a button-radius measurement. Bounds medium confidence. |
| `homepage_bg.png` | Shopping-cart outline icon | `(1138,10,33,34)` | `(0.9523,0.0149,0.0276,0.0505)` | Thin white line art | No button shape. Bounds medium confidence. |
| `homepage_bg.png` | Hero title `DESKPERATE` | `(72,163,438,69)` | `(0.0603,0.2422,0.3665,0.1025)` | Approx. warm yellow (`#FFD84F`); uppercase, very heavy condensed display sans | No button shape. Bounds medium confidence. |
| `homepage_bg.png` | Body: “Transform your workspace into a masterpiece of functionality and style. At Deskperate, we empower remote workers and creatives to design the perfect desk tailored to their unique needs.” | `(68,291,536,84)` | `(0.0569,0.4324,0.4485,0.1248)` | Off-white; regular sans, modest tracking, four lines | No button shape. Bounds medium confidence; line breaks may vary slightly by rendering. |
| `homepage_bg.png` | Instruction: “Click below to bring your dream desk to life.” | `(69,418,369,16)` | `(0.0577,0.6211,0.3088,0.0238)` | Off-white; regular sans | No button shape. Bounds medium confidence. |
| `gui_bg.png` (1195 × 673) | `PRODUCT` | `(717,21,83,12)` | `(0.6000,0.0312,0.0695,0.0178)` | White; uppercase sans, semibold/bold | No button shape. Bounds medium confidence. |
| `gui_bg.png` | `ABOUT` | `(841,21,60,12)` | `(0.7038,0.0312,0.0502,0.0178)` | White; uppercase sans, semibold/bold | No button shape. Bounds medium confidence. |
| `gui_bg.png` | `REACH US` | `(942,21,86,12)` | `(0.7883,0.0312,0.0720,0.0178)` | White; uppercase sans, semibold/bold | No button shape. Bounds medium confidence. |
| `gui_bg.png` | Profile/account outline icon | `(1068,12,30,31)` | `(0.8937,0.0178,0.0251,0.0461)` | Thin white line art | Icon circle only; bounds medium confidence. |
| `gui_bg.png` | Shopping-cart outline icon | `(1137,10,34,34)` | `(0.9515,0.0149,0.0285,0.0505)` | Thin white line art | No button shape. Bounds medium confidence. |
| `background.png` (1920 × 1080) | Room/preview background; no visible text or button artwork | — | — | Photographic room image | High confidence that no UI is baked in. |

`homepage_bg.png` and `gui_bg.png` have matching 1195 × 673 dimensions and nearly identical header content. There is **no baked-in “Customize Now” label or button** in either image. `HomeView` creates that as a real JavaFX button; its current CSS defines a 6 px radius. No other baked-in button silhouette or corner radius was detected. The logo and cart/profile icons are image artwork, not accessible or interactive JavaFX controls.

## 3. Text-Free Backgrounds and Real Controls

### Options considered

| Approach | Benefits | Costs / risks |
|---|---|---|
| **A. Re-export clean backgrounds (recommended)** | Cleanest, sharpest result; preserves original artwork; no visible remnants or artificial patches; simplifies all future UI, accessibility, and localization. | Requires source/editable artwork and a re-export. Designer must preserve the art's composition while removing the listed elements. |
| B. Cover baked artwork with opaque JavaFX controls/panels | No image editing or inpainting dependency; fast prototype. | Not a valid final replacement unless the covering surface fully hides the old text at every supported size. Solid surfaces will clash with textured/photographic art; larger overlays may hide meaningful content and still reveal glyph edges at scaling. High visual risk. |
| C. Patch/inpaint copies of the images | Keeps original files untouched and can remove labels while retaining a continuous-looking backdrop. | Results can smear/duplicate the textured photograph or geometric lines; quality must be checked at native size and at display scaling. Requires image-edit approval and archival of originals. |

**Approved choice:** Use C on copies and preserve both originals under `images/archive/backgrounds/`. The cleaned copies remove the baked wordmark, menu labels, account/cart icons, hero title, body copy, and instruction copy while retaining the background art. `background.png` needs no cleanup.

`HomeView`'s “Customize Now” control is already a real `Button`; retain it and restyle/reposition it after the text-free export. Recreate only navigation with real controls that have actual destinations (for example configurator and cart). Do not recreate `PRODUCT`, `ABOUT`, or `REACH US` as inert controls unless corresponding screens/actions are approved. Use real JavaFX `Label`s for necessary non-interactive copy, not text baked into the background.

### Reusable visual system and geometry

- One `app.css` stylesheet and shared classes such as `button`, `primary-button`, `secondary-button`, `icon-button`, `nav-button`, and `cart-button`; use pseudo-classes for default, `:hover`, `:pressed`, `:focused`, and `:disabled`. Keep keyboard focus visible and retain accessible text/tooltips for icon-only buttons.
- Derive the primary accent from the hero's warm yellow, with white/off-white text, dark charcoal surfaces/shadows, and restrained transparent/dark treatments drawn from the existing artwork. The images contain no button fills or corner radii, so a modest 6–8 px radius is a **design proposal**, not a measured property; compare to the existing `cta-button` style and obtain approval. Do not claim an exact original font: choose an available condensed display face for the hero and a legible sans-serif for controls, with a safe fallback.
- For image-backed home/hero layouts, use a `StackPane` containing a preserve-ratio `ImageView` and a design-coordinate `Pane` at 1195 × 673. Compute one uniform scale (`min(viewWidth/designWidth, viewHeight/designHeight)`), center it, and letterbox with a neutral/dark fill rather than stretching or cropping. Place controls from the measured normalized coordinates, accounting for the full interactive target rather than only the glyph bounds. This keeps artwork and controls on the same transform.
- The configurator should not be constrained to that fixed canvas: use responsive JavaFX layout panes and a ratio-preserving preview. At narrow sizes, reflow/scroll the options and summary rather than clipping them. Test both 16:9 and non-16:9 windows, including the current minimum-window scenario.

## 4. Cart Design

- Add a real `Cart` header button with a count badge. Count units (`sum(quantity)`), not distinct rows, and expose an accessible label such as “Cart, 2 items.”
- Use an immutable `CartItem` snapshot with an item ID, material, size, immutable accessory set, unit price, quantity, derived line total, and snapshot PNG reference/data. `CartService` owns add/update/remove/subtotal behavior; adding an identical configuration may increment quantity, while a different configuration is a separate row.
- Snapshot only the preview's layered image canvas (room + desk + accessory layers), not the `DeskPreviewPane` card padding, options, summary, or header. Expose a dedicated preview-canvas snapshot operation. Snapshot on the JavaFX application thread with `SnapshotParameters` and a scale transform to the source-art resolution (1920 × 1080), or lower if memory measurements justify it. Store PNG bytes in a dedicated per-user snapshot directory and keep a relative asset ID in the cart record; never store the whole screen.
- The application-level state owns both the active `DeskConfiguration` and cart. Navigating to cart and back swaps the view through `SceneManager`; it does not recreate/reset the active model. Removing a cart item has no effect on the in-progress configuration.
- **Persistence decision:** Persist the cart between runs. It is a useful desktop-product feature and demonstrates serialization and resilient local storage. Store versioned JSON under the platform's user-specific application-data directory (home-directory fallback), with PNG sidecars; write to a temporary file then atomically replace the cart file. Handle corrupt/unsupported files and I/O errors visibly and log details without silently discarding data. Keep configuration out of the cart unless explicitly added.

### Cart view

Rows show preview thumbnail, material/size, selected accessories, unit/line price, quantity stepper, and remove action. The view also shows subtotal in RM, an empty state, and a clear checkout action. Quantity must be positive; removing the final row returns to an explicit empty-cart state.

## 5. Checkout, Payment, and Financing Placeholders

### Mock flow and interfaces

The flow is **Configurator → Cart → Checkout → mock result → Cart or Configurator**. Checkout displays cart lines, subtotal, selected payment method, and a financing estimate. Define provider-neutral `PaymentGateway` and `FinancingProvider` interfaces plus immutable request/result/status types. Payment statuses include `PENDING`, `SUCCEEDED`, and `FAILED`; include a non-secret reference/idempotency key and user-readable failure reason. A mock implementation offers controlled success, failure, and pending outcomes, with a simulated asynchronous delay and no network call, credential, or real charge. Pending can be resolved by a mock status action so it is testable.

The financing section is an explicitly mocked calculator. It may show the subtotal divided across a user-selected example term, labelled **illustrative only** and **not a credit offer**; do not imply approval, provider terms, fees, or interest rates. Real installment terms, eligibility, disclosures, and provider identity remain future work.

### Candidate Malaysian integrations (official documentation checked 2026-12-11)

| Need | Candidate and verified documentation | What is verified / still unverified |
|---|---|---|
| Online banking / FPX | Stripe [FPX docs](https://docs.stripe.com/payments/fpx) | Official docs list Malaysia business/customer eligibility and MYR presentment for FPX. Merchant registration/BRN and account approval requirements apply. Current fees and this project's eligibility are **unverified**. |
| Cards and FPX / wallet options | Paydee [developer docs](https://developer.paydee.co/) and [checkout use cases](https://developer.paydee.co/api/use-cases) | Official docs describe hosted/non-hosted checkout for FPX, Visa/Mastercard, and e-wallets; channel inquiry returns available banks/wallets. They also document examples including Touch 'n Go e-Wallet, Boost, and Grab Pay. Merchant onboarding, channel availability for a particular account, fees, and production access are **unverified**. |
| Cards and e-wallet (GrabPay) | Stripe [GrabPay docs](https://docs.stripe.com/payments/grabpay) | Official docs list MY business/customer availability and MYR support for GrabPay. Cards are another candidate through the provider's checkout; confirm current Malaysian account eligibility and method setup before implementation. |
| Buy now, pay later | Atome [merchant developer portal](https://partner.apaylater.com/) and [online integration API docs](https://doc.apaylater.com/v2/) | Official online API documentation names Malaysia among its markets and describes merchant integration. Merchant approval, current MY-specific terms/tenors, pricing, and whether direct integration is available to this project are **unverified**. |

These are candidates, not endorsements or a promise that any service will onboard this application. The docs above establish that integration documentation exists; re-check current API docs, country/account prerequisites, commercial terms, supported currencies, and sandbox access immediately before implementation. Do not list undocumented BNPL or wallet features as available.

### HTTP, JSON, configuration, and secret handling

- This placeholder phase uses **no HTTP**. If a live integration is later approved, use Java's `java.net.http.HttpClient` asynchronously with explicit connect/request timeouts, TLS, typed status mapping, bounded error-body handling, and idempotency for payment creation. Do not blindly retry non-idempotent payment requests; surface timeout/unknown status and reconcile safely.
- Use a maintained JSON library (for example Jackson) for DTO serialization and provider responses. Validate response fields and map provider errors into safe UI messages; log correlation IDs/statuses but redact credentials, payment tokens, and personal data.
- A desktop client must not contain a provider secret key. Real integrations should call a trusted backend, which owns provider credentials in a server-side secret manager. A local ignored `.env` or `application.local.properties` may configure only local development endpoints and mock/sandbox selection; commit `.env.example` with placeholders only, and add `.env` plus `application.local.properties` to `.gitignore`. Add a visible `mock`/`sandbox` mode setting. **Never commit API keys, passwords, signing secrets, or real credentials.**

## 6. Professional Refactor

### Target structure and pattern

Use an **MVVM-oriented JavaFX design**: views own layout and rendering; view models expose JavaFX properties/actions for binding; domain models and services remain UI-independent and testable. This fits an interactive desktop configuration UI while separating price/cart/payment rules from controls. Keep the existing single `Application` entry point, but move route ownership into a `SceneManager`/navigator and keep shared `ApplicationState` outside individual views.

Proposed package layout (subject to the handle/domain answer in §7):

```text
<root>.app/           DeskperateApp, ApplicationState, SceneManager
<root>.model/         DeskConfiguration, CartItem, payment/result value types
<root>.catalog/       material/size/accessory definitions and asset keys
<root>.service/       PricingService, CartService, PaymentGateway, FinancingProvider
<root>.persistence/   CartRepository and versioned JSON DTOs
<root>.config/        non-secret app mode/configuration
<root>.resource/      ResourceLoader and resource keys
<root>.ui.home/       home view and view model
<root>.ui.configurator/ preview, options, summary, view model
<root>.ui.cart/       cart view and view model
<root>.ui.checkout/   checkout view and view model
src/main/resources/   backgrounds, product art, styles/app.css
src/test/java/        pricing, configuration, cart, persistence, resource tests
```

### Concrete refactor items

- Keep one JavaFX `Application` entry point and replace scattered navigation callbacks with a `SceneManager` that navigates home/configurator/cart/checkout while retaining shared models. The current source already has one entry point and simple root switching; formalize/extend it, do not add another `Application`.
- Introduce a `DeskConfiguration` value model and `PricingService`. Move all price, display name, and asset-key definitions into a typed catalog (enum/catalog classes or versioned JSON); have one source of truth. Preserve the existing size base prices/accessory prices unless the owner confirms a Walnut surcharge. Remove price arithmetic from the UI/model.
- Rename/generalize `ImageCatalog` to a single `ResourceLoader` (or keep the current class if a rename adds no value). It must resolve classpath resources centrally, validate missing/invalid assets with explicit exceptions, and provide typed catalog keys rather than repeating path strings.
- Keep Maven and the JavaFX Maven plugin. Align to **JDK 25 LTS and JavaFX 25.x**: Oracle identifies Java 25 as an LTS release; JavaFX 25 is designed to work with JDK 25 and requires JDK 23 or later. Verify the supported maintenance versions at implementation time. Configure VS Code Java support with a documented task/launch path that invokes Maven (not a machine-specific JDK or asset path).
- Add focused JUnit tests for pricing (every size/material/accessory decision and combinations), immutable configuration/catalog behavior, cart quantities/subtotal/remove/persistence, and explicit missing-resource failures. Add JavaFX smoke coverage only where it can run reliably in CI; keep core tests headless.
- Use `java.util.logging` for basic diagnostics unless a dependency is justified; never swallow load/persistence/provider errors. Add Javadoc to public API classes/interfaces and document launch/test commands in `README.md`.

### Re-verified audit findings and planned disposition

| Audit finding | Current verification | Planned phase |
|---|---|---|
| Accessory selection could overwrite material | Current controls use separate typed material and accessory handlers and `DeskConfiguration` keeps separate fields/sets. The old bug is not present in current inspected source. | Refactor-core tests protect separation; no legacy patch required. |
| Unsafe/null selected material and size lookups | Current model constructors/setters reject null and use enums; old string comparisons/default fallbacks are not active. | Refactor-core retains explicit validation and tests. |
| Missing image handling was silent/null-shaped | `ResourceLoader` fails clearly for missing/undecodable resources; classpath resource loading is covered by tests. | Implemented. |
| Combined single + dual arms could use an invalid size | Enum-based configuration and overlay catalog encode the combined arm case. | Implemented with focused configuration and resource tests. |
| Fixed-size / non-responsive screens | Responsive layouts and design-canvas scaling are implemented; manual aspect-ratio verification remains outstanding. | Implemented; manual visual verification pending. |
| Add-to-cart only shows an alert | Cart model, service, persistent storage, snapshot, and UI replace the alert flow. | Implemented. |
| Material base-price ambiguity | Oak and Walnut are priced equally by approval; material is represented in the configuration and line item. | Implemented and documented. |
| Original project lacked build setup / used absolute paths | Maven/JavaFX, classpath resources, and a single `ResourceLoader` are in place. | Implemented; build and startup smoke test passed. |

## 7. Identity, Personal-Environment Cleanup, and Open Questions

The public project identity is **Deskperate**. README and Maven metadata have been neutralized. The historical audit is deleted from the worktree; do not restore it. Avoid rewriting Git history as part of this plan.

The repo-wide cleanup checked source, resources, docs, config, and file/folder names (excluding build output and `.git`) for known legacy identifiers, environment-specific values, and machine-local path/email patterns. The specific identifiers are intentionally not repeated in this document so cleanup documentation does not reintroduce them.

Search hits were reviewed so legitimate resource/package paths remain intact. The approved Maven coordinate and package name are intentional project metadata, not local-machine paths.

**Approved coordinates:** `io.github.kedrick07:deskperate:1.0.0` and Java package `io.github.kedrick07.deskperate`.

**Approved decisions**

1. Patch copies of both text-bearing backgrounds and retain source originals in the archive.
2. Use `io.github.kedrick07` coordinates/package root.
3. Keep Oak and Walnut the same price.
4. Persist the cart locally between sessions.
5. Target JDK 25 LTS with JavaFX 25.x.
6. Omit unfinished home navigation destinations.
7. Remove Floating Shelf so accessories match the brief.

## 8. Phased Roadmap and Acceptance Criteria

The following phases record the approved implementation sequence and acceptance criteria. Code for these phases is now present; do not infer that a Git commit was created. Preserve unrelated worktree changes. Manual responsive-layout review remains open.

| Phase / suggested commit | Tasks | Likely files/areas | Risk | Definition of done |
|---|---|---|---|---|
| 1. Build baseline — `build: align JavaFX toolchain and VS Code run task` | Align Maven compiler and JavaFX plugin to approved JDK 25 LTS/JavaFX 25.x; add VS Code run/test task and neutral project description. | `pom.xml`, `.vscode/`, `.gitignore`, `README.md` | Low–medium (toolchain compatibility) | `mvn test` and the `mvn javafx:run` startup smoke test succeeded; no machine-specific launch config. |
| 2. Asset/resource baseline — `assets: centralize classpath resources and clean backgrounds` | Create approved clean background copies; inventory referenced assets; retain originals; centralize resource lookup and fail-fast checks. | `src/main/resources/images/`, `styles/app.css`, `ResourceLoader`, `.gitignore` | Medium (art mismatch/missing assets) | Active clean backgrounds are visually inspected; resource tests pass; no absolute paths. |
| 3. Domain and pricing — `refactor: separate catalog pricing and configuration state` | Add catalog definitions, `PricingService`, value-oriented configuration, arm-combination rules, and focused unit tests. Resolve material pricing first. | `model/`, `catalog/`, `service/PricingService`, existing `DeskConfiguration`, `Accessory`, `DeskSize`, `Material`, tests | Medium (price regression) | Tests cover defaults, all prices, material decision, accessory combinations, ordering, and totals; summary matches the existing approved price rules. |
| 4. Navigation and real controls — `ui: replace baked navigation with accessible JavaFX controls` | Add/extend `SceneManager`; rebuild home/header navigation as real controls; style all control states in one stylesheet; remove duplicated menu artwork from use. | `DeskperateApp`, `SceneManager`, home/configurator views and view models, `app.css`, clean backgrounds | Medium (visual alignment/focus) | No baked text/icon duplicates; buttons have visible hover/pressed/focus/disabled states and accessible labels; route changes preserve active configuration. |
| 5. Responsive screens — `ui: make configurator responsive across window sizes` | Replace fixed preview/panel sizing with responsive layouts; preserve preview aspect ratio; support scroll/reflow; apply design-canvas scaling and letterboxing to artwork-backed home only. | home/configurator UI, `DeskPreviewPane`, `OptionsPanel`, summary, CSS | High (JavaFX layout behavior) | Manually verify maximized, 16:9, and narrower/non-16:9 windows; no clipped controls, stretched product art, text overlap, or mismatched overlay alignment. |
| 6. Cart and local persistence — `feat: add persistent cart with preview snapshots` | Implement cart model/service/repository, preview-only high-resolution snapshot, cart screen, quantity/remove/subtotal, badge, and return navigation. | model/cart, `CartService`, `CartRepository`, persistence DTOs, preview, cart UI, application state, tests | Medium–high (storage and snapshot lifecycle) | Add/view/update/remove and restart persistence pass tests; snapshots contain only the rendered desk; I/O failures are explicit; current configurator state survives navigation. |
| 7. Checkout mock — `feat: add mock checkout and financing estimate` | Add provider-neutral interfaces and typed result/status DTOs, deterministic mock success/fail/pending, order review, method picker, and clearly labelled financing estimate. | `service/payment`, `service/financing`, checkout UI/view model, config, tests | Medium (misleading financial UX) | All mock states are reachable and tested; no network or credentials; estimate is labelled illustrative and no real payment is claimed. |
| 8. Quality and release docs — `test: document architecture and verify project cleanup` | Add focused tests, basic logging, public API Javadocs, repo-wide trace search, verify asset references and VS Code instructions, update README. | `src/test/`, public Java APIs, `README.md`, `pom.xml`, resources/config | Low–medium | 12 tests pass; app startup smoke test succeeds; cleanup search is clean apart from the approved package coordinate; docs describe verified features; no secrets or local paths. |

## 9. Risks and Mitigations

| Risk | Mitigation |
|---|---|
| Clean art not available, or text removal degrades gradients/texture | Source originals are archived; visually inspect clean copies and prefer source re-exports if visual defects are found. |
| Image and control drift at non-16:9 aspect ratios | Use one uniform transform for background plus overlay controls; letterbox; add manual resize checks at small, wide, and tall aspect ratios. |
| Referenced assets are missing or incorrectly named after reorganization | Central catalog keys, strict `ResourceLoader` failures, and a test that loads every catalogued resource. |
| Existing uncommitted changes conflict with the roadmap | Preserve the worktree; review diffs before each implementation phase and stage only phase-specific files with explicit approval. |
| Local cart JSON is malformed, partially written, or incompatible with a later schema | Version the format, validate before use, use atomic replacement, preserve a recoverable backup, and show a useful recovery error. |
| Payment docs change or a provider declines onboarding | Keep this phase mocked; re-verify official docs and merchant eligibility before integration; keep credentials on a backend and provider logic behind interfaces. |
| JDK/JavaFX version mismatch or OS-specific JavaFX runtime issue | Pin compatible JDK/JavaFX versions, document platform prerequisites, and run build/launch checks on supported operating systems. |
