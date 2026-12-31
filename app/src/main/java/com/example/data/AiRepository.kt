package com.example.data

import kotlinx.coroutines.delay

/**
 * Abstraction for Sakura AI responses.
 * Firebase setup was declined by the user, so this app uses [PlaceholderAiRepository]
 * returning clearly labeled sample replies without any direct Gemini REST call or API key.
 * When Firebase AI Logic is enabled in the future, a FirebaseAiRepository can replace this.
 */
interface AiRepository {
    val isUsingPlaceholder: Boolean
    suspend fun reply(prompt: String): String
}

class PlaceholderAiRepository : AiRepository {
    override val isUsingPlaceholder: Boolean = true

    override suspend fun reply(prompt: String): String {
        delay(650)
        val lower = prompt.lowercase()
        val body = when {
            "haiku" in lower || "poem" in lower ->
                "Petals drift softly 🌸\nNeon twilight meets the moon,\nDreams whisper in pink."
            "recommend" in lower || "anime" in lower || "watch" in lower ->
                "Here are 3 cozy anime picks:\n• Violet Evergarden — breathtaking art & heart\n• Frieren: Beyond Journey's End — serene fantasy\n• Your Name — unforgettable twilight skies 🌅"
            "japan" in lower || "tokyo" in lower || "trip" in lower ->
                "Sample 3-day Tokyo mini-plan:\n1. Morning shrine walk in Asakusa ⛩️\n2. Afternoon Akihabara & Shibuya Crossing 🗼\n3. Sunset view over Odaiba bay + ramen 🍜"
            "sinhala" in lower || "සිංහල" in lower || "hello" in lower || "hi" in lower || "konnichiwa" in lower ->
                "ආයුබෝවන්! / Konnichiwa! 🌸 මම Sakura AI (sample mode). ඔබට අවශ්‍ය anime suggestions, wallpapers හෝ captions ගැන අහන්න!"
            "translate" in lower ->
                "Quick Japanese phrases:\n• Hello — こんにちは (Konnichiwa)\n• Good night — おやすみ (Oyasumi)\n• Thank you — ありがとう (Arigatou) ✨"
            "caption" in lower || "status" in lower ->
                "Sample status captions:\n• \"Midnight sky, lo-fi beats & sakura dreams 🌙🌸\"\n• \"Living in my favorite anime arc ✨\"\n• \"Soft clouds, warm tea, quiet heart 🍵\""
            else ->
                "You asked: \"${prompt.trim().take(80)}\"\n\nI can help brainstorm anime watchlists, Japanese phrases, captions, or travel itineraries once live AI is enabled! 🌸"
        }
        return "[Sample Response — Firebase Required for Live AI]\n\n$body"
    }
}
