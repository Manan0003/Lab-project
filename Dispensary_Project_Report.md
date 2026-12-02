# UCS553: Enterprise Web Application
## Mini Project Report

---

# Thapar Campus Dispensary & Healthcare Management System

### Under the Guidance of:
**Dr. ABC, XYZ**  
Assistant Professor  
Thapar Institute of Engineering & Technology

---

### Submitted By:
| Roll Number | Name | Branch |
| :--- | :--- | :--- |
| *[Your Roll No]* | *[Your Name]* | Computer Engineering |
| *[Partner Roll No]* | *[Partner Name]* | Computer Engineering |
| *[Partner Roll No]* | *[Partner Name]* | Computer Engineering |

<br>

**Computer Science and Engineering Department**  
**Thapar Institute of Engineering & Technology, Patiala**  

*In Partial Fulfilment of the Requirements for the Degree of*  
*Bachelor of Engineering in Computer Engineering*  

**November 2026**

---

## Abstract

Campus medical centres often face challenges managing everyday student visits, scheduling doctor appointments, and keeping track of medicine inventory. In many universities, paper registers or disjointed record sheets are still used. This causes crowded waiting areas, lost medical histories, and slow medicine dispensing.

The **Thapar Campus Dispensary & Healthcare Management System** is a full-featured web application designed to streamline campus healthcare. Built with a Java backend and a responsive web frontend, the system provides dedicated portals for five distinct campus roles: Students, Doctors, Receptionists, Pharmacists, and Administrators. 

A central highlight of the system is its **intelligent slot-based queue**. Rather than relying on simple token numbers that make students wait aimlessly, booked appointments receive dedicated time slots, and walk-in patients are automatically assigned the best available 15-minute slot based on urgency and doctor availability. The system also introduces a 3-column front desk for receptionists, automated allergy alerts during doctor consultations, digital prescription forwarding, and real-time pharmacy stock deduction.

---

## Table of Contents

1. **Chapter 1: Introduction**
   - 1.1 Introduction to the Project
   - 1.2 Problem Statement
   - 1.3 Objectives of the Project
   - 1.4 Scope of the Project
2. **Chapter 2: System Design**
   - 2.1 System Architecture
   - 2.2 Use Case Diagram
   - 2.3 Class Diagram
   - 2.4 Activity Diagram
   - 2.5 Database Design / ER Diagram
   - 2.6 Module Description
3. **Chapter 3: Implementation**
   - 3.1 Technologies and Tools Used
   - 3.2 Project Structure / Package Structure
   - 3.3 Description of Classes and Interfaces
   - 3.4 Implementation of Major Modules
   - 3.5 Exception Handling
   - 3.6 Collection Framework Usage
   - 3.7 Database Connectivity & Persistence
   - 3.8 Important Code Snippets
4. **Chapter 4: Results and Screenshots**
   - 4.1 Main Application Screen
   - 4.2 Functional Screens
   - 4.3 Input and Output Demonstrations
   - 4.4 Error Handling Demonstrations
5. **References**

---

# Chapter 1: Introduction

### 1.1 Introduction to the Project
University campuses are self-contained communities with thousands of resident students, faculty members, and staff. Providing reliable, prompt healthcare on campus is a vital service. Students fall sick during busy academic terms, suffer sports injuries, or need emergency attention. 

The Thapar Campus Dispensary Management System is designed to digitize and connect the entire healthcare journey on campus. From the moment a student feels unwell and requests a consultation, to receptionist verification, doctor examination, digital prescription generation, and pharmacy medicine dispensing, all actions happen on a single unified platform.

The system is engineered as an enterprise web application using Java on the server side and modern web standards on the client side. It runs without heavy external application server containers by taking advantage of Java's built-in HTTP server, keeping it fast, resource-friendly, and portable.

### 1.2 Problem Statement
Manual dispensary management in colleges presents recurring practical bottlenecks:

