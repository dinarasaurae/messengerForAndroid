package com.example.messengerapp.data.repository

import com.example.messengerapp.data.model.Post

class PostsRepository {

    fun getPosts(): List<Post> {
        return listOf(
            Post(
                id = "post1",
                authorName = "Наноинфлюенсер",
                authorAvatar = "",
                content = "Подпишитесь на мой очень полезный телеграм-канал где я делюсь никому не нужными советами",
                timestamp = System.currentTimeMillis() - 1800000,
                likes = 24,
                isLiked = false
            ),
            Post(
                id = "post2",
                authorName = "Мамин инвестор",
                authorAvatar = "",
                content = "Вкладываейтесь в ОФЗ, с них такие иксы лутаю",
                timestamp = System.currentTimeMillis() - 3600000,
                likes = 18,
                isLiked = true
            ),
            Post(
                id = "post3",
                authorName = "Nix",
                authorAvatar = "",
                content = "Сыроедение:, фрукты, воздержание, самодисциплина, медитация, йога, бег, холодный душ, отказ от соцсетей и прочих зависимостей - вот путь к просветлению и долголетию.",
                timestamp = System.currentTimeMillis() - 7200000,
                likes = 42,
                isLiked = false
            ),
            Post(
                id = "post4",
                authorName = "Corporate slave",
                authorAvatar = "",
                content = "Coffee and code - the perfect combination for a productive morning! ☕ Working on some exciting new features for our messenger app.",
                timestamp = System.currentTimeMillis() - 14400000,
                likes = 12,
                isLiked = true
            ),
            Post(
                id = "post5",
                authorName = "Таненбаум",
                authorAvatar = "",
                content = "Ботайте сети ребят а не жс фреймворки",
                timestamp = System.currentTimeMillis() - 86400000,
                likes = 35,
                isLiked = false
            )
        )
    }
}