package tw.edu.pu.csim.s1140337.s1140337

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.vision.digitalink.DigitalInkRecognition
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModel
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModelIdentifier
import com.google.mlkit.vision.digitalink.DigitalInkRecognizerOptions
import com.google.mlkit.vision.digitalink.Ink

data class AnimalItem(
    val label: String,
    val zhName: String,
    val drawableRes: Int
)

data class TimedPoint(
    val x: Float,
    val y: Float,
    val timestampMs: Long
)

data class StrokePath(
    val points: List<TimedPoint>
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
                    AnimalDoodleScreen(studentName = "賴鈺霖")
                }
            }
        }
    }
}

@Composable
fun AnimalDoodleScreen(studentName: String) {
    val animals = remember {
        listOf(
            AnimalItem("fish", "幸福魚", R.drawable.fish),
            AnimalItem("sheep", "喜樂羊", R.drawable.sheep),
            AnimalItem("dove", "平安鴿", R.drawable.dove)
        )
    }

    var selectedAnimal by remember { mutableStateOf(animals.first()) }
    var statusText by remember { mutableStateOf("請在畫布塗鴉，再按「辨識」") }
    var isModelReady by remember { mutableStateOf(false) }
    var isRecognizing by remember { mutableStateOf(false) }

    val completedStrokes = remember { mutableStateListOf<StrokePath>() }
    var currentPoints by remember { mutableStateOf<List<TimedPoint>>(emptyList()) }
    var strokeVersion by remember { mutableStateOf(0) }

    // 初始化 zxx-Zsym-x-autodraw 模型
    val modelIdentifier = remember {
        DigitalInkRecognitionModelIdentifier.fromLanguageTag("zxx-Zsym-x-autodraw")
    }
    val model = remember(modelIdentifier) {
        modelIdentifier?.let { DigitalInkRecognitionModel.builder(it).build() }
    }
    val recognizer = remember(model) {
        model?.let {
            DigitalInkRecognition.getClient(
                DigitalInkRecognizerOptions.builder(it).build()
            )
        }
    }

    LaunchedEffect(model) {
        if (model == null) {
            statusText = "找不到 autodraw 模型識別碼"
            return@LaunchedEffect
        }
        val remoteModelManager = RemoteModelManager.getInstance()
        remoteModelManager.isModelDownloaded(model)
            .addOnSuccessListener { downloaded ->
                if (downloaded) {
                    isModelReady = true
                } else {
                    statusText = "下載 autodraw 辨識模型中..."
                    remoteModelManager.download(model, DownloadConditions.Builder().build())
                        .addOnSuccessListener {
                            isModelReady = true
                            statusText = "請在畫布塗鴉，再按「辨識」"
                        }
                        .addOnFailureListener { e ->
                            statusText = "模型下載失敗：${e.message}"
                        }
                }
            }
            .addOnFailureListener { e ->
                statusText = "檢查模型失敗：${e.message}"
            }
    }

    DisposableEffect(recognizer) {
        onDispose {
            recognizer?.close()
        }
    }

    fun clearCanvas() {
        completedStrokes.clear()
        currentPoints = emptyList()
        strokeVersion++
        statusText = "請在畫布塗鴉，再按「辨識」"
    }

    fun recognizeDrawing() {
        val allStrokes = buildList {
            addAll(completedStrokes)
            if (currentPoints.isNotEmpty()) {
                add(StrokePath(currentPoints))
            }
        }
        if (allStrokes.isEmpty()) {
            statusText = "請先塗鴉"
            return
        }
        if (recognizer == null || !isModelReady) {
            statusText = "模型尚未就緒，請稍後再試"
            return
        }

        val inkBuilder = Ink.builder()
        for (stroke in allStrokes) {
            val strokeBuilder = Ink.Stroke.builder()
            for (pt in stroke.points) {
                strokeBuilder.addPoint(Ink.Point.create(pt.x, pt.y, pt.timestampMs))
            }
            inkBuilder.addStroke(strokeBuilder.build())
        }

        isRecognizing = true
        recognizer.recognize(inkBuilder.build())
            .addOnSuccessListener { result ->
                isRecognizing = false
                val topLabel = result.candidates.firstOrNull()?.text?.trim().orEmpty()
                if (topLabel.isEmpty()) {
                    statusText = "無法辨識，請再試一次"
                } else if (topLabel.equals(selectedAnimal.label, ignoreCase = true)) {
                    statusText = "辨識結果: $topLabel，答對了！"
                } else {
                    statusText = "辨識結果: $topLabel，與題目不符！"
                }
            }
            .addOnFailureListener { e ->
                isRecognizing = false
                statusText = "辨識失敗：${e.message}"
            }
    }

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

        // 右側：按鈕列、提示文字與藍框自由塗鴉畫布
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
                    onClick = { recognizeDrawing() },
                    enabled = !isRecognizing,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5C5470))
                ) {
                    Text(text = if (isRecognizing) "辨識中..." else "辨識", color = Color.White)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = { clearCanvas() },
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
                    .clipToBounds()
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    currentPoints = listOf(
                                        TimedPoint(offset.x, offset.y, System.currentTimeMillis())
                                    )
                                    strokeVersion++
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    currentPoints = currentPoints + TimedPoint(
                                        change.position.x,
                                        change.position.y,
                                        System.currentTimeMillis()
                                    )
                                    strokeVersion++
                                },
                                onDragEnd = {
                                    if (currentPoints.isNotEmpty()) {
                                        completedStrokes.add(StrokePath(currentPoints))
                                        currentPoints = emptyList()
                                        strokeVersion++
                                    }
                                },
                                onDragCancel = {
                                    currentPoints = emptyList()
                                    strokeVersion++
                                }
                            )
                        }
                ) {
                    @Suppress("UNUSED_EXPRESSION")
                    strokeVersion

                    val strokeStyle = Stroke(
                        width = 8f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )

                    for (stroke in completedStrokes) {
                        stroke.points.toComposePath()?.let { path ->
                            drawPath(path = path, color = Color.Black, style = strokeStyle)
                        }
                    }
                    currentPoints.toComposePath()?.let { path ->
                        drawPath(path = path, color = Color.Black, style = strokeStyle)
                    }
                }
            }
        }
    }
}

private fun List<TimedPoint>.toComposePath(): Path? {
    if (isEmpty()) return null
    return Path().apply {
        moveTo(first().x, first().y)
        for (i in 1 until size) {
            val pt = this@toComposePath[i]
            lineTo(pt.x, pt.y)
        }
    }
}