1. **Unpredictable Waiting Times:** Students must physically stand in line at the clinic counter to take a token. When doctors are busy, students miss classes while waiting without knowing when their turn will come.
2. **Disconnected Communication:** Prescriptions written on paper slips often get misplaced by students or misread at the pharmacy desk.
3. **Lack of Allergy & History Safeguards:** In urgent situations, doctors may not know a student's prior drug allergies, which can lead to risky prescription errors.
4. **Inventory Stockout & Expiry:** Pharmacists manually tally stock in logbooks. Expired medicines or stockouts of essential fever and pain medicines are discovered only when a patient arrives.
5. **Missing Administrative Oversight:** Health administrators lack real-time visibility into campus disease outbreaks, daily footfall, and duty roster compliance.

### 1.3 Objectives of the Project
The main goals of this project are:

- **Create Role-Specific Portals:** Provide custom login interfaces and tailored dashboards for Students, Doctors, Receptionists, Pharmacists, and Administrators.
- **Implement a Smart Slot Queue:** Replace raw token counters with schedule-aware slot booking, giving booked appointments their chosen time and walk-in patients the earliest open 15-minute slot.
- **Support Custom ID & Password Creation:** Allow new students and staff to register with their university roll numbers, set passwords, and immediately access their portals.
- **Build a 3-Column Front Desk Workflow:** Help receptionists manage *Today's Schedule*, *Arrival Approval*, and *Completed Appointments* in real time.
- **Enable End-to-End Digital Prescriptions:** Allow doctors to prescribe medicines with auto-deduction from the pharmacy stock upon dispensing.
- **Ensure Reliable Local Persistence:** Use a lightweight, thread-safe JSON datastore so records persist across restarts without complex external database setups.

### 1.4 Scope of the Project
The application is designed specifically for college campus health centres, hostel clinics, and institutional dispensaries:

- **In Scope:**
  - Multi-portal web interface accessible on campus Wi-Fi, desktops, and mobile browsers.
  - Student appointment booking, walk-in token generation, and wait time tracking.
  - Front-desk patient verification and attendance check-in.
  - Doctor consultation interface with allergy warnings and prescription builder.
  - Pharmacy stock control, low-inventory notifications, and 1-click dispensing.
  - Administrative analytics on disease trends and user audit logs.
- **Out of Scope (Future Work):**
  - External SMS gateways (simulated in-app with notifications).
  - Direct integration with multi-hospital city insurance networks.

---

# Chapter 2: System Design

### 2.1 System Architecture
The application uses a **Three-Tier Layered Architecture**:

```mermaid
flowchart TD
    subgraph ClientLayer["Presentation Layer (Client Browser)"]
        UI1["Landing Hub (index.html)"]
        UI2["Auth & Register (login.html)"]
        UI3["Student Portal (student.html)"]
        UI4["Doctor Chamber (doctor.html)"]
        UI5["Reception Desk (receptionist.html)"]
        UI6["Pharmacy Desk (inventory.html)"]
        UI7["Admin Dashboard (admin.html)"]
    end

    subgraph ServiceLayer["Application / Backend Layer (Java 25)"]
        HTTPServer["Java Embedded HTTPServer (Port 8080)"]
        Router["REST Request Dispatcher & Static File Handler"]
        AuthHandler["AuthHandler & AuthService"]
        TokenHandler["TokenHandler & TokenService (Slot Engine)"]
        ApptHandler["AppointmentHandler & Service"]
        DocHandler["DoctorHandler & PatientService"]
        InvHandler["InventoryHandler & InventoryService"]
    end

    subgraph DataLayer["Persistence Layer"]
        DataStore["DataStore Repository (Thread-Safe Concurrent Maps)"]
        JSONStore[("JSON File Storage /data/*.json")]
    end

    ClientLayer <-->|HTTP REST / JSON / Async Fetch| HTTPServer
    HTTPServer --> Router
    Router --> AuthHandler & TokenHandler & ApptHandler & DocHandler & InvHandler
    AuthHandler & TokenHandler & ApptHandler & DocHandler & InvHandler --> DataStore
    DataStore <-->|Auto Sync on Write| JSONStore
```

