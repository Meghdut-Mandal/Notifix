<img src="https://r2cdn.perplexity.ai/pplx-full-logo-primary-dark%402x.png" style="height:64px;margin-right:32px"/>

## MVP Development Plan: Android Notification Spam Blocker App

### Project Overview

**App Name:** NotifyGuard (Notification Spam Blocker)

**Architecture:** MVVM (Model-View-ViewModel) with Clean Architecture principles

**UI Framework:** Jetpack Compose with Material 3

**Key Technologies:**

- NotificationListenerService for notification interception
- Room Database for local data persistence
- Hilt for Dependency Injection
- Jetpack Compose with Material 3 for UI
- Kotlin Coroutines \& Flow for asynchronous operations
- DataStore for preferences management

**Target Platform:** Android 8.0 (API 26) and above

***

### Project Architecture Overview

**Layers:**

1. **Presentation Layer** (UI + ViewModels)
2. **Domain Layer** (Use Cases)
3. **Data Layer** (Repository, Data Sources, Room Database)

**Package Structure:**

```
com.notifyguard
├── presentation
│   ├── main
│   ├── onboarding
│   ├── notifications
│   ├── settings
│   ├── blocklist
│   └── components
├── domain
│   ├── model
│   ├── usecase
│   └── repository
├── data
│   ├── local
│   │   ├── database
│   │   ├── dao
│   │   └── entity
│   ├── repository
│   └── preferences
└── service
```


***

### Core Features for MVP

1. **NotificationListenerService** - Monitor and cancel spam notifications
2. **Notification List Screen** - Display intercepted notifications
3. **Filter Management** - Add/edit/delete keyword-based filters
4. **Block List** - Manage blocked apps
5. **Onboarding Flow** - Setup permissions and explain functionality
6. **Settings Screen** - Configure app behavior
7. **Notification Statistics** - Show blocked count

***

## 6-Week Development Timeline

### **Week 1: Project Setup \& Foundation**

#### Days 1-2: Initial Setup

- Configure build.gradle files with all dependencies[^3][^4][^5]
    - Hilt for DI[^4][^6][^3]
    - Room Database[^7][^8][^9][^10]
    - Compose Material 3[^11][^12][^13]
    - Navigation Compose
    - DataStore Preferences[^14][^15]
    - Kotlin Coroutines \& Flow
- Setup Hilt application class with @HiltAndroidApp[^6][^3][^4]
- Create base package structure
- Configure AndroidManifest.xml with required permissions[^16][^17]
    - BIND_NOTIFICATION_LISTENER_SERVICE
    - POST_NOTIFICATIONS (Android 13+)[^18][^19]


#### Days 3-4: Database Layer

- Define Room entities[^8][^9][^10]
    - NotificationEntity (id, packageName, title, text, timestamp, isBlocked, appName, icon)
    - FilterEntity (id, keyword, filterType, isEnabled, createdDate)
    - BlockedAppEntity (id, packageName, appName, blockCount, lastBlockedTime)
- Create DAOs for each entity[^9][^8]
    - NotificationDao with queries (getAll, insert, delete, getByDateRange, getBlockedCount)
    - FilterDao (getAll, insert, update, delete, getActiveFilters)
    - BlockedAppDao (getAll, insert, update, delete, getBlockedApps)
- Setup Room Database with migration strategy[^10][^20][^8]
- Create Hilt module for database provision[^8][^4]


#### Days 5-7: Repository \& Domain Layer

- Create repository interfaces in domain layer[^21]
- Implement repository classes in data layer[^21]
    - NotificationRepository
    - FilterRepository
    - BlockedAppRepository
- Create DataStore preferences manager[^15][^14]
    - Store user settings (isServiceEnabled, notificationCount, filteringEnabled)
- Implement use cases[^21]
    - GetNotificationsUseCase
    - AddFilterUseCase
    - BlockAppUseCase
    - GetStatisticsUseCase
    - UpdateSettingsUseCase

