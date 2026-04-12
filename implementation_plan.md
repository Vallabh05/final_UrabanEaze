# UrbanEaze — Top-Tier UI Design Implementation Plan

## 🎨 Design System: "UrbanEaze Obsidian"
Stitch Project: https://stitch.withgoogle.com/project/1249645769969248279

Inspired by **Swiggy × Zomato boldness + Neumorphism premium depth**. 8 full screens prototyped.

---

## Screens Designed (Stitch Prototype Ready)

| Screen | Status |
|---|---|
| Splash Screen | ✅ Done |
| Login Screen | ✅ Done |
| Member Home Dashboard | ✅ Done |
| Admin Dashboard Home | ✅ Done |
| Security Guard (Watchman) Dashboard | ✅ Done |
| Visitor Management | ✅ Done |
| Facility Booking | ✅ Done |
| Dashboard / Role Selection | ✅ Done |

---

## New Design System: "UrbanEaze Obsidian"

### Color Palette
| Token | Value | Usage |
|---|---|---|
| `surface_dim` | `#111125` | App background (deepest) |
| `surface_container_low` | `#1A1A2E` | Section backgrounds |
| `surface_container` | `#1E1E32` | Card backgrounds |
| `surface_container_highest` | `#333348` | Interactive card press states |
| `primary` | `#BAC3FF` | Primary text/icons on dark bg |
| `primary_container` | `#4361EE` | Electric blue CTA buttons |
| `tertiary` | `#FFB59D` | Coral accent text |
| `tertiary_container` | `#C6420B` | Coral-red CTA backgrounds |
| `on_surface` | `#E2E0FC` | Primary text color |
| `on_secondary_container` | `#96BAD5` | Secondary/body text |
| `outline_variant` | `#444655` | Ghost dividers (15% opacity) |
| `success` | `#06D6A0` | Green (approved, on-duty) |

### Typography
- **Font**: Inter (Google Fonts — all weights)
- **Display**: 32sp ExtraBold, tight tracking (-0.02)
- **Headline**: 22sp SemiBold
- **Body**: 15sp Regular, 1.4x line height
- **Label/Caption**: 12sp Medium, letter-spaced (+0.08)
- **Rule**: Extreme weight contrast = editorial luxury

### Neumorphism Rules
- Background: `#111125` (dark) — NEVER pure `#000000`
- Cards: 20dp corner radius, blue-tinted ambient shadow
- Buttons: 28dp corner radius super pill, gradient fill
- Input fields: `#0C0C1F` background, inset shadow on focus
- "No-Line Rule": use tonal surface shifts, never 1px dividers

---

## Implementation Phases

### Phase 1: Core Design Tokens

