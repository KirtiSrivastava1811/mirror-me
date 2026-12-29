package com.example.mirrormeai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Preview(name = "Compact 320dp", widthDp = 320, heightDp = 640, showBackground = true)
@Preview(name = "Standard 393dp", widthDp = 393, heightDp = 852, showBackground = true)
@Preview(name = "Large 412dp", widthDp = 412, heightDp = 915, showBackground = true)
@Composable
private fun MirrorMeResponsivePreview() {
    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF7F3EB)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
            contentPadding = PaddingValues(vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("MIRRORME AI", color = Color(0xFFC5A572), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Your style, reflected.", color = Color(0xFF141414), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                }
            }
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFF141414),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(22.dp)
                ) {
                    Text("Build your digital twin from one selfie and your words.", modifier = Modifier.padding(24.dp), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
            item { Text("Preview covers compact, standard and large phone widths.", color = Color(0xFF6E665A), fontSize = 13.sp) }
        }
    }
}
