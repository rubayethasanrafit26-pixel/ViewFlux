package com.example.data.repository

import com.example.data.local.VideoDao
import com.example.data.model.ChannelEntity
import com.example.data.model.CommentEntity
import com.example.data.model.VideoEntity
import com.example.data.model.WatchHistoryEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import java.util.UUID

class VideoRepository(private val videoDao: VideoDao) {

    val allVideos: Flow<List<VideoEntity>> = videoDao.getAllVideos()
    val shorts: Flow<List<VideoEntity>> = videoDao.getShorts()
    val watchHistory: Flow<List<VideoEntity>> = videoDao.getWatchHistory()
    val draftVideos: Flow<List<VideoEntity>> = videoDao.getDraftVideos()
    val downloadedVideos: Flow<List<VideoEntity>> = videoDao.getDownloadedVideos()
    val watchLaterVideos: Flow<List<VideoEntity>> = videoDao.getWatchLaterVideos()
    val favoriteVideos: Flow<List<VideoEntity>> = videoDao.getFavoriteVideos()
    val likedVideos: Flow<List<VideoEntity>> = videoDao.getLikedVideos()

    fun getVideosByCategory(category: String): Flow<List<VideoEntity>> {
        return videoDao.getVideosByCategory(category)
    }

    fun getVideoById(id: String): Flow<VideoEntity?> {
        return videoDao.getVideoById(id)
    }

    fun getCommentsForVideo(videoId: String): Flow<List<CommentEntity>> {
        return videoDao.getCommentsForVideo(videoId)
    }

    fun getChannelById(id: String): Flow<ChannelEntity?> {
        return videoDao.getChannelById(id)
    }

    fun searchVideos(query: String): Flow<List<VideoEntity>> {
        return videoDao.searchVideos(query)
    }

    suspend fun insertVideo(video: VideoEntity) {
        videoDao.insertVideo(video)
    }

    suspend fun updateVideo(video: VideoEntity) {
        videoDao.updateVideo(video)
    }

    suspend fun deleteVideoById(id: String) {
        videoDao.deleteVideoById(id)
    }

    suspend fun insertComment(comment: CommentEntity) {
        videoDao.insertComment(comment)
    }

    suspend fun deleteCommentById(id: String) {
        videoDao.deleteCommentById(id)
    }

    suspend fun updateComment(comment: CommentEntity) {
        videoDao.updateComment(comment)
    }

    suspend fun insertChannel(channel: ChannelEntity) {
        videoDao.insertChannel(channel)
    }

    suspend fun updateChannel(channel: ChannelEntity) {
        videoDao.updateChannel(channel)
    }

    suspend fun addToHistory(videoId: String) {
        videoDao.insertHistoryItem(WatchHistoryEntity(videoId = videoId))
        // Increment views in video
        val video = videoDao.getVideoById(videoId).firstOrNull()
        if (video != null) {
            videoDao.updateVideo(video.copy(views = video.views + 1))
        }
    }

    suspend fun clearHistory() {
        videoDao.clearHistory()
    }