1. **Presentation Layer:** Built with HTML5, CSS3, and JavaScript using responsive layouts. It interacts with the backend strictly via JSON REST APIs.
2. **Application / Business Logic Layer:** Java services handle authentication, slot calculations, triage priority checks, prescription lifecycle, and inventory deductions.
3. **Persistence Layer:** A thread-safe repository backed by JSON files (`data/`) ensures fast memory reads and persistent storage without database driver overhead.

---

### 2.2 Use Case Diagram

```mermaid
flowchart LR
    Student(["Student / Patient"])
    Doctor(["Medical Officer"])
    Receptionist(["Front-Desk Receptionist"])
    Pharmacist(["Pharmacist"])
    Admin(["Chief Administrator"])

    subgraph System["Thapar Dispensary Management System"]
        UC1["Register & Sign In"]
        UC2["Book Appointment (Select Slot)"]
        UC3["Request Walk-In Best Slot Token"]
        UC4["View Live Queue & Wait Time"]
        UC5["Verify Student & Approve Arrival"]
        UC6["Review Patient History & Allergies"]
        UC7["Conduct Consultation & Write E-Prescription"]
        UC8["Dispense Medicines & Deduct Stock"]
        UC9["Add Stock & Track Low Inventory"]
        UC10["View Health Trends & Audit Logs"]
    end

    Student --> UC1
    Student --> UC2
    Student --> UC3
    Student --> UC4

    Receptionist --> UC1
    Receptionist --> UC5
    Receptionist --> UC3

    Doctor --> UC1
    Doctor --> UC6
    Doctor --> UC7

    Pharmacist --> UC1
    Pharmacist --> UC8
    Pharmacist --> UC9

    Admin --> UC1
    Admin --> UC10
```

---

### 2.3 Class Diagram

```mermaid
classDiagram
    class User {
        +String id
        +String username
        +String password
        +String fullName
        +Role role
        +String phone
        +boolean isActive
    }

    class Student {
        +String rollNo
        +String department
        +int year
        +String bloodGroup
        +String allergies
        +String chronicConditions
    }

    class Doctor {
        +String id
        +String name
        +String specialization
        +String chamberNumber
        +boolean isOnDuty
        +int maxDailyPatients
    }

    class Token {
        +String id
        +int tokenNumber
        +String studentRollNo
        +String assignedSlotStart
        +String assignedSlotEnd
        +TokenStatus status
        +Priority priority
        +LocalDateTime createdAt
    }

    class Appointment {
        +String id
        +String studentRollNo
        +String doctorId
        +String preferredSlot
        +String status
        +String reason
    }

    class Prescription {
        +String id
        +String patientRollNo
        +String doctorId
        +String diagnosis
        +List~PrescribedItem~ items
        +String status
    }

    class Medicine {
        +String id
        +String name
        +String category
        +int currentStock
        +int minimumThreshold
        +String expiryDate
    }

    User <|-- Student
    Token "1" --> "1" Student : issued to
    Appointment "1" --> "1" Doctor : booked with
    Prescription "1" --> "1" Doctor : authored by
    Prescription "1" --> "1" Student : prescribed to
    Prescription o-- Medicine : dispenses
```

---

### 2.4 Activity Diagram (Student Consultation Lifecycle)

