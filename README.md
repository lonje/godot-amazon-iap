# Amazon Appstore purchases for Godot 4

A small Godot 4 Android plugin (singleton `AmazonIap`) over Amazon's Appstore SDK, with an export plugin that
adds it only to Android presets that carry the custom feature `amazon`. Every call returns at once and answers with
a signal, so the game never waits for the store.

- Build with JDK 17, Android SDK 36 and Build Tools 36.1.0. Set JAVA_HOME and ANDROID_HOME and run `./build.sh`.
- Copy `addons/amazon_iap` into a project and enable it; the preset needs the Gradle build and the custom
  feature `amazon`. Presets without the feature get nothing from it.
- Methods: `start()`, `query_products(PackedStringArray)`, `purchase(String)`, `query_purchases(bool all)`,
  `fulfill(String receipt_id)`.
- Signals, each with one Dictionary: `products_response`, `purchase_response`, `purchases_response`; the fields are in
  `plugin/src/main/java/org/godotplugins/amazoniap/Answers.java`.
- Amazon's SDK comes from Maven during the game's export and is under Amazon's own license; it is not kept here.
- `./build.sh` runs the tests and writes `addons/amazon_iap/bin/amazon-iap.aar`.

Copyright © 2026 Godot Amazon IAP contributors.
