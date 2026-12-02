# Slide Deck: Thapar Campus Dispensary & Healthcare Management System
**Course:** UCS553: Enterprise Web Application  
**Institution:** Thapar Institute of Engineering & Technology, Patiala  

---

## Slide 1: Title Slide
### Campus Dispensary & Healthcare Management System
**Integrated Digital Health Platform with Slot-Based Queuing & Electronic Medical Records**

- **Course:** UCS553: Enterprise Web Application
- **Guided by:** Dr. ABC, XYZ (Assistant Professor)
- **Department:** Computer Science & Engineering Department, TIET Patiala
- **Team Members:** Student 1, Student 2, Student 3 (B.E. Computer Engineering)
- **Session:** November 2026

---

## Slide 2: Problem Statement
### Practical Issues with the Traditional Campus Dispensary

1. **Chaotic Waiting Lines:** Students wait in physical queues without knowing when a doctor will be available, leading to missed academic classes.
2. **Lost & Misread Paper Slips:** Prescriptions written on slips are easily misplaced by students or misread at the pharmacy desk.
3. **Drug Allergy Blindspots:** Doctors lack immediate digital access to past medical history and critical drug allergies during rapid consultations.
4. **Inventory Disconnect:** Medicines are recorded in physical paper registers, leading to unexpected stockouts or expired medicine batches.
5. **Lack of Administrative Visibility:** Health superintendents have no live data on campus seasonal sickness patterns or daily footfall.

---

## Slide 3: System Architecture
### Lightweight 3-Tier Enterprise Design

- **1. Client Presentation Tier:**
  - Modern HTML5 semantic structure & responsive CSS3 styling
  - Official Thapar crimson branding & campus architectural imagery
  - Asynchronous Vanilla JavaScript (ES6+ `fetch()` and `async/await`)
  - Fast, zero-dependency client load
- **2. Application Service Tier:**
  - Containerless Java 25 built-in `HttpServer` listening on port 8080
  - Modular REST API handlers (`AuthHandler`, `TokenHandler`, `DoctorHandler`, `InventoryHandler`)
  - Business logic services for slot generation, triage prioritization, and allergy safeguards
- **3. Persistence & Data Tier:**
  - In-memory `ConcurrentHashMap` caches for lightning-fast reads
  - Disk-backed JSON files (`data/*.json`) synchronized on every change
  - Automatic state recovery upon server restart

---

## Slide 4: Complete Patient Workflow
### End-to-End Consultation Lifecycle

1. **Step 1: Slot Allocation**
   - Booked online: Student chooses preferred 15-minute time window.
   - Walk-in at clinic: System calculates and assigns the earliest open 15-minute slot.
2. **Step 2: Receptionist Check-in**
   - Student arrives at the dispensary.
   - Receptionist verifies student details and clicks *Approve Arrival* on the desk.
3. **Step 3: Clinical Consultation**
   - Doctor calls the student from the live OPD queue.
   - Doctor screen displays vitals, conditions, and prominent red **Allergy Alerts**.
4. **Step 4: Digital E-Prescription**
   - Doctor enters diagnosis and selects medicine dosages.
   - Prescription transmits digitally to the pharmacy workstation.
5. **Step 5: Pharmacy Dispensing**
   - Pharmacist verifies and clicks *Dispense*.
   - System automatically deducts item quantities from live stock.

---

## Slide 5: The Smart Slot Queue Algorithm
### Why 15-Minute Slot Blocks Replace Raw Token Numbers

- **The Problem with Raw Tokens:**
  - A student with Token #15 has no idea if their turn is in 10 minutes or 2 hours.
  - Students crowd waiting halls instead of attending lectures.
- **The 15-Minute Slot Solution:**
  - Dispensary hours are divided into clean 15-minute blocks (e.g., 09:00 - 09:15, 09:15 - 09:30).
  - Walk-in patients receive dynamic placement into the next available block with doctor capacity (< 2 patients/slot).
  - Queue comparator sorts by **Triage Priority** (Emergency > Urgent > Normal) first, then by **Slot Start Time**.

---

## Slide 6: 5 Specialized Role Portals
### Tailored Workspaces for Every Campus Stakeholder

- **1. Student Portal (`student.html`):**
  - Book preferred appointment slot, track live wait time, view digital prescription history.
- **2. Reception Desk (`receptionist.html`):**
  - 3-Column Desk: *Today's Schedule* $\rightarrow$ *Approval on Arrival* $\rightarrow$ *Today's Completed Appointments*.
- **3. Doctor Chamber (`doctor.html`):**
  - OPD queue, past medical history, drug allergy safety banners, digital prescription builder.
- **4. Pharmacy Desk (`inventory.html`):**
  - Live stock tracking, batch expiry indicators, and 1-click dispensing with auto-deduction.
- **5. Administrator Dashboard (`admin.html`):**
  - Campus sickness trends, doctor duty rosters, and complete system audit logs.

---

## Slide 7: Actual Development Timeline
### 8-Week Iterative Development Plan

