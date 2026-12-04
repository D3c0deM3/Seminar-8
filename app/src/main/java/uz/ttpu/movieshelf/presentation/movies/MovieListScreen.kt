package uz.ttpu.movieshelf.presentation.movies

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import uz.ttpu.movieshelf.domain.model.Movie
import uz.ttpu.movieshelf.ui.theme.MovieShelfTheme

/** Stateless: a function of [state]; events go up through the lambdas. */
@Composable
fun MovieListScreen(
    state: MovieListUiState,
    onFavoriteClick: (Int) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    onFavoritesOnlyChange: (Boolean) -> Unit = {},
) {
    when (state) {
        MovieListUiState.Loading -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        is MovieListUiState.Error -> Column(
            modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(state.message, style = MaterialTheme.typography.bodyLarge)
            Button(onClick = onRefresh, modifier = Modifier.padding(top = 16.dp)) { Text("Retry") }
        }

        is MovieListUiState.Success -> Column(modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                FilterChip(
                    selected = state.favoritesOnly,
                    onClick = { onFavoritesOnlyChange(!state.favoritesOnly) },
                    label = { Text("Favorites only") },
                )
                TextButton(onClick = onRefresh) { Text("Refresh") }
            }
            if (state.isFromCache) {
                Text(
                    "Offline — showing saved data",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.errorContainer)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
            LazyColumn {
                items(state.movies, key = { it.id }) { movie ->
                    MovieItem(movie, onFavoriteClick = { onFavoriteClick(movie.id) })
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
fun MovieItem(movie: Movie, onFavoriteClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(movie.title, fontWeight = FontWeight.Bold)
            Text("${movie.year} · Rating ${movie.rating}", style = MaterialTheme.typography.bodyMedium)
        }
        IconButton(onClick = onFavoriteClick) {
            Icon(
                if (movie.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = if (movie.isFavorite) "Remove ${movie.title} from favorites"
                else "Add ${movie.title} to favorites",
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

// ---- Four previews ---------------------------------------------------------------

private val sampleMovies = listOf(
    Movie(6, "Echoes of Khiva", 2022, 9.0, isFavorite = true),
    Movie(3, "Registan Rhapsody", 2018, 8.4),
    Movie(1, "The Silk Road Express", 2019, 8.4),
)

@Preview(showBackground = true, name = "Loading")
@Composable
private fun LoadingPreview() = MovieShelfTheme {
    MovieListScreen(MovieListUiState.Loading, {}, {})
}

@Preview(showBackground = true, name = "Success")
@Composable
private fun SuccessPreview() = MovieShelfTheme {
    MovieListScreen(MovieListUiState.Success(sampleMovies, isFromCache = false), {}, {})
}

@Preview(showBackground = true, name = "Success from cache")
@Composable
private fun CachedPreview() = MovieShelfTheme {
    MovieListScreen(MovieListUiState.Success(sampleMovies, isFromCache = true), {}, {})
}

@Preview(showBackground = true, name = "Error")
@Composable
private fun ErrorPreview() = MovieShelfTheme {
    MovieListScreen(MovieListUiState.Error("Can't load movies. Check your connection and try again."), {}, {})
}
