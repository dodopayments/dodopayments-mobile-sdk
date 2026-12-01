# Changelog

## 1.2.0

- Fix (Android): the checkout result is no longer lost when `MainActivity`
  has `android:taskAffinity=""`, the `flutter create` default since
  Flutter 3.22. The return used to surface `PLATFORM_ERROR: Checkout was
  launched without its parameters.` for a payment that went through, with
  the Custom Tab left on screen, on every device. Comes from the Android
  core, now `kotlin-v1.1.3`.
- Android: builds with Android Gradle Plugin 9's built-in Kotlin. The plugin
  applies `kotlin-android` only when AGP hasn't registered Kotlin itself,
  and sets `jvmTarget` on the Kotlin compile tasks.
- iOS: Swift Package Manager support. The plugin now ships
  `ios/dodopayments_checkout/Package.swift`, so apps with Swift Package
  Manager enabled (the default since Flutter 3.44) no longer need a Podfile
  for it. CocoaPods keeps working: the podspec compiles the same sources,
  which moved from `ios/Classes/` to
  `ios/dodopayments_checkout/Sources/dodopayments_checkout/`. Building the
  iOS side needs Xcode 26+ (Swift 6.2), as before.
- Pigeon-generated messages regenerated with pigeon 30.

## 1.1.1

- Fix: `checkoutUrl` now also accepts the 8-character payment link URL
  (`https://checkout.dodopayments.com/{id}`) that `POST /checkouts` returns
  when `confirm: true`, on both iOS (core v1.1.1) and Android (core
  kotlin-v1.1.2). `/session/…` URLs are validated as before. Payment link
  URLs carry no `cks_…` id, so `getAbandonedSession()` returns null for
  them; reconcile with the `session_id` / `payment_id` from the create
  response.
- The Android core now comes from JitPack
  (`com.github.dodopayments:dodopayments-mobile-sdk:kotlin-v1.1.2`), and
  the plugin adds the `https://jitpack.io` repository itself.

## 1.1.0

- Add `customization` on `CheckoutParams`: an optional `AndroidBrowserOptions`/
  `IosBrowserOptions` pair. Android covers toolbar and
  navigation-bar(-divider) colors, close button style and position,
  share/title/URL-bar-hiding/bookmarks/downloads toggles, and a forced
  light/dark color scheme. iOS covers dismiss button style, bar-collapsing,
  presentation style, and color scheme. Every field is nullable and simply
  transmitted as `null` when unset, so the underlying platform's own current
  behavior applies rather than this SDK asserting a value on its behalf.
- Bumps `com.dodopayments.api:checkout-android` to 1.1.0 and re-vendors the
  Swift core with the same customization support.

## 1.0.4

- Fix: swiping down to dismiss the checkout sheet left `start()`'s `Future`
  uncompleted, which also kept the in-progress guard set — every later
  `start()` call threw `ALREADY_IN_PROGRESS` until app restart. Re-vendors
  the Swift core at v1.0.2, which completes the `Future` with `cancelled`
  on swipe-dismiss too, same as the Done button.

## 1.0.3

- Bump `com.dodopayments.api:checkout-android` to 1.0.2 and re-vendor the
  Swift core at v1.0.1: a `CheckoutStatus.cancelled`/`.pending` result no
  longer wipes the abandoned-session record, so `getAbandonedSession()` can
  be reconciled after a dismissed or unparseable checkout instead of
  returning `null`.
- README's `reconcileAbandonedSession()` example now reconciles `pending`
  alongside `cancelled`, and only clears the record once the backend
  reports a terminal outcome.

## 1.0.2

- Bump `com.dodopayments.api:checkout-android` to `1.0.1` and downgrade
  `kotlinx-coroutines-android` to `1.9.0` to match — the old pins forced
  compileSdk 36+/AGP 8.9.1+ and a Kotlin 2.2.x-compatible compiler on
  consumers. Lowered this module's own `compileSdk` to 35 to match.
- The plugin's `compileSdk` can now be raised without forking it: set
  `dodoCompileSdk` in your app's `gradle.properties` (or root project
  `ext`). Defaults to 35. Useful if another plugin pulls in an AndroidX
  build that requires compileSdk 36.

## 1.0.1

- No functional changes. Re-releases 1.0.0 through the automated pub.dev
  publishing workflow; the package contents are identical.

## 1.0.0

- Initial release: `DodoCheckout.instance.start(CheckoutParams)` over the
  native iOS/Android checkout cores via Pigeon; typed `CheckoutResult`,
  `CheckoutException`, and abandoned-session recovery
  (`getAbandonedSession` / `clearAbandonedSession`).
