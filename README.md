# Shah Academy Android

Kotlin + XML (ViewBinding) app for Shah Academy, following the DramaBite project structure:
base classes, theme-defined text/button styles, `sdp`/`ssp` sizing and light MVVM
(Activity/Fragment → ViewModel → Repository → `ApiService`).

## Flow

Splash (white → green reveal) → Onboarding (3 pages) → Sign up with Google → Verify phone → OTP
→ Step 1 Commission → Step 2 Post → Step 3 How did you hear about us → Home.
"Log in" path: phone → Welcome back OTP → Home.

## Fake API

The backend is not ready yet, so `FakeApiService` answers every call. Commissions, their posts and the
"how did you hear" options all come from one response:
`app/src/main/assets/fake_api/onboarding.json` (`OnboardingDataResponse`).
OTP `000000` simulates a wrong code.

To switch to the real API, add to `local.properties` (never committed):

```
SHAH_USE_FAKE_API=false
SHAH_BASE_URL=https://your-api-host/
SHAH_API_KEY=...
```

`SHAH_BASE_URL` must be `https://`; cleartext traffic is blocked by the network security config.

## UI checks

Screens are rendered on the JVM with Robolectric + Roborazzi at the design size (375×812 dp):

```
./gradlew testDebugUnitTest
```

Screenshots are written to `app/build/outputs/roborazzi/`.
