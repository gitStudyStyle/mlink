package kr.co.meta_m.metahub_mlink.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kr.co.meta_m.metahub_mlink.core.designsystem.R
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Blue01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.common.util.FileLogger

@Composable
fun LogViewerScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var logContent by remember { mutableStateOf("로딩 중...") }
    var refreshKey by remember { mutableStateOf(0) }
    val scrollState = rememberScrollState()

    fun loadLogs() {
        scope.launch {
            logContent = FileLogger.readAllLogs(context)
        }
    }

    LaunchedEffect(refreshKey) {
        loadLogs()
    }

    fun clearLogs() {
        scope.launch {
            FileLogger.clearAllLogs(context)
            refreshKey++ // 로그 지운 후 새로고침
        }
    }

    fun scrollToBottom() {
        scope.launch {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(M_White)
            .padding(top = 16.dp)
    ) {
        // 커스텀 앱바 (오른쪽에 삭제 버튼 추가)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(color = M_White)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.core_designsystem_ic_topappbar_arrow_back),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(end = 16.dp)
                        .size(28.dp)
                        .clickable {
                            onNavigateBack()
                        },
                    contentScale = ContentScale.FillBounds
                )
                Text(
                    text = "통화 로그",
                    style = MLinkTheme.typography.notoSansMedium18
                )
            }
            
            // 버튼들
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 맨 아래로 이동 버튼
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = M_Blue01.copy(alpha = 0.1f),
                            shape = CircleShape
                        )
                        .clickable {
                            scrollToBottom()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "맨 아래로 이동",
                        modifier = Modifier.size(28.dp),
                        tint = M_Blue01
                    )
                }
                
                // 로그 지우기 버튼
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = M_Blue01.copy(alpha = 0.1f),
                            shape = CircleShape
                        )
                        .clickable {
                            clearLogs()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "로그 지우기",
                        modifier = Modifier.size(28.dp),
                        tint = M_Blue01
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = logContent,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
    }
}

