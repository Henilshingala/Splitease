# SplitEase - Quick Setup Guide

## 🚀 Quick Start

### 1. Prerequisites
- Android Studio Arctic Fox or later
- JDK 8+
- Android SDK API 24+
- Firebase account

### 2. Firebase Setup (Required)

#### Create Firebase Project
1. Go to [Firebase Console](https://console.firebase.google.com)
2. Click "Create a project"
3. Enter project name: `splitease-your-name`
4. Follow the setup wizard

#### Configure Authentication
1. Go to Authentication > Sign-in method
2. Enable **Email/Password**
3. Enable **Phone** (add test phone numbers if needed)

#### Configure Firestore
1. Go to Firestore Database
2. Click "Create database"
3. Start in **test mode** for development
4. Choose a location near you

#### Add Android App
1. Go to Project Settings > General
2. Click "Add app" > Android
3. Package name: `com.splitease.app`
4. Download `google-services.json`
5. Replace the demo file in `app/google-services.json`

### 3. Build & Run
```bash
# Clone the project
git clone <your-repo-url>
cd splitease

# Open in Android Studio
# File > Open > Select splitease folder

# Sync project with Gradle files
# Build > Sync Project with Gradle Files

# Run the app
# Run > Run 'app' or Ctrl+R
```

### 4. Test the App

#### Create Test Account
1. Open the app
2. Click "Sign Up"
3. Fill in details (use a real phone number for OTP)
4. Verify OTP
5. Start creating groups and expenses!

#### Test Features
- ✅ Sign up with email and phone verification
- ✅ Login with email or mobile
- ✅ Create groups
- ✅ Add members by searching username
- ✅ Add expenses
- ✅ View expense history

### 5. Troubleshooting

#### Common Issues

**Build Errors:**
- Ensure `google-services.json` is in the correct location
- Sync project with Gradle files
- Clean and rebuild project

**Authentication Issues:**
- Check Firebase Authentication is enabled
- Verify package name matches in Firebase console
- Ensure SHA-1 fingerprint is added (for phone auth)

**Firestore Issues:**
- Check Firestore is enabled in Firebase console
- Verify security rules allow read/write in test mode

#### Get SHA-1 Fingerprint (for Phone Auth)
```bash
# Debug keystore
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android

# Add the SHA-1 to Firebase console > Project Settings > Your App
```

### 6. Production Deployment

#### Security Rules
Replace test mode rules with:
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
    
    match /groups/{groupId} {
      allow read, write: if request.auth != null && 
        request.auth.uid in resource.data.members;
      
      match /expenses/{expenseId} {
        allow read, write: if request.auth != null && 
          request.auth.uid in get(/databases/$(database)/documents/groups/$(groupId)).data.members;
      }
    }
  }
}
```

#### Release Build
1. Generate signed APK/Bundle
2. Update Firebase security rules
3. Test thoroughly before release

## 📞 Need Help?

- Check the main [README.md](README.md) for detailed documentation
- Create an issue in the repository
- Review Firebase documentation for specific Firebase issues

Happy coding! 🎉
