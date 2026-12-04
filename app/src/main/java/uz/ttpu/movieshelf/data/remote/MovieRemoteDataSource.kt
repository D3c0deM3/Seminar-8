package uz.ttpu.movieshelf.data.remote

/** Mirrors the server's JSON. Never leaves the data layer (see mapper/MovieMappers.kt). */
data class MovieDto(
    val id: Int,
    val title: String,
    val releaseYear: Int,
    val score: Double,
)

// Why suspend everywhere: network and disk I/O are slow and must never block the main
// (UI) thread. A suspend function can wait for the I/O without freezing the app, and the
// caller decides on which dispatcher it runs.
interface MovieRemoteDataSource {
    suspend fun fetchMovies(): List<MovieDto>
}
