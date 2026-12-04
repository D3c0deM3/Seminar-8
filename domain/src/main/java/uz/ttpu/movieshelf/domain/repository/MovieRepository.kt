package uz.ttpu.movieshelf.domain.repository

import uz.ttpu.movieshelf.domain.model.MoviesResult

/**
 * Task 6: interface C of the Dependency Inversion Principle. It is OWNED by the domain,
 * so the use cases (A) depend on it, and the data layer's MovieRepositoryImpl (B)
 * implements it. B now has to follow A's rules, and it can be replaced or stubbed.
 */
interface MovieRepository {
    suspend fun getMovies(): MoviesResult
    suspend fun toggleFavorite(movieId: Int): Boolean
}
