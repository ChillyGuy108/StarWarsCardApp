package com.example.starwarsrandomcharacter
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface SwapiService {
    @GET("api/people/{id}")

    suspend fun getCharacter(
        @Path("id") characterId: Int
    ): Character

}