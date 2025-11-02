package com.musicplayer.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.musicplayer.R

@Composable
@Preview(showBackground = true)
fun SplashScreen(onStarClickd: () -> Unit={}){
    Box(
        modifier = Modifier
            .fillMaxSize()){
                Image(
                    painter = painterResource(id = R.drawable.intro_pic),
                    contentDescription = "Splash Screen",
                    modifier = Modifier.fillMaxSize()
                        .align(Alignment.TopCenter),
                    contentScale = ContentScale.Crop
                )
                Button(
                    onClick = onStarClickd,
                    modifier = Modifier.padding(top = 48.dp, end = 16.dp)
                        .align(Alignment.TopCenter)
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(id = R.color.orange)
                    ), shape = RoundedCornerShape(size = 25.dp)
                ){
                    Text(text = stringResource(id = R.string.get_started),
                        color = colorResource(id = R.color.white),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

            }

}