***

### **Week 2: NotificationListenerService Implementation**

#### Days 1-3: Core Service

- Create NotificationListenerService class[^22][^17][^23][^16]
    - Override onNotificationPosted()[^16][^22]
    - Override onNotificationRemoved()[^22]
    - Override onListenerConnected()[^16]
- Implement notification filtering logic[^24][^25][^26]
    - Check against keyword filters[^27][^25]
    - Check against blocked apps list
    - Check notification category and importance
- Implement notification cancellation[^23][^28][^29]
    - Use cancelNotification(key) method[^29][^23]
- Store intercepted notifications to Room database[^22]
- Update statistics counters


#### Days 4-5: Spam Detection Logic

- Create spam detection algorithm[^30][^25][^26][^24]
    - Define spam keyword patterns[^25][^26][^31][^24]
        - Promotional: "discount", "offer", "sale", "promo", "deal", "limited time"[^26][^31][^25]
        - Urgency: "act now", "urgent", "last chance", "expires today"[^25][^26]
        - Financial: "cashback", "earn money", "free money", "reward"[^26][^25]
        - Ads: "advertisement", "sponsored", "ad", "promotion"
    - Pattern matching utilities
    - App category filtering (games, shopping with promotional patterns)
- Implement confidence scoring system
- Create notification analyzer utility


#### Days 6-7: Service Management

- Create foreground service notification[^22]
- Implement service lifecycle management
- Add broadcast receiver for communication[^22]
- Create helper class to check NotificationListenerService status[^32][^22]
- Implement service restart mechanism

***

### **Week 3: UI Foundation \& Onboarding**

#### Days 1-2: Material 3 Theme Setup

- Create Material 3 color scheme[^12][^13][^11]
    - Define light and dark color palettes
    - Implement dynamic color support (Android 12+)[^13][^11]
- Setup typography scale[^12][^13]
- Define shape system[^13][^12]
- Create custom theme composable[^11]


#### Days 3-4: Onboarding Flow

- Create onboarding navigation graph
- Design welcome screen composable[^33][^34][^35][^36]
    - App value proposition
    - Feature highlights with icons
- Create permission request screen[^37][^38][^18][^33]
    - NotificationListenerService permission flow[^17][^16][^22]
    - POST_NOTIFICATIONS permission (Android 13+)[^19][^18]
    - Show rationale before requesting[^37][^33]
- Create permission priming screens[^34][^39]
    - Explain why permissions are needed
    - Show benefits clearly
- Implement settings intent to enable NotificationListenerService[^40][^17][^22]
- Add skip/continue navigation logic
- Store onboarding completion status in DataStore


#### Days 5-7: Main Screen Structure

- Setup Navigation Component for Compose
- Create main scaffold with bottom navigation bar[^41][^11]
- Implement navigation destinations
    - Home/Dashboard
    - Notifications List
    - Block List
    - Settings
- Create custom TopAppBar component[^41][^11]
- Implement navigation state management with ViewModel

***

### **Week 4: Main Features - Notifications \& Filters**

#### Days 1-3: Notifications List Screen

- Create NotificationsViewModel[^42][^21]
    - Collect Flow from repository[^42]
    - Manage UI state with StateFlow[^42][^21]
    - Implement filtering and sorting logic
- Design notifications list UI[^41]
    - LazyColumn for performance[^42]
    - Notification item card with app icon, title, text, timestamp
    - Swipe actions (delete, block app)
    - Empty state placeholder
    - Loading indicator
- Implement pull-to-refresh
- Add filter chips (All, Blocked, Allowed)
- Create notification detail bottom sheet[^41]


#### Days 4-5: Filter Management Screen

- Create FiltersViewModel
    - Load active filters
    - Add/update/delete filter operations
    - Toggle filter enable/disable
- Design filters list UI[^41]
    - Display keyword filters with enable toggle
    - FAB to add new filter[^41]
    - Edit/delete actions