```mermaid
flowchart TD
    Start([Student Arrives / Opens Portal]) --> Decision1{Booked or Walk-in?}
    
    Decision1 -->|Booked Online| SlotSelect[Select Preferred Time Slot]
    Decision1 -->|Walk-in At Clinic| BestSlot[System Calculates Best Available 15-min Slot]
    
    SlotSelect --> IssueToken[Issue Token with Assigned Slot]
    BestSlot --> IssueToken
    
    IssueToken --> ArriveAtClinic[Student Arrives at Dispensary]
    ArriveAtClinic --> ReceptionCheckin[Receptionist Approves Arrival on Desk]
    
    ReceptionCheckin --> WaitQueue[Token moves to Active Doctor Waiting Queue]
    WaitQueue --> CallDoctor[Doctor Calls Student into Chamber]
    
    CallDoctor --> AllergyAlert{Allergy Flagged?}
    AllergyAlert -->|Yes| WarningBanner[Show Red Warning Banner on Doctor PC]
    AllergyAlert -->|No| SafeExam[Proceed with Examination]
    WarningBanner --> SafeExam
    
    SafeExam --> WriteRx[Doctor Submits Digital Prescription]
    WriteRx --> PharmacyQueue[Prescription Appears on Pharmacy Desk]
    
    PharmacyQueue --> Dispense[Pharmacist Verifies & Clicks Dispense]
    Dispense --> DeductStock[Medicine Inventory Auto-Deducted]
    DeductStock --> EndConsult([Student Receives Medicines - Visit Completed])
```

---

### 2.5 Database Design / ER Diagram

The data persistence uses structured JSON documents mapped to strongly-typed Java models:

```mermaid
erDiagram
    USERS ||--o| STUDENTS : "has profile"
    USERS ||--o| DOCTORS : "has profile"
    STUDENTS ||--o{ TOKENS : "receives"
    STUDENTS ||--o{ APPOINTMENTS : "books"
    DOCTORS ||--o{ APPOINTMENTS : "attends"
    STUDENTS ||--o{ PRESCRIPTIONS : "given"
    DOCTORS ||--o{ PRESCRIPTIONS : "authors"
    PRESCRIPTIONS ||--|{ PRESCRIBED_ITEMS : "contains"
    MEDICINES ||--o{ PRESCRIBED_ITEMS : "referenced in"
    MEDICINES ||--o{ DISPENSE_RECORDS : "deducted in"

    USERS {
        string id PK
        string username UK
        string password
        string fullName
        string role
        string phone
    }

    STUDENTS {
        string rollNo PK
        string name
        string department
        string bloodGroup
        string allergies
    }

    TOKENS {
        string id PK
        int tokenNumber
        string studentRollNo FK
        string assignedSlotStart
        string assignedSlotEnd
        string status
        string priority
    }

    MEDICINES {
        string id PK
        string name
        string category
        int currentStock
        int minimumThreshold
        string expiryDate
    }
```

---

### 2.6 Module Description

#### 1. Authentication & Role Gateway Module (`AuthHandler`, `AuthService`)
Handles secure registration and login for all five roles. It allows students to create credentials using their roll numbers and auto-generates linked healthcare records. Secure bearer tokens track sessions.

#### 2. Smart Slot-Based Queue Module (`TokenHandler`, `TokenService`)
Eliminates first-come-first-served confusion. When an appointment is pre-booked, it is locked to the student's preferred slot. When a walk-in patient arrives, the algorithm analyzes current doctor capacity and assigns the earliest open 15-minute window. It also prioritizes triage emergencies (e.g., severe asthma or trauma).

#### 3. Receptionist 3-Column Desk Module (`receptionist.html`)
Presents an organized, three-column operational board:
- **Column 1: Today's Schedule:** All upcoming booked slots for the day.
- **Column 2: Approval on Arrival:** Patients waiting in the clinic lobby for receptionist check-in.
- **Column 3: Completed Appointments:** Consultations finished during the current shift.

#### 4. Doctor Clinical Workstation Module (`DoctorHandler`, `doctor.html`)
Provides an electronic health record (EHR) workspace. When a patient is called, the doctor sees the student's department, vitals, chronic conditions, and vital drug allergy warnings before writing a digital prescription.

#### 5. Pharmacy & Stock Control Module (`InventoryHandler`, `InventoryService`)
Tracks medicine stocks, low-stock thresholds, and upcoming expiry dates. Dispensing a prescription automatically deducts items from inventory in real time.

#### 6. Administrative Analytics Module (`AdminHandler`, `admin.html`)
Displays hospital KPIs: total patient footfall, top diagnosed symptoms (viral fever, migraines, sports sprains), active duty rosters, and system security audit logs.

---

# Chapter 3: Implementation

