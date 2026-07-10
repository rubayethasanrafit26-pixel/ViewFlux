package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "channels")
data class ChannelEntity(
    @PrimaryKey val id: String,
    val name: String,
    val username: String,
    val avatarUrl: String,
    val bannerUrl: String,
    val subscribersCount: Int = 1000,
    val isSubscribed: Boolean = false,
    val isSuperChatEnabled: Boolean = true,
    val isMembershipEnabled: Boolean = false,
    val totalEarnings: Double = 0.0
)

@Entity(tableName = "videos")
data class VideoEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val thumbnailUrl: String,
    val videoUrl: String, // Mock streaming video url or category
    val duration: String,
    val creatorId: String,
    val creatorName: String,
    val creatorAvatarUrl: String,
    val views: Int = 0,
    val likes: Int = 0,
    val commentsCount: Int = 0,
    val uploadedAt: Long = System.currentTimeMillis(),
    val category: String, // "Trending", "Gaming", "Music", "Tech", "Explore"
    val isLiked: Boolean = false,
    val isDisliked: Boolean = false,
    val isSavedWatchLater: Boolean = false,
    val isSavedFavorites: Boolean = false,
    val isDownloaded: Boolean = false,
    val isDraft: Boolean = false,
    val isShort: Boolean = false, // True if a vertical Short video
    val scheduledTime: Long? = null,
    val tags: String = "", // comma-separated
    val autoCaptions: String? = null
)

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey val id: String,
    val videoId: String,
    val authorName: String,
    val authorAvatarUrl: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val likes: Int = 0,
    val isPinned: Boolean = false
)

@Entity(tableName = "watch_history")
data class WatchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val historyId: Int = 0,
    val videoId: String,
    val watchedAt: Long = System.currentTimeMillis()
)
