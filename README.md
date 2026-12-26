# UM ClimateCap
 
*Climate action around us.* An Android app for the Universiti Malaya (UM) community that builds climate literacy, emergency preparedness and sustainable habits, and measures whether awareness actually grows.
 
**Course:** WIA2007 Mobile Application Development (Group Project, 2026/2027 Semester 1)
**SDG:** SDG 13 Climate Action, Target 13.3 (improve education and awareness-raising on climate change)
**Audience:** UM students, residential college residents and staff
 
## The problem
 
UM faces flash floods after heavy rain, plastic and food waste at the residential colleges, and low awareness of what to do in a campus emergency. UM ClimateCap turns climate knowledge into practical campus actions and uses a Knowledge, Attitude, Practice (KAP) check-in to show whether awareness changes.
 
## Modules
 
| # | Module | What it does | Lead |
|---|--------|--------------|------|
| 1 | Micro-Learning and Quizzes | Short UM-focused climate lessons, each with a scored quiz saved to the local database | Kimie |
| 2 | Emergency Preparedness and Drills | Step-by-step flood, fire and earthquake guides that work offline, with drills that can be marked as completed | Kimie |
| 3 | Gamification (Sustainability Ambassador) | Points, levels, daily streaks and tiered badges | Adif |
| 4 | AI Sustainability Tutor | Chat assistant for climate and UM sustainability questions, with saved chat history and a clear offline message | Farid |
| 5 | KAP Check-in | Short Knowledge, Attitude and Practice survey on Home; first check-in is the baseline, later ones are follow-ups with a before/after comparison | Afifi |
 
## Non-functional requirements
 
1. **Performance:** the app launches and switches between main screens within 2 seconds.
2. **Availability:** lessons, quizzes and emergency drills work without an internet connection. Only the AI Tutor needs internet.
 
## Tech stack
 
- **Platform:** Native Android, Java
- **IDE:** Android Studio
- **Build:** Gradle (Kotlin DSL), min SDK 26, target SDK 37
- **UI:** Material Components, Navigation Component, bottom navigation (Home, Learn, AI Tutor, Profile)
- **Local data:** SQLite via a shared `DatabaseHelper`, plus SharedPreferences for lesson progress, gamification state and chat history
- **AI:** Gemini through Firebase AI Logic, protected by Firebase App Check
- **Testing:** JUnit unit tests for the gamification logic (29) and instrumented tests for the database (10)
- **Collaboration:** GitHub (feature branches and pull requests)
 
## Getting started
 
1. Install the latest **Android Studio**.
2. Clone the repo:
   ```
   git clone https://github.com/syameernazhim/UM-Climate_Cap.git
   ```
3. Open the project folder in Android Studio and let Gradle sync.
4. Create an emulator (for example Medium Phone) or connect a physical device.
5. Press **Run** on the `app` configuration.
 
### Notes on the AI Tutor
 
- The AI Tutor needs an internet connection. Everything else works offline.
- The project uses Firebase (`google-services.json`). Debug builds use the App Check debug provider, so a new device may need its debug token registered in the Firebase console before the AI Tutor responds.
- Never commit private API keys or `local.properties`.
 
### Running the tests
 
- **Unit tests:** right-click the `test` folder and choose Run Tests.
- **Database tests:** start an emulator, then right-click `DatabaseHelperTest` and choose Run (use the `app` configuration).
 
### Resetting progress (for user testing)
 
Profile tab, **Reset progress**. This clears points, badges, quiz scores, lesson progress, chat history and survey responses so the next tester starts fresh.
 
## Project structure
 
```
app/src/main/java/com/example/umclimatecap/
  MainActivity.java          Hosts the nav graph and bottom navigation
  HomeFragment.java          Dashboard, progress bar and Climate check-in card
  LearnFragment.java         Entry to micro-learning
  AITutorFragment.java       Chat screen (Module 4)
  ProfileFragment.java       User stats, badges and Reset progress
  KapSurveyActivity.java     KAP check-in (Module 5)
  UserStats.java             Points, streak and completed quizzes
  data/DatabaseHelper.java   SQLite database and shared helper methods
  learning/                  Module 1: lessons and quizzes
  emergency/                 Module 2: flood, fire and earthquake guides
  gamification/              Module 3: points, levels, streaks, badges
app/src/main/res/            Layouts, navigation graph, themes, icons
app/src/test/                Unit tests (gamification)
app/src/androidTest/         Instrumented tests (database)
```
 
## Team
 
| Member | Role | Focus |
|--------|------|-------|
| Syameer | Group leader, Project Manager and QA Lead | Workflow, code review, testing, NFR verification, stakeholder validation, video and report |
| Daus | UI/UX and Frontend Lead | Design system, navigation, dashboard, profile |
| Kimie | Module 1 and 2 Lead Developer | Micro-learning, quizzes, emergency drills |
| Adif | Module 3 Lead Developer | Gamification, badges, streaks, video editing |
| Farid | Module 4 Lead Developer | AI Tutor |
| Afifi | Module 5 and Database Lead | Database, KAP check-in |
 
## Contributing
 
- Never commit directly to `main`. Create a branch such as `feature/quiz-engine` and open a pull request; one approval is needed to merge.
- Write clear commit messages, for example `Add quiz scoring and save result to database`.
- Every member writes and commits their own code.
- Record any AI tool use (prompt, output summary, your modifications) in the shared AI Usage Log.
- Do not commit personal data or private keys.
 
## Deadlines
 
- Video presentation: 12pm, Sunday 3 January 2027
- Final report and source code: 12pm, Sunday 10 January 2027
 
