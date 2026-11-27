
package com.example.lab2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab2.ui.theme.Lab2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab2Theme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    BusinessCard(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun BusinessCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFE3F2FD))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "🌸  ✿  🌼",
            fontSize = 28.sp
        )

        Text(
            text = "Do Thi My Nhung",
            fontSize = 32.sp,
            color = Color(0xFF1976D2)
        )

        Image(
            painter = painterResource(id = R.drawable.anh1),
            contentDescription = "My photo",
            modifier = Modifier.size(120.dp),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(16.dp))
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Android LAP TRIH DI DONG",
            fontSize = 18.sp,
            color = Color(0xFF555555)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "📞 0383242280",
            fontSize = 16.sp,
            color = Color(0xFF1976D2)
        )

        Text(
            text = "✉️ dothimynhung@gmail.com",
            fontSize = 16.sp,
            color = Color(0xFF1976D2)
        )

        Text(
            text = "🌼  ✿  🌸",
            fontSize = 24.sp
        )
    }
}

@Preview(showBackground = true)
@Composable
fun BusinessCardPreview() {
    Lab2Theme {
        BusinessCard()
    }
}
