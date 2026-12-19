package com.pro.music.model

import java.io.Serializable

class Song : Serializable {
    var id = 0
    var title: String? = null
    var image: String? = null
    var url: String? = null
    var artistId = 0
    var artist: String? = null
    var categoryId = 0
    var isFeatured = false
    var count = 0
    var isPlaying = false
    var isPriority = false
    var favorite: HashMap<String?, UserInfor?>? = null
}