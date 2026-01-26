# Meeting Room Reservation System

Internship Interview Task – Backend Demo  
Task Assigned: 2026-01-12  
Submission Date: 2026-01-23

This project implements a Meeting Room Reservation System based on the requirements provided in the interview task PDF. The focus of this task is backend design, database modeling, and business logic implementation using Spring Boot and PostgreSQL. A minimal React frontend is included only to demonstrate and validate the backend functionality.

---

## 1. Technology Stack

Backend:
- Java 17
- Spring Boot
- Spring Data JPA (Hibernate)
- PostgreSQL
- Maven
- Docker & Docker Compose

Frontend (for demonstration only):
- React
- Ant Design
- Axios

---

## 2. System Overview

The system allows users to reserve meeting rooms with the following capabilities:
- Create reservations for a specific room and time range
- Prevent overlapping reservations for the same room
- Approve, reject, or cancel reservations
- View daily schedules sorted by time
- View monthly reservation statistics by status

The backend strictly enforces business rules and data consistency. The frontend is used only to visualize and test backend behavior.

---

## 3. Database Design

The system consists of three core entities:

### Room
- id
- name
- capacity
- location
- createdAt

### User
- id
- username
- email
- jobNumber
- phone
- role
- createdAt

### Reservation
- id
- room (foreign key)
- user (foreign key)
- startTime
- endTime
- status (processing, approved, rejected, cancelled)
- participantGroups
- meetingPurpose
- attendeeCount
- cancelReason
- cancelRemarks
- cancelledAt
- createdAt

All relationships are implemented using proper JPA mappings and foreign key constraints.

---

## 4. Business Logic Implementation

### Reservation Creation
- New reservations are created with status `processing`
- A room cannot be reserved if the requested time overlaps with an existing reservation

### Status Workflow
- processing → approved
- processing → rejected
- approved → cancelled

### Cancellation Rules
- Cancellation requires a reason
- Optional remarks can be added
- Cancellation time is recorded

---

## 5. Implemented API Endpoints

- POST /api/reservations  
  Create a new reservation

- GET /api/reservations  
  Get reservation overview list

- PATCH /api/reservations/{id}/status  
  Approve or reject a reservation

- POST /api/reservations/{id}/cancel  
  Cancel a reservation with reason

- GET /api/schedule/daily?date=YYYY-MM-DD  
  Get daily schedule (approved reservations only)

- GET /api/stats/monthly?month=YYYY-MM  
  Get monthly reservation statistics by status

---

## 6. Daily Schedule

- Displays only approved reservations
- Sorted by time
- Grouped by selected date
- Matches the task requirement for daily schedule view

---

## 7. Monthly Statistics

The system provides:
- Total reservations
- Approved count
- Processing count
- Rejected count
- Cancelled count

Statistics are visualized in the dashboard and monthly statistics view.

---

## 8. Docker Setup

The backend and database can be started using Docker Compose:

docker-compose up --build

- Backend runs on http://localhost:8080
- PostgreSQL runs inside Docker
- Fake users and rooms are auto-seeded on startup

---

## 9. Testing

- All APIs were tested using Postman
- Edge cases covered:
  - Overlapping reservations
  - Status transitions
  - Cancellation handling
  - Statistics accuracy

---

## 10. Notes for Reviewer

- Backend logic is implemented at the service layer
- Database constraints and validations prevent invalid reservations
- Code is modular, readable, and production-ready
- Frontend is included only for demonstration and verification

---

## 11. Author

Gaby (Amudhavan M)  
Master’s Student – Informatics  
Yuan Ze Univeristy

<img width="1920" height="947" alt="Dashboard" src="https://github.com/user-attachments/assets/ebad4021-2534-4105-aa86-9ae87b50fad3" />
<img width="1920" height="911" alt="reservation" src="https://github.com/user-attachments/assets/f96e7ea4-c4bb-49b9-a27d-3184dd22e3b5" />
<img width="1920" height="911" alt="create reservation" src="https://github.com/user-attachments/assets/5adb4b00-8921-4693-8057-f9ce8d9d0c6e" />
<img width="1920" height="911" alt="Reservation created" src="https://github.com/user-attachments/assets/b0ddf875-b036-4d51-8cfe-0e910b53c11d" />
<img width="1920" height="911" alt="cancel" src="https://github.com/user-attachments/assets/8e863ae3-81db-46f2-9da2-12d6332d65d7" />
<img width="1920" height="911" alt="cancelled" src="https://github.com/user-attachments/assets/7345c45e-1308-48ce-ba0b-19dab656ebe3" />
<img width="1920" height="1135" alt="Daily Schedule" src="https://github.com/user-attachments/assets/583e8479-0a32-4e16-baff-798c79c096a5" />
<img width="1920" height="911" alt="statistics" src="https://github.com/user-attachments/assets/e0077314-ee74-4ddc-85db-8094b77cbeaf" />
