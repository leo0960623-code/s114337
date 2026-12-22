package tw.edu.pu.csim.s1140337.s1140337

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class AnimalItem(
    val label: String,
    val zhName: String,
    val drawableRes: Int
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
                    AnimalDoodleLayoutScreen(studentName = "賴鈺霖")
                }
            }
        }
    }
}

@Composable
fun AnimalDoodleLayoutScreen(studentName: String) {
    val animals = remember {
        listOf(
            AnimalItem("fish", "幸福魚", R.drawable.fish),
            AnimalItem("sheep", "喜樂羊", R.drawable.sheep),
            AnimalItem("dove", "平安鴿", R.drawable.dove)
        )
    }

    var selectedAnimal by remember { mutableStateOf(animals.first()) }
    var statusText by remember { mutableStateOf("請在畫布塗鴉，再按「辨識」") }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        // 左側：標題、作答提示與可上下捲動動物清單
        Column(
            modifier = Modifier
                .weight(0.30f)
                .fillMaxHeight()
                .padding(end = 12.dp)
        ) {
            Text(
                text = "動物塗鴉（$studentName）",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF222222)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "請畫出 ${selectedAnimal.zhName} (${selectedAnimal.label})",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF111111)
            )
            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(animals, key = { it.label }) { animal ->
                    val isSelected = animal.label == selectedAnimal.label
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .clip(CircleShape)
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) Color(0xFF1565C0) else Color.LightGray,
                                shape = CircleShape
                            )
                            .clickable {
                                selectedAnimal = animal
                                statusText = "請在畫布塗鴉，再按「辨識」"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = animal.drawableRes),
                            contentDescription = animal.zhName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        // 右側：按鈕列、提示文字與藍框畫布區
        Column(
            modifier = Modifier
                .weight(0.70f)
                .fillMaxHeight()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { /* 第 5 題接辨識 */ },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5C5470))
                ) {
                    Text(text = "辨識", color = Color.White)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = {
                        statusText = "請在畫布塗鴉，再按「辨識」"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5C5470))
                ) {
                    Text(text = "清除", color = Color.White)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = statusText,
                    fontSize = 16.sp,
                    color = Color(0xFF222222)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFFAF7FF))
                    .border(BorderStroke(2.dp, Color.Blue))
            )
        }
    }
}