# v4.21.27 local validation evidence

Environment: Linux container with OpenJDK 21 compiling all source with `--release 17` and test-only Android Java stubs; native Android SDK/Gradle and phone not available here.

Command: `bash scripts/test_v42127_focus.sh --inherited`

New tests: 44 v4.21.27 original model identity/ES SETUP/input/output assertions passed.
Prior direct parity tests: 255 numerical + 30 UI assertions passed.
Inherited targeted suites: CWRegressionTest 135; commercial manual/edge 102; commercial display/key 76; commercial continuation/review 94; physical submenu 35; LCD overlay 76; commercial display UI 26; commercial keypad layout UI 53; four-mode source/keypad audit 114; universal key feedback 42; Advanced UI 23; phase portraits 1013; graph math 208; engineering 3510; progressive C/D/B 333. All reported PASS in one end-to-end source run.

Original UI identity checks: selector displays model names and an independent-app disclosure; all five historic profile IDs preserved; original ES second setup page allows its manual six options; CMPLX polar/rectangular output responds to preference; CW model settings still use their established navigation; commercial screen labels changed without keymap edits.

Physical fidelity: 5 historical engine/keymap files byte-identical; commercial screen text-only differences normalized against v4.21.25 approved feedback patch; Advanced isolation verified.

Outstanding: native APK compilation **not run**, Android device installation and screen acceptance **not run**, exact original-hardware comparison deferred by user. Full original-manual golden case matrix incomplete. Original manufacturer QR handoff for CW is not implemented. Do not call 100% parity or Play Store-ready.
