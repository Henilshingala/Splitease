# 🔥 Firebase Setup Instructions

## ⚠️ IMPORTANT: You must complete this setup to use the app!

The SplitEase app requires Firebase for authentication and database. Follow these steps:

## Step 1: Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click "Create a project"
3. Name: "SplitEase" (or your preferred name)
4. Enable Google Analytics (optional)
5. Click "Create project"

## Step 2: Add Android App

1. In your Firebase project, click "Add app" → Android
2. **Package name:** `com.splitease.app` (MUST match exactly)
3. **App nickname:** SplitEase
4. **SHA-1:** Leave blank for now
5. Click "Register app"

## Step 3: Download Configuration

1. **Download `google-services.json`**
2. **CRITICAL:** Place the file in `d:/splitease/app/` directory
3. **Replace** the template file `google-services-template.json`

## Step 4: Enable Authentication

1. In Firebase Console → Authentication → Sign-in method
2. **Enable Email/Password:**
   - Click "Email/Password"
   - Toggle "Enable"
   - Click "Save"

3. **Enable Phone Authentication:**
   - Click "Phone"
   - Toggle "Enable"
   - Click "Save"

## Step 5: Create Firestore Database

1. Go to "Firestore Database"
2. Click "Create database"
3. **Start in test mode** (for development)
4. Choose your region
5. Click "Done"

## Step 6: Test the App

1. Place your `google-services.json` in `app/` folder
2. Sync project in Android Studio
3. Build and run the app
4. Try signing up with email/password

## 🔧 Troubleshooting

### "Wrong API Key" Error:
- Ensure `google-services.json` is in the correct location
- Check package name matches exactly: `com.splitease.app`
- Sync project after adding the file

### Authentication Errors:
- Verify Email/Password is enabled in Firebase Console
- Check internet connection
- Ensure Firebase project is active

### Build Errors:
- Clean and rebuild project
- Sync project with Gradle files
- Check Android SDK is properly installed

## 📁 File Structure
```
d:/splitease/
├── app/
│   ├── google-services.json  ← Place your Firebase config here
│   ├── build.gradle
│   └── src/
└── build.gradle
```

## 🚀 Quick Test

After setup, you should be able to:
1. ✅ Sign up with email and password
2. ✅ Receive OTP for phone verification
3. ✅ Access the main dashboard
4. ✅ Create groups and add expenses

Need help? Check the Firebase Console for any error messages or authentication logs.
