# v4.5 verification checkpoint (2026-11-06)

The code was compiled with `javac 21 --release 17` in the provided Linux environment. The complete inherited engine and UI suites passed, along with the 146-assertion v4.5 AST-only regression and 53-assertion v4.5 production key-dispatch regression. All four keypad geometry profiles passed. The separate old-v4.4 vs new-v4.5 numerical oracle compared 4,019 calculations with zero mismatches. Source and static UI contracts were updated for the new version and grammar ownership, then passed.

No Android SDK, Gradle executable/cache, emulator, physical 991ES/991CW device or visual screenshots were available; therefore neither a native APK build nor real hardware/screenshot parity was verified. Run the documented Windows build and physical acceptance checklist before treating this as a production app or a completed physical calculator replica.

Regression logs were produced in the development environment. The release source zip retains runnable tests and scripts, not compiled `.class` files.
