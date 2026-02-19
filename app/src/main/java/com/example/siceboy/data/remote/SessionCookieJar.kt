package com.example.siceboy.data.remote

import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl

class SessionCookieJar : CookieJar {

    private val cookieStore: MutableMap<String, MutableList<Cookie>> = mutableMapOf()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        val host = url.host
        val stored = cookieStore.getOrPut(host) { mutableListOf() }

        // Reemplaza cookies con mismo nombre
        cookies.forEach { newCookie ->
            stored.removeAll { it.name == newCookie.name }
            stored.add(newCookie)
        }
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        return cookieStore[url.host].orEmpty()
    }

    fun clear() = cookieStore.clear()
}