# Steps only the owner can perform

| ID | Action | Why it cannot be automated | Needed by |
|---|---|---|---|
| UA-1 | Play Developer account + one-time fee (OQ-4 pre-existing) | costs money | PH-11 |
| UA-2 | UPLOAD_KEYSTORE_* secrets to GitHub | signing secrets must stay outside the repo (public) | PH-11 |
| UA-3 | Physical-device pass of MANUAL-TEST-SCRIPT.md on one low-end + one current device | no physical hardware in CI | PH-11 |
