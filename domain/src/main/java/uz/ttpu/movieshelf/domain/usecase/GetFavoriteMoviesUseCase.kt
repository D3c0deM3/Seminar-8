package uz.ttpu.movieshelf.domain.usecase

import uz.ttpu.movieshelf.domain.model.MoviesResult

/**
 * Task 14: "Favorites only". Reuses GetMoviesUseCase (so the sorting rule still applies)
 * and does not touch the repository or the data layer at all.
 */
class GetFavoriteMoviesUseCase(private val getMovies: GetMoviesUseCase) {

    suspend operator fun invoke(): MoviesResult {
        val result = getMovies()
        return result.copy(movies = result.movies.filter { it.isFavorite })
    }
}
