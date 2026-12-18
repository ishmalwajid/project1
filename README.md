# Student Record Manager (MAD Assignment 04)

**Course:** Mobile Application Development (CS02310), The University of Lahore
**Student:** Muhammad Arham Tariq, 70147460, Section 7W

## Objective

An Android app that stores student records in Firebase Cloud Firestore with sequential document IDs (`Student-01`, `Student-02`, ...) and displays saved records.

## Features

- Input screen with Student Name and Section fields and a **Save Student** button.
- Empty fields are rejected with a clear validation message.
- Records are saved in the `students` collection with `name` and `section` fields.
- Student IDs are generated with a persistent Firestore counter at `counters/studentCounter` (`next`). A transaction writes the student and increments the counter atomically.
- **View Students** lists each ID, name, and section, and displays empty-state and read-error messages.

## Tools and technologies

Android Studio, Java, XML, Firebase Cloud Firestore (BoM 33.1.2), Google Services plugin, and Gradle.

## Setup

1. Clone this repository and open it in Android Studio.
2. Create a Firebase project and enable Cloud Firestore.
3. Register an Android app with package name `com.arham.studentrecordmanager`.
4. Download your own `google-services.json` from Firebase Console and place it in the `app/` directory, beside `app/build.gradle`. The file is git-ignored; never commit it. `app/google-services.json.example` indicates the expected location.
5. Configure Firestore rules. For a temporary classroom demonstration only, rules can permit access until the stated deadline:

   ```text
   allow read, write: if request.time < timestamp.date(2027, 1, 31);
   ```

   This is not suitable for production: use authenticated, least-privilege rules before deploying or handling real student data.
6. Sync Gradle, run on an emulator or device, and save students.

## Screenshots

Add your screenshots to `screenshots/` and update these links:

| Input screen | Records screen | Firestore console |
|---|---|---|
| `screenshots/input.png` | `screenshots/list.png` | `screenshots/firestore.png` |

## Test cases

| Test | Expected |
|---|---|
| Save 3 students | `Student-01`, `Student-02`, and `Student-03` are created in Firestore |
| Restart the app and save another | The new record is `Student-04` |
| Open View Students | All records are shown |
| Save with an empty field | Validation message appears and nothing is saved |
