# SIS — Console Login (Standalone, No Database)

A simple secure Java login for the Student Information System.
**No database needed. No external libraries. Runs with just the JDK.**

---

## Security Features

| Feature           | How it works                                                      |
| ----------------- | ----------------------------------------------------------------- |
| Password hashing  | SHA-256 + unique random salt per user — plaintext never stored    |
| Input validation  | Whitelist regex — blocks SQL injection characters like `' " ;`    |
| Account lockout   | Account locked after 3 failed attempts                            |
| No info leakage   | Same error message whether username is wrong or password is wrong |
| Role-based access | Students and instructors see completely different menus           |

---

## How to Run (2 steps only)

### Step 1 — Compile

```bash
javac App.java
```

### Step 2 — Run

```bash
java App
```

That's it. No database setup. No JAR files. No configuration.

---

## Test Accounts

| Username  | Password   | Role       |
| --------- | ---------- | ---------- |
| Ahmed     | Pass@1234  | STUDENT    |
| Mohammad  | Hello@5678 | STUDENT    |
| professor | Teach@9999 | INSTRUCTOR |

---

## Example Session

```
╔══════════════════════════════════╗
║  Student Information System      ║
╚══════════════════════════════════╝

Username : Ahmed
Password : Pass@1234

Welcome, Ahmed!  [Role: STUDENT]
─────────────────────────────────────
[1] View my grades
[2] View my profile
[3] Log out
Choice: 1

── Your Grades ──────────────────────
  Intro to Security   :  A
  Database Systems     :  B+
  Software Engineering :  A-
```

---

## Wrong password example

```
Username : Ahmed
Password : wrongpass

Access denied. Incorrect username or password. (2 attempt(s) remaining)
```

After 3 failures:

```
Access denied. Account is now locked after too many failed attempts.
```
