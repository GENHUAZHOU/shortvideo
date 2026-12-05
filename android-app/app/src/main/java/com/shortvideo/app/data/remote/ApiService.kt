package com.shortvideo.app.data.remote

import com.shortvideo.app.data.remote.dto.ApiResponse
import com.shortvideo.app.data.remote.dto.CategoryDto
import com.shortvideo.app.data.remote.dto.CommentDto
import com.shortvideo.app.data.remote.dto.CommentRequestDto
import com.shortvideo.app.data.remote.dto.FavoriteRequestDto
import com.shortvideo.app.data.remote.dto.FollowRequestDto
import com.shortvideo.app.data.remote.dto.LikeRequestDto
import com.shortvideo.app.data.remote.dto.LoginRequestDto
import com.shortvideo.app.data.remote.dto.LoginResponseDto
import com.shortvideo.app.data.remote.dto.PageDto
import com.shortvideo.app.data.remote.dto.RefreshTokenRequestDto
import com.shortvideo.app.data.remote.dto.RegisterRequestDto
import com.shortvideo.app.data.remote.dto.UserDto
import com.shortvideo.app.data.remote.dto.VideoDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * 后端 REST API 定义。实际接口路径请与服务端对齐。
 */
interface ApiService {

    /** 首页动态 Tab：公开的一级分类列表，无需登录。 */
    @GET("categories")
    suspend fun getCategories(): ApiResponse<List<CategoryDto>>

    @GET("videos/feed")
    suspend fun getFeed(
        @Query("categoryId") categoryId: Long?,
        @Query("page") page: Int,
        @Query("size") size: Int,
    ): ApiResponse<PageDto<VideoDto>>

    @GET("videos/search")
    suspend fun searchVideos(
        @Query("q") keyword: String,
        @Query("page") page: Int,
    ): PageDto<VideoDto>

    @GET("videos/{id}")
    suspend fun getVideo(@Path("id") id: String): VideoDto

    @POST("videos/{id}/like")
    suspend fun likeVideo(
        @Path("id") id: String,
        @Body request: LikeRequestDto,
    ): ApiResponse<Unit>

    @POST("videos/{id}/favorite")
    suspend fun favoriteVideo(
        @Path("id") id: String,
        @Body request: FavoriteRequestDto,
    ): ApiResponse<Unit>

    @GET("videos/{id}/comments")
    suspend fun getComments(
        @Path("id") id: String,
        @Query("page") page: Int,
    ): PageDto<CommentDto>

    @POST("videos/{id}/comments")
    suspend fun postComment(
        @Path("id") id: String,
        @Body request: CommentRequestDto,
    ): CommentDto

    @Multipart
    @POST("creator/videos/upload")
    suspend fun uploadVideo(
        @Part file: MultipartBody.Part,
        @Part("title") title: RequestBody,
        @Part("description") description: RequestBody?,
    ): ApiResponse<Long>

    @PUT("creator/videos/{id}/publish")
    suspend fun publishVideo(@Path("id") videoId: Long): ApiResponse<Unit>

    @POST("auth/user/login")
    suspend fun login(@Body request: LoginRequestDto): ApiResponse<LoginResponseDto>

    @POST("auth/refresh")
    suspend fun refreshToken(
        @Header("Authorization") authorization: String? = null,
        @Body request: RefreshTokenRequestDto? = null,
    ): ApiResponse<LoginResponseDto>

    @POST("auth/user/register")
    suspend fun register(@Body request: RegisterRequestDto): ApiResponse<UserDto>

    @GET("users/{id}")
    suspend fun getUser(@Path("id") id: String): UserDto

    @GET("users/{id}/works")
    suspend fun getUserWorks(
        @Path("id") id: String,
        @Query("type") type: String,
        @Query("page") page: Int,
    ): PageDto<VideoDto>

    @POST("users/{id}/follow")
    suspend fun followUser(
        @Path("id") id: String,
        @Body request: FollowRequestDto,
    ): ApiResponse<Unit>
}
