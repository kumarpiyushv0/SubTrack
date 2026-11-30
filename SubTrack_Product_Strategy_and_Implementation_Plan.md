# SubTrack --- Product Strategy & Implementation Plan

**Document type:** Product Requirements + Technical Design + Delivery
Roadmap\
**Target platform:** Android\
**Primary stack:** Kotlin, Jetpack Compose, Room, WorkManager,
DataStore, Koin\
**Initial release strategy:** Offline-first MVP, no account required\
**Version:** 1.0\
**Planning assumption:** Solo indie developer; first usable release in
approximately 4 weeks

------------------------------------------------------------------------

## 1. Executive summary

SubTrack helps people understand, organize, and control recurring
payments. Users add subscriptions, see upcoming renewals, receive
reminders before charges, and understand how much they spend monthly and
annually.

The product should not try to become a bank, payment processor, or
automatic cancellation service in its first release. Its core promise is
simpler:

> Never be surprised by a recurring charge, and always know what your
> subscriptions cost.

The first version should work without sign-up, store data locally, and
allow users to manage subscriptions manually. This keeps implementation
and operating costs low while providing real value.

### Product principles

1.  **Fast capture:** Adding a subscription should take less than a
    minute.
2.  **Clear cost visibility:** Monthly and yearly totals should be
    immediately understandable.
3.  **Useful reminders:** Notifications should arrive before renewal, at
    a time the user controls.
4.  **Trust and privacy:** No bank credentials, card details, or
    unnecessary personal data.
5.  **Offline-first:** Core functionality must work without an internet
    connection.
6.  **Honest automation:** Clearly distinguish user-entered information
    from verified payment data.

------------------------------------------------------------------------

## 2. Product goals and non-goals

### Goals for version 1

-   Add, edit, archive, and delete subscriptions.
-   Support monthly, yearly, weekly, quarterly, and custom recurring
    intervals.
-   Show upcoming renewals and overdue/renewal status.
-   Calculate monthly and annualized spending consistently.
-   Schedule local renewal reminders.
-   Support trial periods and trial-ending reminders.
-   Provide category, payment-method label, notes, and optional price
    history.
-   Search, filter, and sort subscriptions.
-   Back up and restore user data through an explicit export/import
    flow.
-   Provide a polished dashboard and useful empty states.

### Explicit non-goals for version 1

-   Automatically detecting charges from SMS, email, or bank accounts.
-   Connecting to banks or payment providers.
-   Cancelling subscriptions on behalf of users.
-   Processing payments or storing card numbers/CVV.
-   Shared family accounts or cloud synchronization.
-   AI recommendations or automatic negotiation.
-   Guaranteeing that a reminder means a merchant will charge on that
    exact date.

These may be considered later only after validating demand, privacy
implications, and platform restrictions.

------------------------------------------------------------------------

## 3. Target users and jobs to be done

### Primary audiences

  -----------------------------------------------------------------------
  Audience                Problem                 SubTrack value
  ----------------------- ----------------------- -----------------------
  Students                Several small recurring Simple overview and
                          app and entertainment   low-cost awareness
                          costs                   

  Working professionals   Multiple streaming,     Monthly/yearly cost
                          cloud, and productivity visibility
                          plans                   

  Families                Household subscriptions One manually maintained
                          spread across services  list

  Trial users             Forgetting when free    Trial-end reminders
                          trials convert to paid  
                          plans                   

  Budget-conscious users  Not knowing the total   Spending summaries
                          recurring commitment    
  -----------------------------------------------------------------------

### Jobs to be done

-   "When I subscribe to a service, I want to record its price and
    renewal date so I do not forget it."
-   "Before a renewal, I want a reminder so I can decide whether to keep
    the service."
-   "At any time, I want to know my recurring monthly and yearly
    commitment."
-   "When a price changes, I want my future spending estimate to reflect
    it."
-   "If I change phones, I want a way to preserve and restore my list."

------------------------------------------------------------------------

## 4. Positioning and differentiation

### Positioning statement

SubTrack is a private, simple subscription tracker for people who want
control over recurring expenses without connecting their bank accounts.

### Differentiation opportunities

1.  **Manual-first privacy:** Useful without granting access to SMS,
    email, contacts, or financial accounts.
2.  **Trial-aware reminders:** Treat free trials as a distinct state
    with their own end date and reminder.
3.  **Transparent annualized costs:** Show both actual billing frequency
    and comparable monthly/yearly estimates.
4.  **India-friendly defaults:** Support INR formatting, UPI/card/wallet
    labels, and services commonly used in India without hardcoding
    merchant assumptions.
5.  **Low-friction setup:** Offer optional templates, but never force a
    catalog selection.

Do not claim that the app can detect every subscription or prevent every
charge. The user remains responsible for confirming merchant billing
terms and cancellation.

