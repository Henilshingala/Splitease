# SplitEase - Group Expense Splitting Android App

A modern, professional Android application built with Java that allows users to create groups, add friends, log shared expenses, and automatically split costs equally among group members.

## 🚀 Features

### Authentication
- **Secure Sign Up**: Email, username, mobile number, and password registration
- **OTP Verification**: Phone number verification using Firebase Authentication
- **Login**: Support for both email and mobile number login
- **Auto-login**: Persistent user sessions

### Group Management
- **Create Groups**: Easy group creation with intuitive UI
- **Group Dashboard**: View all groups with member count and last activity
- **Real-time Updates**: Live synchronization of group data

### Expense Management
- **Add Expenses**: Log shared expenses with name and amount
- **Equal Split**: Automatic equal distribution among all group members
- **Expense History**: Chronological list of all group expenses
- **Payment Status**: Track who paid and who owes money

### Member Management
- **Add Members**: Search and add users by username
- **Member List**: View all group members with admin badges
- **Real-time Search**: Instant user search with live results

## 🛠 Technology Stack

- **Language**: Java
- **Platform**: Android (API 24+, Target API 34)
- **Database**: Firebase Firestore for real-time data storage
- **Authentication**: Firebase Authentication (Email/Password + Phone)
- **UI Framework**: Material Design 3 with AndroidX libraries
- **Architecture**: MVVM pattern with ViewBinding

## 📱 Screenshots

The app features a modern Material Design 3 interface with:
- Clean, intuitive navigation
- Beautiful card-based layouts
- Consistent color scheme and typography
- Responsive design for different screen sizes

## 🏗 Project Structure

```
app/
├── src/main/
│   ├── java/com/splitease/app/
│   │   ├── activities/          # All activity classes
│   │   │   ├── LoginActivity.java
│   │   │   ├── SignUpActivity.java
│   │   │   ├── OtpVerificationActivity.java
│   │   │   ├── MainActivity.java
│   │   │   ├── CreateGroupActivity.java
│   │   │   ├── GroupDetailsActivity.java
│   │   │   ├── AddExpenseActivity.java
│   │   │   └── AddMemberActivity.java
│   │   ├── adapters/            # RecyclerView adapters
│   │   │   ├── GroupsAdapter.java
│   │   │   ├── ExpensesAdapter.java
│   │   │   ├── MembersAdapter.java
│   │   │   └── SearchUsersAdapter.java
│   │   ├── models/              # Data model classes
│   │   │   ├── User.java
│   │   │   ├── Group.java
│   │   │   └── Expense.java
│   │   └── utils/               # Utility classes
│   │       └── ValidationUtils.java
│   ├── res/
│   │   ├── layout/              # XML layout files
│   │   ├── drawable/            # Icons and graphics
│   │   ├── values/              # Colors, strings, styles
│   │   └── menu/                # Menu resources
│   └── AndroidManifest.xml
├── google-services.json         # Firebase configuration
└── build.gradle                # Dependencies and build config
```

## 🔧 Setup Instructions

### Prerequisites
- Android Studio Arctic Fox or later
- JDK 8 or later
- Android SDK API 24 or later
- Firebase project setup

### Installation Steps

1. **Clone the Repository**
   ```bash
   git clone https://github.com/yourusername/splitease.git
   cd splitease
   ```