### 3.1 Technologies and Tools Used
- **Backend Language:** Java (Java 25 LTS)
- **Web Server Engine:** `com.sun.net.httpserver.HttpServer` (Java Standard Library)
- **Frontend Technologies:** HTML5, CSS3, Vanilla JavaScript (ES6+ async/await, Fetch API)
- **Data Serialization:** Custom lightweight JSON parser and serializer (`JsonUtil.java`)
- **Persistence Storage:** Structured JSON files on local disk (`data/` directory)
- **Build Tools:** Bash automation scripts (`compile.sh`, `run.sh`) and standard `javac`
- **Development Environment:** Visual Studio Code, Git, macOS / POSIX Shell

### 3.2 Project Structure / Package Structure

```
Lab-project/
├── index.html                                <-- Root redirector page
├── compile.sh                                <-- Compilation script
├── run.sh                                    <-- Server launch script
├── pom.xml                                   <-- Project definition file
├── data/                                     <-- JSON Database storage
│   ├── users.json
│   ├── students.json
│   ├── doctors.json
│   ├── tokens.json
│   ├── appointments.json
│   ├── prescriptions.json
│   └── medicines.json
└── src/main/
    ├── java/com/college/dispensary/
    │   ├── Main.java                         <-- HTTP Server entry point
    │   ├── config/AppConfig.java             <-- System constants & configs
    │   ├── model/                            <-- Domain entity POJOs
    │   │   ├── User.java, Student.java, Doctor.java
    │   │   ├── Token.java, Appointment.java
    │   │   └── Medicine.java, Prescription.java
    │   ├── repository/DataStore.java         <-- In-memory thread-safe storage
    │   ├── service/                          <-- Business logic
    │   │   ├── AuthService.java
    │   │   ├── TokenService.java             <-- Slot scheduling algorithm
    │   │   ├── AppointmentService.java
    │   │   └── InventoryService.java
    │   ├── handler/                          <-- HTTP REST Controllers
    │   │   ├── AuthHandler.java
    │   │   ├── TokenHandler.java
    │   │   ├── StaticFileHandler.java
    │   │   └── DoctorHandler.java
    │   └── util/JsonUtil.java, HttpUtil.java
    └── resources/web/                        <-- Frontend Web Application
        ├── index.html                        <-- Main landing page
        ├── login.html                        <-- Role portal login & registration
        ├── student.html                      <-- Student appointment & queue board
        ├── receptionist.html                 <-- 3-column front desk
        ├── doctor.html                       <-- Clinical workstation
        ├── inventory.html                    <-- Pharmacy stock management
        ├── admin.html                        <-- Administrative analytics
        ├── css/style.css                     <-- Unified UI styles
        └── images/                           <-- Campus & official brand images
```

### 3.3 Description of Classes and Interfaces

1. **`Main.java`**: Configures the HTTP server on port 8080, registers REST routes (`/api/auth`, `/api/tokens`, `/api/appointments`, `/api/inventory`), and binds static file delivery.
2. **`TokenService.java`**: Implements the slot-based scheduling logic. It contains methods to calculate the next open 15-minute slot and sort active queues chronologically.
3. **`DataStore.java`**: Manages entity storage in thread-safe `ConcurrentHashMap` collections and handles disk persistence to the `data/` folder.
4. **`AuthHandler.java`**: Handles `/api/auth/login` and `/api/auth/register` endpoints, checking credentials and returning auth tokens.
5. **`StaticFileHandler.java`**: Serves HTML, CSS, JavaScript, and image files directly with correct MIME types (`text/html`, `image/jpeg`, `image/webp`).

### 3.4 Implementation of Major Modules

#### Slot-Based Allocation Algorithm
Rather than assigning a flat integer token number, the system groups daily consultations into 15-minute time windows (e.g., 09:00 - 09:15, 09:15 - 09:30):