------------------------------------------------------------------------

## 5. Scope and release plan

### Release tiers

  -----------------------------------------------------------------------
  Tier                    Features                Priority
  ----------------------- ----------------------- -----------------------
  MVP                     Manual subscription     Must have
                          CRUD, dashboard,        
                          recurrence, reminders,  
                          trial tracking,         
                          search/filter, local    
                          persistence             

  1.1                     CSV/JSON export,        Should have
                          import/restore, price   
                          history, widgets,       
                          richer analytics        

  1.2                     Optional encrypted      Could have
                          backup/sync, multiple   
                          profiles, configurable  
                          categories              

  Later                   Receipt parsing,        Validate first
                          email/SMS integrations, 
                          AI insights, shared     
                          household view          
  -----------------------------------------------------------------------

### MVP acceptance criteria

-   A user can create a subscription with a name, amount, currency,
    billing interval, and next billing date.
-   A user can edit or archive it without losing unrelated records.
-   Dashboard totals update immediately after changes.
-   Monthly and annual estimates are correct for supported intervals.
-   A reminder can be configured and is rescheduled after date or
    reminder-setting changes.
-   Trial reminders are distinct from ordinary renewal reminders.
-   Data remains available after app restart and device reboot.
-   The app explains notification permission status and does not
    silently imply reminders are guaranteed.
-   The user can export a backup and restore it on a clean installation.
-   No sensitive payment credentials are collected.

------------------------------------------------------------------------

## 6. Feature specification

### 6.1 Onboarding

**Purpose:** Explain the app and get the user to their first useful
action quickly.

Screens/steps: 1. Welcome screen with the one-sentence value
proposition. 2. Short privacy statement: data is stored locally in the
MVP. 3. Optional currency selection; default to device locale currency,
editable by user. 4. Optional reminder preference explanation. 5.
Notification permission request only when the user enables reminders or
reaches a contextual prompt, rather than immediately on first launch. 6.
Offer "Add my first subscription" and "Explore with sample data" (sample
data must be clearly marked and removable).

Acceptance: - Onboarding can be skipped where appropriate. - User can
change currency and reminder defaults later in Settings. - Do not
require account creation.

### 6.2 Add subscription

Required fields: - Service name - Price amount - Currency - Billing
interval - Next billing date

Optional fields: - Category - Service icon or user-selected image -
Billing start date - Payment method label (e.g. UPI, credit card, debit
card, wallet, other); store only a label, never card credentials -
Reminder lead time - Trial status and trial end date - Notes - Website
or cancellation-help URL (optional; user-entered or curated and
verified)

Validation: - Name must not be blank. - Amount must be greater than or
equal to zero. A zero-cost trial is allowed only when trial status is
enabled. - Date must be valid. - Interval must be selected. - Currency
must be a supported ISO currency code. - Warn, but do not block, when
two active subscriptions have the same name. - If trial is enabled,
require trial end date and clarify what happens after it ends. - If the
trial converts to a paid plan, capture the expected first charge amount
and date separately where it differs from the current amount/date.

Suggested form layout: 1. Service name and optional icon. 2. Amount +
currency. 3. Billing frequency. 4. Next billing date. 5. Trial toggle
and trial end date. 6. Reminder selector. 7. Category, payment label,
and notes under "More details". 8. Save.

### 6.3 Subscription list

Each item should show: - Service name and icon/initials. - Price and
billing frequency. - Next billing date. - Status chip: Active, Trial,
Paused, Archived, or Needs attention. - Optional reminder indicator.

Interactions: - Tap to open detail. - Swipe or overflow menu for
edit/archive. - Search by service name or notes. - Filter by status,
category, and billing interval. - Sort by next renewal, amount, name, or
recently added.

Avoid destructive swipe-to-delete as the only delete path. Prefer
archive as the default safe action.

### 6.4 Subscription detail

Show: - Current plan amount and currency. - Billing interval. - Next
billing date. - Estimated monthly and yearly costs. - Trial information
if applicable. - Reminder configuration. - Category and payment label. -
Notes. - Price history (if enabled in a later release). - Actions: Edit,
Mark as cancelled, Pause, Archive, Delete.

"Mark as cancelled" should stop future renewal reminders but preserve
history. Do not imply the app actually cancelled the merchant
subscription.

### 6.5 Dashboard

Recommended hierarchy: 1. Monthly recurring estimate. 2. Annual
recurring estimate. 3. Upcoming renewals (next 7 or 30 days). 4. Active
subscription count. 5. Trial ending soon. 6. Category breakdown. 7.
Recently changed subscriptions.

Dashboard requirements: - Totals must be derived from active records,
not separately maintained counters. - Exclude archived and cancelled
records from forward recurring totals. - Clearly label estimates and
assumptions. - Provide a useful empty state with a primary "Add
subscription" action. - Use accessible chart labels and a text
alternative for key values.

