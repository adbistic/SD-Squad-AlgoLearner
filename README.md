# SD-Squad: AlgoLearn

**AlgoLearn** is a desktop app that teaches algorithms step by step.
Students go through three levels (**Easy**, **Intermediate** and **Hard**). Each level has short lessons
with explanations, Java code and complexity, and ends with a **milestone quiz**.
Passing a quiz (60% or more) unlocks the next level.

Built in **Java** (JavaFX) as a team project for our Git & teamwork course.

## Levels

| Level | Lessons |
|---|---|
| 🟢 Easy | Linear Search & Big-O · Bubble Sort · Selection Sort |
| 🟡 Intermediate | Binary Search · Insertion Sort · Merge Sort |
| 🔴 Hard | Quick Sort · Graphs: BFS & DFS · Dijkstra's Shortest Path |

## Phase 1: Design & planning (first presentation)

| Member | Task |
|---|---|
| Toumani | **Figma design:** all app screens and the clickable prototype |
| Solaiman | **Learning material:** what each of the 9 lessons explains |
| Youssef | **Quiz questions:** 5 questions per level, with answers and explanations |
| Feryel | **PowerPoint:** the first presentation (idea, roles, Trello, Figma design) |

Everyone creates and updates their own Trello cards.

## Phase 2: Development (final presentation)

| Member | Task |
|---|---|
| Toumani | App structure, navigation, home screen and visual style · **gives the final presentation** |
| Solaiman | Easy level and the quiz engine (quiz screen and results screen) |
| Youssef | Intermediate level and progress saving (level screen and lesson screen) |
| Feryel | Hard level, graph algorithms and the animated sorting visualizer |

## How we work

- Every task is a **Trello card** with an owner.
- Every change goes on its own **branch** and is merged through a **pull request**.
- Every pull request is **reviewed** by another member before merging.

## Links

- Design: [Figma](#)
- Planning: [Trello board](#)

## Team

Each member adds their own row to this table.

| Member | GitHub | Role |
|---|---|---|
| Toumani Adib | [@adbistic](https://github.com/adbistic) | Figma design · App structure & navigation · Final presentation |
| Alhamad Solaiman | [@solaimanalhamad20-dev](https://github.com/solaimanalhamad20-dev) | Learning material · Easy level & quiz engine |
| Youssef Jelassi | [@youcefjlassi](https://github.com/youcefjlassi) | Quiz questions · Intermediate level & progress saving |
| Feryel Jebali | [@Feryel021](https://github.com/Feryel021) | PowerPoint · Hard level & sorting visualizer |

## Run the app

You need **Java 21** (or newer). Maven downloads JavaFX and JUnit automatically.

**In IntelliJ IDEA**
1. Open the project folder; IntelliJ loads it as a Maven project.
2. Open `src/main/java/com/algolearn/Launcher.java` and press the green ▶ next to `main`.

**From a terminal**
```bash
mvn javafx:run   # start the app
mvn test         # run the automatic tests
```

Your progress (finished lessons, passed levels and best scores) is saved in `~/.algolearn/progress.properties`.

## Project structure

| Package | What it contains | Owner |
|---|---|---|
| `com.algolearn` | `App`, `Launcher` and the `Navigator` that switches screens | Toumani |
| `model` | Levels, lessons and quiz questions | Toumani |
| `ui` | Home screen, shared components (`Components`, `Icons`) and `styles.css` | Toumani |
| `algorithms.easy`, `content.EasyLevel` | Easy level: linear search, bubble sort, selection sort | Solaiman |
| `quiz`, `ui.QuizView`, `ui.ResultView` | Quiz engine, quiz screen and results screen | Solaiman |
| `algorithms.intermediate`, `content.IntermediateLevel` | Intermediate level: binary search, insertion sort, merge sort | Youssef |
| `progress`, `ui.LevelView`, `ui.LessonView` | Progress saving, level screen and lesson screen | Youssef |
| `algorithms.hard`, `content.HardLevel` | Hard level: quick sort, BFS & DFS, Dijkstra | Feryel |
| `visualizer` | Animated sorting visualizer and graph visualizer | Feryel |

Lesson text comes from [docs/learning-material.md](docs/learning-material.md) and the quiz from [docs/quiz-questions.md](docs/quiz-questions.md).
