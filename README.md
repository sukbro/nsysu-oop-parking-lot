# Parking Lot Management System (NSYSU CSE391 OOP Final Project)

An object-oriented Parking Lot Management System developed in Java for the Object-Oriented Programming course (CSE391) at National Sun Yat-sen University (NSYSU).

## 1. Architecture & OOP Design Principles

The backend core consists of 15 classes designed around key Object-Oriented Programming principles and design patterns:

* **Abstraction & Inheritance**:
  * `Vehicle` (abstract base class) encapsulates common attributes (license plate, entry timestamp, `equals`/`hashCode` contract) and defines abstract methods for hourly rates and spot requirements.
  * `Car` ($40/hr, requires `REGULAR` spot) and `Motorcycle` ($20/hr, prefers `COMPACT` spot with fallback compatibility for `REGULAR` spots) extend `Vehicle` to implement polymorphic behavior.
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

## 2. Project Structure

```text
├── src/                    # Java backend domain classes and Swing GUI source files
├── docs/
│   ├── UML_backend.pdf     # Backend UML Class Diagram
│   └── UML_Frontend.pdf    # Frontend UML Class Diagram
├── run.bat                 # Windows launcher script
├── run.sh                  # macOS / Linux launcher script
└── README.md               # Project overview and build instructions
```

## 3. Running the Swing GUI

Requires JDK 17+.

* Windows: double-click `run.bat`
* macOS / Linux: `sh run.sh`

Or compile manually (the `-encoding UTF-8` flag is required, otherwise the Chinese UI text is garbled):

```text
javac -encoding UTF-8 -d out src/*.java
java -cp out ParkingApp
```

Use **Demo → Add Demo Vehicles** to load the same three vehicles as the console demo. The **English / 中文** button in the header switches the UI language.

Frontend design: MVC (`ParkingLotModel` is the model, the `*Panel` classes are views) with Observer for refresh and language switching (`I18n`); all UI strings live in `Text.java`; `PaymentForm` mirrors the backend `PaymentProcessor` polymorphism.
