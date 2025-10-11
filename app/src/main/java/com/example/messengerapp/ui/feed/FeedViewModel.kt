package com.example.messengerapp.ui.feed

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.messengerapp.data.model.Post
import com.example.messengerapp.data.repository.PostsRepository

class FeedViewModel : ViewModel() {

    private val repository = PostsRepository()

    private val _posts = MutableLiveData<List<Post>>()
    val posts: LiveData<List<Post>> = _posts

    init {
        loadPosts()
    }


    private fun loadPosts() {
        _posts.value = repository.getPosts()
    }
}