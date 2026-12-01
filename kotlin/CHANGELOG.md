# Changelog

## Unreleased

- Fix: the checkout result is no longer lost when the app's launcher
  activity has `android:taskAffinity=""` (the `flutter create` default).
  Chrome starts the redirect with `FLAG_ACTIVITY_NEW_TASK`, and an empty
  affinity never matches an existing task, so `BrowserRedirectActivity`
  landed in a new task, created a fresh host with no parameters, and
  reported `PLATFORM_ERROR` for a payment that went through, with the
  Custom Tab left on screen. The redirect is now delivered into the live
  host's own task through `ActivityManager.AppTask`, so the result arrives
  regardless of the app's affinity setup, and the throwaway task is
  removed from Recents. This happened on every device, not only some OEM
  skins (#38).

## 1.1.2

- Distribution moves from Maven Central to JitPack. The dependency is now
  `com.github.dodopayments:dodopayments-mobile-sdk:kotlin-v1.1.2`
  and needs the `https://jitpack.io` repository. Versions up to 1.1.0 stay on
  Maven Central as `com.dodopayments.api:checkout-android`.
- Includes the 1.1.1 fix below. 1.1.1 itself was never published.

## 1.1.1

- Fix: `checkoutUrl` now also accepts the 8-character payment link URL
  (`https://checkout.dodopayments.com/{id}`) that `POST /checkouts` returns
  when `confirm: true`, matching the web checkout SDK. `/session/…` URLs are
  validated as before. Payment link URLs carry no `cks_…` id, so starting
  one clears any earlier abandoned-session record instead of leaving it
  stale, and `getAbandonedSession()` returns null for it; reconcile with
  the `session_id` / `payment_id` from the create response.

## 1.1.0

- Add `BrowserCustomization` on `CheckoutParams`: toolbar and
  navigation-bar(-divider) colors, close button style (`DEFAULT`/`BACK`) and
  position, share/title/URL-bar-hiding/bookmarks/downloads toggles, and a
  forced light/dark `colorScheme`. Every field defaults to `null`, and `null`
  means the corresponding `CustomTabsIntent.Builder` setter is never called
  at all — the Custom Tab host's own current behavior applies rather than
  this SDK asserting a value on its behalf.

## 1.0.2

- Fix: a `CANCELLED` or `PENDING` result no longer wipes the abandoned-session
  record. Dismissing the Custom Tab is one outcome the SDK cannot vouch for --
  no return URL arrived, so the payment may well have succeeded (e.g. tapping
  the close button while the hosted success page counts down its redirect).
  `PENDING` is the other: it's also the fallback for a missing or unrecognized
  `status`, so a malformed return URL landed here too, sometimes with no
  `paymentId`/`subscriptionId` either -- clearing then left no handle at all.
  The `cks_...` session id now survives both, so `getAbandonedSession()`
  returns it and the merchant can reconcile server-side instead of guessing.
  Statuses parsed off the return URL with a durable outcome still clear the
  record as before, and pre-presentation failures still clear it so no
  phantom session is left behind -- except a checkout activity recreated by a
  late redirect with no launch parameters, which can follow a real payment in
  a now-dead process and no longer clears blindly.
- No API change: the five statuses and their triggers are untouched.

## 1.0.1

- Downgrade `androidx.activity`/`androidx.browser` to versions that don't
  force compileSdk 36+/AGP 8.9.1+ on consumers, and `kotlinx-coroutines-android`
  to a version compatible with older Kotlin compilers. Lowered our own
  `compileSdk` to 35 to match.

## 1.0.0

- Initial release: `DodoCheckout.start(activity, params, onEvent)` and a
  launcher-style `DodoCheckout.contract()` over a Custom Tab; typed
  `CheckoutResult`, `CheckoutError`, and abandoned-session recovery
  (`getAbandonedSession` / `clearAbandonedSession`).
- `BrowserRedirectActivity` auto-provisioned via the
  `manifestPlaceholders["dodoCallbackScheme"]` Gradle property, with a
  fail-fast resolvability check before presenting the Custom Tab.
