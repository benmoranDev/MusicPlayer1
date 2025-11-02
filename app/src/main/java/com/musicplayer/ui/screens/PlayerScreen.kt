package com.musicplayer.ui.screens

import android.content.ContentUris
import android.net.Uri
import android.provider.MediaStore
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.musicplayer.R
import com.musicplayer.data.Song
import kotlinx.coroutines.delay
import kotlin.random.Random




@Composable
fun PlayerSreen(
    songList: List<Song>,
    initialIndex: Int = 0,
    onBack:()->Unit
){
    val context = LocalContext.current
    val exoPlayer = remember{ExoPlayer.Builder(context).build()}

    var currentIndex by rememberSaveable { mutableStateOf(initialIndex) }
    var isShuffled by rememberSaveable { mutableStateOf(false) }
    var isReapat by rememberSaveable { mutableStateOf(false) }
    var isPlaying by rememberSaveable { mutableStateOf(false) }
    var elased by rememberSaveable { mutableStateOf(0L) }
    var duration by rememberSaveable { mutableStateOf(0L) }
    var shuffedList by rememberSaveable { mutableStateOf(songList) }

    val waveform = remember{getWaveform()}
    var waveformProgress: Any = remember{mutableStateOf(0f)}

    LaunchedEffect(key1 = currentIndex, key2 = isShuffled) {
        val list = if (isShuffled) songList.shuffled() else songList
        val song = list.getOrNull(currentIndex) ?: return@LaunchedEffect

        exoPlayer.setMediaItem(
            MediaItem.fromUri(
                ContentUris.withAppendedId(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    song.id
                )
            )
        )
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }
    DisposableEffect(exoPlayer){

       val listener = object : Player.Listener {
           override fun onIsPlayingChanged(isPlay: Boolean) {
               isPlaying = isPlay
           }
           override fun onPlaybackStateChanged(playbackState: Int) {
               if(playbackState == Player.STATE_READY){
                   duration = exoPlayer.duration
           }
           if(playbackState == Player.STATE_ENDED){
               currentIndex =(currentIndex+1)%(if(isShuffled)shuffedList.size
               else songList.size)
                }
           }
       }
        exoPlayer.addListener(listener)
        onDispose {

            exoPlayer.release()
        }
    }
    LaunchedEffect(key1 = isPlaying) {
        while (isPlaying){
            elased = exoPlayer.currentPosition
            waveformProgress= if(duration>0) elased.toFloat()/duration else 0f
            delay(500)

        }
    }
    val song = (if(isShuffled)shuffedList else songList).getOrNull(currentIndex)

    Box(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(color = 0xff191c1f),
                Color(color = 0xff2c2c38)
                )))
    ){
        song?.let {
            val albumUri = ContentUris.withAppendedId(
                Uri.parse("content://media/external/audio/albumart"), it.albumId
            )
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(albumUri)
                    .build(),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(18.dp),
                contentScale = ContentScale.Crop,
                alpha = 0.40f,
                 error = painterResource( R.drawable.baseline_music_note_24),
                placeholder = painterResource(R.drawable.baseline_music_note_24)

            )
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 48.dp)
            ) {
                IconButton(
                    onBack,
                    modifier = Modifier.size(48.dp)
                        .background(Color(color = 0x30fffff), shape = CircleShape)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                    { },
                    modifier = Modifier.size(48.dp)
                        .background(Color(color = 0x30fffff), shape = CircleShape)
                ) {
                    Icon(Icons.Default.FavoriteBorder, contentDescription = null, tint = Color.White)
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 90.dp),
                horizontalAlignment = Alignment.CenterHorizontally

            ){
                AsyncImage(
                    model = song?.let{
                        ContentUris.withAppendedId(
                            Uri.parse("content://media/external/audio/albumart"), it.albumId
                        )
                    }
                        ?:R.drawable.baseline_music_note_24,
                    contentDescription = null,
                    modifier = Modifier
                        .size(320.dp)
                        .background(Color(color = 0x30fffff), shape = CircleShape),
                    contentScale = ContentScale.Crop,
                    error = painterResource(R.drawable.baseline_music_note_24),
                    placeholder = painterResource(R.drawable.baseline_music_note_24)

                )
                Text(
                    text = song?.title.orEmpty(),
                    color = Color.White,
                    fontSize = 24.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 16.dp)
                )
                Text(
                    text = song?.artist.orEmpty(),
                    color = Color.White,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            Row(modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 54.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                //repet ou voltar a musica
                IconButton(onClick = {
                    isReapat = !isReapat
                    exoPlayer.repeatMode= if(isReapat)Player.REPEAT_MODE_ALL else Player.REPEAT_MODE_OFF
                }) {
                    Icon(painter = painterResource(id = R.drawable.outline_repeat_one_on_24), contentDescription = null,
                        tint = if(isReapat)Color(color=0xff9c27b0) else Color.White)

                }
                //skip previous ou voltar a musica
                IconButton(onClick  = {
                    val list = if(isShuffled)songList else shuffedList
                    currentIndex= if (currentIndex - 1 < 0) list.size - 1 else currentIndex - 1
                }) {
                    Icon(painter = painterResource(id = R.drawable.outline_skip_previous_24), contentDescription = null,
                        tint = Color.White
                    )
                }
                // play or pause
                IconButton(onClick = {
                    if(exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                }) {
                    Icon(painter = painterResource(id = if (isPlaying)R.drawable.baseline_pause_24 else R.drawable.outline_play_arrow_24), contentDescription = null,
                        tint = Color(color = 0xff1a1a1a)
                    )
                }
                //skip next ou proxima musica
                IconButton(onClick  = {
                    val list = if(isShuffled)songList else shuffedList
                    currentIndex= (currentIndex + 1) % list.size
                }) {
                    Icon(painter = painterResource(id = R.drawable.outline_skip_next_24), contentDescription = null,
                        tint = Color.White
                    )
                }
                //skip next ou proxima musica
                IconButton(onClick  = {
                    isShuffled = !isShuffled
                    shuffedList = if(isShuffled) songList.shuffled() else songList
                    currentIndex= (currentIndex + 1) % shuffedList.size
                }) {
                    Icon(painter = painterResource(id = R.drawable.outline_shuffle_24), contentDescription = null,
                        tint = Color.White
                    )
                }
            }
        }
    }
}




fun getWaveform(): IntArray{
    val random = Random(System.currentTimeMillis())
    return IntArray(50){5+random.nextInt(50)}
}