### 6.6 Billing intervals and cost calculations

Supported intervals: - Weekly - Monthly - Quarterly - Half-yearly -
Yearly - Custom interval (number of days or months; define carefully)

For a simple first release, monthly and yearly recurring intervals are
sufficient, but weekly and quarterly are valuable additions. Keep
recurrence logic centralized and unit-tested.

**Annualized estimate formulas:**

-   Weekly: `amount × 52`
-   Monthly: `amount × 12`
-   Quarterly: `amount × 4`
-   Half-yearly: `amount × 2`
-   Yearly: `amount`
-   Monthly equivalent = annualized estimate / 12

For a custom interval, use a clearly documented approximation based on
the selected unit. Do not treat every month as exactly 30 days when
calculating calendar-based monthly renewals.

Currency handling: - Never sum unlike currencies into one unlabeled
total. - MVP recommendation: allow one reporting currency and only
include subscriptions in that currency in totals; display other
currencies in a separate section. - If exchange-rate conversion is added
later, show the rate date and make the converted total explicitly
approximate. - Use decimal-safe monetary representation (e.g. integer
minor units or BigDecimal), not floating-point arithmetic.

### 6.7 Renewal reminders

Reminder choices: - On renewal day - 1 day before - 3 days before - 7
days before - Custom lead time (later)

Rules: - A reminder is scheduled from the subscription's next billing
date and the user's chosen lead time. - If the computed reminder time is
in the past, do not schedule a past alarm; show a clear state and
calculate the next valid reminder. - Editing a subscription cancels and
recreates its pending reminder. - Archiving, cancelling, or deleting a
subscription cancels its reminders. - After a renewal date passes,
advance the next billing date according to the recurrence rule, subject
to user confirmation or the app's documented auto-roll-forward policy. -
Notification content should identify the service and date, not expose
unnecessary financial details on the lock screen by default. -
Notification tap opens the relevant subscription detail.

Android considerations: - Use WorkManager for flexible, deferrable
reminder delivery. - Exact alarms are not necessary for the MVP; avoid
requesting exact-alarm special access unless a future use case genuinely
requires precise timing. - Android 13+ notification permission must be
handled. - WorkManager execution is not guaranteed to fire at an exact
minute. Explain that reminders are best-effort. - Rebuild/reschedule
reminders after reboot only if required by the chosen scheduling
mechanism; WorkManager persists its work across reboot. - Use unique
work names per subscription/reminder type to prevent duplicate
schedules.

### 6.8 Free trials

Trial fields: - Trial enabled - Trial end date - Expected first paid
amount - First paid date (if different from trial end) - Reminder lead
time

Trial states: - Active trial - Ending soon - Converted to paid -
Cancelled (user-reported) - Expired / needs review

When the trial ends: - Notify the user. - Do not assume a charge
happened. - Ask the user to confirm whether it converted, was cancelled,
or should be updated. - If the user confirms conversion, convert it into
an active paid subscription and set the next renewal date.

### 6.9 Categories

Suggested defaults: - Entertainment - Music - Productivity - Cloud
storage - Shopping - Education - Fitness - Gaming - Utilities - Other

Allow custom categories later. Categories should be editable and not
tied to a fixed service catalog.

### 6.10 Search, filters, and sorting

Search: - Service name - Notes - Category

Filters: - Active / trial / paused / archived / cancelled - Category -
Billing interval - Upcoming in 7 / 30 days

Sort: - Next billing date - Highest amount - Lowest amount -
Alphabetical - Recently added

### 6.11 Data export and restore

MVP or 1.1: - Export a versioned JSON backup. - Optionally provide CSV
for spreadsheet use. - Use Android's Storage Access Framework so the
user chooses the destination. - Validate backup schema before import. -
Preview number of records before restore. - Define import behavior:
replace all data or merge; make the choice explicit. - Never silently
overwrite existing user data. - Include schema version and export
timestamp. - Do not export secrets because the app should not store
payment credentials.

### 6.12 Settings

-   Reporting currency
-   Default reminder lead time
-   Notification enable/disable
-   Default dashboard period
-   Theme: system/light/dark
-   Export data
-   Import/restore data
-   Privacy policy
-   App version and feedback
-   Delete all local data with explicit confirmation

------------------------------------------------------------------------

## 7. Main user journeys and workflows

### Journey A: First launch and first subscription

1.  User launches app.
2.  App explains the benefit and local data approach.
3.  User selects or confirms currency.
4.  User taps Add subscription.
5.  User enters service, amount, interval, and next billing date.
6.  User optionally configures a reminder.
7.  App validates and saves the record.
8.  Dashboard refreshes and shows totals/upcoming renewal.
9.  If reminders are enabled, app checks notification permission and
    schedules work.