- Create add/edit filter dialog[^41]
    - Text field for keyword input
    - Filter type selection (contains, exact match, regex)
    - Save/cancel actions
- Implement filter validation logic


#### Days 6-7: Block List Screen

- Create BlockListViewModel
    - Load blocked apps from database
    - Unblock app functionality
    - Show blocking statistics
- Design block list UI[^41]
    - LazyColumn with app items
    - App icon, name, block count
    - Unblock button
    - Search functionality
- Create app picker dialog for manual blocking
    - Get installed apps list
    - Filter system apps
    - Search apps by name

***

### **Week 5: Settings \& Dashboard**

#### Days 1-3: Settings Screen

- Create SettingsViewModel[^43][^44][^45]
    - Load user preferences from DataStore
    - Update preferences
- Design settings UI with preference items[^44][^46][^43]
    - Service enable/disable toggle
    - Auto-block promotional notifications switch
    - Notification categories to monitor
    - Blocked notification action (silent/cancel)
    - Export/import filters
    - Clear all data option
    - About section
- Implement preference composables[^43][^44]
    - SwitchPreference component[^44][^43]
    - ListPreference component
    - PreferenceCategory component
- Add navigation to specific system settings[^40]


#### Days 4-5: Dashboard Screen

- Create DashboardViewModel
    - Calculate statistics (blocked count, saved interruptions, top blocked apps)
    - Load recent blocked notifications
- Design dashboard UI[^41]
    - Statistics cards with Material 3 styling[^11][^41]
        - Total blocked notifications
        - Today's blocks
        - Weekly trend
    - Top blocked apps chart (simple list with counts)
    - Recent activity list
    - Quick actions (add filter, view blocks)
- Implement data refresh logic


#### Days 6-7: Polish \& Refinements

- Add app icons and branding elements
- Implement error handling UI
    - Error snackbars[^41]
    - Retry mechanisms
- Add loading states across screens
- Implement empty states with illustrations
- Create confirmation dialogs for destructive actions[^41]
- Add haptic feedback for user actions

***

### **Week 6: Integration, Polish \& Final Testing**

#### Days 1-2: Service Integration Testing

- Test NotificationListenerService with real apps
- Verify notification filtering accuracy[^47][^48]
- Test service persistence across device reboots
- Handle edge cases (rapid notifications, null values)
- Test database operations under load
- Verify memory management


#### Days 3-4: UI/UX Polish

- Implement smooth animations and transitions
- Add Material 3 motion patterns[^13]
- Refine color contrast and accessibility[^11]
- Implement dark theme support[^13][^11]
- Add content descriptions for accessibility
- Test on different screen sizes
- Optimize performance (recomposition, LazyColumn)


#### Days 5: Bug Fixes \& Optimization

- Fix reported bugs from internal testing
- Optimize database queries[^20][^8]
- Reduce app size (ProGuard rules)
- Implement proper error logging
- Handle permission denial gracefully
- Add analytics events (optional for MVP)


#### Days 6-7: Final Review \& Documentation

- Code review and refactoring
- Remove test/debug code
- Add code documentation
- Create README with setup instructions
- Prepare MVP for release
- Build signed APK
- Conduct final walkthrough

***

## Technical Implementation Details

### Key Classes Structure

**NotificationListenerService Implementation:**

```kotlin
@AndroidEntryPoint
class NotificationMonitorService : NotificationListenerService() {
    
    @Inject lateinit var notificationRepository: NotificationRepository
    @Inject lateinit var filterRepository: FilterRepository
    
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        // Analyze and filter notification
        // Cancel if spam detected
    }
}
```

**ViewModel Pattern:**

```kotlin
@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val getNotificationsUseCase: GetNotificationsUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<NotificationsUiState>(Loading)
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()
}
```


### Dependencies (build.gradle)

