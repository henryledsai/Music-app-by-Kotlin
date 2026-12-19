package com.pro.music.model

import com.google.gson.Gson

class User {

    var email: String? = null


    constructor() {}

    constructor(email: String?) {
        this.email = email

    }

    fun toJSon(): String {
        val gson = Gson()
        return gson.toJson(this)
    }
}