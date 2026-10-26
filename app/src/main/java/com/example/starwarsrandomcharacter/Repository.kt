package com.example.starwarsrandomcharacter

import kotlin.random.Random


class Repository(private val swapiService: SwapiService) {

    suspend fun getRandomCharacter(): Pair<Int, Character> {
        val randomId = (1..83).random()
        return try {
            randomId to swapiService.getCharacter(randomId)
        } catch (e: Exception) {
            if (e is retrofit2.HttpException && e.code() == 404) {
                getRandomCharacter()
            } else {
                throw e
            }
        }
    }
}