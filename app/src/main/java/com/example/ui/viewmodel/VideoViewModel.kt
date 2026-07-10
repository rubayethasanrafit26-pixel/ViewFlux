package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.ChannelEntity
import com.example.data.model.CommentEntity
import com.example.data.model.VideoEntity
import com.example.data.repository.VideoRepository
import com.example.data.remote.GeminiService
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class VideoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: VideoRepository
    
    // --- Dark Mode State ---
    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    fun toggleTheme() {
        _isDarkMode.value = !_isDarkMode.value
    }

    // --- Active User State ---
    private val _currentUserName = MutableStateFlow("Alif Rahman")
    val currentUserName: StateFlow<String> = _currentUserName.asStateFlow()

    private val _currentUserUsername = MutableStateFlow("alif_creator")
    val currentUserUsername: StateFlow<String> = _currentUserUsername.asStateFlow()

    private val _currentUserAvatar = MutableStateFlow("https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150&auto=format&fit=crop&q=60")
    val currentUserAvatar: StateFlow<String> = _currentUserAvatar.asStateFlow()

    private val _currentUserCover = MutableStateFlow("https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=800&auto=format&fit=crop&q=80")
    val currentUserCover: StateFlow<String> = _currentUserCover.asStateFlow()

    fun updateProfile(name: String, username: String, avatar: String, cover: String) {
        _currentUserName.value = name
        _currentUserUsername.value = username
        _currentUserAvatar.value = avatar
        _currentUserCover.value = cover
    }

    // --- Video Feeds ---
    val allVideos: StateFlow<List<VideoEntity>>
    val shorts: StateFlow<List<VideoEntity>>
    val watchLater: StateFlow<List<VideoEntity>>
    val favorites: StateFlow<List<VideoEntity>>
    val downloads: StateFlow<List<VideoEntity>>
    val likedVideos: StateFlow<List<VideoEntity>>
    val watchHistory: StateFlow<List<VideoEntity>>
    val draftVideos: StateFlow<List<VideoEntity>>

    // --- Active Video Selection ---
    private val _selectedVideoId = MutableStateFlow<String?>(null)
    val selectedVideoId: StateFlow<String?> = _selectedVideoId.asStateFlow()

    val currentVideo: StateFlow<VideoEntity?> = _selectedVideoId
        .flatMapLatest { id ->
            if (id == null) flowOf(null)
            else repository.getVideoById(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentVideoComments: StateFlow<List<CommentEntity>> = _selectedVideoId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else repository.getCommentsForVideo(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Search & Search Suggestions ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<VideoEntity>> = _searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.isEmpty()) flowOf(emptyList())
            else repository.searchVideos(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- AI Smart Recommendation Feed ---
    private val _aiRecommendationStatus = MutableStateFlow("Ready for personalized feed")
    val aiRecommendationStatus: StateFlow<String> = _aiRecommendationStatus.asStateFlow()

    private val _aiRecommendedVideos = MutableStateFlow<List<VideoEntity>>(emptyList())
    val aiRecommendedVideos: StateFlow<List<VideoEntity>> = _aiRecommendedVideos.asStateFlow()

    // --- AI Operations States ---
    private val _aiTagsSuggestion = MutableStateFlow<List<String>>(emptyList())
    val aiTagsSuggestion: StateFlow<List<String>> = _aiTagsSuggestion.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    private val _copyrightScanStatus = MutableStateFlow<String?>(null)
    val copyrightScanStatus: StateFlow<String?> = _copyrightScanStatus.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = VideoRepository(database.videoDao())

        // Launch database pre-population
        viewModelScope.launch {
            repository.prePopulateDatabaseIfEmpty()
            // Pull initial recommendation
            repository.allVideos.collect { videos ->
                _aiRecommendedVideos.value = videos.shuffled()
            }
        }

        allVideos = repository.allVideos.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        shorts = repository.shorts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        watchLater = repository.watchLaterVideos.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        favorites = repository.favoriteVideos.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        downloads = repository.downloadedVideos.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        likedVideos = repository.likedVideos.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        watchHistory = repository.watchHistory.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        draftVideos = repository.draftVideos.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun selectVideo(videoId: String?) {
        _selectedVideoId.value = videoId
        if (videoId != null) {
            viewModelScope.launch {
                repository.addToHistory(videoId)
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // --- Video Controls & Room Updates ---
    fun toggleLikeVideo(video: VideoEntity) {
        viewModelScope.launch {
            val updated = video.copy(
                isLiked = !video.isLiked,
                likes = if (!video.isLiked) video.likes + 1 else video.likes - 1,
                isDisliked = false
            )
            repository.updateVideo(updated)
        }
    }

    fun toggleDislikeVideo(video: VideoEntity) {
        viewModelScope.launch {
            val updated = video.copy(
                isDisliked = !video.isDisliked,
                isLiked = false,
                likes = if (video.isLiked) video.likes - 1 else video.likes
            )
            repository.updateVideo(updated)
        }
    }

    fun toggleWatchLater(video: VideoEntity) {
        viewModelScope.launch {
            repository.updateVideo(video.copy(isSavedWatchLater = !video.isSavedWatchLater))
        }
    }

    fun toggleFavorite(video: VideoEntity) {
        viewModelScope.launch {
            repository.updateVideo(video.copy(isSavedFavorites = !video.isSavedFavorites))
        }
    }

    fun toggleDownload(video: VideoEntity) {
        viewModelScope.launch {
            val nextState = !video.isDownloaded
            repository.updateVideo(video.copy(
                isDownloaded = nextState,
                videoUrl = if (nextState) "offline_cached_${video.id}.mp4" else video.videoUrl
            ))
        }
    }

    fun deleteVideo(video: VideoEntity) {
        viewModelScope.launch {
            repository.deleteVideoById(video.id)
        }
    }

    fun postComment(videoId: String, contentText: String) {
        viewModelScope.launch {
            // Anti-Spam Checking Simulation (Local rules / AI)
            val isSpam = contentText.contains("WIN FREE", ignoreCase = true) || 
                         contentText.contains("CLICK MY PROFILE", ignoreCase = true) || 
                         contentText.contains("GIFT CARD", ignoreCase = true)

            val comment = CommentEntity(
                id = "com_" + UUID.randomUUID().toString().take(6),
                videoId = videoId,
                authorName = _currentUserName.value,
                authorAvatarUrl = _currentUserAvatar.value,
                content = if (isSpam) "[Flagged as Spam] $contentText" else contentText,
                likes = 0,
                isPinned = false
            )
            repository.insertComment(comment)

            // Update comment count on video
            repository.getVideoById(videoId).firstOrNull()?.let { video ->
                repository.updateVideo(video.copy(commentsCount = video.commentsCount + 1))
            }
        }
    }

    fun togglePinComment(comment: CommentEntity) {
        viewModelScope.launch {
            repository.updateComment(comment.copy(isPinned = !comment.isPinned))
        }
    }

    fun deleteComment(comment: CommentEntity) {
        viewModelScope.launch {
            repository.deleteCommentById(comment.id)
            repository.getVideoById(comment.videoId).firstOrNull()?.let { video ->
                repository.updateVideo(video.copy(commentsCount = (video.commentsCount - 1).coerceAtLeast(0)))
            }
        }
    }

    fun toggleSubscribe(channelId: String) {
        viewModelScope.launch {
            repository.getChannelById(channelId).firstOrNull()?.let { channel ->
                val nextSubscribed = !channel.isSubscribed
                val nextCount = if (nextSubscribed) channel.subscribersCount + 1 else channel.subscribersCount - 1
                repository.updateChannel(channel.copy(
                    isSubscribed = nextSubscribed,
                    subscribersCount = nextCount
                ))
            }
        }
    }

    // --- AI Integration Methods ---
    fun requestAiRecommendations() {
        _isAiLoading.value = true
        _aiRecommendationStatus.value = "Analyzing watch history & user likes..."
        viewModelScope.launch {
            val watchHistoryTitles = watchHistory.value.take(3).joinToString { it.title }
            val likedTitles = likedVideos.value.take(3).joinToString { it.title }

            val prompt = """
                You are a smart content algorithm for ViewFlux, a premium video platform.
                The user has watched: [$watchHistoryTitles]
                The user has liked: [$likedTitles]
                
                Generate a short 1-line personalized recommendation style sentence for their feed home screen, explaining their vibe.
                Keep it short, direct, and under 80 characters.
            """.trimIndent()

            val response = GeminiService.getAiResponse(prompt)
            _aiRecommendationStatus.value = response
            _aiRecommendedVideos.value = allVideos.value.shuffled()
            _isAiLoading.value = false
        }
    }

    fun requestAiTagsSuggestion(videoTitle: String, videoDescription: String) {
        _isAiLoading.value = true
        viewModelScope.launch {
            val prompt = """
                You are an AI video tag advisor for ViewFlux.
                The user is uploading a video:
                Title: $videoTitle
                Description: $videoDescription
                
                Suggest exactly 5 relevant tags, comma-separated. Do not output anything else. No introductory text. Just the comma separated list.
            """.trimIndent()

            val response = GeminiService.getAiResponse(prompt)
            val tagList = response.split(",").map { it.trim().removePrefix("#") }.filter { it.isNotEmpty() }
            if (tagList.isNotEmpty()) {
                _aiTagsSuggestion.value = tagList
            } else {
                _aiTagsSuggestion.value = listOf("tech", "video", "viewflux", "creator", "trending")
            }
            _isAiLoading.value = false
        }
    }

    fun requestAutoCaptions(video: VideoEntity) {
        _isAiLoading.value = true
        viewModelScope.launch {
            val prompt = """
                You are an automatic caption generator for the ViewFlux video player.
                Video Title: ${video.title}
                Video Description: ${video.description}
                
                Write a 1-sentence funny captions line synchronized for this video.
                Keep it under 100 characters, in quotes.
            """.trimIndent()

            val response = GeminiService.getAiResponse(prompt)
            repository.updateVideo(video.copy(autoCaptions = response))
            _isAiLoading.value = false
        }
    }

    fun scanCopyrightContentId(videoTitle: String, videoDescription: String) {
        _isAiLoading.value = true
        _copyrightScanStatus.value = "Scanning ViewFlux Content ID databases..."
        viewModelScope.launch {
            val prompt = """
                You are the ViewFlux Content ID Automated Rights Manager.
                The creator is uploading a video with title: "$videoTitle" and description: "$videoDescription".
                We must scan it against the registered catalogs of RetroVibe records, AeroTech Labs, Universal, etc.
                
                Analyze if the title contains copyrighted terms.
                If it looks completely safe, write: "PASSED: No copyright matches found. Content ID safe."
                If it contains copyrighted musical tracks (like "Neon Shadows" or "Synthwave remix"), write: "CLAIMED: Content ID matched audio signatures of 'RetroVibe Records'. Monetization will be split."
                Keep it short and extremely professional.
            """.trimIndent()

            val response = GeminiService.getAiResponse(prompt)
            _copyrightScanStatus.value = response
            _isAiLoading.value = false
        }
    }

    fun uploadCustomVideo(
        title: String,
        description: String,
        category: String,
        isShort: Boolean,
        isDraft: Boolean,
        scheduledTime: Long? = null,
        tags: List<String> = emptyList()
    ) {
        viewModelScope.launch {
            val mockThumbnail = when (category) {
                "Gaming" -> "https://images.unsplash.com/photo-1538481199705-c710c4e965fc?w=600&auto=format&fit=crop&q=80"
                "Music" -> "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=600&auto=format&fit=crop&q=80"
                "Tech" -> "https://images.unsplash.com/photo-1593508512255-86ab42a8e620?w=600&auto=format&fit=crop&q=80"
                else -> "https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?w=600&auto=format&fit=crop&q=80"
            }

            val newVideo = VideoEntity(
                id = "user_vid_" + UUID.randomUUID().toString().take(6),
                title = title,
                description = description,
                thumbnailUrl = mockThumbnail,
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                duration = if (isShort) "0:45" else "8:30",
                creatorId = "user_chan_id",
                creatorName = _currentUserName.value,
                creatorAvatarUrl = _currentUserAvatar.value,
                category = category,
                isShort = isShort,
                isDraft = isDraft,
                scheduledTime = scheduledTime,
                tags = tags.joinToString(", ")
            )
            repository.insertVideo(newVideo)
            _copyrightScanStatus.value = null
            _aiTagsSuggestion.value = emptyList()
        }
    }
}
