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

}