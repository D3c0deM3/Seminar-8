package uz.ttpu.movieshelf

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.ttpu.movieshelf.domain.model.Movie
import uz.ttpu.movieshelf.domain.model.MoviesResult
import uz.ttpu.movieshelf.domain.repository.MovieRepository
import uz.ttpu.movieshelf.domain.usecase.GetFavoriteMoviesUseCase
import uz.ttpu.movieshelf.domain.usecase.GetMoviesUseCase

/** A stub for interface C: no Android, no network, no database. */
class FakeMovieRepository(
    private val result: MoviesResult,
) : MovieRepository {
    override suspend fun getMovies() = result
    override suspend fun toggleFavorite(movieId: Int) = true
}

/**
 * Task 12. To see the break: remove `.thenBy { it.title }` from GetMoviesUseCase,
 * run, watch the sorting test fail (C, B, A), and revert.
 */
class GetMoviesUseCaseTest {

    @Test
    fun movies_are_sorted_by_rating_desc_then_title() = runBlocking<Unit> {
        // Arrange: B (8.0), A (8.0), C (9.1)
        val repo = FakeMovieRepository(
            MoviesResult(
                listOf(
                    Movie(1, "B", 2020, 8.0),
                    Movie(2, "A", 2021, 8.0),
                    Movie(3, "C", 2022, 9.1),
                ),
                isFromCache = false,
            )
        )
        // Act
        val result = GetMoviesUseCase(repo)()
        // Assert
        assertEquals(listOf("C", "A", "B"), result.movies.map { it.title })
    }

    @Test
    fun is_from_cache_flag_is_passed_through() = runBlocking<Unit> {
        val repo = FakeMovieRepository(
            MoviesResult(listOf(Movie(1, "A", 2020, 7.0)), isFromCache = true)
        )
        assertTrue(GetMoviesUseCase(repo)().isFromCache)
    }
}

/** Task 14: the new use case, tested with the same stub. */
class GetFavoriteMoviesUseCaseTest {

    @Test
    fun only_favorites_are_returned_still_sorted() = runBlocking<Unit> {
        val repo = FakeMovieRepository(
            MoviesResult(
                listOf(
                    Movie(1, "Low", 2020, 6.0, isFavorite = true),
                    Movie(2, "Not fav", 2021, 9.5, isFavorite = false),
                    Movie(3, "High", 2022, 8.5, isFavorite = true),
                ),
                isFromCache = false,
            )
        )
        val result = GetFavoriteMoviesUseCase(GetMoviesUseCase(repo))()

        assertEquals(listOf("High", "Low"), result.movies.map { it.title })
        assertTrue(result.movies.all { it.isFavorite })
    }
}