2. **Firebase Setup**
   - Create a new Firebase project at [Firebase Console](https://console.firebase.google.com)
   - Enable Authentication (Email/Password and Phone)
   - Enable Firestore Database
   - Download `google-services.json` and place it in `app/` directory
   - Replace the demo `google-services.json` with your actual file

3. **Open in Android Studio**
   - Open Android Studio
   - Select "Open an existing project"
   - Navigate to the cloned directory and select it

4. **Build and Run**
   - Sync project with Gradle files
   - Connect an Android device or start an emulator
   - Click "Run" or press Ctrl+R

### Firebase Configuration

1. **Authentication Setup**
   - Go to Firebase Console > Authentication > Sign-in method
   - Enable "Email/Password" provider
   - Enable "Phone" provider and configure your phone numbers for testing

2. **Firestore Database Setup**
   - Go to Firebase Console > Firestore Database
   - Create database in test mode (or production mode with proper security rules)
   - The app will automatically create the required collections:
     - `users` - User profiles
     - `groups` - Group information
     - `groups/{groupId}/expenses` - Expense subcollections

3. **Security Rules (Recommended for Production)**
   ```javascript
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       // Users can read/write their own user document
       match /users/{userId} {
         allow read, write: if request.auth != null && request.auth.uid == userId;
       }
       
       // Users can read/write groups they are members of
       match /groups/{groupId} {
         allow read, write: if request.auth != null && 
           request.auth.uid in resource.data.members;
         
         // Expenses within groups
         match /expenses/{expenseId} {
           allow read, write: if request.auth != null && 
             request.auth.uid in get(/databases/$(database)/documents/groups/$(groupId)).data.members;
         }
       }
     }
   }
   ```

## 📦 Dependencies

### Core Dependencies
```gradle
// AndroidX Libraries
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'com.google.android.material:material:1.10.0'
implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
implementation 'androidx.recyclerview:recyclerview:1.3.2'
implementation 'androidx.cardview:cardview:1.0.0'

// Firebase
implementation platform('com.google.firebase:firebase-bom:32.7.0')
implementation 'com.google.firebase:firebase-auth'
implementation 'com.google.firebase:firebase-firestore'
implementation 'com.google.firebase:firebase-analytics'

// Country Code Picker
implementation 'com.hbb20:ccp:2.7.0'

// Loading Animations
implementation 'com.airbnb.android:lottie:6.2.0'
```

## 🎨 UI/UX Features

### Material Design 3
- **Dynamic Color System**: Adaptive color palette
- **Modern Components**: Cards, FABs, TextInputLayouts
- **Consistent Typography**: Material Design type scale
- **Elevation and Shadows**: Proper depth hierarchy

### User Experience
- **Intuitive Navigation**: Clear app flow and back navigation
- **Loading States**: Progress indicators for all async operations
- **Error Handling**: User-friendly error messages
- **Empty States**: Helpful illustrations and messages
- **Real-time Updates**: Live data synchronization

## 🔐 Security Features

- **Firebase Authentication**: Secure user authentication
- **Phone Verification**: OTP-based phone number verification
- **Input Validation**: Client-side validation for all user inputs
- **Firestore Security Rules**: Server-side data access control
- **Password Requirements**: Minimum password strength enforcement

## 📊 Database Schema

### Users Collection
```json
{
  "uid": "string",
  "email": "string",
  "username": "string",
  "mobile": "string",
  "phoneVerified": "boolean",
  "createdAt": "timestamp"
}
```

### Groups Collection
```json
{
  "groupName": "string",
  "members": ["userId1", "userId2"],
  "createdBy": "string",
  "createdAt": "timestamp",
  "lastActivity": "timestamp"
}
```

### Expenses Subcollection
```json
{
  "expenseName": "string",
  "amount": "number",
  "paidBy": "string",
  "timestamp": "timestamp",
  "settledBy": ["userId1"],
  "groupId": "string"
}
```

## 🚀 Future Enhancements

- [ ] Push notifications for new expenses
- [ ] Unequal expense splitting options
- [ ] Expense categories and tags
- [ ] Export expense reports
- [ ] Dark theme support
- [ ] Multi-currency support
- [ ] Expense photos and receipts
- [ ] Settlement tracking and reminders
- [ ] Group chat functionality

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👨‍💻 Developer

Created with ❤️ by [Your Name]

## 📞 Support

For support, email support@splitease.com or create an issue in this repository.

---

**Note**: This is a demo application. For production use, ensure you:
- Replace the demo Firebase configuration with your own
- Implement proper security rules
- Add comprehensive error handling
- Perform thorough testing
- Follow Android security best practices
