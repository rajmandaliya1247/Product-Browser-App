# Revest Product Browser (Kotlin Multiplatform)

A cross-platform mobile product catalog prototype built with **Kotlin Multiplatform Mobile (KMM)** and **Compose Multiplatform**, targeting both Android and iOS. This project demonstrates a clean, scalable architecture for consuming a public REST API.

## 1. Summary of Business Requirements

The goal of this application is to provide a functional product catalog prototype for internal use at Revest. The core features implemented are:

| Feature | Status | Description |
| :--- | :--- | :--- |
| **View Product List** | **Implemented** | Shows product name, price, and thumbnail. |
| **View Product Detail** | **Implemented** | Shows title, description, brand, price, and rating. |
| **Search Products** | **Implemented** | Integrates with the API's search endpoint to filter products by keyword. |
| **Filter by Category** | **Implemented (Bonus)** | Allows filtering the product list by selecting a product category. |

## 2. Project Architecture Overview

The application strictly follows the **Clean Architecture** principles, separating the codebase into three distinct layers within the `shared` module:

### 2.1. Layers

| Layer | Module | Responsibilities | Key Components |
| :--- | :--- | :--- | :--- |
| **Presentation** | `shared/presentation` | Manages UI state, handles user input, and orchestrates data flow to the UI. | `KMMViewModel`, `StateFlow`, `ProductListViewModel`, `ProductDetailViewModel`, `App.kt` (Compose UI) |
| **Domain** | `shared/domain` | Contains the business logic and core entities of the application. It is independent of other layers. | `Product` (Model), `ProductRepository` (Interface), Use Cases (`GetProductsUseCase`, `SearchProductsUseCase`, etc.) |
| **Data** | `shared/data` | Responsible for fetching data from external sources (API) and mapping it to domain entities. | `ProductApi` (Interface), `ProductApiImpl` (Ktor), `ProductDto`, `ProductRepositoryImpl` (Implementation) |

### 2.2. Technology Stack

*   **Kotlin Multiplatform Mobile (KMM):** For sharing business logic and UI code between Android and iOS.
*   **Compose Multiplatform:** For building the shared, native UI.
*   **Ktor Client:** For all network requests to the [DummyJSON API](https://dummyjson.com/docs/products).
*   **Kotlinx.Serialization:** For efficient and type-safe JSON parsing.
*   **Kotlin Coroutines/StateFlow:** For asynchronous operations and reactive UI state management.
*   **Manual Dependency Injection (DI):** A simple `DI` object is used for manual dependency resolution, as allowed by the requirements.

## 3. Instructions on How to Build and Run the App

### Prerequisites

1.  **Android Studio:** Recommended for running the Android app.
2.  **Xcode:** Required for running the iOS app on a simulator or device (macOS only).
3.  **JDK 17**

### Android

1.  Open the project in **Android Studio**.
2.  Select the `androidApp` run configuration.
3.  Choose an Android Emulator or physical device.
4.  Click the **Run** button (or `Shift + F10`).

### iOS

1.  Open the project in **Xcode**.
    *   Navigate to `revest-product-browser/iosApp/` and open the `.xcodeproj` file.
2.  Select the `iosApp` target.
3.  Choose an iOS Simulator (e.g., iPhone 15).
4.  Click the **Run** button (or `Cmd + R`).

### Run Unit Tests

The project includes a unit test for one business use case (`GetProductsUseCaseTest`).

1.  Open the project in **Android Studio** or **IntelliJ IDEA**.
2.  Navigate to `shared/src/commonTest/kotlin/com/revest/productbrowser/domain/usecase/SearchProductsUseCaseTest`.
3.  Run the tests using the gutter icons next to the test class or function names.

## 4. Trade-offs and Assumptions

| Area | Trade-off/Assumption | Rationale |
| :--- | :--- | :--- |
| **Image Loading** | Image placeholders (`Text("IMG")`) are used instead of actual images. | Implementing a cross-platform image loading solution (e.g., Coil for Compose Multiplatform) is non-trivial and outside the core scope of Clean Architecture and KMM evaluation. This was deferred to keep the focus on the core requirements. |
| **Error Handling** | Basic `Result<T>` wrapper is used in the Domain layer. Error messages are simple strings displayed in the UI. | For a prototype, this is sufficient. A production application would require a more robust, sealed class-based error hierarchy (e.g., `NetworkError`, `SerializationError`, `DomainError`). |
| **Dependency Injection** | Manual Dependency Injection via a simple `DI` object is used. | The requirement stated that DI is optional (manual is acceptable). This approach is simple and effective for a small prototype but would be replaced by a framework like Koin or Hilt/Kodein in a larger project. |
| **Pagination** | The initial product list fetches the first 30 products (`skip=0`, `limit=30`). No infinite scroll or manual pagination is implemented. | The core requirement was to "View a list of products." Implementing full pagination was considered a secondary optimization outside the core scope. |
| **Filtering** | The category filtering feature uses the dedicated `/products/category/{category}` API endpoint, which does not support pagination. | The API's design dictates this. The implementation assumes that the list of products for a single category is small enough for a single request. |