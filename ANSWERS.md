# Seminar 8 — Lab 9: Clean Architecture on Android (MovieShelf)

The project is `MovieShelf`, package `uz.ttpu.movieshelf`, built to its **final state after Task 15**:
- the domain layer is its own module (Task 10);
- favorites are stored in SharedPreferences (Task 11);
- the "Favorites only" feature is added (Task 14);
- the CleanFlow logs have been removed and the analysis comment is at the top of `MovieListViewModel.kt` (Task 15).

Open the `Seminar 8` folder in Android Studio. **Git (Tasks 1, 11, 14):** create the repository and
publish it to GitHub yourself (VCS → Create Git Repository, then Share Project on GitHub).

```
domain/  (pure Kotlin module, Task 10)  uz.ttpu.movieshelf.domain
  model/Movie.kt                Movie, MoviesResult
  repository/MovieRepository.kt the interface the domain owns (Task 6)
  usecase/                      GetMoviesUseCase, ToggleFavoriteUseCase, GetFavoriteMoviesUseCase (Task 14)
app/  uz.ttpu.movieshelf
  data/remote                   MovieDto, MovieRemoteDataSource, FakeMovieRemoteDataSource
  data/local                    MovieLocalDataSource, InMemory…, SharedPrefs… (Task 11)
  data/mapper/MovieMappers.kt   MovieDto.toDomain()
  data/repository               MovieRepositoryImpl : MovieRepository
  presentation/movies           MovieListViewModel (+ Task 15 analysis), MovieListScreen (+ 4 previews)
  di/AppContainer.kt            composition root
  MovieShelfApp.kt, MainActivity.kt
app/src/test                    GetMoviesUseCaseTest (+ GetFavoriteMoviesUseCaseTest), MovieRepositoryImplTest
```

## Comments the lab asks for (also in the code)
- **Task 2, why `suspend`**: network and disk I/O are slow and **must not block the main thread**.
- **Task 3, why the mapper is in data**: it has to know the DTO, and **the domain must not know about DTOs**.
  The translation happens at the boundary.
- **Task 5, the deliberate mistake**: the use cases imported `MovieRepositoryImpl`, a class from the **data**
  layer, so the domain (inner) depended on data (outer). That breaks the Dependency Rule (dependencies point inward).
- **Task 6**: Extract Interface → `domain.repository.MovieRepository`. A search for `movieshelf.data` in
  `domain` finds **0 results**.
- **Task 7**: there are no `movieshelf.data` imports in `presentation`.
- **Task 10**: in `domain`, both `import android.util.Log` and any `uz.ttpu.movieshelf.data…` import turn red.
  The module has neither on its classpath.
- **Task 11, which layers changed**: the new `SharedPrefsMovieLocalDataSource`, `AppContainer` (now takes a
  `Context`) and `MovieShelfApp`. **Nothing in domain or presentation.**
- **Task 14, which layer needed no change**: **data**. Added: `GetFavoriteMoviesUseCase` (domain) and its
  test. Modified: `MovieListViewModel`, `MovieListScreen` (presentation), `AppContainer` (di) and
  `MainActivity` (factory). This is the opposite pattern to Task 11.
- **Task 15**: the analysis is the comment block at the top of `MovieListViewModel.kt`, covering (1) the call order,
  (2) the dependency arrows (`MovieRepositoryImpl → MovieRepository` points against the call: Dependency
  Inversion), and (3) why the domain can't use `Log.d`: use a `Logger` interface in the domain and
  implement it outside. To repeat the log experiment, add
  `Log.d("CleanFlow", "<Layer>: …")` in the four Android classes and `println("CleanFlow: …")` in
  `ToggleFavoriteUseCase`, then remove them again.

## Expected checkpoint results (verify on your device)
- **Task 9, run 1**: spinner ~0.8 s, then the first three movies are **Echoes of Khiva (9.0), Registan Rhapsody
  (8.4), The Silk Road Express (8.4)**. The 8.4 tie is broken alphabetically.
- **Run 2**: heart a movie, switch the network OFF, press Refresh. The list stays, the "Offline — showing saved
  data" banner appears, and the heart is still filled.
- **Run 3**: set `isOnline = false` as the default and run. You see the Error screen. Switch ON and press Retry:
  the list loads. Restore the default.
- **Task 11**: hearts survive Stop → Run. `shared_prefs/movieshelf.xml` contains `<set name="favorites">`.
- **Task 14**: heart two movies and turn on "Favorites only": exactly two remain. Un-heart one and it disappears.
- **Tests**: 7 tests (2 use case, 1 favorites use case, 4 repository). All green, no emulator.
  The deliberate breaks are described in each test class's comment.