| Week | Milestone Accomplished | Deliverables & Implementation | Status |
| :--- | :--- | :--- | :--- |
| **Week 1-2** | Requirements & System Architecture | Surveyed campus clinic; defined 3-tier layout, schemas, and UML diagrams. | Completed |
| **Week 3-4** | Core Backend & Data Persistence | Java HttpServer setup, REST routing, and thread-safe JSON datastore. | Completed |
| **Week 5** | Smart Queue & Triage Logic | 15-minute slot generator, `calculateBestAvailableSlot()`, custom comparator. | Completed |
| **Week 6** | Frontend Portals & 3-Column Desk | Student, Doctor, Receptionist 3-column, Pharmacy, and Admin portals. | Completed |
| **Week 7** | Clinical Integration & Stock Sync | Drug allergy banners, digital prescriptions, and 1-click stock deduction. | Completed |
| **Week 8** | Lab Testing, UI Polish & Report | TIET branding, relative path conversion, test runs, and final report. | Completed |

---

## Slide 8: Challenges Faced & Engineering Solutions

1. **Challenge 1: Queue Sorting Conflict with Pre-Booked Slots**
   - *Problem:* Default timestamp sorting mixed up booked slots and walk-in arrivals.
   - *Solution:* Implemented `compareTokensBySlotAndTime()` which prioritizes medical triage severity first, followed chronologically by slot start time.
2. **Challenge 2: Asset Loading on Local Machines**
   - *Problem:* Absolute links (`/css/style.css`) worked on the HTTP server but broke when evaluating HTML files locally or in VS Code.
   - *Solution:* Standardized all resources to relative paths and introduced a root `index.html` redirector.
3. **Challenge 3: Multi-User Concurrent Booking**
   - *Problem:* Simultaneous walk-in requests risked over-allocating doctor slot capacity.
   - *Solution:* Used thread-safe `ConcurrentHashMap` and synchronized slot validation blocks.
4. **Challenge 4: Simulation Data Reset**
   - *Problem:* Hardcoded test tokens interfered with live demonstration of new student registrations.
   - *Solution:* Cleaned `DataStore.seedInitialData()` to keep on-duty doctors while providing a clean slate for custom roll numbers.

---

## Slide 9: Test Cases & Verification Results

| Test ID | Test Scenario | Input / Action | Expected Result | Actual Result |
| :--- | :--- | :--- | :--- | :--- |
| **TC-01** | User Registration | Roll: `102103999`, Role: `STUDENT`, Pass: `pass123` | Account created, session issued, redirected to Student Portal | **PASS** |
| **TC-02** | Walk-in Slot Calculation | Request walk-in token at 10:02 AM | Dynamically assigns next 15-min slot: `10:15 - 10:30 AM` | **PASS** |
| **TC-03** | Reception Desk Arrival | Click "Approve Arrival" on receptionist desk | Status updates from `WAITING_ARRIVAL` to `IN_QUEUE` | **PASS** |
| **TC-04** | Allergy Safety Check | Doctor calls student with Penicillin allergy | Flashing red allergy alert banner on Doctor PC | **PASS** |
| **TC-05** | Inventory Auto-Deduction | Pharmacist clicks "Dispense" for 10 tablets | Paracetamol stock immediately drops (e.g. 200 $\rightarrow$ 190) | **PASS** |
| **TC-06** | Emergency Override | Token created with Priority: `EMERGENCY` | Token immediately moves to #1 in Doctor queue | **PASS** |

---

## Slide 10: Technology Stack & Design Decisions

- **Java 25 (LTS):** Modern object-oriented backend without heavy container overhead.
- **Embedded HttpServer:** Zero third-party container setup needed to run the app.
- **Vanilla Modern JavaScript (ES6+):** Async `fetch()`, modular architecture, instant UI updates.
- **HTML5 & CSS3:** Semantic markup, responsive flexbox/grid, authentic Thapar crimson theme.
- **Self-Contained JSON Persistence:** Fully runnable offline on local campus lab machines.

---

## Slide 11: Future Enhancements

1. **SMS & WhatsApp Turn Alerts:** Ping students 10 minutes before their slot so they only leave their hostel room when the doctor is ready.
2. **Single Sign-On (SSO):** Integrate with Thapar University Webkiosk / LMS credentials.
3. **Hostel Tele-Consultation:** Secure WebRTC video consultation for students quarantined with contagious illnesses.
4. **Automated Procurement:** Auto-generate medicine purchase requisitions when stocks drop below safety thresholds.

---

## Slide 12: Conclusion & Demonstration

- **Demonstrated System:** Fully functional web healthcare platform operating live at `http://localhost:8080`.
- **Key Takeaways:**
  - Eliminated physical queue crowding through 15-minute slot blocks.
  - Connected Reception, Doctor, and Pharmacy into one continuous paperless loop.
  - Implemented patient safety safeguards through automated allergy warnings.

**Thank You! Questions & Discussion**
