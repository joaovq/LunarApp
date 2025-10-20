package br.com.joaovq.lunarappcompose.search.screen

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import br.com.joaovq.article_domain.model.Article
import br.com.joaovq.article_presentation.article_list.component.article_list.LazyArticlesList
import br.com.joaovq.article_presentation.article_list.component.article_list.ShimmerArticleList
import br.com.joaovq.lunarappcompose.R
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf

@Composable
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
fun SearchScreen(
    modifier: Modifier = Modifier,
    articles: LazyPagingItems<Article>,
    query: String = "",
    onQueryChanged: (String) -> Unit = {},
    onClickArticleCard: (Int) -> Unit = {},
    onBookmarkChanged: (Boolean, Int) -> Unit = { _, _ -> }
) {
    val focusManager = LocalFocusManager.current
    val interactionSource by remember {
        mutableStateOf(MutableInteractionSource())
    }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val listState = rememberLazyListState()
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemScrollOffset }
            .distinctUntilChanged()
            .collect {
                focusManager.clearFocus()
            }
    }
    Scaffold(modifier = modifier) { _ ->
        Column(modifier = Modifier.fillMaxSize()) {
            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                interactionSource = interactionSource,
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_search_tiny_stroke),
                        contentDescription = null
                    )
                },
                placeholder = {
                    Text("Search for some article...")
                },
                value = query,
                onValueChange = onQueryChanged,
                maxLines = 1,
                shape = RoundedCornerShape(100.dp),
                singleLine = true,
                trailingIcon = {
                    AnimatedVisibility(query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChanged("") }) {
                            Icon(Icons.Outlined.Clear, contentDescription = null)
                        }
                    }
                }
            )
            when (articles.loadState.refresh) {
                is LoadState.Loading -> ShimmerArticleList()
                else -> LazyArticlesList(
                    articles = articles,
                    onClickArticleCard = onClickArticleCard,
                    onBookmarkChanged = onBookmarkChanged,
                    lazyListState = listState
                )
            }
        }
    }
}

@Preview
@Composable
private fun PreviewSearchScreen() {
    SearchScreen(articles = flowOf(PagingData.from(listOf<Article>())).collectAsLazyPagingItems())
}