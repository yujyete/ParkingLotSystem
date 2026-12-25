# Parking Lot Management System

A Java Swing desktop app that simulates a 5-floor, 105-spot parking lot: vehicle entry and exit, billing, fines and reports. Built as a university group project.

![Admin panel](docs/admin.png)

## Features

- **Entry:** finds spots that suit the vehicle type, handicapped card holders and VIPs, then issues a ticket
- **Exit:** calculates the bill (hours rounded up), adds unpaid fines, and takes cash or card (simulated)
- **Admin:** shows live occupancy, revenue, parked vehicles and unpaid fines
- **Fines:** covers stays over 24 hours and non-VIPs in reserved spots, with three overstay schemes
- **Time simulation:** skips the clock forward to test overstays
- **Saved state:** saves data on exit and reloads it on the next run

![Vehicle entry](docs/entry.png)

## Pricing

| Spot | Rate per hour | Who can park |
|---|---|---|
| Compact | RM 2 | Motorcycles, cars |
| Regular | RM 5 | Cars, SUVs |
| Handicapped | Free | Handicapped card holders |
| Reserved | RM 10 | VIPs (others are fined RM 50) |

Handicapped card holders get RM 2 per hour off in other spots.

## Design patterns

- **Strategy:** `FineStrategy` has fixed, hourly and progressive versions, so the scheme can be switched while the app is running.
- **Observer:** the admin and report panels implement `ParkingObserver` and refresh when the lot changes.

## Run it

You need JDK 10 or later. There are no other dependencies.

**Windows**

```
.\compile.bat
.\run.bat
```

**macOS / Linux**

```
./compile.sh
./run.sh
```

## Structure

```
java_files/main/java/com/parking/
  model/      vehicles, spots, tickets, bills, fines
  pattern/    Strategy and Observer code
  service/    parking and payment logic
  database/   saving and loading
  ui/         Swing panels
```
