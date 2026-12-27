# 🏨 Hotel Room Booking System

A Java-based web application built using **Hibernate ORM**, **Maven**, and a layered architecture (`entity`, `dao`, `service`, `util`) for managing hotel rooms, guests, amenities, and bookings.

## 🚀 Features
- **Room & Amenity Management:** Browse available rooms and check room details and amenities.
- **Guest Booking & Validation:** Book rooms with input validation (including phone number and Aadhaar validation) and duplicate-booking prevention.
- **Role-Based Access Control:** 
  - **Admin:** Full access to manage rooms, modify/cancel bookings, and update credentials.
  - **User:** Browse rooms and make bookings.
- **Web Interface:** Integrated lightweight web server (`HotelWebServer`) with a browser-based UI (`index.html`).

## 🛠️ Tech Stack
- **Language:** Java
- **ORM / Persistence:** Hibernate (HQL & Entity Mappings)
- **Build Tool:** Maven (`pom.xml`)
- **Frontend:** HTML, CSS, JavaScript
- **IDE:** Eclipse IDE

## 📁 Project Structure
```text
hibernateHotelBooking/
├── src/main/java/com/anudip/hotel/
│   ├── App.java
│   ├── HotelWebServer.java
│   ├── dao/          # Data Access Layer (HotelDAO, HotelDAOImpl)
│   ├── entity/       # Entity classes (Room, Guest, Booking, IDProof, Amenity)
│   ├── service/      # Business logic layer
│   └── util/         # Hibernate configuration & utility helpers
└── pom.xml           # Maven dependencies
