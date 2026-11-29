package com.liquidglass.icon

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min

data class IconGlassStyle(
    val id: Int,
    val title: String,
    val accent: Color,
    val refraction: Float = 0.65f,
    val causticIntensity: Float = 0.8f,
    val depth: Float = 0.75f,
    val rimLight: Boolean = true
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LiquidGlassScreen()
        }
    }
}

@Composable
fun LiquidGlassScreen() {
    var styles by remember {
        mutableStateOf(
            listOf(
                IconGlassStyle(0, "Glass I", Color(0xFF4CC9F0)),
                IconGlassStyle(1, "Glass II", Color(0xFFF72585)),
                IconGlassStyle(2, "Glass III", Color(0xFF7209B7)),
                IconGlassStyle(3, "Glass IV", Color(0xFF4361EE))
            )
        )
    }
    var selectedId by remember { mutableIntStateOf(0) }
    val active = styles[selectedId]

    fun updateActive(transform: (IconGlassStyle) -> IconGlassStyle) {
        styles = styles.mapIndexed { index, item ->
            if (index == selectedId) transform(item) else item
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF0A0D16), Color(0xFF151B2E), Color(0xFF090B12))
                )
            )
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = "Liquid Glass Icons",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            styles.forEach { style ->
                val isSelected = style.id == selectedId
                LiquidSquircleIcon(
                    style = style,
                    selected = isSelected,
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clickable { selectedId = style.id }
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF171C2B))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Настройка: ${active.title}",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )

            Text("Преломление: ${(active.refraction * 100).toInt()}%", color = Color(0xFFCBD5E1), fontSize = 13.sp)
            Slider(
                value = active.refraction,
                onValueChange = { v -> updateActive { it.copy(refraction = v) } }
            )

            Text("Каустика и блики: ${(active.causticIntensity * 100).toInt()}%", color = Color(0xFFCBD5E1), fontSize = 13.sp)
            Slider(
                value = active.causticIntensity,
                onValueChange = { v -> updateActive { it.copy(causticIntensity = v) } }
            )

            Text("3D-глубина: ${(active.depth * 100).toInt()}%", color = Color(0xFFCBD5E1), fontSize = 13.sp)
            Slider(
                value = active.depth,
                onValueChange = { v -> updateActive { it.copy(depth = v) } }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Граничный свет (Rim)", color = Color(0xFFCBD5E1), fontSize = 14.sp)
                Switch(
                    checked = active.rimLight,
                    onCheckedChange = { checked -> updateActive { it.copy(rimLight = checked) } }
                )
            }
        }
    }
}

@Composable
fun LiquidSquircleIcon(
    style: IconGlassStyle,
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val minDim = min(w, h)
        val corner = CornerRadius(minDim * 0.28f, minDim * 0.28f)

        val baseOffset = minDim * 0.06f * style.depth
        drawRoundRect(
            color = style.accent.copy(alpha = 0.28f * style.depth),
            topLeft = Offset(baseOffset, baseOffset * 1.2f),
            size = Size(w - baseOffset, h - baseOffset),
            cornerRadius = corner
        )

        val shift = (style.refraction - 0.5f) * minDim * 0.16f
        drawRoundRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    style.accent.copy(alpha = 0.9f),
                    style.accent.copy(alpha = 0.35f),
                    Color.White.copy(alpha = 0.12f * style.causticIntensity)
                ),
                center = Offset(w * 0.38f + shift, h * 0.32f - shift * 0.5f),
                radius = minDim * 0.72f
            ),
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = corner
        )

        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.42f * style.causticIntensity),
                    Color.Transparent,
                    style.accent.copy(alpha = 0.3f * style.causticIntensity)
                ),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            ),
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = corner
        )

        if (style.rimLight || selected) {
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (selected) 0.9f else 0.55f),
                        Color.White.copy(alpha = 0.1f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w * 0.8f, h * 0.8f)
                ),
                topLeft = Offset(1.5f, 1.5f),
                size = Size(w - 3f, h - 3f),
                cornerRadius = corner,
                style = Stroke(width = if (selected) 3.5f else 2f)
            )
        }
    }
}
