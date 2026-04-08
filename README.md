# Google Wallet SDK Extras

`GoogleWalletSDKExtras` is a lightweight Android library that adds a simple, portable
state layer on top of the Google Wallet API. The stock Google Wallet SDK
does not expose a way for your application to inspect the user’s wallet or
determine whether a pass has been added. This library addresses that gap
by providing a local registry that remembers which passes were saved by
your app.

## Features

* **Deterministic pass keys** – Choose your own unique keys (for example,
  `customerId:policyType:policyId`) to identify each pass. Those keys
  remain stable across sessions and devices.
* **Local pass registry** – Persistently stores the set of saved pass keys
  using Android `SharedPreferences`. No backend service is required.  
  The registry only reflects passes your app has saved, not the
  authoritative state of the user’s wallet.
* **Simple API** – Mark a pass as saved, remove it when the user deletes
  it in your UI, and query whether a pass has been saved previously.
* **Portable & scalable** – Implemented in plain Kotlin with no external
  dependencies beyond the Android SDK. The implementation is small,
  modular and easily testable.

## Getting Started

This library is intended to be included as a module in your existing
Android project. To build it locally, clone this repository and open it
in Android Studio:

```bash
$ git clone https://github.com/Cortlandd/GoogleWalletSDKExtras
$ cd GoogleWalletSDKExtras
$ ./gradlew clean build
```

### Usage

Create an instance of `GoogleWalletEnhancements` with an Android `Context`
to use the built-in `SharedPreferences` store by default:

```kotlin
val context = requireContext() // e.g. Activity or Application
val walletExtras = GoogleWalletEnhancements(context)

// Determine if a specific pass has been marked as saved locally
val key = "customer123:auto:policyABC"
if (walletExtras.hasSavedPassLocally(key)) {
    // show "Added" state
} else {
    // show "Add to Google Wallet" button
}

// When your app confirms the pass was successfully saved
walletExtras.markPassSaved(key)

// When the user removes a pass from your UI
walletExtras.removePass(key)

// To clear all saved markers
walletExtras.clearAll()
```

If you want explicit control over the preferences file, you can also pass
`SharedPreferences` directly:

```kotlin
val context = requireContext()
val prefs = context.getSharedPreferences("wallet_store", MODE_PRIVATE)
val walletExtras = GoogleWalletEnhancements(prefs, preferencesKey = "saved_passes")
```

If you need full control over storage implementation details, you can still
inject your own `LocalPassStore`:

```kotlin
val context = requireContext()
val prefs = context.getSharedPreferences("wallet_store", MODE_PRIVATE)
val store = SharedPreferencesPassStore(prefs)
val walletExtras = GoogleWalletEnhancements(store)
```

### Limitations

This library provides a local cache of passes saved through your
application. It does **not** query Google Wallet for a definitive
membership check. The registry reflects only the passes that were
successfully saved via your app and marked accordingly. If the user
removes a pass outside of your app, the registry will remain out of
sync until you clear it or explicitly remove the pass.

If you require authoritative state across devices or when passes are
removed outside your application, consider implementing a backend
service and using whichever Google Wallet integration path your app
already relies on to keep pass state in sync.

## Module structure

This repository consists of a single Android library module.  
The source code can be found under `src/main/java` and the unit tests
under `src/test/java`.

```text
GoogleWalletSDKExtras/
├── build.gradle
├── settings.gradle
├── src/
│   ├── main/
│   │   ├── AndroidManifest.xml
│   │   └── java/
│   │       └── com/
│   │           └── google/
│   │               └── wallet/
│   │                   └── sdk/
│   │                       └── extras/
│   │                           ├── GoogleWalletEnhancements.kt
│   │                           ├── LocalPassStore.kt
│   │                           └── SharedPreferencesPassStore.kt
│   └── test/
│       └── java/
│           └── com/
│               └── google/
│                   └── wallet/
│                       └── sdk/
│                           └── extras/
│                               └── GoogleWalletEnhancementsTest.kt
└── LICENSE
```

## License

This project is licensed under the Apache License 2.0 – see the
`LICENSE` file for details.
