# MirrorMe AI

MirrorMe AI is a native Kotlin and Jetpack Compose MVP for a private, selfie-first virtual styling experience.

## Architecture

- Kotlin, Jetpack Compose, Material 3
- MVVM with StateFlow
- Hilt dependency injection
- Room for local wardrobe persistence
- Retrofit API contract prepared for a future backend
- Camera permission and Android Photo Picker flows
- Mock repositories for twin generation, stylist responses, shopping imports, and friends voting

## Local setup

Open the project in Android Studio and run the app configuration. The default build uses mock data and does not require API keys or a backend.

Build from a terminal:

    .\gradlew.bat :app:assembleDebug

## Implemented MVP

- Splash, onboarding, mock login/registration and guest access
- Luxury Black & Gold theme
- Home dashboard with working navigation
- Selfie selection with Android Photo Picker
- Voice/text body description flow
- Approximate, customizable digital twin generation through a mock repository
- Virtual trial room with mock products and wardrobe save
- Camera permission flow and eyewear fallback surface
- Rule-based personal stylist
- Room-backed wardrobe
- Outfit comparison and Android Sharesheet
- Mock smart-shopping import
- Friends room with simulated voting
- Profile, settings and privacy controls

Generated proportions, try-on output, shopping imports, and recommendations are explicitly simulated until real AI/backend services are connected. A full-body photo is never required.

## Future integration

The repository interfaces and Retrofit API contract are ready for backend integration. Replace mock repository bindings in di/AppModule.kt with authenticated implementations for production AI, image processing, collaboration, and product parsing.
