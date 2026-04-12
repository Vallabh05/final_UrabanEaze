# UrbanEaze — Complete Project Context

## 🏢 What is UrbanEaze?

**UrbanEaze** is a smart **housing society management Android application** built by a 5-person team at Y.B. Patil Polytechnic. It digitizes and streamlines everything that happens in a residential gated community — from visitor entry approvals to RFID-based car gate logging, facility bookings, complaints, announcements, and more.

**Team Members:**
1. Vallabh Sacchidanand Chikhale
2. Atharva Santosh Pawar
3. Atharva Ravindra Deshmukh
4. Vinit Satish Hivakar
5. Pranav Santosh Swami (the USER)

---

## 🛠 Tech Stack

| Layer | Technology |
|---|---|
| Language | Java (Android) |
| UI | XML layouts, Material Design |
| Backend | Firebase Realtime Database + Firestore |
| Auth | Firebase Authentication |
| Storage | Firebase Cloud Storage |
| Messaging | Firebase Cloud Messaging (FCM) |
| IoT Hardware | Arduino Uno + RC522 RFID Reader + HC-05 Bluetooth Module + IR Sensors + Servo Motors |
| Image Loading | Glide 4.16.0 |
| Animations | Lottie 6.4.0 |
| HTTP | OkHttp 4.9.3 (Supabase integration attempt) |
| Min SDK | 24 (Android 7.0) |
| Target SDK | 35 (Android 15) |
| Build | Gradle with ViewBinding enabled |

---

## 🏗 Architecture

**Client-Server (Serverless):**
- **Android App** → Role-based dashboards (Admin, Member, Watchman)
- **Firebase Realtime Database** → Core data store (societies, members, visitors, bookings, etc.)
- **Firebase Auth** → Email/password authentication
- **Hardware Layer** → Arduino + RC522 RFID + HC-05 BT module → Android app via Bluetooth SPP

**Navigation Pattern:** Fragment-based with `BottomNavigationView` on each dashboard

**Session Management:** `SharedPreferences` with key `"UserSession"` stores `userId`, `role`, `societyCode`

---

## 👥 Role-Based Access Control (RBAC)

Three distinct user roles, each with their own Dashboard Activity + Fragment set:

### 🔑 Admin
- **Activity:** `AdminDashboardActivity`
- **Fragments:** `AdminHomeFragment`, `AdminAnnouncementFragment`, `AdminMembersFragment`, `AdminProfileFragment`
- **Powers:** Register society, approve/reject join requests, manage members, post announcements, view complaints, manage vendors, view security reports, view all bookings

### 🏠 Member (Resident)
- **Activity:** `MemberDashboardActivity`
- **Fragments:** `MemberHomeFragment`, `MemberAnnouncementFragment`, `AdminMembersFragment` (shared), `MemberProfileFragment`
- **Powers:** View notices/announcements, file complaints, book amenities (with calendar + time slot picker), view visitor logs for their flat, pay maintenance (mock gateway), view vendor contacts, receive visitor approval notifications

### 👮 Watchman
- **Activity:** `WatchmanDashboardActivity`
- **Fragments:** `WatchmenHomeFragment`, `WatchmanVisitorFragment`, `SecurityReportsFragment`, `WatchmanProfileFragment`
- **Powers:** Log visitor entries, manage RFID car logs, verify facility bookings at entry, view/generate security reports, monitor BLE-connected RFID scanner

---

## 📱 App Flow (Activity/Screen Map)

```
SplashActivity (LAUNCHER)
  → checks FirebaseAuth session
  → checks role in Firebase DB
  ↓
LoginActivity ←→ RegisterActivity
  ↓
DashboardSelectionActivity
  ├── SocietyRegistrationActivity  (creates society → AdminDashboard)
  └── JoinSocietyActivity          (sends join request → PendingApprovalActivity)
       ↓ [admin approves]
  ├── AdminDashboardActivity
  ├── MemberDashboardActivity
  └── WatchmanDashboardActivity
```

**Key Sub-Activities (launched from dashboards):**
- `ComplainActivity` — file a complaint
- `FacilityBookingActivity` — book amenities with CalendarView + time slot grid
- `UserBookingsActivity` / `OwnerBookingsActivity` — view your bookings
- `ViewFacilityBookingsActivity` — admin/watchman view all bookings
- `VisitorLogsActivity` / `FlatCarLogsActivity` — view visitor/car logs
- `CarLogsActivity` — watchman RFID log view
- `CarEntryActivity` — manual RFID car entry
- `VendorListActivity` / `AddVendorActivity` — vendor management
- `FakePaymentActivity` — mock payment gateway
- `PaymentHistoryActivity` — payment history
- `AnnouncementsActivity` — view announcements
- `ProfileActivity` — user profile
- `AdminLoginActivity` — special admin login
- `AdminSecurityReportsActivity` — security reports for admin
- `WatchmanFacilityBookingActivity` — watchman facility verification

---

## 🗄 Firebase Database Structure