1. **For Booked Appointments:** When a student chooses a preferred time slot online, the system validates doctor availability and confirms that exact window.
2. **For Walk-In Patients:** When a walk-in student arrives at the clinic, the method `calculateBestAvailableSlot()` inspects all active tokens for the day, finds the first slot that has not exceeded doctor capacity, and assigns it automatically.
3. **Chronological Sorting:** The queue comparator sorts tokens first by triage priority (Emergency > Urgent > Normal), and second by slot start time rather than arrival time.

### 3.5 Exception Handling
The server wraps all network and JSON parsing logic in structured `try-catch` blocks:
- **`HttpUtil.sendError(exchange, statusCode, message)`**: Ensures any invalid request returns a clean JSON error response (such as HTTP 400 Bad Request or HTTP 404 Not Found) instead of dropping the connection.
- **Malformed JSON Handling**: If a client sends an incomplete payload, the parser catches the error gracefully and warns the client without crashing the server.
- **Thread Safety**: Read and write operations to the storage collections use concurrent data structures to prevent `ConcurrentModificationException` when multiple students book tokens simultaneously.

### 3.6 Collection Framework Usage
The Java Collections Framework is used throughout the backend:
- **`ConcurrentHashMap<String, T>`**: Used in `DataStore.java` to store users, tokens, medicines, and appointments with lock-free concurrent reads.
- **`ArrayList<T>`**: Used to filter and return slices of records (such as all appointments belonging to a specific doctor or date).
- **`Collections.sort()` with Custom Comparators**: Used in `TokenService.java` to sort the queue chronologically by slot time and triage priority.

### 3.7 Database Connectivity & Persistence
To keep the application self-contained for evaluation and lab execution, persistence is handled by a file-based engine. Every write operation updates the in-memory `ConcurrentHashMap` and immediately writes to the corresponding file in the `data/` directory using standard Java File I/O (`Files.writeString`). When the application restarts, `DataStore.loadAllData()` rehydrates the in-memory state from disk.

### 3.8 Important Code Snippets

#### 1. Best Available Slot Calculation (`TokenService.java`)
```java
public String[] calculateBestAvailableSlot() {
    LocalTime now = LocalTime.now();
    int minute = now.getMinute();
    // Round up to the next clean 15-minute interval
    int nextBlockMinute = ((minute / 15) + 1) * 15;
    LocalTime candidate = now.withMinute(0).withSecond(0).plusMinutes(nextBlockMinute);

    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("hh:mm a");
    LocalTime endOfDay = LocalTime.of(17, 0); // 05:00 PM closing

    while (candidate.isBefore(endOfDay)) {
        String slotStart = candidate.format(fmt);
        String slotEnd = candidate.plusMinutes(15).format(fmt);

        long countInSlot = dataStore.getAllTokens().stream()
            .filter(t -> slotStart.equalsIgnoreCase(t.getAssignedSlotStart()))
            .filter(t -> t.getStatus() != TokenStatus.COMPLETED && t.getStatus() != TokenStatus.CANCELLED)
            .count();

        // Max 2 patients per 15-minute slot across on-duty doctors
        if (countInSlot < 2) {
            return new String[]{ slotStart, slotEnd };
        }
        candidate = candidate.plusMinutes(15);
    }
    return new String[]{ "04:45 PM", "05:00 PM" };
}
```

#### 2. Chronological Queue Ordering (`TokenService.java`)
```java
public int compareTokensBySlotAndTime(Token t1, Token t2) {
    // 1. Triage priority comes first (EMERGENCY > URGENT > NORMAL)
    int p1 = getPriorityWeight(t1.getPriority());
    int p2 = getPriorityWeight(t2.getPriority());
    if (p1 != p2) return Integer.compare(p2, p1);

    // 2. Chronological slot start time order
    if (t1.getAssignedSlotStart() != null && t2.getAssignedSlotStart() != null) {
        int slotComp = t1.getAssignedSlotStart().compareToIgnoreCase(t2.getAssignedSlotStart());
        if (slotComp != 0) return slotComp;
    }

    // 3. Fallback to arrival timestamp
    return t1.getCreatedAt().compareTo(t2.getCreatedAt());
}
```

---

# Chapter 4: Results and Screenshots