```gradle
// Compose
implementation "androidx.compose.ui:ui:1.6.0"
implementation "androidx.compose.material3:material3:1.2.0"

// Hilt
implementation "com.google.dagger:hilt-android:2.50"
kapt "com.google.dagger:hilt-compiler:2.50"

// Room
implementation "androidx.room:room-runtime:2.6.1"
implementation "androidx.room:room-ktx:2.6.1"
kapt "androidx.room:room-compiler:2.6.1"

// DataStore
implementation "androidx.datastore:datastore-preferences:1.0.0"

// Navigation
implementation "androidx.navigation:navigation-compose:2.7.6"
```


### Spam Keywords Categories

Based on research, implement these spam detection categories:[^31][^24][^30][^25][^26]

**Promotional Terms:** discount, offer, sale, deals, cashback, voucher, coupon, promo code, limited offer, exclusive deal, special price[^31][^25][^26]

**Urgency Words:** urgent, act now, limited time, expires, last chance, hurry, immediate, today only, don't miss, final hours[^25][^26][^31]

**Financial Terms:** earn money, free money, win cash, prize, lottery, gambling, investment, credit score, debt relief[^26][^31][^25]

**Advertisements:** sponsored, advertisement, promoted, marketing, campaign[^24][^30]

***

## Deliverables

1. Fully functional Android app with Jetpack Compose UI
2. NotificationListenerService implementation for spam detection
3. Room database with proper architecture
4. MVVM architecture with clean separation of concerns
5. Hilt dependency injection setup
6. Material 3 themed UI with dark mode support
7. Complete onboarding flow with permission handling
8. Settings screen with DataStore preferences
9. Signed APK ready for distribution

***

## Notes for Implementation

- Focus on core functionality first - notification interception and basic filtering[^17][^16][^22]
- Use StateFlow over LiveData for better Compose integration[^42]
- Implement proper error handling throughout the service lifecycle[^22]
- Keep spam detection rules simple and extensible for MVP[^47][^24][^25]
- Ensure service runs reliably as a foreground service
- Follow Material 3 design guidelines for consistent UI[^49][^11][^13]
- Test thoroughly on different Android versions (especially Android 13+ for notification permissions)[^18][^19]
- Handle edge cases where NotificationListenerService gets killed by system
- Implement proper database migrations from day one[^20][^8]

This 6-week timeline provides a realistic schedule for a senior engineer to build a production-ready MVP with all essential features, proper architecture, and a polished user experience.
<span style="display:none">[^50][^51][^52][^53][^54][^55][^56][^57][^58][^59][^60][^61][^62][^63][^64][^65][^66][^67][^68][^69][^70][^71][^72][^73][^74][^75][^76][^77][^78][^79][^80][^81][^82][^83][^84][^85][^86][^87][^88][^89][^90][^91][^92][^93][^94][^95][^96]</span>

<div align="center">⁂</div>

[^1]: https://www.reddit.com/r/Kotlin/comments/1kcumo5/ideal_architecture_for_jetpack_compose_mvvm_clean/

[^2]: https://developer.android.com/develop/ui/compose/performance/bestpractices

[^3]: https://write.agrevolution.in/dependency-injection-in-android-with-hilt-part-1-6c19d06ec2bd

[^4]: https://developer.android.com/training/dependency-injection/hilt-android

[^5]: https://vtsen.hashnode.dev/how-to-implement-hilt-in-android-app

[^6]: https://www.geeksforgeeks.org/android/dagger-hilt-in-android-with-example/

[^7]: https://www.youtube.com/watch?v=DNLOC6syy1Q

[^8]: https://stackoverflow.com/questions/79688065/whats-a-minimal-way-to-implement-room-database-in-jetpack-compose

[^9]: https://dev.to/aseemwangoo/using-room-in-jetpack-compose-44a5

[^10]: https://github.com/alexmamo/RoomJetpackCompose

[^11]: https://proandroiddev.com/getting-started-with-material-design-3-in-jetpack-compose-e2e6db2b9fce

[^12]: https://codelabs.developers.google.com/jetpack-compose-theming

[^13]: https://developer.android.com/develop/ui/compose/designsystems/material3

