package uz.ttpu.movieshelf.data.local

import uz.ttpu.movieshelf.data.remote.MovieDto

/** Task 2: everything is lost when the process dies. Still used by the unit tests. */
class InMemoryMovieLocalDataSource : MovieLocalDataSource {

    private var cached: List<MovieDto>? = null
    private val favorites = mutableSetOf<Int>()

    override suspend fun getCachedMovies(): List<MovieDto>? = cached

    override suspend fun saveMovies(movies: List<MovieDto>) {
        cached = movies
    }

    override suspend fun getFavoriteIds(): Set<Int> = favorites.toSet()

    override suspend fun setFavorite(id: Int, favorite: Boolean) {
        if (favorite) favorites.add(id) else favorites.remove(id)
    }
}
