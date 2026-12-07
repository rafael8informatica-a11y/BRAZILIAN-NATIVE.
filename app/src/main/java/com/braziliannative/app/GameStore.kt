package com.braziliannative.app

import android.content.Context
import android.net.Uri

data class Game(val name: String, val uri: Uri)

/** Guarda só a referência (URI) do arquivo que o usuário escolheu; nada é copiado. */
class GameStore(context: Context) {
    private val prefs = context.getSharedPreferences("games", Context.MODE_PRIVATE)
    private val sep = "\u0001"

    fun load(): List<Game> =
        (prefs.getStringSet("items", emptySet()) ?: emptySet())
            .mapNotNull { raw ->
                val p = raw.split(sep, limit = 2)
                if (p.size == 2) Game(p[0], Uri.parse(p[1])) else null
            }
            .sortedBy { it.name.lowercase() }

    fun add(game: Game) = save(load().filter { it.uri != game.uri } + game)

    fun remove(game: Game) = save(load().filter { it.uri != game.uri })

    private fun save(list: List<Game>) {
        prefs.edit().putStringSet("items", list.map { "${it.name}$sep${it.uri}" }.toSet()).apply()
    }
}
