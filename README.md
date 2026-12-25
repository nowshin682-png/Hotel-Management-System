# Haven Hotel Management System

A Java Swing desktop application for managing hotel customers, rooms, and bookings.

## Requirements
- JDK 17 or newer
- Visual Studio Code (Java Extension Pack recommended)

## Run in VS Code
1. Extract this project folder.
2. Open the `HotelManagementSystem_Project` folder in VS Code.
3. Open `HotelManagementSystem.java`.
4. Click the **Run** button above `main()`.

Or run from the VS Code terminal:

```bash
javac HotelManagementSystem.java
java HotelManagementSystem
```

## Features
- Dashboard with customer, room, available-room, and booking totals
- Customer CRUD and search
- Room CRUD, room categories, nightly prices, and availability
- Booking creation, editing, cancellation, date validation, and overlapping-booking checks
- JTable lists and sidebar navigation
- Automatic Java object serialization to `customers.dat`, `rooms.dat`, and `bookings.dat`

The `.dat` files are created in the application's working directory when records are saved.
