# Firestore rules tests

These tests use only the local Firestore emulator and project `demo-allergytrack`; they never read or write production records.

```powershell
Set-Location tools/firestore-tests
npm ci
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
npm test
```

Node.js 24.12+ and Java 21+ are required by the installed Firebase tools. The first run downloads the official Firestore emulator. The rules tested here are the same root `firestore.rules` referenced by `firebase.json`.

Tests cover owner-only read/write/list, signed-out and cross-account denial, revision checks, exact fields/types, server timestamps, content wiping, terminal tombstones, physical-delete denial and denial of other paths.
