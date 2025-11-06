package br.com.joaovq.lunarappcompose.search.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import br.com.joaovq.article_domain.repository.ArticleRepository
import br.com.joaovq.article_domain.usecase.UpdateBookmarkArticleUseCase
import br.com.joaovq.common.di.annotations.LunarDispatcher
import br.com.joaovq.common.di.annotations.MyDispatchers
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onEmpty
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class SearchViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val articleRepository: ArticleRepository,
    private val updateBookmarkArticleUseCase: UpdateBookmarkArticleUseCase,
    @LunarDispatcher(MyDispatchers.IO) private val dispatcher: CoroutineDispatcher
) : ViewModel() {
    private val log = Timber.tag(this::class.java.simpleName)
    private val _query = MutableStateFlow<String?>(savedStateHandle["query"])
    val query = _query.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    val articles = query.debounce(500.milliseconds).flatMapLatest { newQuery ->
        articleRepository
            .searchByQuery(query = newQuery)
            .onEach { log.d("articles fetched: $it") }
            .catch { log.d("error occurred: ${it.message}") }
            .onEmpty { log.d("articles list is empty") }
            .flowOn(dispatcher)
    }.cachedIn(viewModelScope)

    fun onQueryChanged(query: String) {
        viewModelScope.launch {
            log.d("new query search: $query")
            _query.update { query }
        }
    }

    fun onBookmarkChanged(isBookmark: Boolean, id: Int) {
        viewModelScope.launch {
            try {
                updateBookmarkArticleUseCase(
                    isBookmark = isBookmark,
                    id = id
                )
            } catch (e: Exception) {
                log.e(e)
            }
        }
    }
}