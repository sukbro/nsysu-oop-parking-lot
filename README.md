# Parking Lot Management System (NSYSU CSE391 OOP Final Project)

An object-oriented Parking Lot Management System developed in Java for the Object-Oriented Programming course (CSE391) at National Sun Yat-sen University (NSYSU). It manages parking spaces and vehicles, assigns available spots, tracks entry and exit times, and calculates parking fees based on duration.

The project is split into two strictly separated layers: a **backend engine** (15 classes) that holds every business rule and has no dependency on Swing, and a **Swing GUI frontend** (15 classes) that only talks to the backend through its public API.

## 1. Features

* **Vehicle entry** — park a `Car` or `Motorcycle`; the system assigns a spot automatically and issues a ticket (`TKT-0001`, `TKT-0002`, …).
* **Multi-floor lot** — 2 floors, each with 4 compact and 6 regular spots (20 spots in total), shown as a live parking map. Clicking an occupied spot jumps straight to its checkout.
* **Exit & payment** — fees are billed per started hour, with a minimum of 1 hour: `max(1, ⌈minutes / 60⌉) × hourly rate`. Pay by cash (change is calculated) or credit card.
* **Error handling** — full lot, invalid ticket, and duplicate vehicle are reported with error codes `1001`–`1003` instead of crashing the app.
* **Save / Load** — the whole lot state can be saved to and restored from a file via the **File** menu.
* **Bilingual UI** — switch between Chinese and English at runtime. The activity log is re-rendered in the new language too.

## 2. Architecture & OOP Design Principles

### Backend (15 classes)

* **Abstraction & Inheritance**:
  * `Vehicle` (abstract base class) encapsulates common attributes (license plate, entry timestamp, `equals`/`hashCode` contract) and defines abstract methods for hourly rates and spot requirements.
  * `Car` (NT\$40/hr, requires `REGULAR` spot) and `Motorcycle` (NT\$20/hr, prefers `COMPACT` spot with fallback compatibility for `REGULAR` spots) extend `Vehicle` to implement polymorphic behavior.
* **Strategy Pattern**:
  * `PaymentProcessor` defines a unified payment contract implemented by `CashPayment` (cash tendered and change calculation) and `CreditCardPayment` (card number validation and last-4-digit masking).
* **Composition, Aggregation & Facade Pattern**:
  * `ParkingLot` acts as a Facade coordinating multi-floor allocation, entry/exit workflows, and read-only collection views for the UI layer.
  * `ParkingFloor` owns the lifecycle of its `ParkingSpot` instances via composition (`F{floor}-C{num}` / `F{floor}-R{num}`).
  * `ParkingSpot` and `ParkingTicket` maintain aggregation relationships with active `Vehicle` instances.
* **Custom Exception Handling**:
  * Checked exceptions `ParkingFullException` (Code `1001`), `InvalidTicketException` (Code `1002`), and `DuplicateVehicleException` (Code `1003`) enforce domain constraints during entry and exit operations.
* **Persistence**:
  * `ParkingLotStorage` handles state serialization and deserialization, automatically synchronizing `ParkingTicket` sequence counters upon restoration.

### Frontend (Swing GUI, 15 classes)

* **MVC + Observer**: `ParkingLotModel` wraps the backend `ParkingLot` and notifies every registered view (`ParkingLotModel.Listener`) when the lot changes. Views never write to `ParkingLot` directly.
* **Views**: `MainFrame` (menu bar, tabs, activity log), `EntryPanel`, `ExitPanel`, and `ParkingMapPanel` with one `SpotTile` per spot.
* **Polymorphic payment forms**: the abstract `PaymentForm` is extended by `CashPaymentForm` and `CardPaymentForm`; each builds its matching backend `PaymentProcessor`, mirroring the backend's payment polymorphism.
* **`VehicleKind` enum**: each constant overrides `create()`, so the UI never needs an `if/else` to choose which `Vehicle` subclass to instantiate.
* **Internationalization**: `I18n` and the `Text` enum keep every UI string in both Chinese and English.
* **Helpers**: `ErrorDialogs` turns backend exceptions into friendly messages, `Theme` keeps the shared colors and fonts, and `ParkingApp` is the entry point.

## 3. Project Structure

```text
├── src/                                                        # Java backend domain classes and Swing GUI source files (30 files)
├── docs/
│   ├── Group1 Parking Lot OOP Report(full).pdf                 # Final Project Report (full version)
│   ├── Group1 Parking Lot OOP Report (extract).pdf             # Project Report Extract (13-page short version)
│   ├── Parking Lot Management System — OOP Final Presentation.pptx # Final Presentation Slides
│   ├── UML_backend.pdf                                         # Backend UML Class Diagram
│   └── UML_Frontend.pdf                                        # Frontend UML Class Diagram
├── run.bat                                                     # Windows launcher script
├── run.sh                                                      # macOS / Linux launcher script
└── README.md                                                   # Project overview and build instructions
```

## 4. How to Run

Requires **JDK 17+**.

* **Windows:** double-click `run.bat`
* **macOS / Linux:** run `sh run.sh`

Or compile manually (the `-encoding UTF-8` flag is required, otherwise the Chinese UI text is garbled):

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out ParkingApp
```

Quick start:

1. The UI starts in **Chinese**. Click the **English** button in the header to switch to English (click **中文** to switch back).
2. Use **Demo → Add Demo Vehicles** (**展示 → 加入示範車輛**) to load three sample vehicles.
3. Park a vehicle in the **Entry** tab, then check it out and pay in the **Exit & Pay** tab. The **Simulated entry time** option lets a vehicle "arrive" a few hours earlier, so a fee shows up right away.
4. Use **File → Save Lot… / Load Lot…** to save or restore the lot.

## 5. Documents

> ⚠️ **The Final Project Report PDF must be downloaded and opened locally** (Adobe Acrobat, Edge, Chrome, Preview, etc.). It contains **clickable links / jump-to-section navigation**, which does **not** work in GitHub's online preview.

| Document | Link |
|---|---|
| **Final Project Report Full (PDF)** — clickable navigation, download required | [⬇️ Download](https://github.com/sukbro/nsysu-oop-parking-lot/raw/main/docs/Group1%20Parking%20Lot%20OOP%20Report%28full%29.pdf) |
| Project Report Extract (PDF, 13 pages) | [View](docs/Group1%20Parking%20Lot%20OOP%20Report%20%28extract%29.pdf) |
| Backend UML Class Diagram (PDF) | [View](docs/UML_backend.pdf) |
| Frontend UML Class Diagram (PDF) | [View](docs/UML_Frontend.pdf) |
| Final Presentation Slides (PPTX) | [⬇️ Download](https://github.com/sukbro/nsysu-oop-parking-lot/raw/main/docs/Parking%20Lot%20Management%20System%20%E2%80%94%20OOP%20Final%20Presentation.pptx) |

## 6. Team (Group 1)

| Name | Contributions |
|---|---|
| 吳承翰 | Back-end UML Diagramming, Back-end Development, Core Report Writing & Integration (Back-end), Oral Presentation, Slide Preparation |
| 保賢哲 | Front-end UML Diagramming, Core Report Writing & Integration (Front-end), Oral Presentation, Slide Preparation |
| 許庭耀 | Front-end Development, Minor Back-end Modifications, Minor Report Revisions, Oral Presentation, Slide Preparation |
| 陳兆豪 | Minor Report Revisions, Oral Presentation, Slide Preparation |
| 李淳仕 | Minor Report Revisions, Oral Presentation, Slide Preparation |
| 劉允謙 | Minor Report Revisions, Oral Presentation, Slide Preparation |
