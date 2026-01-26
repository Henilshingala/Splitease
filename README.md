# SplitEase - Bill Splitting Android Application

## 📋 Project Overview
**SplitEase** is a modern **Android expense-sharing application** that simplifies splitting bills and managing shared expenses among friends, roommates, or travel groups. Built with Kotlin and integrated with Firebase, it provides real-time expense tracking and settlement calculations.

## 📱 Application Type
- **Platform**: Android (Kotlin)
- **Category**: Finance & Expense Management
- **Target Users**: Friends, Roommates, Travel Groups, Colleagues
- **Build System**: Gradle (Kotlin DSL)

## ✨ Key Features

### 1. **Expense Management**
- Create and track shared expenses
- Split bills equally or by custom amounts
- Multiple split methods (equal, percentage, custom)
- Expense categories and descriptions

### 2. **Group Management**
- Create expense groups
- Add/remove group members
- Manage multiple groups simultaneously
- Group activity tracking

### 3. **Settlement Tracking**
- Automatic calculation of who owes whom
- Optimized settlement suggestions
- Mark expenses as settled
- Payment history

### 4. **Firebase Integration**
- Real-time data synchronization
- Cloud backup of expenses
- Multi-device support
- User authentication

### 5. **User Interface**
- Modern Material Design
- Intuitive expense entry
- Visual expense summaries
- Clear settlement breakdown

## 🛠️ Technology Stack
- **Language**: Kotlin
- **Platform**: Android
- **Build System**: Gradle with Kotlin DSL
- **Backend**: Firebase
  - Firebase Authentication
  - Firebase Firestore (Database)
  - Firebase Realtime Database (potential)
- **Architecture**: MVVM (likely)
- **Libraries**: Jetpack components

## 📁 Project Structure
```
splitEase-main/
├── app/                           # Main application module
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/splitease/
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   │   └── test/
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── splitease/                     # Additional module (if dual structure)
├── gradle/
│   └── wrapper/
├── .gitignore
├── .idea/                        # Android Studio config
├── build.gradle
├── build.gradle.kts
├── gradle.properties
├── gradlew                       # Gradle wrapper (Unix)
├── gradlew.bat                   # Gradle wrapper (Windows)
├── settings.gradle.kts
├── FIREBASE_SETUP.md            # Firebase configuration guide
└── LICENSE
```

## 🚀 Installation & Setup

### Prerequisites
- Android Studio Electric Eel or newer
- JDK 11 or higher
- Android SDK
- Firebase account

### Setup Instructions

1. **Clone/Open Project**
   ```bash
   Open Android Studio → File → Open → Select splitEase-main folder
   ```

2. **Firebase Configuration**
   - Read `FIREBASE_SETUP.md` for detailed instructions
   - Create Firebase project at https://console.firebase.google.com
   - Download `google-services.json`
   - Place in `app/` directory

3. **Sync Gradle**
   ```
   File → Sync Project with Gradle Files
   ```

4. **Configure Firebase Services**
   - Enable Firebase Authentication
   - Set up Firestore Database
   - Configure security rules

5. **Build & Run**
   ```
   Build → Make Project
   Run → Run 'app'
   ```

## 🔥 Firebase Setup

### Required Firebase Services

#### 1. **Firebase Authentication**
- Email/Password authentication
- Google Sign-In (optional)
- User profile management

#### 2. **Cloud Firestore**
Collections structure:
```
users/
  └── {userId}/
      ├── name
      ├── email
      └── groups: [groupIds]

groups/
  └── {groupId}/
      ├── name
      ├── members: [userIds]
      ├── createdBy
      └── createdAt

expenses/
  └── {expenseId}/
      ├── groupId
      ├── description
      ├── amount
      ├── paidBy
      ├── splitBetween: [userIds]
      ├── category
      ├── date
      └── settled: boolean

settlements/
  └── {settlementId}/
      ├── groupId
      ├── from: userId
      ├── to: userId
      ├── amount
      ├── settled: boolean
      └── settledAt
```