### Journey B: Edit a subscription

1.  User opens subscription detail.
2.  Taps Edit.
3.  Changes amount, interval, date, or reminder.
4.  App validates the changes.
5.  Database transaction updates the record.
6.  Existing reminder work is cancelled.
7.  New reminder work is scheduled if enabled.
8.  Dashboard and list recompute from database state.

### Journey C: Trial ending

1.  Trial is created with trial end date and expected paid amount.
2.  Reminder is scheduled for the configured lead time.
3.  Notification opens the trial detail.
4.  User chooses converted, cancelled, or update details.
5.  App updates state and future reminders accordingly.
6.  No payment is assumed or recorded automatically.

### Journey D: Renewal date passes

1.  App identifies that the next billing date has passed.
2.  App presents a "Review renewal" state.
3.  User confirms renewed, cancelled, or date changed.
4.  If renewed, next date advances using the billing interval.
5.  If cancelled, future reminders stop.
6.  If uncertain, leave the record flagged for review.

For MVP, prefer user confirmation over silently assuming a successful
payment.

------------------------------------------------------------------------

## 8. Mermaid diagrams

The following diagrams are intended to render in Mermaid-compatible
Markdown viewers.

### 8.1 Application navigation flow

``` mermaid
flowchart TD
    A[App launch] --> B{First launch?}
    B -- Yes --> C[Welcome and privacy]
    C --> D[Currency and reminder defaults]
    D --> E[Dashboard]
    B -- No --> E
    E --> F[Subscription list]
    E --> G[Upcoming renewals]
    E --> H[Spending overview]
    E --> I[Settings]
    E --> J[Add subscription]
    F --> K[Subscription detail]
    G --> K
    K --> L[Edit]
    K --> M[Mark cancelled]
    K --> N[Archive]
    J --> O[Validate form]
    O --> P{Valid?}
    P -- No --> J
    P -- Yes --> Q[Save to local database]
    Q --> R[Schedule reminder if enabled]
    R --> E
    L --> O
```

### 8.2 Add subscription activity flow

``` mermaid
flowchart TD
    A([User taps Add]) --> B[Enter service name]
    B --> C[Enter price and currency]
    C --> D[Choose billing interval]
    D --> E[Choose next billing date]
    E --> F{Is this a free trial?}
    F -- Yes --> G[Enter trial end and expected paid amount]
    F -- No --> H[Choose reminder]
    G --> H
    H --> I[Add optional category and notes]
    I --> J[Validate fields]
    J --> K{Validation passes?}
    K -- No --> L[Show field-level errors]
    L --> B
    K -- Yes --> M[Persist subscription]
    M --> N[Schedule reminder]
    N --> O[Recalculate dashboard]
    O --> P([Show saved subscription])
```

### 8.3 Reminder scheduling and lifecycle

``` mermaid
flowchart TD
    A[Subscription saved or edited] --> B{Reminders enabled?}
    B -- No --> C[Cancel existing reminder work]
    B -- Yes --> D[Calculate reminder date]
    D --> E{Reminder date in future?}
    E -- No --> F[Show reminder cannot be scheduled for past date]
    E -- Yes --> G[Create unique WorkManager request]
    G --> H[Wait until eligible execution time]
    H --> I{Subscription still active?}
    I -- No --> J[Exit without notification]
    I -- Yes --> K{Notifications permitted?}
    K -- No --> L[Record unavailable permission state]
    K -- Yes --> M[Post renewal notification]
    M --> N[User opens detail]
    N --> O{User action}
    O -- Renewed --> P[Advance next billing date]
    O -- Cancelled --> Q[Stop future reminders]
    O -- Edit date --> A
    O -- No action --> R[Keep record for review]
```

### 8.4 Trial lifecycle

``` mermaid
stateDiagram-v2
    [*] --> ActiveTrial
    ActiveTrial --> EndingSoon: Reminder window reached
    EndingSoon --> Converted: User confirms paid conversion
    EndingSoon --> Cancelled: User confirms cancellation
    EndingSoon --> NeedsReview: Trial end passes without confirmation
    NeedsReview --> Converted: User confirms conversion
    NeedsReview --> Cancelled: User confirms cancellation
    NeedsReview --> ActiveTrial: User corrects trial date
    Converted --> ActivePaidSubscription
    ActivePaidSubscription --> Cancelled: User marks cancelled
    Cancelled --> [*]
```

### 8.5 Data architecture

``` mermaid
flowchart LR
    UI[Compose screens] --> VM[ViewModels]
    VM --> UC[Use cases]
    UC --> REPO[Repository interfaces]
    REPO --> DB[(Room database)]
    UC --> SCHED[Reminder scheduler]
    SCHED --> WM[WorkManager]
    WM --> NOTIF[Notification manager]
    DB --> FLOW[Flow streams]
    FLOW --> REPO
    REPO --> VM
    VM --> UI
    SETTINGS[DataStore settings] --> REPO
```

