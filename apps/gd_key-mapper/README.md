# GD Key Mapper Android module

This module provides an Android AccessibilityService that maps Bluetooth keyboard keys to simulated touch gestures intended for Geometry Dash mobile.

Notes:
- The module requests the SYSTEM_ALERT_WINDOW and BIND_ACCESSIBILITY_SERVICE permissions; installing the APK will require granting these permissions.
- The module is a minimal prototype: calibration and mapping editing UIs are basic.
- Build with Android Studio or Gradle (no Gradle wrapper is included).