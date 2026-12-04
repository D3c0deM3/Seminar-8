package uz.ttpu.movieshelf.domain.usecase

import uz.ttpu.movieshelf.domain.model.Movie
import uz.ttpu.movieshelf.domain.model.MoviesResult
import uz.ttpu.movieshelf.domain.repository.MovieRepository

/*
 * Task 5 (the deliberate mistake, now fixed): this use case first took a MovieRepositoryImpl,
 * so the domain imported a class from the DATA layer. The domain (inner layer) depended on
 * the data layer (outer layer), which breaks the Dependency Rule: source-code dependencies
 * must point inward only. Task 6 fixed it by depending on the domain-owned MovieRepository
 * interface; since Task 10 the compiler won't even allow the old import here.
 */

/** Business rule: best-rated first; ties sorted alphabetically by title. */
class GetMoviesUseCase(private val repository: MovieRepository) {

    suspend operator fun invoke(): MoviesResult {
        val result = repository.getMovies()
        return result.copy(
            movies = result.movies.sortedWith(
                compareByDescending<Movie> { it.rating }.thenBy { it.title }
            ),
        )
    }
}
