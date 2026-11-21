# UM-Climate-Cap
An Android app for the Universiti Malaya (UM) community that builds climate literacy, emergency preparedness and sustainable habits.

**Course:** WIA2007 Mobile Application Development (Group Project, 2026/2027 Semester 1)
**SDG:** SDG 13 Climate Action, Target 13.3 (education, awareness-raising and capacity building on climate change mitigation, adaptation, impact reduction and early warning)
**Audience:** UM students, residential college residents and staff

## The problem

UM faces flash floods from heavy rain, haze and waste problems, but many students and staff don't know the campus emergency procedures or how to build greener habits. UM ClimateCap turns climate knowledge into practical campus actions and measures how awareness grows over time.

## Modules

| # | Module | Purpose | Status |
|---|--------|---------|--------|
| 1 | Micro-Learning and Quizzes | Bite-sized UM-focused climate lessons with scored quizzes | In progress (screens built, quiz logic pending) |
| 2 | Emergency Preparedness and Drills | Step-by-step flood and haze drills, emergency contacts, safe zones | In progress (layouts built, logic pending) |
| 3 | Sustainability Ambassador | Badges, points and daily streaks | Database ready, UI and rules pending |
| 4 | AI Sustainability Tutor | Chatbot for climate questions and UM green policies | Screen placeholder, API integration pending |
| 5 | KAP Analytics | Knowledge-Attitude-Practice surveys and progress charts | Database ready, UI pending |

## Tech stack

- **Platform:** Native Android, Java
- **IDE:** Android Studio
- **Build:** Gradle (Kotlin DSL), min SDK 24, target SDK 37
- **UI:** Material Components, Navigation Component, bottom navigation
- **Local data:** SQLite via `DatabaseHelper`
- **AI:** Generative AI API (Gemini), planned
- **Collaboration:** GitHub (feature branches), Trello

## Getting started

1. Install the latest **Android Studio**.
2. Clone the repo:
   ```
   git clone https://github.com/syameernazhim/UM-Climate_Cap.git
   ```
3. Open the project folder in Android Studio and let Gradle sync.
4. Create an emulator (for example Medium Phone) or connect a physical device.
5. Press **Run** on the `app` configuration.

### API keys (when the AI tutor is added)

Never commit API keys. Put them in `local.properties`, which is git-ignored:
```
GEMINI_API_KEY=your_key_here
```

## Project structure

```
app/src/main/java/com/example/umclimatecap/
  MainActivity.java        Hosts the nav graph and bottom navigation
  HomeFragment.java        Dashboard
  LearnFragment.java       Entry to micro-learning
  AITutorFragment.java     Chat screen (Module 4)
  ProfileFragment.java     User stats and badges
  data/DatabaseHelper.java SQLite database and shared helper methods
  learning/                Module 1: lessons and quizzes
  emergency/               Module 2: drills, contacts, safe zones
app/src/main/res/          Layouts, navigation graph, themes, icons
```

## Team

| Member | Role | Focus |
|--------|------|-------|
| Syameer | Project Manager and QA Lead | Workflow, repository, testing, video and report assembly |
| Daus | UI/UX and Frontend Lead | Design system, app shell, dashboard, profile |
| Kimie | Module 1 and 2 Lead Developer | Micro-learning, quizzes, emergency drills |
| Adif | Module 3 Lead Developer | Gamification, badges, streaks |
| Farid | Module 4 Lead Developer | AI tutor and chatbot |
| Afifi | Module 5 and Database Lead | Database, KAP analytics |

## Contributing

- Never commit directly to `main`. Create a branch such as `feature/quiz-engine` and open a pull request.
- Write clear commit messages, for example `Add quiz scoring and save result to database`.
- Every member writes and commits their own code.
- Record any AI tool use (prompt, output summary, your modifications) in the shared AI usage log.
- Do not commit API keys, `local.properties`, `google-services.json` or personal data.

## Deadlines

- Video presentation: 12pm, Sunday 3 January 2027
- Final report and source code: 12pm, Sunday 10 January 2027