[^14]: https://developer.android.com/codelabs/android-preferences-datastore

[^15]: https://www.kodeco.com/books/saving-data-on-android/v2.0/chapters/5-jetpack-datastore

[^16]: https://github.com/Chagall/notification-listener-service-example

[^17]: https://developer.android.com/reference/android/service/notification/NotificationListenerService

[^18]: https://stackoverflow.com/questions/77313705/how-to-request-notification-permission-in-jetpack-compose-with-a-button

[^19]: https://developer.android.com/develop/ui/views/notifications/notification-permission

[^20]: https://developer.android.com/codelabs/basic-android-kotlin-compose-persisting-data-room

[^21]: https://blog.stackademic.com/mvvm-architecture-and-package-structure-with-jetpack-compose-7158ab583767

[^22]: https://www.javacodegeeks.com/2013/10/android-notificationlistenerservice-example.html

[^23]: https://learn.microsoft.com/en-us/dotnet/api/android.service.notification.notificationlistenerservice.cancelnotification?view=net-android-35.0

[^24]: https://affiliates.bloodstock.uk.com/how-to-stop-spam-notifications-on-android/

[^25]: https://blog.mystrika.com/spam-trigger-words/

[^26]: https://respona.com/blog/spam-words/

[^27]: https://stackoverflow.com/questions/41990634/detect-if-incoming-message-has-keyword

[^28]: http://weimenglee.blogspot.com/2014/03/android-tip-notification-listener.html

[^29]: https://emanual.github.io/Android-docs/reference/android/service/notification/NotificationListenerService.html

[^30]: https://help.moengage.com/hc/en-us/articles/39023078633876-Google-Chrome-Spam-Filter-for-Web-Push-Notifications-on-Android

[^31]: https://mailmeteor.com/blog/spam-words

[^32]: https://stackoverflow.com/questions/77686298/how-to-use-notificationlistenerservice-in-android-14

[^33]: https://developers.home.google.com/apis/android/onboarding-guidance

[^34]: https://www.justinmind.com/ux-design/user-onboarding

[^35]: https://uxcam.com/blog/10-apps-with-great-user-onboarding/

[^36]: https://userpilot.com/blog/app-onboarding-best-practices/

[^37]: https://www.droidcon.com/2024/09/15/jetpack-compose-handling-permissions-github-video-preview/

[^38]: https://google.github.io/accompanist/permissions/

[^39]: https://adapty.io/blog/mobile-app-onboarding/

[^40]: https://www.geeksforgeeks.org/kotlin/android-jetpack-compose-open-specific-settings-screen/

[^41]: https://github.com/Dinesh2510/Jetpack-Compose-UI-Components-Material-3

[^42]: https://tomasgis.com/creating-lists-in-android-jetpack-compose-using-mvvm-with-viewmodel-in-kotlin-dcfc76945ae7

[^43]: https://stackoverflow.com/questions/68718655/building-a-preference-screen-with-android-jetpack-compose

[^44]: https://composeexamples.com/components/application-ui/screens/settings

[^45]: https://www.reddit.com/r/androiddev/comments/12i0al0/whats_modern_approach_to_handling_preferences_ui/

[^46]: https://github.com/alorma/Compose-Settings

[^47]: https://research.manchester.ac.uk/files/255250763/Accepted_Not_Published_Extracting_behavioural_features_from_smartphone_notifications.pdf

[^48]: https://yaoguopku.github.io/papers/Li-BigData-18.pdf

[^49]: https://m3.material.io/develop/android/jetpack-compose

[^50]: https://www.scribd.com/document/939375785/SMS-Spam-Filter-Project-Documentation

[^51]: https://ijrpr.com/uploads/V4ISSUE5/IJRPR12727.pdf

[^52]: https://www.droidcon.com/2023/01/05/jetpack-compose-migration-best-practices-and-strategies/

[^53]: https://github.com/snehadalvi/SMSSpamFilter

