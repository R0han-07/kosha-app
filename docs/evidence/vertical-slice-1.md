# Vertical slice 1 (PH-02-01 fragment) — evidence

- Test-first red: `:core-database:compileDebugUnitTestKotlin` exit 1
  (KoshaDatabase/NoteRepository/NoteEntity unresolved) before
  implementation; ViewModel test red before LibraryViewModel existed.
- Green: NoteRepositoryTest 4/4 against a REAL in-memory Room DB
  (Robolectric, API 36); LibraryViewModelTest 4/4 (fake NoteDao +
  StateFlow collection with advanceUntilIdle).
- Room + SQLCipher: net.zetetic:sqlcipher-android 4.20.0 (LIB-04,
  BSD-3-Clause; verified present in Maven Central metadata). The
  SupportFactory class is `net.zetetic.database.sqlcipher.Support
  OpenHelperFactory` (NOT SupportFactory — the first attempt failed
  to resolve, fixed from the AAR's class listing).
- P0 mutation 9: createdAt zeroed -> KILLED by NoteRepositoryTest
  `created notes carry a non-blank id and creation timestamp`.
- Gates: :core-database + :feature-library tests, :app:assembleDebug
  (real debug APK builds with the slice wired) ALL GREEN.
- Trap hit: stale build dir masked a compile error as a test failure
  (assertEquals "expected 1 but was 0" from an old class); fixed by
  rm -rf feature-library/build.
- DI: DatabaseModule provides KoshaDatabase via DatabaseFactory
  (SQLCipher SupportOpenHelperFactory). Passphrase is a documented
  session placeholder (byteArrayOf(0)) until PH-03 key management -
  NOT hidden, NOT claimed secure.
