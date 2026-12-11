# Deskperate

Deskperate is a JavaFX desktop demo for designing and pricing a custom standing desk. Select a material, size, and accessories, preview the layered design, and manage it in a persistent local cart.

## Features

- Oak or Walnut tabletop selection, with the same material price.
- Small, Medium, and Large desk sizes with live RM pricing.
- Headphone Hook, Single/Dual Monitor Arm, Cup Holder, Cable Tray, and PC Mount options.
- Layered 16:9 desk preview, including the combined triple-arm overlay.
- Responsive home and configurator pages with accessible JavaFX controls.
- Cart thumbnails, quantity controls, subtotal, and local persistence.
- Mock checkout for FPX, cards, e-wallets, and BNPL choices. **No payment provider is connected and no money is taken.**
- Clearly illustrative installment calculator; it is not a financing offer.

## Prices

| Item | Price (RM) |
|---|---:|
| Small desk | 1,200 |
| Medium desk | 1,500 |
| Large desk | 1,800 |
| Headphone Hook | 50 |
| Single Monitor Arm | 150 |
| Dual Monitor Arm | 250 |
| Cup Holder | 50 |
| Cable Tray | 80 |
| PC Mount | 200 |

Oak and Walnut are currently priced equally. Prices are demo catalog values.

## Architecture

The application uses a single JavaFX `Application` entry point and `SceneManager`. JavaFX views bind to a configurator view model; immutable configuration and cart models are priced by services. A classpath `ResourceLoader` centralizes image lookup. Cart metadata is stored as versioned JSON with preview PNG sidecars in `~/.deskperate/` (or the equivalent user's home directory).

```text
src/main/java/io/github/kedrick07/deskperate/
├── app/             Shared application state
├── config/          Non-secret local configuration
├── model/           Desk, cart, payment, and quote value types
├── navigation/      Single-scene view navigation
├── persistence/     JSON cart repository and snapshots
├── resource/        Classpath image loader
├── service/         Pricing, cart, mock payment, and financing
├── ui/              JavaFX views and shared controls
└── viewmodel/       Observable configurator state
```

## Requirements and running

- JDK 25 LTS
- Apache Maven 3.9+

Run tests and launch from a terminal:

```sh
mvn test
mvn javafx:run
```

In VS Code, run **Deskperate: Run** or **Deskperate: Test** from the Tasks menu. The Java extension should use a JDK 25 installation.

## Local configuration and payment safety

`application.local.properties.example` documents the local `payment.mode` setting. Copy it to `application.local.properties` to select `mock` or `sandbox` demo mode; the real file is ignored by Git. Both modes are simulations in this project. Provider credentials and API keys must never be committed or embedded in this desktop client. A future real integration would require a trusted backend and renewed provider/API verification.

The app's cart and preview images are local user data. They are not committed to the repository.

## Artwork

The cleaned homepage and configurator backgrounds are used by the app. Original versions are preserved under `src/main/resources/images/archive/backgrounds/`. The configurator preview background and desk/accessory overlays remain separate layered assets.