[^54]: https://github.com/aj3423/SpamBlocker

[^55]: https://blog.stackademic.com/exploring-the-notification-listener-service-in-android-7db54d65eca7

[^56]: https://kudosity.com/resources/articles/the-android-spam-filter-the-hidden-barrier-to-sms-visibility

[^57]: https://www.youtube.com/watch?v=EblILs35j-M

[^58]: https://proandroiddev.com/mvvm-does-everything-mvi-promises-7ed51af56cc2

[^59]: https://developer.android.com/develop/connectivity/telecom/dialer-app/screen-calls

[^60]: https://www.tutorialspoint.com/how-to-detect-a-new-android-notification

[^61]: https://blog.devgenius.io/android-developer-interview-questions-mastering-jetpack-compose-mvvm-clean-architecture-di-e97c2bd7952e

[^62]: https://blog.stackademic.com/notifications-in-android-w-jetpack-compose-firebase-integration-37048e300717

[^63]: https://android.gadgethacks.com/news/chromes-ai-filter-blocks-30-of-spam-notifications/

[^64]: https://stackoverflow.com/questions/23668219/notificationlistenerservice-cancelnotification-wont-work

[^65]: https://www.youtube.com/watch?v=euDQ4zdAfnk

[^66]: https://www.activecampaign.com/blog/spam-words

[^67]: https://android.googlesource.com/platform/frameworks/base/+/4600f9b/core/java/android/service/notification/NotificationListenerService.java

[^68]: https://github.com/farimarwat/PermissionMateCompose-Example

[^69]: https://github.com/Yubyf/DataStorePreferences

[^70]: https://proandroiddev.com/forbidden-love-of-preference-and-datastore-part-1-7770e8d98604

[^71]: https://www.youtube.com/watch?v=bbMsuI2p1DQ

[^72]: https://developer.android.com/training/data-storage/shared-preferences

[^73]: https://developer.android.com/jetpack/androidx/releases/room

[^74]: https://blog.mindorks.com/dagger-hilt-tutorial

[^75]: https://stackoverflow.com/questions/66067126/how-to-implement-datastore-in-java-based-android-app

[^76]: https://proandroiddev.com/storing-data-in-local-database-like-a-boss-introducing-room-in-compose-multiplatform-2e39781c7b6a

[^77]: https://dagger.dev/hilt/

[^78]: https://www.netguru.com/blog/mvp-timeline

[^79]: https://lunka.tech/blog/mvp-timeline-how-long-does-it-take-to-build-an-mvp/

[^80]: https://www.scnsoft.com/software-development/mvp

[^81]: https://instantly.ai/blog/spam-trigger-words/

[^82]: https://solveit.dev/blog/guide-mvp-development

[^83]: https://www.youtube.com/watch?v=h7K4n9C2jkI

[^84]: https://boxward.com/spam-words-checker-list-of-741-spam-words/

[^85]: https://inoxoft.com/blog/software-development-time-estimation-how-to-calculate-hours-for-building-product-mvp/

[^86]: https://fullscale.io/blog/software-development-project-timeline/

[^87]: https://www.smscountry.com/blog/spam-words-list/

[^88]: https://www.atlassian.com/agile/product-management/minimum-viable-product

[^89]: https://discovery.ucl.ac.uk/10051130/1/Mehrotra_PrefMiner_GetMobile.pdf

[^90]: https://developer.android.com/develop/ui/views/notifications

[^91]: https://developer.android.com/develop/ui/compose/documentation

[^92]: https://m2.material.io/design/platform-guidance/android-notifications.html

[^93]: https://developers.google.com/machine-learning/guides/rules-of-ml

[^94]: https://www.techaheadcorp.com/blog/19-mobile-app-onboarding-best-practices-examples/

[^95]: https://dl.acm.org/doi/full/10.1145/3732365.3732426

[^96]: https://proandroiddev.com/creating-pixel-perfect-ui-with-jetpack-compose-17376455f16b

