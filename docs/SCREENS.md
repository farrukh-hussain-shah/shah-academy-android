# Screens: design vs app

Every image is **Design | App | Diff**. In the diff, gray means the pixel matches the design and red means it differs.
The top 44 dp (phone status bar) is ignored in the score.

App screenshots are rendered by the UI tests (Robolectric + Roborazzi) at the design size, 375 × 812 dp,
with a 44 dp status bar. The GitHub Action re-runs this on every push and fails if any screen drops below 85 %. A second job boots a real Android emulator (API 34, 375 × 812 dp), runs the whole flow and uploads its screenshots as `emulator-screens`.

| # | Screen | Match |
|---|---|---|
| 01 | Splash (white) | 99.2% |
| 02 | Splash (green) | 99.2% |
| 03 | Onboarding 1, Top educators | 90.2% |
| 04 | Onboarding 2, Every MCQ explained | 89.3% |
| 05 | Onboarding 3, Everything in one app | 90.9% |
| 06 | Create your account | 91.0% |
| 07 | Verify your phone number | 92.4% |
| 08 | Enter the 6-digit code | 90.1% |
| 09 | Log in to your account | 91.5% |
| 10 | Welcome back | 93.4% |
| 11 | Step 1, Commission | 87.2% |
| 12 | Step 2, Posts | 91.9% |
| 13 | Step 3, How did you hear | 90.7% |
| 14 | Home (compact banner on request) | 85.2% |
| 16 | Past Papers | 90.8% |
| 17 | Paper detail | 91.0% |
| 18 | Quiz question | 92.7% |
| 19 | Quiz answer selected | 88.8% |
| 20 | Quiz answer checked | 87.9% |
| 21 | Quiz result | 93.0% |
| 22 | Review answers | 91.0% |
| 25 | Change exam | 84.3% |
| 26 | Change exam, posts (Save moved to bottom on request) | 83.2% |
| 27 | Exam changed toast | 82.3% |
| 28 | Practice | 93.9% |
| 29 | Courses (header, no pill, 3 dummy teachers, smaller cards on request) | 70.6% |
| 30 | Profile (more top space on request) | 91.2% |
| 31 | My Profile (more top space on request) | 92.2% |

Most of the remaining red is anti-aliasing on text edges, the fake status bar icons in the design, and a few dp of
size difference because `sdp`/`ssp` scale in 30 dp steps.

## 01 Splash (white)
![01](screens/01_splash_white.png)

## 02 Splash (green)
![02](screens/02_splash_green.png)

## 03 Onboarding 1
![03](screens/03_onboarding_1.png)

## 04 Onboarding 2
![04](screens/04_onboarding_2.png)

## 05 Onboarding 3
![05](screens/05_onboarding_3.png)

## 06 Create your account
![06](screens/06_auth_create_account.png)

## 07 Verify your phone number
![07](screens/07_auth_verify_phone.png)

## 08 Enter the 6-digit code
![08](screens/08_auth_verify_code.png)

## 09 Log in to your account
![09](screens/09_auth_login.png)

## 10 Welcome back
![10](screens/10_auth_welcome_back.png)

## 11 Step 1, Commission
![11](screens/11_setup_commission.png)

## 12 Step 2, Posts
![12](screens/12_setup_posts.png)

## 13 Step 3, How did you hear
![13](screens/13_setup_hear_about.png)

## 14 Home
<img src="screens/14_home.png" width="375">

## Run locally

```
./gradlew testDebugUnitTest designMatch
```

Results: `app/build/outputs/roborazzi/` (screenshots) and `app/build/outputs/design-match/` (comparisons and `report.md`).

## 16 Past Papers
![16](screens/16_past_papers.png)

## 17 Paper detail
![17](screens/17_paper_detail.png)

## 18 Quiz question
![18](screens/18_quiz_question.png)

## 19 Quiz answer selected
![19](screens/19_quiz_selected.png)

## 20 Quiz answer checked
![20](screens/20_quiz_checked.png)

## 21 Quiz result
![21](screens/21_quiz_result.png)

## 22 Review answers
![22](screens/22_review_answers.png)

## 23 Review question (wrong answer)
![23](screens/23_review_question.png)

## 24 Review question (not attempted)
![24](screens/24_review_skipped.png)

## 25 Change exam
![25](screens/25_change_exam.png)

## 26 Change exam, posts
![26](screens/26_change_exam_posts.png)

## 27 Exam changed
![27](screens/27_exam_changed.png)

## 28 Practice
![28](screens/28_practice.png)

## 29 Courses
![29](screens/29_courses.png)

## 30 Profile
![30](screens/30_profile.png)

## 31 My Profile
![31](screens/31_edit_profile.png)
