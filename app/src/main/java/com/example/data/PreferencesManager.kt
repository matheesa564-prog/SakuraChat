package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserPrefs(
    val displayName: String = "Kaito",
    val about: String = "Chasing sakura blossoms & late-night anime 🌸",
    val avatarEmoji: String = "🦊",
    val avatarColorIndex: Int = 0,
    val darkTheme: Boolean = true,
    val useIosRoundedFont: Boolean = true,
    val wallpaperId: String = AppWallpaper.SAKURA_NIGHT.id,
    val petalsEnabled: Boolean = true,
    val wallpaperDim: Float = 0.42f,
    val readReceipts: Boolean = true,
    val showLastSeen: Boolean = true,
    val disappearingDefault: Boolean = false,
    val appLockPreview: Boolean = false,
    val recentEmojis: List<String> = listOf("🌸", "❤️", "😂", "✨", "🔥", "😭", "🥰", "😍")
)

class PreferencesManager(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("sakura_prefs", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(loadPrefs())
    val state: StateFlow<UserPrefs> = _state.asStateFlow()

    private fun loadPrefs(): UserPrefs {
        val recentRaw = prefs.getString("recent_emojis", null)
        val recentList = recentRaw?.split(",")?.filter { it.isNotBlank() }?.takeIf { it.isNotEmpty() }
            ?: listOf("🌸", "❤️", "😂", "✨", "🔥", "😭", "🥰", "😍")
        return UserPrefs(
            displayName = prefs.getString("display_name", "Kaito") ?: "Kaito",
            about = prefs.getString("about", "Chasing sakura blossoms & late-night anime 🌸") ?: "",
            avatarEmoji = prefs.getString("avatar_emoji", "🦊") ?: "🦊",
            avatarColorIndex = prefs.getInt("avatar_color", 0),
            darkTheme = prefs.getBoolean("dark_theme", true),
            useIosRoundedFont = prefs.getBoolean("ios_rounded_font", true),
            wallpaperId = prefs.getString("wallpaper_id", AppWallpaper.SAKURA_NIGHT.id)
                ?: AppWallpaper.SAKURA_NIGHT.id,
            petalsEnabled = prefs.getBoolean("petals_enabled", true),
            wallpaperDim = prefs.getFloat("wallpaper_dim", 0.42f),
            readReceipts = prefs.getBoolean("read_receipts", true),
            showLastSeen = prefs.getBoolean("show_last_seen", true),
            disappearingDefault = prefs.getBoolean("disappearing_default", false),
            appLockPreview = prefs.getBoolean("app_lock_preview", false),
            recentEmojis = recentList
        )
    }

    fun updateProfile(name: String, about: String, emoji: String, colorIndex: Int) {
        prefs.edit()
            .putString("display_name", name.trim().ifEmpty { "Kaito" })
            .putString("about", about.trim())
            .putString("avatar_emoji", emoji)
            .putInt("avatar_color", colorIndex)
            .apply()
        _state.value = loadPrefs()
    }

    fun setDarkTheme(enabled: Boolean) {
        prefs.edit().putBoolean("dark_theme", enabled).apply()
        _state.value = loadPrefs()
    }

    fun setIosRoundedFont(enabled: Boolean) {
        prefs.edit().putBoolean("ios_rounded_font", enabled).apply()
        _state.value = loadPrefs()
    }

    fun setWallpaper(wallpaper: AppWallpaper) {
        prefs.edit().putString("wallpaper_id", wallpaper.id).apply()
        _state.value = loadPrefs()
    }

    fun setWallpaperDim(dim: Float) {
        prefs.edit().putFloat("wallpaper_dim", dim.coerceIn(0.15f, 0.78f)).apply()
        _state.value = loadPrefs()
    }

    fun setPetalsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("petals_enabled", enabled).apply()
        _state.value = loadPrefs()
    }

    fun setReadReceipts(enabled: Boolean) {
        prefs.edit().putBoolean("read_receipts", enabled).apply()
        _state.value = loadPrefs()
    }

    fun setShowLastSeen(enabled: Boolean) {
        prefs.edit().putBoolean("show_last_seen", enabled).apply()
        _state.value = loadPrefs()
    }

    fun setDisappearingDefault(enabled: Boolean) {
        prefs.edit().putBoolean("disappearing_default", enabled).apply()
        _state.value = loadPrefs()
    }

    fun setAppLockPreview(enabled: Boolean) {
        prefs.edit().putBoolean("app_lock_preview", enabled).apply()
        _state.value = loadPrefs()
    }

    fun recordEmoji(emoji: String) {
        val current = _state.value.recentEmojis.toMutableList()
        current.remove(emoji)
        current.add(0, emoji)
        val trimmed = current.take(12)
        prefs.edit().putString("recent_emojis", trimmed.joinToString(",")).apply()
        _state.value = _state.value.copy(recentEmojis = trimmed)
    }
}
