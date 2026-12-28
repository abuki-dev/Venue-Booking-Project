# Phase  Report: Forward and Reverse Engineering

**Project:** EVBMS, Event Venue Booking and Management System
**Tool:** Enterprise Architect 17.2 (trial), Java

## 1. Class diagram

Our diagram has 17 types: the User hierarchy (client, Manager, Admin, Staff), the booking classes (Booking, Venue, AddOn, payment, Refund), the work and record classes (Task, VenueIssue, Notification, ActivityLog, Report), PaymentGateway and BookingStatus. It uses inheritance, composition, aggregation, association and dependency.

![Class diagram](images/01_class_diagram.jpg)

## 2. Auto-generated code

We used Enterprise Architect's code generation. The methods were generated as empty stubs, for example in Booking:

```java
public double calculateTotal(){
	return 0;
}
```

![Generated code](images/02_generated_code.png)

Our first generation produced 10 files. We generated again and got 16. PaymentGateway was still missing, probably because it was drawn as a dataType instead of an interface.

## 3. Manual changes

We edited three classes:

| Class | Changes |
|---|---|
| User | Constructor, getters and setters, login, changePassword, updateProfile |
| Booking | Constructor, getters and setters, calculateTotal, overlaps, approve, reject, cancel |
| Venue | Constructor, getters and setters, checkAvailability, setPricePerDay, deactive |

We also added BookingStatus.java by hand, because our first generation did not produce it. For example, the new calculateTotal in Booking:

```java
public double calculateTotal(){
	long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
	totalAmount = days * m_Venue.getPricePerDay();
	return totalAmount;
}
```

![Manual changes](images/03_manual_changes.png)

## 4. Diagram after reverse engineering

We imported the code into Enterprise Architect. The diagram has all 17 types, and User, Booking and Venue now show the new constructors, getters and setters. Admin, Manager, Staff, ActivityLog, Report, PaymentGateway and BookingStatus were imported from files written by hand, because our first generation did not produce them and we had not yet generated again.

![After reverse engineering](images/04_after_reverse.png)

## 5. What we noticed

- Relationship fields such as m_Venue and m_Booking now appear inside the classes.
- Composition and aggregation came back as plain association lines.
- The dependencies to PaymentGateway and Report's link to Booking were not redrawn, so those two boxes stand alone.
- The layout had to be arranged again.
- Still to fix: generate PaymentGateway as an interface, and correct the names client, payment, verifypayment, deactive and bookingid.
