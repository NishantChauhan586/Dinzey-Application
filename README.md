## 📖 Project Overview
### 🍔 Dinzey is a modern, native Android application designed for food discovery, restaurant exploration, and seamless food ordering. Built with Java and powered by Firebase, Dinzey offers an intuitive UI and a smooth user experience from login to cart checkout.

## ✨ Features
- **🔐 User Authentication**: Secure login and sign-up powered by Firebase Auth.
- **👤 Profile Management**: User profile setup and customization.
- **🏠 Interactive Home Dashboard**: Explore trending dishes, curated categories, and featured restaurants.
- **🔍 Search & Filter**: Discover dishes and restaurants by category.
- **📋 Restaurant Menus**: Detailed menu pages for restaurants with dish specifications.
- **🛒 Shopping Cart**: Dynamic cart management to add items, adjust quantities, and calculate order totals.
- **❤️ Favorites**: Bookmark favorite dishes and restaurants for quick access.
---
## 🛠️ Tech Stack & Dependencies
- **Language**: Java 11 (Android SDK minSdk 24, targetSdk 36)
- **UI Architecture**: ViewBinding, Material Components, ConstraintLayout
- **Backend & Cloud**: Firebase Authentication, Cloud Firestore, Firebase Analytics
- **Data Parsing**: Gson
- **Build System**: Gradle
---
## 📂 Project Structure
```text
com.example.dinzey
 ├── ActivityBottomNav.java          # Bottom Navigation Bar controller
 ├── CartActivity.java               # Cart UI & Order checkout screen
 ├── CartDomain.java / CartItem.java  # Cart models & data entities
 ├── CartManager.java                # Cart state & persistence helper
 ├── CategoryResultsActivity.java    # Category-filtered results screen
 ├── CompleteProfileActivity.java    # Initial profile setup screen
 ├── ExploreActivity.java            # Food & restaurant search/explore screen
 ├── FavoritesActivity.java          # Saved favorites display screen
 ├── FavoritesManager.java           # Favorites state manager
 ├── HomeActivity.java               # Main dashboard UI
 ├── MainActivity.java               # Auth splash & login entry point
 ├── MenuActivity.java               # Restaurant menu screen
 ├── ProfileActivity.java            # User profile overview
 └── SignUpActivity.java             # User registration screen