    suspend fun prePopulateDatabaseIfEmpty() {
        val existingVideos = videoDao.getAllVideos().first()
        if (existingVideos.isNotEmpty()) return

        // Create mock channels
        val channels = listOf(
            ChannelEntity(
                id = "chan_aerotech",
                name = "AeroTech Labs",
                username = "aerotech_labs",
                avatarUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=150&auto=format&fit=crop&q=60",
                bannerUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=800&auto=format&fit=crop&q=80",
                subscribersCount = 1450000,
                isSubscribed = false,
                totalEarnings = 4825.40
            ),
            ChannelEntity(
                id = "chan_retrovibe",
                name = "RetroVibe Records",
                username = "retrovibe",
                avatarUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=150&auto=format&fit=crop&q=60",
                bannerUrl = "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=800&auto=format&fit=crop&q=80",
                subscribersCount = 890000,
                isSubscribed = true,
                totalEarnings = 2390.15
            ),
            ChannelEntity(
                id = "chan_nomad",
                name = "Nomad Wanderer",
                username = "nomad_travel",
                avatarUrl = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?w=150&auto=format&fit=crop&q=60",
                bannerUrl = "https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?w=800&auto=format&fit=crop&q=80",
                subscribersCount = 340000,
                isSubscribed = false,
                totalEarnings = 1120.50
            ),
            ChannelEntity(
                id = "chan_pixelforge",
                name = "PixelForge Gaming",
                username = "pixelforge",
                avatarUrl = "https://images.unsplash.com/photo-1560253023-3ec5d502959f?w=150&auto=format&fit=crop&q=60",
                bannerUrl = "https://images.unsplash.com/photo-1538481199705-c710c4e965fc?w=800&auto=format&fit=crop&q=80",
                subscribersCount = 2100000,
                isSubscribed = false,
                totalEarnings = 9450.00
            )
        )

        channels.forEach { videoDao.insertChannel(it) }

        // Create mock videos
        val videos = listOf(
            VideoEntity(
                id = "vid_tech_1",
                title = "Future of Spatial Computing: Visionary OS 3.0 Hands-On",
                description = "We spent 48 hours with the brand new Visionary OS 3.0 development kit! Exploring the custom volumetric user interfaces, redesigned dynamic gesture recognition models, and the upcoming neural interface APIs.\n\nTimestamps:\n0:00 Introduction\n1:20 Redesigned Volumetric Shell\n4:15 Neural Eye Tracking Control\n8:10 Real-time 3D Environment Relighting\n12:30 Verdict & Release Date",
                thumbnailUrl = "https://images.unsplash.com/photo-1593508512255-86ab42a8e620?w=600&auto=format&fit=crop&q=80",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                duration = "15:42",
                creatorId = "chan_aerotech",
                creatorName = "AeroTech Labs",
                creatorAvatarUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=150&auto=format&fit=crop&q=60",
                views = 425000,
                likes = 32800,
                commentsCount = 1420,
                uploadedAt = System.currentTimeMillis() - 86400000 * 2, // 2 days ago
                category = "Tech",
                isSavedWatchLater = false,
                isSavedFavorites = false,
                tags = "spatial computing, Visionary OS, augmented reality, AeroTech, Tech, hands-on",
                autoCaptions = "Hey everyone! Aero here from AeroTech Labs, and today we are looking at the absolutely revolutionary Visionary OS 3.0."
            ),
            VideoEntity(
                id = "vid_music_1",
                title = "Neon Shadows (Synthesizer Remix) - RetroVibe Records",
                description = "Official audio-visual stream for 'Neon Shadows', standard dynamic synthwave rhythms optimized for coding, driving, and relaxation. Visual artwork created in-house by the RetroVibe creative team using standard modern vector pipelines.",
                thumbnailUrl = "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=600&auto=format&fit=crop&q=80",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                duration = "4:12",
                creatorId = "chan_retrovibe",
                creatorName = "RetroVibe Records",
                creatorAvatarUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=150&auto=format&fit=crop&q=60",
                views = 1250000,
                likes = 94300,
                commentsCount = 4800,
                uploadedAt = System.currentTimeMillis() - 86400000 * 10, // 10 days ago
                category = "Music",
                isLiked = true,
                isSavedWatchLater = false,
                tags = "synthwave, neon shadows, lofi, coding music, retrovibe, chillwave"
            ),
            VideoEntity(
                id = "vid_travel_1",
                title = "Hidden Waterfalls of Silver Peak Wilderness",
                description = "Join us on an incredible 12-mile wilderness backpacking trek deep into the Silver Peak Wilderness. Today we are looking for two undocumented, pristine waterfalls hidden inside deep canyon ravines. Pack is light, cameras are ready, let's explore!",
                thumbnailUrl = "https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?w=600&auto=format&fit=crop&q=80",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                duration = "18:20",
                creatorId = "chan_nomad",
                creatorName = "Nomad Wanderer",
                creatorAvatarUrl = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?w=150&auto=format&fit=crop&q=60",
                views = 84000,
                likes = 6200,
                commentsCount = 380,
                uploadedAt = System.currentTimeMillis() - 86400000 * 5, // 5 days ago
                category = "Explore",
                tags = "travel, adventure, hiking, wilderness, waterfalls, backpacking"
            ),
            VideoEntity(
                id = "vid_game_1",
                title = "Chronicles of Void: Pure Gameplay Showcase [4K 60fps]",
                description = "Check out this raw, unedited 4K gameplay capture of Chronicles of Void. We showcase standard light and shadow mechanics, deep combat mechanics, weapon upgrading, and the first major boss fight inside the ruined cathedral.",
                thumbnailUrl = "https://images.unsplash.com/photo-1538481199705-c710c4e965fc?w=600&auto=format&fit=crop&q=80",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                duration = "22:15",
                creatorId = "chan_pixelforge",
                creatorName = "PixelForge Gaming",
                creatorAvatarUrl = "https://images.unsplash.com/photo-1560253023-3ec5d502959f?w=150&auto=format&fit=crop&q=60",
                views = 3100000,
                likes = 240000,
                commentsCount = 18900,
                uploadedAt = System.currentTimeMillis() - 86400000 * 1, // 1 day ago
                category = "Gaming",
                tags = "gaming, chronicles of void, action rpg, 4k 60fps, walkthrough, game showcase"
            ),

            // --- Shorts ---
            VideoEntity(
                id = "short_1",
                title = "AI Thumbnail Generator Secrets in 30 Seconds!",
                description = "Here is exactly how major channels use automatic vision models to predict high click-through-rate thumbnails. Standard parameters analyzed and optimized instantly!",
                thumbnailUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=400&auto=format&fit=crop&q=80",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
                duration = "0:30",
                creatorId = "chan_aerotech",
                creatorName = "AeroTech Labs",
                creatorAvatarUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=150&auto=format&fit=crop&q=60",
                views = 98000,
                likes = 12500,
                commentsCount = 230,
                uploadedAt = System.currentTimeMillis() - 3600000 * 3, // 3 hours ago
                category = "Tech",
                isShort = true,
                tags = "shorts, tech, AI, design, creator hacks"
            ),
            VideoEntity(
                id = "short_2",
                title = "How to Brew the Perfect Espresso at home",
                description = "Getting the grind size right, tamping pressure consistency, and water temperature is all you need for professional grade coffee in your kitchen! #shorts #coffee",
                thumbnailUrl = "https://images.unsplash.com/photo-1509042239860-f550ce710b93?w=400&auto=format&fit=crop&q=80",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4",
                duration = "0:45",
                creatorId = "chan_nomad",
                creatorName = "Nomad Wanderer",
                creatorAvatarUrl = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?w=150&auto=format&fit=crop&q=60",
                views = 540000,
                likes = 45000,
                commentsCount = 1200,
                uploadedAt = System.currentTimeMillis() - 3600000 * 12, // 12 hours ago
                category = "Explore",
                isShort = true,
                tags = "shorts, coffee, espresso, morning routine, travel vlog"
            ),
            VideoEntity(
                id = "short_3",
                title = "That Synthesizer Jam Beat Drop 🎹🔥",
                description = "Quick modular synth patch jam! Turning up the analog filters and dropping a fat analog bass line! #synthwave #modularsynth #beats",
                thumbnailUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=400&auto=format&fit=crop&q=80",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4",
                duration = "0:58",
                creatorId = "chan_retrovibe",
                creatorName = "RetroVibe Records",
                creatorAvatarUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=150&auto=format&fit=crop&q=60",
                views = 150000,
                likes = 22000,
                commentsCount = 420,
                uploadedAt = System.currentTimeMillis() - 3600000 * 1, // 1 hour ago
                category = "Music",
                isShort = true,
                tags = "shorts, synth, music, modular, studio"
            )
        )

        videos.forEach { videoDao.insertVideo(it) }

        // Create mock comments
        val comments = listOf(
            CommentEntity(
                id = "com_1_1",
                videoId = "vid_tech_1",
                authorName = "Jordan Kyle",
                authorAvatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150&auto=format&fit=crop&q=60",
                content = "Visionary OS 3.0 looks absolutely unreal. The volumetric app scaling and dynamic eye relighting look like absolute game-changers!",
                timestamp = System.currentTimeMillis() - 3600000 * 4,
                likes = 230,
                isPinned = true
            ),
            CommentEntity(
                id = "com_1_2",
                videoId = "vid_tech_1",
                authorName = "Emily Chen",
                authorAvatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150&auto=format&fit=crop&q=60",
                content = "As a VR/AR developer, that neural interface API is exactly what we have been waiting for. Can't wait to test this on my dev kit next week!",
                timestamp = System.currentTimeMillis() - 3600000 * 10,
                likes = 45,
                isPinned = false
            ),
            CommentEntity(
                id = "com_1_3",
                videoId = "vid_tech_1",
                authorName = "RetroBot",
                authorAvatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150&auto=format&fit=crop&q=60",
                content = "CHECK MY PROFILE TO WIN FREE CRUISE GIFTS EXTREMELY REAL 🎁❌",
                timestamp = System.currentTimeMillis() - 1000000,
                likes = 0,
                isPinned = false // Spammer comment to test our spam detection AI feature
            ),

            CommentEntity(
                id = "com_2_1",
                videoId = "vid_music_1",
                authorName = "Alex Rivera",
                authorAvatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150&auto=format&fit=crop&q=60",
                content = "I've had this synthesizer jam looping in the background for my entire coding session today. Simply incredible work, RetroVibe!",
                timestamp = System.currentTimeMillis() - 86400000 * 1,
                likes = 1205,
                isPinned = true
            ),
            CommentEntity(
                id = "com_3_1",
                videoId = "vid_travel_1",
                authorName = "Marcus Aurelius",
                authorAvatarUrl = "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=150&auto=format&fit=crop&q=60",
                content = "Those pristine cascading waterfalls are absolutely gorgeous. Silver Peak is an incredible backcountry, super high quality drone footage too!",
                timestamp = System.currentTimeMillis() - 86400000 * 2,
                likes = 85,
                isPinned = false
            ),
            CommentEntity(
                id = "com_4_1",
                videoId = "vid_game_1",
                authorName = "GamerX_42",
                authorAvatarUrl = "https://images.unsplash.com/photo-1522075469751-3a6694fb2f61?w=150&auto=format&fit=crop&q=60",
                content = "This game's lighting engine is absolutely next level. Ruined cathedral bosses are notoriously hard, great dodge timing around 14:20!",
                timestamp = System.currentTimeMillis() - 3600000 * 5,
                likes = 1420,
                isPinned = true
            )
        )

        comments.forEach { videoDao.insertComment(it) }
    }
}
