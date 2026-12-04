/*
 * Task 15 — tracing one heart tap through the layers (logs were added, observed, then removed).
 *
 * (1) Order of calls (flow of control, from the outside in):
 *     MovieItem (UI) heart click
 *       -> MovieListViewModel.onFavoriteClick
 *         -> ToggleFavoriteUseCase.invoke
 *           -> MovieRepositoryImpl.toggleFavorite
 *             -> SharedPrefsMovieLocalDataSource.setFavorite
 *     and the answer (Boolean) travels back out the same way.
 *
 * (2) Source-code dependency arrows between the same five classes:
 *     MovieItem -> MovieListViewModel (via the lambda it receives)
 *     MovieListViewModel -> ToggleFavoriteUseCase
 *     ToggleFavoriteUseCase -> MovieRepository (domain interface)
 *     MovieRepositoryImpl -> MovieRepository     <-- points the OPPOSITE way to the call
 *     MovieRepositoryImpl -> MovieLocalDataSource <- SharedPrefsMovieLocalDataSource
 *     At run time the use case calls INTO the data layer, but in the source code the data
 *     layer depends on the domain: MovieRepositoryImpl implements the domain-owned interface.
 *     That is Dependency Inversion: control flows outward, dependencies still point inward.
 *
 * (3) The use case lives in the pure-Kotlin domain module, which has no Android on its
 *     classpath, so android.util.Log does not even compile there (and it shouldn't: it would
 *     tie business logic to Android). The clean way: declare `interface Logger { fun d(msg: String) }`
 *     in the domain, inject it into the use case, and implement it in an outer layer with
 *     Log.d (AppContainer wires it). Dependency Inversion again.
 */
package uz.ttpu.movieshelf.presentation.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uz.ttpu.movieshelf.domain.model.Movie
import uz.ttpu.movieshelf.domain.usecase.GetFavoriteMoviesUseCase
import uz.ttpu.movieshelf.domain.usecase.GetMoviesUseCase
import uz.ttpu.movieshelf.domain.usecase.ToggleFavoriteUseCase
import java.io.IOException

sealed interface MovieListUiState {
    data object Loading : MovieListUiState
    data class Success(
        val movies: List<Movie>,
        val isFromCache: Boolean,
        val favoritesOnly: Boolean = false,      // Task 14
    ) : MovieListUiState
    data class Error(val message: String) : MovieListUiState
}

/** Talks to the domain layer only: no import from uz.ttpu.movieshelf.data in this package. */
class MovieListViewModel(
    private val getMovies: GetMoviesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val getFavoriteMovies: GetFavoriteMoviesUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<MovieListUiState>(MovieListUiState.Loading)
    val state: StateFlow<MovieListUiState> = _state.asStateFlow()

    private var favoritesOnly = false

    init { load() }

    fun onRefresh() = load()

    fun onFavoritesOnlyChange(enabled: Boolean) {
        favoritesOnly = enabled
        load()
    }

    fun onFavoriteClick(movieId: Int) {
        viewModelScope.launch {
            val nowFavorite = toggleFavorite(movieId)
            // Only that movie's flag changes; no network reload.
            _state.update { current ->
                if (current !is MovieListUiState.Success) return@update current
                val updated = current.movies.map {
                    if (it.id == movieId) it.copy(isFavorite = nowFavorite) else it
                }
                // In the Favorites view an un-hearted movie disappears immediately.
                current.copy(movies = if (current.favoritesOnly) updated.filter { it.isFavorite } else updated)
            }
        }
    }

    private fun load() {
        _state.value = MovieListUiState.Loading
        val onlyFavorites = favoritesOnly
        viewModelScope.launch {
            _state.value = try {
                val result = if (onlyFavorites) getFavoriteMovies() else getMovies()
                MovieListUiState.Success(result.movies, result.isFromCache, onlyFavorites)
            } catch (e: IOException) {
                MovieListUiState.Error("Can't load movies. Check your connection and try again.")
            }
        }
    }
}
