package id.com.faiz.moviechart.presentation.common

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import id.com.faiz.moviechart.R

@Composable
fun CinemaTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
    MaterialTheme(colorScheme = colors) {
        Surface(Modifier.fillMaxSize(), content = content)
    }
}

@Composable
fun Header(title: String, back: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = if (back == null) 16.dp else 4.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (back != null) {
            IconButton(onClick = back) {
                Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Kembali")
            }
            Spacer(Modifier.width(4.dp))
        }
        Text(title, style = MaterialTheme.typography.titleLarge)
    }
    HorizontalDivider()
}

@Composable
fun Feedback(message: String? = null, retry: (() -> Unit)? = null) {
    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (message == null) CircularProgressIndicator() else Text(message)
        if (retry != null) TextButton(onClick = retry) { Text("Coba lagi") }
    }
}

@Composable
fun PagingFeedback(items: LazyPagingItems<*>, empty: String) {
    val state = items.loadState
    when (val load = if (state.refresh is LoadState.NotLoading) state.append else state.refresh) {
        is LoadState.Loading -> Feedback()
        is LoadState.Error -> Feedback(load.error.readableMessage(), items::retry)
        is LoadState.NotLoading -> if (items.itemCount == 0) Feedback(empty)
    }
}

fun score(value: Double) = if (value > 0) "★ %.1f".format(value) else "Belum dinilai"