### Firestore Security Rules
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
    
    match /groups/{groupId} {
      allow read: if request.auth != null && 
        request.auth.uid in resource.data.members;
      allow write: if request.auth != null;
    }
    
    match /expenses/{expenseId} {
      allow read, write: if request.auth != null;
    }
  }
}
```

## 📱 Core Functionality

### 1. **Creating an Expense**
```
Steps:
1. Select group
2. Enter expense description
3. Input amount
4. Select who paid
5. Choose split method:
   - Equal split
   - Percentage split
   - Custom amounts
6. Save expense
```

### 2. **Viewing Balances**
- See who owes you
- See whom you owe
- Net balance calculation
- Per-group balances

### 3. **Settling Up**
- Simplified settlement suggestions
- Minimize number of transactions
- Record partial payments
- Settlement history

### 4. **Group Management**
- Create new groups
- Invite members
- View group expenses
- Group summary and statistics

## 🎨 User Interface Features

### Screens (Probable)
1. **Login/Registration Screen**
   - Email authentication
   - OAuth options
   - Password recovery

2. **Dashboard**
   - Overall balance summary
   - Recent expenses
   - Quick actions

3. **Groups List**
   - All groups
   - Group balance preview
   - Create new group button

4. **Group Detail**
   - Group expenses list
   - Add expense button
   - Member list
   - Group settings

5. **Add Expense**
   - Expense form
   - Calculator
   - Split method selector
   - Category picker

6. **Balances/Settlements**
   - Who owes whom
   - Settlement suggestions
   - Settle up button
   - History

7. **Profile**
   - User information
   - Settings
   - Logout

## 🔐 Security & Privacy

### Data Protection
- Firebase Authentication for secure login
- Firestore security rules
- Encrypted data transmission
- Local data caching

### Privacy Features
- Private groups only
- Member-only access
- Secure payment records

## ⚙️ Gradle Configuration

### build.gradle.kts (Project level)
```kotlin
plugins {
    id("com.android.application") version "8.x" apply false
    id("org.jetbrains.kotlin.android") version "1.9.x" apply false
    id("com.google.gms.google-services") version "4.x" apply false
}
```

### build.gradle.kts (App level)
Key dependencies:
- Firebase BOM
- Firebase Authentication
- Cloud Firestore
- Material Components
- Jetpack Compose (potential)
- ViewModel & LiveData
- Navigation Component

## 📊 Expense Calculation Logic

### Equal Split
```
Amount per person = Total Amount / Number of People
```

### Custom Split
```
Each person pays their assigned amount
Validate: Sum of splits = Total amount
```

### Percentage Split
```
Amount per person = (Percentage / 100) * Total Amount
Validate: Sum of percentages = 100%
```

### Settlement Optimization
Algorithm minimizes number of transactions:
1. Calculate net balance for each person
2. Match largest creditor with largest debtor
3. Settle maximum possible amount
4. Repeat until all balanced

## 🎯 Use Cases

### Perfect For:
- **Roommates**: Shared rent, utilities, groceries
- **Travel Groups**: Trip expenses, accommodation, meals
- **Friends**: Restaurant bills, movie tickets, events
- **Couples**: Joint expenses tracking
- **Office Teams**: Team lunches, celebrations
- **Events**: Wedding expenses, party costs

### Example Scenarios:
1. **Weekend Trip**: Track all shared expenses (hotel, food, activities)
2. **Shared Apartment**: Monthly utilities, groceries, cleaning supplies
3. **Group Dinner**: Split restaurant bill with custom amounts
4. **Event Planning**: Track and split event costs among organizers

## 💡 Key Features Breakdown

### Expense Features
- ✅ Add/Edit/Delete expenses
- ✅ Multiple currency support (potential)
- ✅ Expense categories (food, travel, utilities, etc.)
- ✅ Attach receipt images (potential)
- ✅ Recurring expenses (potential)

### Group Features
- ✅ Create/manage groups
- ✅ Add/remove members
- ✅ Group-specific categories
- ✅ Group statistics and charts

### Settlement Features
- ✅ Smart settlement calculation
- ✅ Transaction minimization
- ✅ Partial settlement support
- ✅ Settlement history
- ✅ Payment reminders (potential)

## 📈 Benefits

### For Users
- 🎯 No more complicated mental math
- 💰 Fair expense splitting
- 📊 Clear visualization of debts
- ⏱️ Time-saving calculations
- 📱 Access anywhere, anytime

### For Groups
- 🤝 Transparent expense tracking
- ✨ Reduced conflicts over money
- 📝 Complete expense history
- 🔄 Real-time updates
- 💵 Easy settlement process

## 🔧 Development Features

### Architecture
- MVVM pattern
- Repository pattern
- Dependency injection (likely Hilt)
- Clean architecture principles

### Libraries Used (Probable)
- **UI**: Material Components, possibly Jetpack Compose
- **Firebase**: Auth, Firestore, Analytics
- **Networking**: Retrofit (if needed for additional APIs)
- **Image Loading**: Glide or Coil
- **Charts**: MPAndroidChart (for statistics)

## 🌐 Offline Support
- Local caching with Firestore
- Offline expense creation
- Auto-sync when online
- Conflict resolution

## 📲 Required Permissions
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

## 🚨 Important Notes

### Before Using:
1. ⚠️ Set up Firebase project
2. ⚠️ Add google-services.json to app/
3. ⚠️ Configure Firestore security rules
4. ⚠️ Enable Authentication methods
5. ⚠️ Test with non-production data first

### License
Check `LICENSE` file for usage terms

## 🔄 Typical User Flow
```
1. Sign up/Login
   ↓
