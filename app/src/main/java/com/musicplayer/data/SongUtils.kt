package com.musicplayer.data

import android.content.Context
import android.provider.MediaStore


fun getSons(context: Context):List<Song>{
    val sons = mutableListOf<Song>()
    val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
    val selection= MediaStore.Audio.Media.IS_MUSIC + "!=0"
    val sortOrder = MediaStore.Audio.Media.TITLE + "ASC"
    val projection = arrayOf(
        MediaStore.Audio.Media._ID,
        MediaStore.Audio.Media.TITLE,
        MediaStore.Audio.Media.ARTIST,
        MediaStore.Audio.Media.ALBUM_ID,
        MediaStore.Audio.Media.DURATION
    )
    val cursor = context.contentResolver.query(
        uri,
        projection,
        selection,
        null,
        sortOrder
    )
    cursor?.use{
        val idCol= it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
        val titleCol= it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
        val artistCol= it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
        val albumIdCol= it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
        val durationCol= it.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)

        while(it.moveToNext()){
            val id = it.getLong(idCol)
            val title = it.getString(titleCol)
            val artist = it.getString(artistCol)
            val albumId = it.getLong(albumIdCol)
            val duration = it.getLong(durationCol)

        }
    }
    return sons
}