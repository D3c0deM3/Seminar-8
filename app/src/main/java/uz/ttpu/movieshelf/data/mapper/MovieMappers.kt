package uz.ttpu.movieshelf.data.mapper

import uz.ttpu.movieshelf.data.remote.MovieDto
import uz.ttpu.movieshelf.domain.model.Movie

// Why here and not in the domain: the mapper has to know BOTH types. The domain must not
// know about DTOs (the server's format), so the translation happens at the boundary, in
// the data layer, which is allowed to depend inward on the domain.
fun MovieDto.toDomain(isFavorite: Boolean): Movie = Movie(
    id = id,
    title = title,
    year = releaseYear,
    rating = score,
    isFavorite = isFavorite,
)