### 8.6 Edit and archive workflow

``` mermaid
flowchart TD
    A[Open subscription detail] --> B{Choose action}
    B -->|Edit| C[Update form]
    C --> D[Validate]
    D --> E[Update Room record]
    E --> F[Cancel old reminder]
    F --> G[Schedule new reminder]
    G --> H[Refresh UI]
    B -->|Archive| I[Confirm archive]
    I --> J[Set archived state]
    J --> K[Cancel reminders]
    K --> H
    B -->|Mark cancelled| L[Confirm user-reported cancellation]
    L --> M[Set cancelled state]
    M --> K
    B -->|Delete| N[Explicit destructive confirmation]
    N --> O[Delete record]
    O --> K
```

------------------------------------------------------------------------

## 9. Screen inventory and activity chart

  -----------------------------------------------------------------------
  Screen            Main purpose      Primary actions   Important states
  ----------------- ----------------- ----------------- -----------------
  Onboarding        Explain product   Continue, skip    First launch,
                    and privacy                         completed

  Dashboard         Spending snapshot Add, view         Empty, populated,
                                      upcoming, open    loading
                                      list              

  Subscription list Browse all        Search, filter,   Empty, no
                    records           sort, add         matches,
                                                        populated

  Add/Edit          Capture or update Save, cancel      Validation
                    data                                errors, saving

  Detail            Show one          Edit, cancel,     Active, trial,
                    subscription      archive, delete   cancelled

  Upcoming          Focus on upcoming Open detail,      No upcoming items
                    charges           change date       

  Analytics         Spending          Change            No data, one
                    breakdown         period/category   currency, mixed
                                                        currencies

  Settings          Configure app     Currency,         Permission
                                      reminders, theme, denied, defaults
                                      backup            

  Backup/Restore    Preserve data     Export, import    Invalid file,
                                                        conflict, success
  -----------------------------------------------------------------------

### Suggested bottom navigation

-   Home
-   Subscriptions
-   Insights
-   Settings

Use a floating or prominent Add action on Home and Subscriptions. Do not
add more top-level destinations until real usage justifies them.

### Dashboard wireframe (text)

``` text
┌─────────────────────────────────────┐
│ SubTrack                     Profile│
├─────────────────────────────────────┤
│ Monthly estimate                    │
│ ₹2,450                              │
│ Annual estimate: ₹29,400            │
├─────────────────────────────────────┤
│ Upcoming                            │
│ Netflix       ₹199       3 Dec      │
│ Spotify       ₹119       8 Dec      │
│ Cloud         ₹130      12 Dec      │
│                         See all     │
├─────────────────────────────────────┤
│ Trial ending soon                   │
│ Design app             5 Dec        │
├─────────────────────────────────────┤
│ Spending by category                │
│ Entertainment  ███████  55%         │
│ Productivity   ███      25%         │
│ Other          ██       20%         │
├─────────────────────────────────────┤
│ Home   Subscriptions   Insights     │
└─────────────────────────────────────┘
```

------------------------------------------------------------------------

## 10. Data model

### Subscription entity

Recommended fields:

  --------------------------------------------------------------------------
  Field                      Type                    Notes
  -------------------------- ----------------------- -----------------------
  id                         String/UUID             Stable primary key

  name                       String                  Required

  amountMinor                Long                    Amount in minor
                                                     currency units

  currencyCode               String                  ISO 4217 code

  intervalUnit               Enum                    WEEK, MONTH, YEAR, DAY

  intervalCount              Int                     e.g. 1 month, 3 months

  nextBillingDate            LocalDate               Next expected billing
                                                     date

  startDate                  LocalDate?              Optional

  categoryId                 String?                 Optional

  paymentMethodLabel         String?                 Label only; no
                                                     credentials

  status                     Enum                    ACTIVE, TRIAL, PAUSED,
                                                     CANCELLED, ARCHIVED,
                                                     NEEDS_REVIEW

  trialEndDate               LocalDate?              Required for trial

  expectedFirstChargeMinor   Long?                   Optional

  expectedFirstChargeDate    LocalDate?              Optional

  reminderLeadDays           Int?                    Null means disabled

  notes                      String?                 Optional

  createdAt                  Instant                 Audit field

  updatedAt                  Instant                 Audit field
  --------------------------------------------------------------------------

### Category entity

-   id
-   name
-   iconKey
-   isBuiltIn
-   sortOrder

### Price history entity (1.1)

-   id
-   subscriptionId
-   oldAmountMinor
-   newAmountMinor
-   currencyCode
-   effectiveDate
-   createdAt

### Settings

Store lightweight preferences in DataStore: - reportingCurrency -
defaultReminderLeadDays - notificationsEnabled - themeMode -
onboardingCompleted

