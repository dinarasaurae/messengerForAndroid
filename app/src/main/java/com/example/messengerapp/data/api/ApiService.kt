package com.example.messengerapp.data.api

import com.example.messengerapp.data.model.CommentsResponse
import com.example.messengerapp.data.model.CommentResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @GET("comments")
    suspend fun getAllComments(
        @Query("limit") limit: Int = 20,
        @Query("skip") skip: Int = 0
    ): Response<CommentsResponse>

    @GET("comments/{id}")
    suspend fun getCommentById(@Path("id") id: Int): Response<CommentResponse>

    @GET("comments/post/{postId}")
    suspend fun getCommentsByPost(@Path("postId") postId: Int): Response<CommentsResponse>

    @GET("comments")
    suspend fun getAllMessages(): Response<List<CommentResponse>>

    @GET("comments/{id}")
    suspend fun getMessageById(@Path("id") id: Int): Response<CommentResponse>
}