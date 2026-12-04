package uz.ttpu.movieshelf.data.repository

import uz.ttpu.movieshelf.data.local.MovieLocalDataSource
import uz.ttpu.movieshelf.data.mapper.toDomain
import uz.ttpu.movieshelf.data.remote.MovieRemoteDataSource
import uz.ttpu.movieshelf.domain.model.MoviesResult
import uz.ttpu.movieshelf.domain.repository.MovieRepository
import java.io.IOException

/**
 * Two sources, one truth. Conflict rule: fresh remote data wins; if the network fails,
 * the cache is the fallback. Local storage is the source of truth for favorites.
 * No DTO leaves this class.
 */
class MovieRepositoryImpl(
    private val remote: MovieRemoteDataSource,
    private val local: MovieLocalDataSource,
) : MovieRepository {

    override suspend fun getMovies(): MoviesResult {
        val favoriteIds = local.getFavoriteIds()
        return try {
            val fresh = remote.fetchMovies()
            local.saveMovies(fresh)
            MoviesResult(fresh.map { it.toDomain(it.id in favoriteIds) }, isFromCache = false)
        } catch (e: IOException) {
            // Only IOException is caught: CancellationException (and bugs) still propagate.
            val cached = local.getCachedMovies() ?: throw e
            MoviesResult(cached.map { it.toDomain(it.id in favoriteIds) }, isFromCache = true)
        }
    }

    override suspend fun toggleFavorite(movieId: Int): Boolean {
        val nowFavorite = movieId !in local.getFavoriteIds()
        local.setFavorite(movieId, nowFavorite)
        return nowFavorite
    }
}