```
/
├── users/
│   └── {userId}/
│       └── role, name, email, phone, etc.
│
├── Users/   (note: inconsistency - some code uses 'Users', some 'users')
│   └── {userId}/
│       └── name, phone, flatNumber, role, societyCode, occupancy
│
├── societies/
│   └── {societyCode}/
│       ├── societyName, address, numOfFlats, contactPerson, contactNumber, adminId
│       ├── amenities/         [list of amenity strings]
│       ├── members/
│       │   └── {userId}/  → role, username, flatNumber
│       ├── flats/
│       │   └── {flatNumber}/ → ownerName
│       ├── visitorRequests/
│       │   └── {requestId}/ → visitorName, flat, status, timestamp, purpose
│       ├── carLogs/
│       │   └── {pushId}/ → rfidTag, carNumber, ownerName, timestamp
│       ├── CarRFIDTags/
│       │   └── {rfidTag}/ → carNumber, ownerName
│       ├── facility_bookings/
│       │   └── {amenity}/
│       │       └── {date}/
│       │           └── {pushId}/ → userId, userName, amenity, date, startTime, endTime, societyCode
│       └── payments/
│           └── {pushId}/ → userId, amount, date, status
│
├── joinRequests/
│   └── {requestId}/ → userId, societyId, username, role, flatNumber, status, requestId
│
└── securityReports/  (likely under societies too)
```

---

## 🔧 Key Technical Components

### 1. RFID Car Entry System (IoT)
- **Hardware:** Arduino Uno + RC522 RFID reader + HC-05 Bluetooth module
- **Android:** `CarEntryService` — a foreground `Service` that connects to HC-05 over Bluetooth SPP (UUID: `00001101-0000-1000-8000-00805F9B34FB`)
- **Flow:** HC-05 sends 11-char RFID tag data → service reads, validates format (`XX XX XX XX`), queries `CarRFIDTags` in Firebase → logs entry to `carLogs`
- **Debounce:** 10-second cooldown per tag to prevent duplicate logs
- **Starts on:** `WatchmanDashboardActivity` launch (after BT permission grant)

### 2. Visitor Management System
- **Watchman** logs visitor entry via `WatchmanVisitorFragment` / `VisitorEntryActivity`
- **Member** receives a system notification via `VisitorPopupService` (a background `Service`)
- `VisitorPopupService` listens to `visitorRequests` node for "Pending" entries matching the member's flat number
- Notification has **Approve / Reject / Call Watchman** action buttons
- `VisitorStatusReceiver` (BroadcastReceiver) handles approve/deny actions and updates Firebase

### 3. Facility Booking System
- `FacilityBookingActivity` — CalendarView + time slot grid (06:00–22:00, 1-hour slots)
- Max 2 slots per user per day
- Realtime sync: already-booked slots are grayed out
- Only bookable amenities (from a hardcoded Set of 43 amenity types) appear in spinner

### 4. Society Registration
- Admin registers society → generates unique 6-char code (3 letters + 3 digits)
- Chooses from 90+ amenity presets
- Admin is automatically added as first member

### 5. Join Request Flow
- User enters society code + flat number (or selects Watchman role)
- Request goes to `joinRequests` node with status "pending"
- Admin sees requests in `AdminMembersFragment` / `JoinRequestAdapter`
- Approve → user added to `societies/{code}/members/` with correct role

---

## 🎨 UI/Design

- **Theme:** `Theme.MaterialComponents.DayNight.NoActionBar` (light by default)
- **Primary Color:** `#6200EE` (Material Design Purple)
- **Secondary/Alt Color:** `#004AAD` (Blue used in some places — inconsistency exists)
- **Accent:** `#FFC107` (Amber)
- **Window Background:** White
- **Animations:** Lottie used, fade-in on splash screen logo
- **Layout Pattern:** Fragment-based dashboards with BottomNavigationView
- **70 layout XML files** — covering all activities, fragments, and list items
- **Custom:** Custom toast, custom toolbar, calendar day views

---

## 🐛 Known Issues / Inconsistencies

1. **Database path inconsistency:** Some code reads from `"Users"` (capital U), others from `"users"` (lowercase). This causes data fetch failures.
2. **Case-sensitive status checks:** `VisitorPopupService` checks `"Pending"` but logs show `"pending"` — case mismatch bug.
3. **Hardcoded phone number** in `VisitorPopupService`: `"tel:1234567890"` — not fetched from watchman's actual number.
4. **`MemberDashboardActivity`** imports `AdminMembersFragment` for the members tab — not a dedicated member view.
5. **`WatchmanDashboardActivity`** does `user.getDisplayName()` without null check — will crash if display name is null.
6. **No FCM push notifications** yet — visitor alerts rely on real-time DB listeners (app must be open/service running).
7. **Mock payment only** — `FakePaymentActivity` simulates payment, not a real gateway.
8. **`ViewComplaintsActivity`** is only 325 bytes — likely a stub/incomplete feature.
9. **Supabase helper exists** (`SupabaseHelper.java`) but seems unused/incomplete.

---

## 🔭 Future Scope (from Blackbook)

- Facial recognition for visitor/staff verification
- In-app video calls between residents and gate
- Multi-language support
- Smart home device integration
- Commercial complex adaptation

---

## 📁 File Count Summary

| Package | Files |
|---|---|
| `models/Admin` | 16 files |
| `models/Common` | 34 files |
| `models/Login` | 8 files |
| `models/Members` | 7 files |
| `models/Watchman` | 14 files |
| `models/Database` | 1 file (SupabaseHelper) |
| `res/layout` | 70 XML files |
| `res/values` | 8 files (colors, strings, styles, themes, attrs, arrays, dimens, refs) |
