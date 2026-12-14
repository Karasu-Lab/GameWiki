package com.karasu256.gamewiki.download

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.karasu256.gamewiki.images.ImageRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DownloadUiState {
    data object Idle : DownloadUiState
    data object Preparing : DownloadUiState
    data class Confirming(val urls: List<String>) : DownloadUiState
    data class Downloading(val percent: Int) : DownloadUiState
}

class DownloadViewModel(application: Application) : AndroidViewModel(application) {
    private val downloader = DataDownloader(
        store = LocalImageStore.of(application),
        cache = ImageRepository.loader(application).diskCache,
    )
    private val _uiState = MutableStateFlow<DownloadUiState>(DownloadUiState.Idle)
    val uiState: StateFlow<DownloadUiState> = _uiState.asStateFlow()

    private var job: Job? = null

    fun prepare() {
        if (_uiState.value != DownloadUiState.Idle) return

        _uiState.value = DownloadUiState.Preparing
        job = viewModelScope.launch {
            _uiState.value = try {
                DownloadUiState.Confirming(downloader.pendingUrls())
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                DownloadUiState.Idle
            }
        }
    }

    fun confirm() {
        val confirming = _uiState.value as? DownloadUiState.Confirming ?: return
        if (confirming.urls.isEmpty()) {
            _uiState.value = DownloadUiState.Idle
            return
        }

        _uiState.value = DownloadUiState.Downloading(0)
        job = viewModelScope.launch {
            try {
                downloader.download(confirming.urls).collect { percent ->
                    _uiState.value = DownloadUiState.Downloading(percent)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
            } finally {
                _uiState.value = DownloadUiState.Idle
            }
        }
    }

    fun cancel() {
        job?.cancel()
        _uiState.value = DownloadUiState.Idle
    }
}