### Database rules

-   Use Room migrations; never destructively reset user data during
    normal upgrades.
-   Use foreign keys where appropriate.
-   Use transactions for multi-step state changes.
-   Store dates as ISO local dates or epoch-day consistently.
-   Keep money in integer minor units or BigDecimal; do not use
    Float/Double for monetary arithmetic.
-   Derive dashboard totals from repository queries or use cases, not
    duplicated mutable totals.

------------------------------------------------------------------------

## 11. Architecture and code organization

### Recommended architecture

Use a pragmatic layered architecture. Avoid creating abstractions for
every class in a small MVP, but keep UI, domain calculations,
persistence, and scheduling separate.

``` text
app/
  navigation/
  di/
  notification/

core/
  model/
  database/
  datastore/
  designsystem/
  common/
  date/

feature/
  onboarding/
  dashboard/
  subscriptions/
  subscriptiondetail/
  analytics/
  settings/
  backup/

domain/
  subscription/
  billing/
  reminders/
```

Possible module split for a solo developer: - `:app` -
`:core:database` - `:core:model` - `:core:designsystem` -
`:feature:dashboard` - `:feature:subscriptions` - `:feature:settings`

Start as a single Gradle app module with packages if module overhead
slows down development. Extract modules when boundaries become stable.

### Data flow

1.  Compose screen sends user intent to ViewModel.
2.  ViewModel calls a use case or repository.
3.  Repository validates/coordinates domain and database work.
4.  Room emits updated data through Flow.
5.  ViewModel maps domain state to UI state.
6.  Compose recomposes from state.
7.  Reminder scheduler updates WorkManager after relevant changes.

### Core components

-   `SubscriptionRepository`
-   `SubscriptionDao`
-   `BillingCalculator`
-   `NextBillingDateCalculator`
-   `ReminderScheduler`
-   `RenewalReminderWorker`
-   `NotificationPermissionHandler`
-   `BackupExporter`
-   `BackupImporter`

### Dependency injection

Use Koin consistently for: - Database and DAO - Repository
implementations - Use cases/calculators - ViewModels - Reminder
scheduler

Keep Android-specific dependencies (Context, WorkManager,
NotificationManager) in platform/data layers rather than domain logic.

------------------------------------------------------------------------

## 12. Implementation plan: four-week solo roadmap

### Week 1 --- Foundation and core records

**Day 1: Product setup** - Finalize MVP scope. - Create project, package
structure, version catalog. - Set theme, typography, navigation shell. -
Define enums and domain models.

**Day 2: Persistence** - Add Room. - Create entities, DAO, database. -
Add repository implementation. - Write database tests.

**Day 3: Add subscription** - Build form UI. - Add validation. -
Implement create/update. - Test date and amount input.

**Day 4: List and detail** - Build subscription list. - Build detail
screen. - Implement edit, archive, delete. - Add empty and error states.

**Day 5: Recurrence calculations** - Implement annualized cost
calculations. - Implement next billing date calculations. - Add unit
tests for month-end and leap-year cases.

**Week 1 exit criteria:** A user can add, view, edit, archive, and
delete records; calculations are unit tested.

### Week 2 --- Dashboard and reminders

**Day 6: Dashboard** - Monthly and yearly totals. - Upcoming list. -
Active count and trial card. - Empty state.

**Day 7: Categories and search** - Category selection. - Search,
filters, sort. - List state restoration.

**Day 8: Reminder scheduler** - Add WorkManager dependency. - Create
unique work per subscription. - Implement cancellation/rescheduling. -
Test date calculations separately from actual delivery.

**Day 9: Notifications** - Notification channel. - Android 13+
permission flow. - Notification tap navigation. - Permission-denied
explanation.

**Day 10: Trial flow** - Trial fields. - Trial reminder. -
Conversion/cancel/review actions.

**Week 2 exit criteria:** Dashboard is useful; renewal and trial
reminder workflows are implemented and tested.

### Week 3 --- Polish, backup, and reliability

**Day 11: Insights** - Category breakdown. - Upcoming 7/30 days. -
Currency-safe summaries.

**Day 12: Settings** - Currency preference. - Theme. - Default
reminder. - Notification status.

**Day 13: Export** - Versioned JSON export. - CSV export if time
permits. - Storage Access Framework integration.

**Day 14: Import** - Schema validation. - Preview and explicit
replace/merge choice. - Error handling.

**Day 15: UX polish** - Loading, empty, error, and confirmation
states. - Accessibility labels. - Large font and dark theme checks.

**Week 3 exit criteria:** User can preserve data; app is coherent and
resilient.

### Week 4 --- Testing and release

**Day 16--17: Automated tests** - Domain unit tests. - DAO tests. -
ViewModel tests. - Reminder scheduling tests using a testable scheduler
abstraction.

