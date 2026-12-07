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
├── src/                                                        # Java backend domain classes and Swing GUI source files
├── docs/
│   ├── Group1 Parking Lot OOP Report.pdf                       # Final Project Report
│   ├── Group1 Parking Lot OOP Report (extract).pdf             # Project Report Extract
│   ├── Parking Lot Management System - OOP Final Presentation.pptx # Final Presentation Slides
│   ├── UML_backend.pdf                                         # Backend UML Class Diagram
│   └── UML_Frontend.pdf                                        # Frontend UML Class Diagram
├── run.bat                                                     # Windows launcher script
├── run.sh                                                      # macOS / Linux launcher script
└── README.md                                                   # Project overview and build instructions