#### [MODIFY] `res/values/colors.xml`
- Replace Navy+Coral palette with full Obsidian Dark palette
- Add all `surface_*` tier tokens
- Add `primary_container` (#4361EE), `tertiary`/`tertiary_container`
- Add glassmorphism overlay colors

#### [MODIFY] `res/values/themes.xml`
- Switch to `Theme.Material3.DayNight.NoActionBar`
- Default to DARK mode
- Map all Material3 color roles to Obsidian palette

#### [MODIFY] `res/values/styles.xml`
- `Button.Primary` → blue-to-purple gradient, 28dp radius, white bold text
- `Card.Elevated` → dark `#1E1E32` bg, neumorphic shadow, 20dp radius
- `TextInput.Rounded` → inset dark style, `#0C0C1F` bg
- NEW `Card.Action` → large 2-col action tiles with gradient bg
- NEW `StatusPill` → 9999dp radius pill chips

---

### Phase 2: Splash & Auth Screens

#### [MODIFY] `layout/activity_splash.xml`
- Full navy-to-electric-blue gradient (#1A1A2E → #4361EE)
- Hexagonal logo emblem (electric blue, building icon inside)
- Coral orange accent line (32dp × 3dp) between logo and text
- "SMART SOCIETY MANAGEMENT" + 3 coral bouncing dots at bottom

#### [MODIFY] `layout/activity_login.xml`
- Dark hero top (40% screen): "Welcome Back" 32sp ExtraBold + subtitle
- Floating neumorphic form card (#1E1E32, 28dp radius, blue ambient shadow)
- Inset email/password fields + Forgot Password? link
- Gradient "Sign In" button (blue-to-purple pill)
- Outlined "Admin Login" secondary button
- Coral "Register" highlight link at bottom

#### [MODIFY] `layout/activity_register.xml`
- Matching dark aesthetic, dark hero header
- Multi-step registration in neumorphic card sections
- Progress dots indicator in electric blue

---

### Phase 3: Dashboard Selection

#### [MODIFY] `layout/dashboard_selection_activity.xml`
- Dark navy hero with "Welcome to UrbanEaze" editorial headline
- 2 large gradient role cards (vertical stack, Swiggy-style):
  - "Society Admin" → coral-red gradient card with feature pills
  - "Join as Member or Watchman" → electric blue-purple gradient card
- Small "Need help?" + version label at bottom

---

### Phase 4: All Three Dashboards

#### [MODIFY] `layout/fragment_member_home.xml`
- Gradient hero (navy→blue) + user monogram avatar circle + notification bell
- Coral maintenance due banner "₹2,400 due • Pay Now →"  
- 3×3 quick action grid: each tile unique gradient icon container
- Recent activity timeline cards (colored left borders)
- Glassmorphic floating bottom nav pill

#### [MODIFY] `layout/fragment_admin_home.xml`
- "ADMIN PANEL" label in electric blue caps (letter-spaced)
- Society name 28sp ExtraBold + society code neumorphic badge
- Stats row: 42 Members (blue) | 8 Pending (amber) | 3 Alerts (coral) chips
- 2-col large management cards with gradient backgrounds per function
- Command center / control room aesthetic

#### [MODIFY] `layout/fragment_watchmen_home.xml`
- "SECURITY COMMAND CENTER" gradient header
- Guard name 22sp ExtraBold + "ON DUTY" green pill + RFID chip teal status
- Live digital clock display (large 48sp)
- 2×3 quick action cards with pending count badges
- Live activity feed with colored dot timeline + entry timestamps

---

### Phase 5: Key Feature Screens

#### [MODIFY] `layout/fragment_watchman_visitor.xml`
- Filter tab chips: All / Pending (amber) / Approved (green) / Rejected (red)
- Coral gradient "LOG NEW VISITOR" card prominent at top
- Neumorphic form fields (visitor name, flat, purpose, contact)
- Pending cards: visitor info + Approve (green gradient) | Reject (outlined red)
- Timeline-style recent entries at bottom

#### [MODIFY] `layout/activity_facility_booking.xml`
- Horizontal scrollable amenity chip row (Gym 🏋️, Pool 🏊, Tennis 🎾, etc.)
- Custom neumorphic calendar (blue today highlight, blue selected, coral unavailable)
- 3-col time slot grid: available (dark card) | selected (blue gradient) | booked (coral tint + strikethrough)
- Sticky bottom summary card + "Confirm Booking" gradient CTA

#### [MODIFY] `layout/society_registration.xml`
- Multi-section neumorphic form cards
- Amenity selection with colorful pill chip grid
- Dark header with coral primary CTA

---

### Phase 6: List & Item Cards

#### [MODIFY] `layout/item_announcement.xml`
- Dark card (#1E1E32), colored left accent border by priority
- White title, muted timestamp, priority badge chip

#### [MODIFY] `layout/item_visitor_request.xml`
- Visitor initials monogram circle (gradient bg)
- Status pill (Pending amber | Approved green | Rejected red)
- Approve / Reject action buttons in compact row

#### [MODIFY] `layout/item_member.xml`
- Monogram avatar in gradient circle
- Role badge chip (Admin coral | Member blue | Watchman teal)
- Flat number displayed prominently

#### [MODIFY] `layout/item_car_log.xml`
- RFID/NFC icon with electric blue tint
- Car plate number bold + timestamp muted
- Entry/exit direction pill

---

### Phase 7: New Drawables

#### [NEW] `drawable/gradient_button_primary.xml`
Electric blue (#4361EE) → Purple (#7B2FBE), 0° horizontal

#### [NEW] `drawable/gradient_card_coral.xml`
Coral-red gradient for urgent action cards

#### [NEW] `drawable/gradient_card_teal.xml`
Teal-green gradient for success action cards

#### [NEW] `drawable/gradient_card_purple.xml`
Purple gradient for facility/vendor cards

#### [NEW] `drawable/gradient_card_amber.xml`
Amber gradient for pending state cards

#### [MODIFY] `drawable/brand_gradient.xml`
Update: `#1A1A2E` → `#2A2A6E` → `#4361EE` (135° diagonal)

---

## Design Rules ("Immersive Concierge")

> [!IMPORTANT]
> **DO:** Use tonal surface shifts (not 1px lines) to separate content. Use extreme scale contrast (32sp + 12sp). Round everything (9999dp pills, 20dp cards). Tint shadows with blue, never gray.

> [!WARNING]
> **DON'T:** Use `#000000`. Draw 1px divider lines. Mix Material 2 + Material 3. Use flat icon containers without gradient backgrounds.

---

## Verification Plan
1. Build the project and verify all screens compile
2. Install on emulator (dark mode forced) and screenshot each screen
3. Verify neumorphic shadows render on API 24+ (min SDK)
4. Check action grid tap animations
5. Validate bottom navigation glow/active state
6. Compare each screen to Stitch prototype screenshot
