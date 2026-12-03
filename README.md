# Lasa't Lahi – Digital Filipino Cookbook 🇵🇭

**Celebrating Filipino Culture, One Recipe at a Time.**

Lasa't Lahi is a native Android application designed to showcase and preserve Filipino culinary heritage through a digital cookbook. It provides users with an accessible platform to explore traditional Filipino dishes, discover recipes, learn cooking procedures, and save their favorite meals.

The application focuses on presenting Filipino cuisine in an organized and user-friendly format while incorporating personalized features such as user accounts, dietary preferences, and favorite recipes.

---

## 📱 Features

### User Authentication
- User registration and account creation.
- Login using username or email.
- Input validation.
- Password and account management.
- Logout functionality.
- Account deletion.

### Filipino Recipe Collection
- Browse a collection of Filipino dishes.
- Explore recipes from different Philippine regions.
- View recipe images and descriptions.
- Access detailed ingredient lists.
- Follow step-by-step cooking procedures.
- View preparation information.

### Personalized Experience
- Save recipes to favorites.
- Manage personal favorite recipes.
- Select dietary preferences.
- Customize food preferences.
- Access profile and account settings.

### Cooking Guide
- Organized ingredient lists.
- Step-by-step cooking instructions.
- Dedicated cooking interface.
- Cooking completion functionality.

---

## 📸 Application Screenshots

The following screenshots showcase the user interface and major features of the Lasa't Lahi mobile application.

### Welcome and Authentication

| Welcome Screen | Login Screen |
|---|---|
| ![Welcome Screen](screenshots/Screenshot_20261203_203019.webp) | ![Login Screen](screenshots/Screenshot_20261203_203206.webp) |

### Main Application

| Home Screen | Recipe Details |
|---|---|
| ![Home Screen](screenshots/Screenshot_20261203_203237.webp) | ![Recipe Details](screenshots/Screenshot_20261203_203305.webp) |

### Recipe and Cooking Features

| Cooking Instructions | My Favorites |
|---|---|
| ![Cooking Instructions](screenshots/Screenshot_20261203_203318.webp) | ![My Favorites](screenshots/Screenshot_20261203_203242.webp) |

### User Profile and Menu

![User Profile and Menu](screenshots/Screenshot_20261203_203248.webp)

The application interface includes:
- Welcome and account authentication screens.
- Regional Filipino recipe browsing.
- Detailed recipe information and ingredients.
- Step-by-step cooking instructions.
- Personalized favorite recipes.
- User profile and account management.


## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Main application programming language |
| XML | Android user interface development |
| Android Studio | Application development environment |
| Gradle | Build automation and dependency management |
| SQLite / Local Data | Data management, where implemented |
| AndroidX | Android support libraries |
| Material Components | UI components and design |
| Glide | Image loading and management |
| Git & GitHub | Version control and project repository |

### Main Libraries

- AndroidX AppCompat
- Material Components for Android
- AndroidX Navigation Component
- ConstraintLayout
- Glide

---

## 🏗️ Application Architecture

The application uses a native Android structure, separating its user interface, application logic, navigation, and data-handling components.

```mermaid
flowchart TD
    A[User] --> B[Android Application]
    B --> C[User Interface - XML]
    C --> D[Java Application Logic]
    D --> E[Authentication]
    D --> F[Recipe Management]
    D --> G[User Preferences]
    D --> H[Favorites Management]
    E --> I[Account Data]
    F --> J[Filipino Recipe Collection]
    G --> K[Dietary Preferences]
    H --> L[Favorite Recipes]
```

### Main Application Modules

1. **Authentication Module** – Handles registration, login, and account-related operations.
2. **Recipe Module** – Displays Filipino recipes, descriptions, ingredients, and cooking procedures.
3. **Favorites Module** – Allows users to save and access their preferred recipes.
4. **Preferences Module** – Handles users' selected dietary preferences.
5. **Profile and Menu Module** – Provides access to account settings and application options.
6. **Cooking Module** – Presents organized cooking instructions to guide users through recipe preparation.

---

## 📂 Project Structure

```text
Lasat-Lahi-Filipino-Cookbook/
│
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/example/lasatlahi/
│   │       │
│   │       ├── res/
│   │       │   ├── drawable/
│   │       │   ├── font/
│   │       │   ├── layout/
│   │       │   ├── navigation/
│   │       │   ├── values/
│   │       │   └── mipmap/
│   │       │
│   │       └── AndroidManifest.xml
│   │
│   └── build.gradle.kts
│
├── gradle/
│   └── libs.versions.toml
│
├── gradlew
├── gradlew.bat
├── settings.gradle.kts
└── README.md
```

---

## ⚙️ Installation and Setup

### Prerequisites

- Android Studio
- Android SDK
- Java Development Kit (JDK) compatible with the project configuration
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/neewrrahd/Lasat-Lahi-Filipino-Cookbook.git
```

### 2. Open the Project

Open Android Studio and select **Open**.

Locate the cloned `Lasat-Lahi-Filipino-Cookbook` folder and allow Gradle synchronization to finish.

### 3. Run the Application

Connect an Android device with USB debugging enabled or start an Android emulator.

Click the **Run** button in Android Studio.

### 4. Build the APK

For Windows:

```powershell
.\gradlew.bat assembleDebug
```

For Linux/macOS:

```bash
./gradlew assembleDebug
```

The generated debug APK can be found at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## 🎯 Project Objectives

- Promote and preserve Filipino culinary heritage through digital technology.
- Provide convenient access to traditional Filipino recipes.
- Help users understand ingredients and cooking procedures.
- Encourage exploration of Filipino cuisine.
- Provide a personalized digital cookbook experience.

---

## 👨‍💻 Development

Lasa't Lahi is an academic Android application project developed using Java and XML.

The project involves application interface development, Java programming, navigation implementation, account management, recipe presentation, and integration of personalized cookbook features.

Development activities include:
- Android application setup and configuration.
- UI and UX implementation.
- Java application logic.
- Recipe browsing and presentation.
- Account registration and authentication.
- Favorites and dietary preference functionality.
- Debugging and application testing.
- GitHub repository management.

---

## 📌 Project Information

| Category | Details |
|---|---|
| Project Name | Lasa't Lahi |
| Project Type | Mobile Application |
| Platform | Android |
| Programming Language | Java |
| UI Development | XML |
| Development Environment | Android Studio |
| Build System | Gradle |
| Version Control | Git and GitHub |

---

## ❤️ About Lasa't Lahi

Food is an important part of Filipino identity, history, and culture. Through Lasa't Lahi, traditional Filipino dishes are brought into a digital platform where users can explore recipes, learn cooking techniques, and appreciate the diversity of Filipino cuisine.

**Lasa't Lahi – A taste of Filipino heritage in your hands.**
