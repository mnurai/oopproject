# Research-Oriented University System

Plain Java console application for managing users, course registration, marks, reports, schedule generation, communication, and university research activity.

## Main Features

- Role-based users: admin, manager, teacher, student, professor/researcher.
- Authentication through the console entry point.
- Course registration with manager approval.
- Credit limit enforcement: students cannot exceed 21 credits.
- Mark model with first attestation, second attestation, and final exam.
- Transcript and GPA calculation.
- Teacher course view, student view, and mark entry.
- Admin user creation, update, removal, and log viewing.
- Manager course assignment, course creation, registration approval, statistical reports, news, requests, and sorted student/teacher views.
- Researcher role using a decorator-style wrapper.
- Research papers, research projects, h-index checks, paper sorting by date/citations/pages, and top cited researcher queries.
- Custom exceptions for low h-index supervisors and non-researcher project participants.
- Demo data is created in memory through `DataManager`.

## Design Patterns Used

- Singleton: `DataManager`.
- Factory: `UserFactory`.
- Decorator/Role Object: `ResearcherRole`.
- Strategy: `Comparator<ResearchPaper>` implementations for paper sorting.

## Build

```bash
javac -d bin $(find src -name '*.java')
```

## Run

```bash
java -cp bin university.core.Main
```

The project currently runs without `university_data.dat`. Data is not written to a file; each new program start recreates the demo data from `DataManager.seedDemoData()`.

Demo logins created by seed data:

- `admin` / `admin`
- `m1` / `manager`
- `d1` / `dean`
- `t1` / `teacher`
- `p1` / `professor`
- `r1` / `researcher`
- `s1` / `student`
- `s2` / `student2`
- `s3` / `student3`
- `s4` / `student4`

## Smoke Test

```bash
javac -d /tmp/university-build $(find src -name '*.java')
java -cp /tmp/university-build university.core.SmokeTest
```