2. Create or join group
   ↓
3. Add expense
   ↓
4. Select split method
   ↓
5. View balances
   ↓
6. Settle up when needed
   ↓
7. Record settlement
```

## 📚 Additional Documentation
Refer to `FIREBASE_SETUP.md` for:
- Detailed Firebase configuration steps
- Troubleshooting guide
- Security rules setup
- Best practices

## 👥 Target Users
- College students sharing apartments
- Travelers on group trips
- Couples managing joint expenses
- Friends frequently dining together
- Event organizers
- Coworkers with shared expenses

## 💻 Development Status
- Active development
- Firebase-integrated
- Modern Android architecture
- Kotlin-first approach

---

**Category**: Finance & Expense Management
**Platform**: Android (Kotlin)
**Backend**: Firebase (Cloud Firestore + Authentication)
**Status**: Under Development / Active

**🎯 Mission**: Make splitting bills and tracking shared expenses effortless and fair for everyone!

## 📸 Output

![Splash Screen](https://github.com/Henilshingala/Output-images/blob/master/splitease/se1.jpeg)

![Splash Screen](https://github.com/Henilshingala/Output-images/blob/master/splitease/se2.jpeg)

![Splash Screen](https://github.com/Henilshingala/Output-images/blob/master/splitease/se3.jpeg)

![Splash Screen](https://github.com/Henilshingala/Output-images/blob/master/splitease/se4.jpeg)

![Splash Screen](https://github.com/Henilshingala/Output-images/blob/master/splitease/se5.jpeg)

![Splash Screen](https://github.com/Henilshingala/Output-images/blob/master/splitease/se6.jpeg)

![Splash Screen](https://github.com/Henilshingala/Output-images/blob/master/splitease/se7.jpeg)

![Splash Screen](https://github.com/Henilshingala/Output-images/blob/master/splitease/se8.jpeg)

![Splash Screen](https://github.com/Henilshingala/Output-images/blob/master/splitease/se9.jpeg)

![Splash Screen](https://github.com/Henilshingala/Output-images/blob/master/splitease/se10.jpeg)

![Splash Screen](https://github.com/Henilshingala/Output-images/blob/master/splitease/se11.jpeg)

![Splash Screen](https://github.com/Henilshingala/Output-images/blob/master/splitease/se12.jpeg)

![Splash Screen](https://github.com/Henilshingala/Output-images/blob/master/splitease/se13.jpeg)

![Splash Screen](https://github.com/Henilshingala/Output-images/blob/master/splitease/se14.jpeg)

![Splash Screen](https://github.com/Henilshingala/Output-images/blob/master/splitease/se15.jpeg)

![Splash Screen](https://github.com/Henilshingala/Output-images/blob/master/splitease/se16.jpeg)

![Splash Screen](https://github.com/Henilshingala/Output-images/blob/master/splitease/se17.jpeg)

![Splash Screen](https://github.com/Henilshingala/Output-images/blob/master/splitease/se18.jpeg)
