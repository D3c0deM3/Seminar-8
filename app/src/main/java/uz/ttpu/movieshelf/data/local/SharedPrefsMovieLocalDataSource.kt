package uz.ttpu.movieshelf.data.local

import android.content.Context
import uz.ttpu.movieshelf.data.remote.MovieDto

/**
 * Task 11: favorites survive a restart. Only this file, AppContainer and MovieShelfApp
 * changed; domain and presentation were not touched, because they only know the interface.
 * Stored in data/data/uz.ttpu.movieshelf/shared_prefs/movieshelf.xml.
 */
class SharedPrefsMovieLocalDataSource(context: Context) : MovieLocalDataSource {

    private val prefs = context.getSharedPreferences("movieshelf", Context.MODE_PRIVATE)
    private var cached: List<MovieDto>? = null

    override suspend fun getCachedMovies(): List<MovieDto>? = cached

    override suspend fun saveMovies(movies: List<MovieDto>) {
        cached = movies
    }

    override suspend fun getFavoriteIds(): Set<Int> =
        prefs.getStringSet(KEY_FAVORITES, emptySet()).orEmpty()
            .mapNotNull { it.toIntOrNull() }
            .toSet()

    override suspend fun setFavorite(id: Int, favorite: Boolean) {
        // The set returned by getStringSet must not be modified: copy it first.
        val ids = prefs.getStringSet(KEY_FAVORITES, emptySet()).orEmpty().toMutableSet()
        if (favorite) ids.add(id.toString()) else ids.remove(id.toString())
        prefs.edit().putStringSet(KEY_FAVORITES, ids).apply()
    }

    private companion object {
        const val KEY_FAVORITES = "favorites"
    }
}
