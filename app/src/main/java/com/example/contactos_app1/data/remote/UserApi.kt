package com.example.contactos_app1.data.remote

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface UserApi {

    @Headers("Accept: application/json")
    @GET("api/users")
    suspend fun getUsers(): Response<UserResponse>

    @Headers("Accept: application/json")
    @POST("api/users")
    suspend fun createUser(
        @Body user: UserDto
    ): Response<ResponseBody>

    @Headers("Accept: application/json")
    @PUT("api/users/{id}")
    suspend fun updateUser(
        @Path("id") id: Int,
        @Body user: UserDto
    ): Response<ResponseBody>

    @Headers("Accept: application/json")
    @DELETE("api/users/{id}")
    suspend fun deleteUser(
        @Path("id") id: Int
    ): Response<ResponseBody>
}