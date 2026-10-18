package com.example.nuestraapp.ui.theme.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.nuestraapp.R

@Composable
fun LogoPequeno(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.logo_jojo),
        contentDescription = "Logo La Casa JoJo",
        modifier = modifier.height(44.dp)
    )
}