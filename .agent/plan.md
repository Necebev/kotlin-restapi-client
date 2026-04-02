# Project Plan

A library management REST client for a PHP server that supports CRUD operations for books, categories, publishers, and writers with a user interface. Includes base URL configuration for local server development.

## Project Brief

# Project Brief: Library Management System REST Client

This application is a specialized REST API client designed for a Library Management system. It provides a Material 3 interface to manage books, authors, publishers, and categories through a PHP backend.

### Features
*   **Comprehensive CRUD Management**:
    *   **Books**: Full lifecycle management (Create, Read, Update, Delete).
    *   **Categories, Publishers, & Writers**: Dedicated sections to manage metadata for the library.
*   **Relational Navigation**:
    *   View books filtered by specific **Categories**.
    *   View books associated with specific **Publishers**.
    *   View books written by specific **Writers**.
*   **Environment Settings**: A settings screen to configure the **Base URL** (e.g., `http://10.0.2.2/` for emulator development).
*   **Modern UI/UX**:
    *   Search and filter capabilities.
    *   Detailed views for each entity (`Books`, `Writers`, etc.).
    *   Loading states, error handling, and offline awareness.

### High-Level Technical Stack
*   **Language**: Kotlin.
*   **UI Framework**: Jetpack Compose with Material 3.
*   **Networking**: Retrofit & OkHttp (configured for cleartext HTTP for local dev).
*   **Serialization**: Moshi (via KSP) for JSON handling.
*   **Architecture**: MVVM (ViewModel, Repository, StateFlow).

### API Endpoints
- /books: GET (all), POST (create)
- /books/{id}: GET (specific), PUT (edit), DELETE (delete)
- /categories: GET (all), POST (create)
- /categories/{id}: GET (specific), PUT (edit), DELETE (delete)
- /publishers: GET (all), POST (create)
- /publishers/{id}: GET (specific), PUT (edit), DELETE (delete)
- /writers: GET (all), POST (create)
- /writers/{id}: GET (specific), PUT (edit), DELETE (delete)
- /categories/{category}/books: GET (books by category)
- /publishers/{publisher}/books: GET (books by publisher)
- /writers/{writer}/books: GET (books by writer)

## Implementation Steps
**Total Duration:** 23m 4s

### Task_1_Data_Network: Define Moshi data models, Retrofit API interfaces for all entities (Books, Categories, Publishers, Writers), and a DataStore-backed repository for the Base URL configuration. Configure OkHttp to allow cleartext HTTP for local development.
- **Status:** COMPLETED
- **Updates:** Defined Moshi data models (Book, Writer, Category, Publisher) and a custom ApiResponseAdapter to handle numbered JSON keys. Created Retrofit ApiService covering all CRUD and relational endpoints. Implemented BaseUrlRepository with DataStore. Configured network security for cleartext HTTP (10.0.2.2). Added necessary dependencies.
- **Acceptance Criteria:**
  - Data models match API endpoints
  - Retrofit interfaces cover all CRUD and relational GET operations
  - DataStore correctly saves and retrieves Base URL
  - OkHttp configured for local server access

### Task_2_Metadata_CRUD: Implement the ViewModels and UI for managing Categories, Publishers, and Writers. This includes list screens with delete capability and form screens for creating and updating these entities.
- **Status:** COMPLETED
- **Updates:** Implemented LibraryRepository, ViewModels (Category, Publisher, Writer), and Compose UI screens for listing and editing metadata. Set up NavHost in MainActivity with a BottomNavigationBar. Handled loading and error states using StateFlow and Material 3 components. Created LibraryApplication for dependency management.
- **Acceptance Criteria:**
  - CRUD operations for Categories work correctly
  - CRUD operations for Publishers work correctly
  - CRUD operations for Writers work correctly
  - UI handles loading and error states
- **Duration:** 2m 43s

### Task_3_Book_Management: Implement the Book management module, including the list of books, book details, and CRUD operations. Add functionality to filter books by Category, Publisher, or Writer (relational navigation).
- **Status:** COMPLETED
- **Updates:** Implemented Book CRUD operations (list, details, create, update, delete) and relational filtering. Books are displayed in a grid with Base64 decoded cover images. Added relational navigation from Category, Publisher, and Writer lists to the filtered Book list. Implemented a Settings screen for runtime Base URL configuration using DataStore. Verified seamless navigation and Material 3 UI consistency.
- **Acceptance Criteria:**
  - Book list displays with correct metadata
  - CRUD operations for Books function as expected
  - Filtering books by Category/Publisher/Writer works
  - Navigation between entities is seamless
- **Duration:** 3m 42s

### Task_4_UI_Theme_Finalization: Apply Material 3 theme with a vibrant color scheme, implement Edge-to-Edge display, and create an adaptive app icon. Add the Settings screen for Base URL configuration. Perform final verification of all features.
- **Status:** COMPLETED
- **Updates:** Finalized the Material 3 theme with a vibrant color scheme, implemented full Edge-to-Edge display, and created an adaptive app icon. Updated MainActivity to host the LibraryApp UI. Verified all CRUD and relational features. App is stable and build is successful.
- **Acceptance Criteria:**
  - Material 3 theme applied with vibrant colors
  - Full Edge-to-Edge implementation
  - Adaptive app icon created
  - Settings screen updates the API Base URL dynamically
  - App is stable, no crashes, and all features verified
- **Duration:** 16m 39s

