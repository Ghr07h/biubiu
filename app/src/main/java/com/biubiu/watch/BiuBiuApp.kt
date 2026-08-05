package com.biubiu.watch

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText

/** 开火状态 */
enum class FiringState {
    IDLE,
    FIRING
}

/**
 * BiuBiu 主界面 — 单页横向循环滑动选择武器
 *
 * 顶部：BiuBiu 标题
 * 中部：无限循环横向滑动武器页面（准星 + 武器名）
 * 底部：页面指示器（小圆点）
 */
@Composable
fun BiuBiuApp(
    firingState: FiringState,
    onWeaponChanged: (Int) -> Unit,
) {
    // 无限循环：用超大 pageCount + 取模映射
    val realCount = WEAPONS.size
    val virtualCount = Int.MAX_VALUE
    val startIndex = virtualCount / 2 - (virtualCount / 2) % realCount  // 从中间开始，保证双向都能滑

    val pagerState = rememberPagerState(
        initialPage = startIndex,
        pageCount = { virtualCount },
    )

    // 当前武器索引（取模映射回真实索引）
    val currentWeaponIndex = pagerState.currentPage % realCount

    // 武器切换时通知外部
    LaunchedEffect(currentWeaponIndex) {
        onWeaponChanged(currentWeaponIndex)
    }

    Scaffold(
        timeText = { TimeText() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF1A1A1A)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                // 标题
                Text(
                    text = "BiuBiu",
                    color = Color(0xFF888888),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )

                Spacer(modifier = Modifier.height(4.dp))

                // 横向循环滑动武器页面
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                ) { page ->
                    val weapon = WEAPONS[page % realCount]
                    WeaponPage(weapon = weapon, firingState = firingState)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 页面指示器
                PageIndicator(
                    totalPages = realCount,
                    currentPage = currentWeaponIndex,
                )
            }

            // 枪口闪光覆盖层
            val currentWeapon = WEAPONS[currentWeaponIndex]
            val flashAlpha by animateFloatAsState(
                targetValue = if (firingState == FiringState.FIRING) 0.6f else 0f,
                animationSpec = tween(durationMillis = 200),
                label = "flashAlpha"
            )

            if (flashAlpha > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(currentWeapon.flashColor).copy(alpha = flashAlpha))
                )
            }
        }
    }
}

/**
 * 单个武器页面：准星 + 武器名
 */
@Composable
private fun WeaponPage(
    weapon: Weapon,
    firingState: FiringState,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // 准星（开火时脉冲放大）
        val crosshairScale by animateFloatAsState(
            targetValue = if (firingState == FiringState.FIRING) 1.3f else 1.0f,
            animationSpec = spring(dampingRatio = 0.4f, stiffness = 400f),
            label = "crosshairScale"
        )

        val crosshairColor = if (firingState == FiringState.FIRING) {
            Color(weapon.flashColor)
        } else {
            Color.White
        }

        Crosshair(
            color = crosshairColor,
            modifier = Modifier
                .size(52.dp)
                .scale(crosshairScale)
        )

        Spacer(modifier = Modifier.height(6.dp))

        // 武器名 emoji + 名称
        val textColor = if (firingState == FiringState.FIRING) {
            Color(weapon.flashColor)
        } else {
            Color.White
        }

        Text(
            text = "${weapon.emoji} ${weapon.name}",
            color = textColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * 页面指示器 — 小圆点
 */
@Composable
private fun PageIndicator(
    totalPages: Int,
    currentPage: Int,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 0 until totalPages) {
            val color = if (i == currentPage) Color.White else Color(0xFF666666)
            Canvas(modifier = Modifier.size(6.dp)) {
                drawCircle(color = color, radius = size.minDimension / 2f)
            }
        }
    }
}

/**
 * 自定义准星绘制：外圈 + 十字线 + 中心点
 */
@Composable
private fun Crosshair(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f * 0.7f
        val strokeWidth = 2.5f * density
        val crossLength = radius * 0.6f
        val gap = radius * 0.3f

        drawCircle(
            color = color,
            radius = radius,
            center = center,
            style = Stroke(width = strokeWidth)
        )

        drawLine(
            color = color,
            start = Offset(center.x, center.y - gap),
            end = Offset(center.x, center.y - gap - crossLength),
            strokeWidth = strokeWidth
        )
        drawLine(
            color = color,
            start = Offset(center.x, center.y + gap),
            end = Offset(center.x, center.y + gap + crossLength),
            strokeWidth = strokeWidth
        )
        drawLine(
            color = color,
            start = Offset(center.x - gap, center.y),
            end = Offset(center.x - gap - crossLength, center.y),
            strokeWidth = strokeWidth
        )
        drawLine(
            color = color,
            start = Offset(center.x + gap, center.y),
            end = Offset(center.x + gap + crossLength, center.y),
            strokeWidth = strokeWidth
        )

        drawCircle(
            color = color,
            radius = 3f * density,
            center = center
        )
    }
}