### 4.1 Main Application Screen
The main landing page (`index.html`) introduces the Thapar Institute Dispensary portal:
- **Header & Branding:** Displays the official Thapar Institute red logo and university title.
- **Hero Banner:** Features an architectural background image of the Thapar campus with an emergency contact strip showing ambulance dispatch details (`XXXXXXXXXX`).
- **Portal Selection Cards:** Five interactive cards allowing direct access to the Student, Doctor, Pharmacy, Reception, and Administrator portals.

### 4.2 Functional Screens
1. **Login & Registration Portal (`login.html`):** Role selector tabs allow users to sign in or register new student roll numbers with custom passwords.
2. **Student Healthcare Dashboard (`student.html`):** Displays the student's assigned slot, estimated doctor wait time, real-time queue status, and past digital prescriptions.
3. **Receptionist Front Desk (`receptionist.html`):** Divided into three clear columns:
   - *Today's Schedule:* Lists all pre-booked student slots.
   - *Approval on Arrival:* Enables 1-click check-in when a student walks into the dispensary.
   - *Today's Completed Appointments:* Displays all finished consultations for the day.
4. **Doctor Consultation Workstation (`doctor.html`):** Shows the live OPD queue, highlights patient drug allergies in bold red banners, and provides a multi-medicine digital prescription builder.
5. **Medicine Inventory & Dispensing Desk (`inventory.html`):** Displays live medicine stock, highlights expiring batches, and features 1-click dispensing with instant inventory deduction.
6. **Administrator KPI Dashboard (`admin.html`):** Visualizes campus footfall trends, top diagnosed conditions, on-duty doctor rosters, and complete system audit logs.

### 4.3 Input and Output Demonstrations

| Action / Test Case | Input Provided | Expected Output | Actual Result |
| :--- | :--- | :--- | :--- |
| **New Student Registration** | Roll: `102103999`, Name: `Simran Kaur`, Password: `password123`, Dept: `COE` | User account created and session token issued | Pass (Navigates to Student Portal) |
| **Walk-in Token Request** | Symptoms: `Fever & chills`, Priority: `Normal` | Assigns next open 15-min slot (e.g. `10:15 AM - 10:30 AM`) | Pass (Slot displayed on dashboard) |
| **Receptionist Arrival Check-in** | Click "Approve Arrival" on waiting token | Status changes from `WAITING_ARRIVAL` to `IN_QUEUE` | Pass (Token moves to Doctor's active list) |
| **Prescription Medicine Dispensing** | Doctor prescribes 10 tablets of Paracetamol; Pharmacist clicks "Dispense" | Medicine stock decreases (e.g., 200 $\rightarrow$ 190) and record logged | Pass (Inventory updated immediately) |

### 4.4 Error Handling Demonstrations
- **Duplicate User Registration:** Submitting an already-registered roll number returns a clear toast message: *"Username already exists. Please choose a different ID."*
- **Empty Symptom Submission:** Attempting to book a token without entering symptoms flags the field with HTML5 form validation.
- **Non-existent API Routes:** Requesting an unmapped URL returns a structured 404 error with a clean JSON payload rather than an unhandled server crash.

---

# References

1. **Oracle Java Documentation:** Standard Java SE 25 API Specification for `com.sun.net.httpserver.HttpServer` and Java Collections Framework (`https://docs.oracle.com/en/java/`).
2. **MDN Web Docs:** Modern HTML5, Responsive CSS Grid, and JavaScript Fetch API (`https://developer.mozilla.org/`).
3. **Enterprise Application Architecture:** Fowler, Martin. *Patterns of Enterprise Application Architecture*, Addison-Wesley Professional.
4. **Clean Code & Object-Oriented Design:** Martin, Robert C. *Clean Code: A Handbook of Agile Software Craftsmanship*, Prentice Hall.
5. **Thapar Institute Official Portal:** Course curriculum guidelines for UCS553: Enterprise Web Applications, Department of Computer Science and Engineering, Thapar Institute of Engineering & Technology, Patiala.
