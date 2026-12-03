# Decisions awaiting owner approval (Provisional decisions with product/risk impact)

| ID | Provisional decision | Reason | Impact if wrong | How to revert |
|---|---|---|---|---|
| PD-1 | Onboarding ack stored in a plain SharedPreferences file (`kosha_onboarding`), written once off-main | smallest surface consistent with TC-ONB-05's "no preferences file until completion" | low: file is not secret material (flag+timestamp only) | swap store backing; routing tests unchanged (pure seam) |
| PD-2 | J-2 nightly emulator suites run sequentially (one gradlew per suite) | concurrent instrumentations on one emulator wedged the biometric prompt (hang, whole-log evidence) | slower nightly (~+2 min) | revert ci.yml script block |
