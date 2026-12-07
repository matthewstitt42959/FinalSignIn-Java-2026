# FinalSignIn-Java-2026

A rebuild of **FinalSignin**, the first Java application I wrote (2018): a sign-in system for a college
learning center. Students sign in with a card swipe or a username, say what they came to do, and sign out;
admins manage tutors and courses and print usage reports.

The original Swing version is untouched at [`FinalSignin`](https://github.com/matthewstitt42959/FinalSignin).
This version keeps its structure, class names and flow, but runs in the browser on Spring Boot, and keeps
its data in a local JSON file instead of MySQL.

## Run it

You need Java 21. No database and no other installs.

```bash
./gradlew bootRun        # Windows: gradlew.bat bootRun
```

Then open http://localhost:8080.

The first run creates `data/finalsignin.json` from `src/main/resources/data/seed.json`. Delete that file to
start over. It is git-ignored.

**Demo accounts** (from the seed file, change them if you ever put this anywhere real):

| Role    | Username       | Password          | UIN  |
|---------|----------------|-------------------|------|
| Admin   | `demo-admin`   | `demo-admin-pass` | 0000 |
| Student | `demo-student` | `demo-student-pass` | 1001 |
| Student | `riley`        | `riley-demo-pass` | 1002 |
| Tutor   | `jordan.lee`   | `jordan-demo-pass` | 2001 |

Tests: `./gradlew test`. GitHub Actions builds and tests every push.

## Where everything went

The packages and class names follow the original project. Each class has a comment saying what it was.

| Original (Swing, 2018)            | Now (Spring Boot)                                                        |
|-----------------------------------|---------------------------------------------------------------------------|
| `src/ProjectMain`                 | `ProjectMain`: starts the web server instead of opening windows           |
| `backend/JDBC_Connect`            | `backend/JSON_Connect`: loads and saves the local JSON data               |
| `backend/SqlQuery`                | `backend/SqlQuery`: same methods (`ManualVerification`, `CardVerification`, `isFlaggedLoggedIn`, `selection`, `insert`) |
| `backend/MagData`                 | `backend/MagData`: same card-swipe parsing                                |
| `src/ManualLogin`, `CardLogin`    | controllers of the same names: `/manual-login`, `/card-login`             |
| `src/Register`                    | `/register`                                                               |
| `src/SelectionPage`               | `/selection`: purposes, tutor, course list, sign out                      |
| `src/Session_Log`                 | `src/Session_Log`: `Login`, `Logout`, `Delete`                            |
| `src/Tutor`                       | `src/Tutor`                                                               |
| `admin/SelectionPage_admin`       | `/admin`                                                                  |
| `admin/Add_Tutor`, `Add_Course`   | `/admin/add-tutor`, `/admin/add-course`                                   |
| `admin/SqlQuery_admin`            | `admin/SqlQuery_admin`                                                    |
| `report/Printfrm`, `PrintLog`, `PrinttoJasper` | same names: `/admin/reports`, usage log, JasperReports PDFs  |
| MySQL tables `REGISTERED_USER_TABLE`, `TUTOR`, `WAIVERS`, `SESSION_ACTIVE`, `SESSION_LOG` | the lists in `DataStore` (`users`, `tutors`, `courses`, `sessionActive`, `sessionLog`) |
| `ACCESS = 9` means admin          | the same                                                                  |

## What changed on purpose

- **Passwords are hashed** (BCrypt). The original stored and compared plain text.
- **Admins can't sign in by card swipe.** A card number is not a secret.
- **The old user report printed passwords.** The new one does not.
- Every form carries a one-time token, sign-in attempts are rate limited, and admin pages check the session.
- `SqlQuery` no longer keeps one student's details in fields, so many students can use it at once.
- The card-number check in `MagData` always passed in the original (`charAt(i) >= 0 || charAt(i) <= 9`). It is fixed and tested.
- The sign-in confirmation ("Student is signed in. Log off the account?") is kept as a Yes/No page.

## Not carried over

- The Swing windows, and the college logo and screenshots from `Resources/`.
- Printing straight to a printer. Reports open as PDFs, and you print from the PDF viewer.
- The JDBC/MySQL code. Everything goes through `JSON_Connect`.

## Notes

- Data changes are written to the JSON file right away. It is fine for one center on one machine, not for many servers.
- Reports use JasperReports 6.21.5 (the old project used 5.5). I tried 7.0.6 first, but it did not accept these templates, so the build stays on 6.x. The templates are in `src/main/resources/reports/`.
