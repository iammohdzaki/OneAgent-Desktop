package ai.oneagent.ui.screens

import ai.oneagent.downloader.DownloadState
import ai.oneagent.isDesktop
import ai.oneagent.mvi.AssistantIntent
import ai.oneagent.mvi.ChatMessage
import ai.oneagent.presentation.theme.Dimens
import ai.oneagent.sdui.SduiCardRenderer
import ai.oneagent.viewmodel.AssistantViewModel
import ai.oneagent.viewmodel.DownloadUiState
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import oneagent.shared.generated.resources.Res
import oneagent.shared.generated.resources.launcher
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Send
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    dlState: DownloadUiState,
    onRetryDownload: () -> Unit,
    onNavigateSettings: () -> Unit,
    onCloseRequest: () -> Unit = {}
) {
    val vm: AssistantViewModel = koinInject()
    val state by vm.state.collectAsState()
    val listState = rememberLazyListState()
    var inputText by remember { mutableStateOf("") }

    val sendMessage = {
        if (inputText.isNotBlank()) {
            vm.onIntent(AssistantIntent.SendText(inputText.trim()))
            inputText = ""
        }
    }

    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    val isInputEnabled = dlState.engineReady && !state.isLoading

    Scaffold(
        topBar = {
            Surface(tonalElevation = 2.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    CenterAlignedTopAppBar(
                        title = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "OneAgent",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (state.isTyping) "typing…" else "online",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (state.isTyping) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                                )
                            }
                        },
                        navigationIcon = {
                            Image(
                                painter = org.jetbrains.compose.resources.painterResource(Res.drawable.launcher),
                                contentDescription = "OneAgent Icon",
                                modifier = Modifier.padding(start = Dimens.md).size(Dimens.xl)
                            )
                        },
                        actions = {
                            IconButton(onClick = onNavigateSettings) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { vm.onIntent(AssistantIntent.NewSession) }) {
                                Icon(Icons.Default.Refresh, contentDescription = "New Session", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (isDesktop) {
                                IconButton(onClick = onCloseRequest) {
                                    Icon(Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )
                    
                    // Stats Strip
                    AnimatedVisibility(
                        visible = state.lastMetrics != null,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        state.lastMetrics?.let { m ->
                            val perfVm: ai.oneagent.viewmodel.PerformanceViewModel = koinInject()
                            perfVm.updateInferenceSpeed(m.tokensPerSecond)
                            
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .clickable { perfVm.setWindowOpen(true) }
                                    .padding(vertical = 4.dp, horizontal = Dimens.md),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Speed: %.1f tk/s   |   TTFT: %dms".format(m.tokensPerSecond, m.ttftMs),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Column {

                    // Error Banner
                    state.error?.let { err ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .background(MaterialTheme.colorScheme.error)
                                .padding(horizontal = Dimens.md, vertical = Dimens.sm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = "Error", tint = MaterialTheme.colorScheme.onPrimary)
                            Spacer(Modifier.width(Dimens.sm))
                            Text(
                                err, style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { vm.onIntent(AssistantIntent.DismissError) }) {
                                Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = MaterialTheme.colorScheme.onPrimary)
                            }
                        }
                    }

                    // Input Row
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = Dimens.md, vertical = Dimens.sm),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            modifier = Modifier.weight(1f).onKeyEvent { event ->
                                if (isDesktop &&
                                    event.type == KeyEventType.KeyDown &&
                                    event.key == Key.Enter &&
                                    event.isCtrlPressed
                                ) {
                                    sendMessage()
                                    true
                                } else false
                            },
                            placeholder = {
                                Text(
                                    if (isDesktop) "Ask anything… (Ctrl+Enter to send)"
                                    else "Ask anything…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            shape = MaterialTheme.shapes.large,
                            maxLines = 4,
                            enabled = isInputEnabled,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant,
                                disabledBorderColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                cursorColor = MaterialTheme.colorScheme.primary
                            ),
                            textStyle = MaterialTheme.typography.bodyMedium,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { sendMessage() })
                        )
                        Spacer(Modifier.width(Dimens.sm))
                        FilledIconButton(
                            onClick = sendMessage,
                            modifier = Modifier.size(Dimens.touchTarget),
                            enabled = isInputEnabled && inputText.isNotBlank(),
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Icon(
                                Icons.Default.Send,
                                contentDescription = "Send",
                                tint = if (isInputEnabled && inputText.isNotBlank()) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (state.messages.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    WaveAnimation()
                    Spacer(Modifier.height(Dimens.lg))
                    Text(
                        "How can I help?", style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(Dimens.sm))
                    if (isDesktop) {
                        Text(
                            "Press Ctrl+Enter to send", style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(Dimens.md),
                verticalArrangement = Arrangement.spacedBy(Dimens.sm)
            ) {
                items(state.messages, key = { it.id }) { msg ->
                    val isVisible = msg.content.isNotBlank() || msg.card != null || msg.role == ChatMessage.Role.USER
                    AnimatedVisibility(
                        visible = isVisible,
                        enter = fadeIn(tween(250)) + slideInVertically(
                            initialOffsetY = { it / 2 },
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        )
                    ) {
                        MessageBubble(msg)
                    }
                }
                if (state.isTyping) {
                    item { TypingIndicator() }
                }
            }
        }
    }
}

@Composable
fun MessageBubble(msg: ChatMessage) {
    val isUser = msg.role == ChatMessage.Role.USER
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Image(
                painter = org.jetbrains.compose.resources.painterResource(Res.drawable.launcher),
                contentDescription = "OneAgent",
                modifier = Modifier.size(28.dp).align(Alignment.Bottom)
            )
            Spacer(Modifier.width(Dimens.sm))
        }

        Column(modifier = Modifier.weight(0.85f, fill = false)) {
            val card = msg.card
            if (card != null && !isUser) {
                SduiCardRenderer(card)
            } else {
                Box(
                    modifier = Modifier.animateContentSize(spring(stiffness = Spring.StiffnessMediumLow)).clip(
                        if (isUser) RoundedCornerShape(18.dp, 4.dp, 18.dp, 18.dp)
                        else RoundedCornerShape(4.dp, 18.dp, 18.dp, 18.dp)
                    ).background(
                        if (isUser) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    ).padding(horizontal = Dimens.md, vertical = Dimens.sm)
                ) {
                    if (isUser) {
                        Text(
                            msg.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        com.mikepenz.markdown.m3.Markdown(
                            content = msg.content,
                            colors = com.mikepenz.markdown.m3.markdownColor(
                                text = MaterialTheme.colorScheme.onSurface,
                                codeBackground = MaterialTheme.colorScheme.surface,
                                inlineCodeBackground = MaterialTheme.colorScheme.surface
                            ),
                            typography = com.mikepenz.markdown.m3.markdownTypography(
                                text = MaterialTheme.typography.bodyMedium,
                                paragraph = MaterialTheme.typography.bodyMedium,
                                ordered = MaterialTheme.typography.bodyMedium,
                                bullet = MaterialTheme.typography.bodyMedium,
                                list = MaterialTheme.typography.bodyMedium,
                                quote = MaterialTheme.typography.bodyMedium.copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic),
                                code = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                                inlineCode = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                                textLink = androidx.compose.ui.text.TextLinkStyles(
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                                    ).toSpanStyle()
                                ),
                                table = MaterialTheme.typography.bodyMedium
                            )
                        )
                    }
                }
            }
        }

        if (isUser) Spacer(Modifier.width(Dimens.sm))
    }
}

@Composable
fun TypingIndicator() {
    val infiniteTransition = rememberInfiniteTransition()
    Row(
        modifier = Modifier.clip(RoundedCornerShape(4.dp, 18.dp, 18.dp, 18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant).padding(horizontal = Dimens.md, vertical = Dimens.sm),
        horizontalArrangement = Arrangement.spacedBy(Dimens.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(0, 150, 300).forEach { delayMs ->
            val alpha by infiniteTransition.animateFloat(
                initialValue = 0.3f, targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    tween(600, delayMillis = delayMs, easing = EaseInOut), RepeatMode.Reverse
                )
            )
            Box(
                Modifier.size(6.dp).alpha(alpha).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant)
            )
        }
    }
}

@Composable
fun WaveAnimation() {
    val infiniteTransition = rememberInfiniteTransition()
    val rings = listOf(0, 700, 1400).map { delayMs ->
        val radius by infiniteTransition.animateFloat(
            initialValue = 0f, targetValue = 120f,
            animationSpec = infiniteRepeatable(
                tween(2100, easing = LinearEasing, delayMillis = delayMs), RepeatMode.Restart
            )
        )
        val alpha by infiniteTransition.animateFloat(
            initialValue = 0.9f, targetValue = 0f,
            animationSpec = infiniteRepeatable(
                tween(2100, easing = FastOutSlowInEasing, delayMillis = delayMs), RepeatMode.Restart
            )
        )
        Pair(radius, alpha)
    }
    val orbScale by infiniteTransition.animateFloat(
        initialValue = 0.92f, targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(1000, easing = EaseInOut), RepeatMode.Reverse)
    )
    val primaryColor = MaterialTheme.colorScheme.primary
    Box(Modifier.size(200.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            rings.forEach { (radius, alpha) ->
                drawCircle(
                    color = primaryColor.copy(alpha = alpha), radius = radius,
                    style = Stroke(width = 3f)
                )
            }
        }
        Box(Modifier.size((52 * orbScale).dp).clip(CircleShape).background(primaryColor))
    }
}