**Day 18: Device testing** - Test on at least one Android 13+ device and
one older supported API level. - Test reboot, app update, permission
denial, battery restrictions, and timezone changes.

**Day 19: Privacy and store readiness** - Privacy policy. - Data safety
form review. - App icon, screenshots, store listing. - Verify no
unnecessary permissions.

**Day 20: Release candidate** - Internal testing track. - Fix critical
bugs. - Verify backup/restore. - Publish a staged production rollout
when ready.

A four-week schedule is a target, not a guarantee. Reduce scope rather
than shipping unreliable reminders or unsafe data handling.

------------------------------------------------------------------------

## 13. Testing strategy

### Unit tests

**Billing calculations** - Weekly × 52. - Monthly × 12. - Quarterly ×
4. - Half-yearly × 2. - Yearly × 1. - Zero-cost trial. - Large amounts
and currency minor units. - Mixed-currency totals excluded from a
single-currency total.

**Date calculations** - Monthly renewal from January 31. - Monthly
renewal from February 28/29. - Leap-year transitions. - Yearly renewal
from February 29. - Month-end behavior must be explicitly defined and
consistent. - Timezone changes should not shift a date-only billing date
unexpectedly.

**State transitions** - Trial to paid. - Trial to cancelled. - Active to
cancelled. - Active to archived. - Archived record excluded from
totals. - Cancelled record has no future reminders.

### Integration tests

-   DAO insert/update/delete.
-   Repository Flow updates.
-   Work scheduling and cancellation.
-   Notification permission denied.
-   Backup export/import round trip.
-   Invalid backup file.
-   Duplicate import handling.

### Manual QA checklist

-   [ ] Add a monthly subscription.
-   [ ] Add an annual subscription.
-   [ ] Add a free trial.
-   [ ] Edit the next billing date.
-   [ ] Change reminder lead time.
-   [ ] Archive a subscription.
-   [ ] Mark a subscription cancelled.
-   [ ] Confirm totals update correctly.
-   [ ] Deny notification permission.
-   [ ] Re-enable notifications from system settings.
-   [ ] Reboot device and verify scheduled work remains.
-   [ ] Change device timezone.
-   [ ] Export and restore backup.
-   [ ] Use app with no internet.
-   [ ] Test large font and screen reader.
-   [ ] Test dark mode.

------------------------------------------------------------------------

## 14. Privacy, security, and compliance

-   Do not request SMS, call-log, contacts, or accessibility permissions
    for the MVP.
-   Do not store full card numbers, CVV, bank passwords, or UPI PINs.
-   Keep local data private to the app sandbox.
-   Use Android's document picker for user-controlled exports.
-   Explain exactly what backup contains and where it is stored.
-   If cloud sync is introduced, use authenticated access, encryption in
    transit, and a clear deletion/export policy.
-   Avoid sending subscription names or financial details to analytics.
-   Use privacy-preserving, opt-in crash/usage analytics only if needed.
-   Publish an accurate privacy policy and complete Play Console Data
    safety disclosures based on the actual implementation.
-   Provide an in-app way to delete local data.
-   Never state that a reminder guarantees a merchant will not charge
    the user.

------------------------------------------------------------------------

## 15. Monetization strategy

### Recommended approach: Free core + one-time Pro unlock

The app's core value should remain usable for free. Avoid making users
pay just to see their total spending.

**Free** - Up to a generous number of subscriptions (or unlimited
initially). - Manual add/edit/archive. - Dashboard totals. - Basic
reminders. - Basic categories and search.

**Pro (potential features)** - Unlimited custom categories. - Advanced
analytics and spending trends. - Multiple reporting views. - Price
history. - Home screen widgets. - CSV export and richer backup tools. -
Multiple profiles/households, if implemented.

### Pricing experiments

For an India-first audience, test a low one-time price rather than
assuming a subscription model is appropriate. Example test ranges: -
₹99--₹199 one-time introductory unlock. - ₹249--₹499 one-time full Pro
unlock.

These are hypotheses for testing, not validated market prices. Check
current Google Play Billing requirements and regional pricing before
release.

### Avoid early monetization mistakes

-   Do not show intrusive ads around financial data.
-   Do not sell or share user subscription data.
-   Do not add a recurring fee before delivering ongoing premium value.
-   Do not build expensive cloud features before validating willingness
    to pay.

------------------------------------------------------------------------

## 16. Analytics and product validation

Track only events needed to understand product usefulness. Avoid
collecting service names or exact amounts in analytics.

Suggested privacy-conscious events: - `onboarding_completed` -
`subscription_created` - `subscription_edited` -
`subscription_archived` - `reminder_enabled` -
`reminder_permission_granted` - `reminder_permission_denied` -
`trial_created` - `backup_exported` - `backup_imported` -
`pro_screen_viewed` - `purchase_completed`

