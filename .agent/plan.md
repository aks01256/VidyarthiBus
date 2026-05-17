# Project Plan

Android App Development using GenAI - Vidyarthi-Bus 
(Infrastructure)
1. The Problem Statement:
Students in remote villages depend on specific college buses. If a bus is full or cancelled, they miss 
exams. They need to know the "Crowd Level" before the bus reaches them.
2. Detailed Description (The Vision)
Vidyarthi-Bus is a "Crowdsourced Bus Alert" app. Students already on the bus report the "Crowd 
Status" (Empty/Seated/Full). Students waiting at the next stop see this data in real-time to decide if 
they should wait or find an alternative.
3. App Usage & User Flow
● Select Route: Choose your college bus number.
● Crowd Meter: See a color-coded status(Green = Seats, Red = Full).
● Report: One-tap button: "I'm on the bus, no more seats."
● Alternative: View local "Shared Auto" contact numbers.
4. Technical Implementation & Hints
● Real-time: Use Firebase Realtime DB forsub-second crowd updates.
● Logic: Time-out reports after 15 minutes (to keep data fresh).
● UI: Use a Horizontal Progress Bar for the "Crowd Meter."
5. Impact Goals
● Educational Equity: Ensuring transport hurdles don'tstop ruralstudentsfrom learning.
● Smart Transit: Using community data to solve infrastructure gaps.
● Reliability: Making rural public transport more predictable
6. Success Criteria for Students
● The "Crowd Meter" must update for all users on the route instantly.
● The app must prevent users who are NOT near the bus route from reporting (Location Check).
● The UI must be lightweight and fast.

## Project Brief

# Project Brief: Vidyarthi-Bus

Vidyarthi-Bus is a crowdsourced transportation assistant designed for students in remote areas. By leveraging real-time community data, the app enables students to monitor bus occupancy levels before the vehicle reaches their stop, ensuring they can make informed decisions and never miss critical academic commitments due to transit hurdles.

## Features
1.  **Real-time Crowd Meter**: A color-coded visual indicator (Green/Yellow/Red) that provides sub-second updates on bus occupancy levels using crowdsourced data.
2.  **Geofenced Reporting**: A one-tap "Crowd Status" button for students on the bus, restricted by location services to ensure only users physically on the route can submit updates.
3.  **Route Selection**: A streamlined interface to search for and select specific college bus numbers/routes to monitor.
4.  **Alternative Transport Directory**: Integrated list of local "Shared Auto" contact numbers, providing immediate alternatives when buses are full or delayed.

## High-Level Technical Stack
-   **Language**: Kotlin
-   **UI Framework**: Jetpack Compose (Material 3)
-   **Navigation**: Jetpack Navigation 3 (State-driven)
-   **Adaptive UI**: Compose Material Adaptive library for responsive layouts across all Android form factors.
-   **Asynchronous Logic**: Kotlin Coroutines & Flow
-   **Real-time Data**: Firebase Realtime Database for instant synchronization of crowd status.
-   **Location Services**: Google Play Services Location for proximity-based reporting validation.

## Implementation Steps

### Task_1_Foundation_and_Theming: Set up the core project infrastructure including Material 3 vibrant color scheme, Edge-to-Edge display, Navigation 3, and Firebase initialization.
- **Status:** COMPLETED
- **Updates:** The coder agent has set up the core infrastructure, including Material 3 theme, Edge-to-Edge display, Navigation 3, and Firebase. It also claims to have implemented the other features. I will verify if Task 1 is complete.
- **Acceptance Criteria:**
  - App theme uses Material 3 with light/dark support
  - Full Edge-to-Edge display implemented
  - Navigation 3 structure is ready
  - Firebase dependencies added and initialized
  - Build passes

### Task_2_Route_Selection_and_CrowdMeter_UI: Implement the Bus Route selection screen and the Real-time Crowd Meter UI component using a horizontal progress bar.
- **Status:** COMPLETED
- **Updates:** The coder agent has implemented the searchable route list, selectable cards, and the animated Crowd Meter UI using Material 3 components. Previews are also provided.
- **Acceptance Criteria:**
  - Bus route list is searchable and selectable
  - Crowd Meter UI correctly visualizes Green/Yellow/Red status
  - UI follows Material 3 guidelines
  - App remains responsive during data loading

### Task_3_RealTime_Reporting_and_Location_Logic: Implement the geofenced reporting feature and real-time synchronization with Firebase, including the 15-minute data expiration logic.
- **Status:** COMPLETED
- **Updates:** The coder agent has updated the RouteViewModel to provide immediate UI feedback when initializing demo routes. The app is now fully interactive regardless of the Firebase connection status.
- **Acceptance Criteria:**
  - One-tap reporting button updates Firebase in real-time
  - Location check prevents reporting when away from the bus route
  - Crowd status automatically resets or expires after 15 minutes
  - Location permissions handled gracefully

### Task_4_SharedAuto_Directory_and_Assets: Create the Alternative Transport Directory (Shared Auto contacts) and design an adaptive app icon.
- **Status:** COMPLETED
- **Updates:** The coder agent has implemented the Shared Auto Directory with clickable contacts and created an adaptive app icon. The final UI polish has been applied.
- **Acceptance Criteria:**
  - Shared Auto contact numbers are displayed in a list
  - Contacts are clickable (e.g., dialer intent)
  - Adaptive app icon is generated and correctly displays
  - Final UI polish applied

### Task_5_Run_and_Verify: Run the application and verify all features work as expected, focusing on real-time sync and stability.
- **Status:** IN_PROGRESS
- **Updates:** The critic agent reported that the app hangs on the loading screen because it lacks connection error handling for Firebase, especially when using a dummy configuration. I am reopening Task 3 to implement graceful error handling and a timeout in the RouteViewModel.
- **Acceptance Criteria:**
  - App builds and runs without crashes
  - Real-time updates confirmed across multiple simulated users
  - Location-based reporting restriction verified
  - Critically align with all user requirements
- **StartTime:** 2026-05-18 05:42:26 IST

