package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.EmbedResponse
import com.example.data.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class EmbedViewModel : ViewModel() {

    private val _url = MutableStateFlow("")
    val url: StateFlow<String> = _url.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private var themeInitialized = false

    fun initTheme(systemInDarkTheme: Boolean) {
        if (!themeInitialized) {
            _isDarkTheme.value = systemInDarkTheme
            themeInitialized = true
        }
    }

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    private val _selectedPlatform = MutableStateFlow("YouTube")
    val selectedPlatform: StateFlow<String> = _selectedPlatform.asStateFlow()

    private val _embedResult = MutableStateFlow<Resource<EmbedResponse>>(Resource.Idle)
    val embedResult: StateFlow<Resource<EmbedResponse>> = _embedResult.asStateFlow()

    private val _urlError = MutableStateFlow<String?>(null)
    val urlError: StateFlow<String?> = _urlError.asStateFlow()

    // OkHttpClient to resolve shortened link redirects (e.g. TikTok)
    private val httpClient = OkHttpClient.Builder()
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    fun updateUrl(newUrl: String) {
        _url.value = newUrl
        if (_urlError.value != null) {
            _urlError.value = null
        }
        detectAndSetPlatform(newUrl)
    }

    private fun detectAndSetPlatform(url: String) {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return

        if (trimmed.contains("youtube.com", ignoreCase = true) ||
            trimmed.contains("youtu.be", ignoreCase = true)
        ) {
            _selectedPlatform.value = "YouTube"
        } else if (trimmed.contains("instagram.com", ignoreCase = true)) {
            _selectedPlatform.value = "Instagram"
        } else if (trimmed.contains("tiktok.com", ignoreCase = true) ||
            trimmed.contains("tiktok", ignoreCase = true)
        ) {
            _selectedPlatform.value = "TikTok"
        }
    }

    fun updatePlatform(platform: String) {
        _selectedPlatform.value = platform
    }

    fun generateEmbed() {
        val currentUrl = _url.value.trim()
        val currentPlatform = _selectedPlatform.value

        if (currentUrl.isBlank()) {
            _urlError.value = "URL cannot be empty"
            return
        }

        // Loose initial validation
        val isValid = when (currentPlatform) {
            "YouTube" -> currentUrl.contains("youtube.com", ignoreCase = true) ||
                    currentUrl.contains("youtu.be", ignoreCase = true)
            "Instagram" -> currentUrl.contains("instagram.com", ignoreCase = true)
            "TikTok" -> currentUrl.contains("tiktok.com", ignoreCase = true)
            else -> true
        }

        if (!isValid) {
            _urlError.value = "Invalid URL for selected platform: $currentPlatform"
            return
        }

        _urlError.value = null
        _embedResult.value = Resource.Loading

        viewModelScope.launch {
            try {
                // If it's TikTok, it might be a shortened link (e.g., vm.tiktok.com or tiktok.com/t/)
                // We resolve the redirects on a background IO thread.
                val resolvedUrl = if (currentPlatform == "TikTok") {
                    resolveRedirectUrl(currentUrl)
                } else {
                    currentUrl
                }

                val response = parseUrlAndCreateEmbed(resolvedUrl, currentPlatform)
                if (response != null) {
                    _embedResult.value = Resource.Success(response)
                } else {
                    _embedResult.value = Resource.Error(
                        "Could not parse a valid video ID from the provided $currentPlatform URL. Please verify the URL is correct and public."
                    )
                }
            } catch (e: Exception) {
                _embedResult.value = Resource.Error("Error processing video URL: ${e.localizedMessage}")
            }
        }
    }

    private suspend fun resolveRedirectUrl(inputUrl: String): String = withContext(Dispatchers.IO) {
        if (inputUrl.contains("tiktok.com/t/", ignoreCase = true) ||
            inputUrl.contains("vm.tiktok.com", ignoreCase = true) ||
            inputUrl.contains("v.tiktok.com", ignoreCase = true) ||
            inputUrl.contains("vt.tiktok.com", ignoreCase = true)
        ) {
            try {
                val request = Request.Builder()
                    .url(inputUrl)
                    .header("User-Agent", "Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/114.0.0.0 Mobile Safari/537.36")
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    return@withContext response.request.url.toString()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return@withContext inputUrl
    }

    private fun parseUrlAndCreateEmbed(url: String, platform: String): EmbedResponse? {
        return when (platform) {
            "YouTube" -> {
                val id = extractYouTubeId(url)
                if (id != null) {
                    val embedUrl = "https://www.youtube.com/embed/$id"
                    val html = """<iframe src="$embedUrl" frameborder="0" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" allowfullscreen></iframe>"""
                    EmbedResponse(id = id, embedUrl = embedUrl, html = html)
                } else null
            }
            "Instagram" -> {
                val code = extractInstagramCode(url)
                if (code != null) {
                    val embedUrl = "https://www.instagram.com/p/$code/embed"
                    val isReel = url.contains("/reel/", ignoreCase = true)
                    val html = if (isReel) {
                        """<iframe src="$embedUrl" width="1080" height="1920" frameborder="0" scrolling="no" allowtransparency="true"></iframe>"""
                    } else {
                        """<iframe src="$embedUrl" frameborder="0" scrolling="no" allowtransparency="true"></iframe>"""
                    }
                    EmbedResponse(id = code, embedUrl = embedUrl, html = html)
                } else null
            }
            "TikTok" -> {
                val id = extractTikTokId(url)
                if (id != null) {
                    val embedUrl = "https://www.tiktok.com/embed/$id"
                    val html = """<iframe src="$embedUrl" frameborder="0" allowfullscreen></iframe>"""
                    EmbedResponse(id = id, embedUrl = embedUrl, html = html)
                } else null
            }
            else -> null
        }
    }

    private fun extractYouTubeId(url: String): String? {
        val patterns = listOf(
            "(?:https?:\\/\\/)?(?:www\\.)?youtube\\.com\\/watch\\?v=([^&\\s]+)",
            "(?:https?:\\/\\/)?(?:www\\.)?youtu\\.be\\/([^?\\s]+)",
            "(?:https?:\\/\\/)?(?:www\\.)?youtube\\.com\\/embed\\/([^?\\s]+)",
            "(?:https?:\\/\\/)?(?:www\\.)?youtube\\.com\\/shorts\\/([^?\\s]+)"
        )
        for (pattern in patterns) {
            val regex = Regex(pattern, RegexOption.IGNORE_CASE)
            val match = regex.find(url)
            if (match != null && match.groupValues.size > 1) {
                return match.groupValues[1]
            }
        }
        return null
    }

    private fun extractInstagramCode(url: String): String? {
        val pattern = "(?:https?:\\/\\/)?(?:www\\.)?instagram\\.com\\/(?:p|reel|tv)\\/([^/?\\s]+)"
        val regex = Regex(pattern, RegexOption.IGNORE_CASE)
        val match = regex.find(url)
        if (match != null && match.groupValues.size > 1) {
            return match.groupValues[1]
        }
        return null
    }

    private fun extractTikTokId(url: String): String? {
        val patterns = listOf(
            "(?:https?:\\/\\/)?(?:www\\.)?tiktok\\.com\\/@[^/]+\\/video\\/(\\d+)",
            "(?:https?:\\/\\/)?(?:www\\.)?tiktok\\.com\\/v\\/(\\d+)",
            "(?:https?:\\/\\/)?(?:www\\.)?tiktok\\.com\\/embed\\/v2\\/(\\d+)",
            "(?:https?:\\/\\/)?(?:www\\.)?tiktok\\.com\\/embed\\/(\\d+)"
        )
        for (pattern in patterns) {
            val regex = Regex(pattern, RegexOption.IGNORE_CASE)
            val match = regex.find(url)
            if (match != null && match.groupValues.size > 1) {
                return match.groupValues[1]
            }
        }
        return null
    }

    fun clear() {
        _url.value = ""
        _embedResult.value = Resource.Idle
        _urlError.value = null
    }
}