### Early success metrics

For the first 100--500 users, focus on: - Activation: percentage who add
at least one subscription. - Time to first subscription. - Subscriptions
added per activated user. - Weekly active users. - Reminder opt-in
rate. - 7-day and 30-day retention. - Backup usage and restore
success. - Crash-free sessions. - Qualitative feedback about missed or
confusing reminders.

Do not optimize for downloads alone. The strongest early signal is
whether users keep their list accurate and return around renewal dates.

### Validation before full build

1.  Interview 8--12 people who manage multiple subscriptions.
2.  Ask how they currently remember renewals.
3.  Ask about the last time they forgot a trial or payment.
4.  Show a clickable prototype.
5.  Ask users to add 3 real subscriptions.
6.  Observe whether they understand monthly vs annual cost.
7.  Run a small closed test before adding advanced features.

Do not lead interviews by asking "Would you use this app?" Ask about
actual past behavior.

------------------------------------------------------------------------

## 17. Risks and mitigations

  -----------------------------------------------------------------------
  Risk                    Why it matters          Mitigation
  ----------------------- ----------------------- -----------------------
  Reminder delivery is    WorkManager is not an   Describe reminders as
  delayed                 exact alarm             best-effort; test
                                                  device conditions

  Users expect automatic  Product name/category   State clearly that
  cancellation            can create wrong        tracking is not
                          expectations            cancellation

  Date calculation bugs   Month-end and leap-year Centralize recurrence
                          behavior is subtle      logic and test edge
                                                  cases

  Mixed currencies        Adding INR and USD is   Separate totals by
  distort totals          misleading              currency

  Users do not maintain   Manual entry creates    Fast add flow,
  records                 friction                templates, optional
                                                  fields

  Data loss               Local-only storage can  Export/restore early;
                          be lost with device     later offer optional
                                                  encrypted backup

  Scope creep             Too many features delay Keep integrations and
                          launch                  AI out of MVP

  Weak differentiation    Many trackers exist     Focus on privacy, trial
                                                  lifecycle, and
                                                  transparent cost
                                                  estimates
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 18. Release checklist

### Product

-   [ ] MVP scope complete.
-   [ ] First-run experience understandable.
-   [ ] Empty states guide users.
-   [ ] Monthly/yearly calculations verified.
-   [ ] Trial flow tested.
-   [ ] Mixed-currency behavior clearly labeled.

### Android

-   [ ] Minimum SDK selected intentionally.
-   [ ] Notification permission handled.
-   [ ] Notification channel created.
-   [ ] WorkManager unique work used.
-   [ ] Database migrations tested.
-   [ ] Process death and reboot tested.
-   [ ] Accessibility and dark mode checked.

### Privacy and Play Store

-   [ ] Privacy policy published.
-   [ ] Data safety answers match actual behavior.
-   [ ] Permissions justified.
-   [ ] Store screenshots and description ready.
-   [ ] App content and target audience declarations accurate.
-   [ ] Billing implementation tested if Pro is included.

### Operations

-   [ ] Crash reporting configured only if needed and disclosed.
-   [ ] Feedback contact available.
-   [ ] Backup/restore tested.
-   [ ] Release notes prepared.
-   [ ] Staged rollout plan ready.

------------------------------------------------------------------------

## 19. Suggested backlog after MVP

Prioritize based on user feedback, not novelty.

**Potential 1.1** - Home screen widget showing next renewal. - Price
increase history. - Custom categories. - CSV export. - Calendar view. -
Multiple reminders per subscription.

**Potential 1.2** - Optional encrypted cloud backup. - Multi-device
sync. - Household profiles. - Receipt attachment. - Subscription
templates.

**Research-only ideas** - Email receipt parsing. - SMS transaction
detection. - AI categorization. - Merchant cancellation guidance. -
Automatic recurring payment detection.

These later ideas can introduce sensitive permissions, backend costs,
provider dependencies, and privacy obligations. Validate each before
implementation.

------------------------------------------------------------------------

## 20. Final recommended build order

Build in this order:

1.  Domain model and recurrence calculations.
2.  Room database and repository.
3.  Add/edit subscription flow.
4.  Subscription list and detail.
5.  Dashboard totals and upcoming renewals.
6.  Reminder scheduler and notification permissions.
7.  Trial lifecycle.
8.  Search, categories, filters.
9.  Settings and currency behavior.
10. Backup and restore.
11. Tests, accessibility, privacy review.
12. Closed testing and Play Store release.

### Definition of a successful MVP

A person can install SubTrack, add their real subscriptions in a few
minutes, understand their recurring cost, receive a useful best-effort
reminder before a renewal, and retain control of their data without
creating an account.

That is the product to ship first. Everything else is a hypothesis until
users demonstrate that they need it.
