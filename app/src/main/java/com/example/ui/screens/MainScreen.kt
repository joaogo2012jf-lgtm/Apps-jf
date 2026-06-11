package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.Note
import com.example.ui.AppInfo
import com.example.ui.MultitaskViewModel
import com.example.ui.WidgetType
import kotlinx.coroutines.launch

data class StrokeLine(val path: Path, val color: Color, val width: Float)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MultitaskViewModel) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(1) }
    val tabHistory = remember { mutableStateListOf<Int>() }
    
    val selectTab: (Int) -> Unit = { tab ->
        if (selectedTab != tab) {
            tabHistory.add(selectedTab)
            selectedTab = tab
        }
    }
    
    val handleBack: () -> Unit = {
        if (tabHistory.isNotEmpty()) {
            selectedTab = tabHistory.removeLast()
        } else if (selectedTab != 0) {
            selectedTab = 0
        } else {
            android.widget.Toast.makeText(context, "Sua Tela Inicial de multitarefa já está ativa", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
    
    val tabs = listOf(
        Triple("Área Dividida", Icons.Default.VerticalSplit, "workspace_tab"),
        Triple("Segundo Plano", Icons.Default.Layers, "taskmanager_tab"),
        Triple("Manual de Fixação", Icons.Default.MenuBook, "tutorial_tab")
    )

    Scaffold(
        bottomBar = {
            Column {
                // Barra de Gestos com exatamente os três botões principais do Android (|||, O, <)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("system_nav_bar")
                        .pointerInput(Unit) {
                            var verticalDragAmount = 0f
                            detectDragGestures(
                                onDragStart = { verticalDragAmount = 0f },
                                onDragEnd = {
                                    if (verticalDragAmount < -50f) { // Deslizar para cima (valor negativo)
                                        selectTab(1)
                                        android.widget.Toast.makeText(context, "Gesto de Deslizar para Cima: Recentes / Multitarefa aberto!", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onDragCancel = { verticalDragAmount = 0f },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    verticalDragAmount += dragAmount.y
                                }
                            )
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .height(54.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1. RECENTES "|||" (Abre a aba Segundo Plano / Lista de Processos - BOTÃO PRINCIPAL)
                        Box(
                            modifier = Modifier
                                .weight(1.4f)
                                .fillMaxHeight()
                                .clickable {
                                    selectTab(1)
                                    android.widget.Toast.makeText(
                                        context,
                                        "Segundo Plano: visualize processos, feche tarefas e otimize a RAM do dispositivo",
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                }
                                .testTag("nav_recents"),
                            contentAlignment = Alignment.Center
                        ) {
                            val isActive = selectedTab == 1
                            Box(
                                modifier = Modifier
                                    .size(width = 86.dp, height = 36.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        if (isActive) MaterialTheme.colorScheme.primaryContainer 
                                        else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    repeat(3) {
                                        Box(
                                            modifier = Modifier
                                                .width(3.2.dp)
                                                .height(16.dp)
                                                .clip(RoundedCornerShape(1f))
                                                .background(
                                                    if (isActive) MaterialTheme.colorScheme.onPrimaryContainer 
                                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                                                )
                                        )
                                    }
                                }
                            }
                        }

                        // 2. INÍCIO "O" (Retorna imediatamente para a Área Dividida)
                        Box(
                            modifier = Modifier
                                .weight(1.2f)
                                .fillMaxHeight()
                                .clickable {
                                    selectTab(0)
                                    android.widget.Toast.makeText(
                                        context,
                                        "Área Dividida: Retornou à tela de simulação multitarefa",
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                }
                                .testTag("nav_home"),
                            contentAlignment = Alignment.Center
                        ) {
                            val isActive = selectedTab == 0
                            Box(
                                modifier = Modifier
                                    .size(width = 68.dp, height = 34.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isActive) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .border(
                                            width = 2.8.dp,
                                            color = if (isActive) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                                            shape = CircleShape
                                        )
                                )
                            }
                        }

                        // 3. VOLTAR "<" (Controle de navegação com memória inteligente)
                        Box(
                            modifier = Modifier
                                .weight(1.2f)
                                .fillMaxHeight()
                                .clickable { handleBack() }
                                .testTag("nav_back"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 68.dp, height = 34.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = "Voltar",
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        )
                    )
                )
        ) {
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                when (selectedTab) {
                    0 -> SplitWorkspaceTab(viewModel)
                    1 -> TaskManagerTab(viewModel)
                    2 -> TutorialTab()
                }
            }
        }
    }
}

// ==========================================
// TAB 1: SPLIT SCREEN WORKSPACE SIMULATOR
// ==========================================

@Composable
fun SplitWorkspaceTab(viewModel: MultitaskViewModel) {
    val topApp by viewModel.topApp.collectAsState()
    val bottomApp by viewModel.bottomApp.collectAsState()
    
    // Draggable Divider Split weight (0.2f to 0.8f)
    var splitWeight by remember { mutableStateOf(0.5f) }
    
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val totalHeight = maxHeight
        
        Column(modifier = Modifier.fillMaxSize()) {
            
            // Selector Header
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Widget A Selector
                    Row(
                        modifier = Modifier.weight(0.4f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "App 1:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        WidgetSelectorSpinner(
                            selected = topApp,
                            onSelected = { viewModel.setTopApp(it) },
                            exclude = bottomApp
                        )
                    }
                    
                    // Invert button
                    IconButton(
                        onClick = { viewModel.swapApps() },
                        modifier = Modifier
                            .weight(0.2f)
                            .size(36.dp)
                            .testTag("swap_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = "Inverter fatias",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    
                    // Widget B Selector
                    Row(
                        modifier = Modifier.weight(0.4f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            "App 2:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        WidgetSelectorSpinner(
                            selected = bottomApp,
                            onSelected = { viewModel.setBottomApp(it) },
                            exclude = topApp
                        )
                    }
                }
            }
            
            // Main Splitted View Screen Workspace
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            ) {
                // Top app pane container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(splitWeight)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    WidgetFactory(type = topApp, viewModel = viewModel, positionLabel = "App Superior")
                }
                
                // Draggable Custom Handle
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val dragDeltaPercentage = dragAmount.y / size.height.toFloat()
                                splitWeight = (splitWeight + dragDeltaPercentage).coerceIn(0.25f, 0.75f)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .width(80.dp)
                            .height(6.dp)
                    ) {}
                    
                    Text(
                        "Deslize para redimensionar dividida",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }
                
                // Bottom app pane container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f - splitWeight)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    WidgetFactory(type = bottomApp, viewModel = viewModel, positionLabel = "App Inferior")
                }
            }
        }
    }
}

// Custom drop down spinner/selector
@Composable
fun WidgetSelectorSpinner(
    selected: WidgetType,
    onSelected: (WidgetType) -> Unit,
    exclude: WidgetType
) {
    var expanded by remember { mutableStateOf(false) }
    
    Box {
        Button(
            onClick = { expanded = true },
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            modifier = Modifier.height(34.dp)
        ) {
            Text(
                text = selected.displayName.split(" ").first(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }
        
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            WidgetType.values().forEach { type ->
                if (type != exclude) {
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = when(type.iconName) {
                                        "chat" -> Icons.Default.ChatBubble
                                        "web" -> Icons.Default.Language
                                        "notes" -> Icons.Default.EditNote
                                        "calculate" -> Icons.Default.Calculate
                                        else -> Icons.Default.Brush
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(type.displayName, fontSize = 13.sp)
                            }
                        },
                        onClick = {
                            onSelected(type)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

// Widget renderer dispatcher
@Composable
fun WidgetFactory(type: WidgetType, viewModel: MultitaskViewModel, positionLabel: String) {
    Box(modifier = Modifier.fillMaxSize()) {
        when (type) {
            WidgetType.GEMINI_CHAT -> GeminiChatWidget(viewModel)
            WidgetType.BROWSER -> WebBrowserWidget()
            WidgetType.NOTES -> NotesPersistenceWidget(viewModel)
            WidgetType.CALCULATOR -> CalculatorWidget()
            WidgetType.SKETCHPAD -> DrawingCanvasWidget()
        }
        
        // Small corner badge
        Badge(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
        ) {
            Text(positionLabel, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(2.dp))
        }
    }
}

// ==========================================
// SUB-WIDGET 1: GEMINI AI COPILOT
// ==========================================

@Composable
fun GeminiChatWidget(viewModel: MultitaskViewModel) {
    val messages by viewModel.chatMessages.collectAsState()
    val isLoading by viewModel.isGeminiLoading.collectAsState()
    var inputText by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val scrollState = rememberLazyListState()
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            scrollState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(6.dp)
    ) {
        // Chat Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.SmartToy,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Copiloto AI", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            TextButton(
                onClick = { viewModel.clearChat() },
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.height(24.dp)
            ) {
                Text("Limpar chat", fontSize = 10.sp)
            }
        }

        Divider(color = MaterialTheme.colorScheme.surfaceVariant)

        // Message board list
        LazyColumn(
            state = scrollState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(messages) { msg ->
                val isUser = msg.sender == "USER"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Card(
                        shape = RoundedCornerShape(
                            topStart = 12.dp,
                            topEnd = 12.dp,
                            bottomStart = if (isUser) 12.dp else 2.dp,
                            bottomEnd = if (isUser) 2.dp else 12.dp
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .padding(horizontal = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = msg.text,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            if (isLoading) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "O Copiloto está pensando...",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }

        // Input bottom bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Fale sobre tela dupla...", fontSize = 11.sp) },
                maxLines = 2,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(max = 50.dp)
                    .testTag("gemini_chat_input"),
                textStyle = LocalTextStyle.current.copy(fontSize = 12.sp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (inputText.isNotBlank() && !isLoading) {
                            viewModel.sendGeminiMessage(inputText)
                            inputText = ""
                            keyboardController?.hide()
                        }
                    }
                )
            )
            
            Spacer(modifier = Modifier.width(6.dp))

            FloatingActionButton(
                onClick = {
                    if (inputText.isNotBlank() && !isLoading) {
                        viewModel.sendGeminiMessage(inputText)
                        inputText = ""
                        keyboardController?.hide()
                    }
                },
                modifier = Modifier
                    .size(38.dp)
                    .testTag("send_button"),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Enviar",
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// ==========================================
// SUB-WIDGET 2: REAL WEB BROWSER WEBVIEW
// ==========================================

@Composable
fun WebBrowserWidget() {
    var urlInput by remember { mutableStateOf("https://pt.wikipedia.org") }
    var loadedUrl by remember { mutableStateOf("https://pt.wikipedia.org") }
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(6.dp)
    ) {
        // Simple Navigation Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = urlInput,
                onValueChange = { urlInput = it },
                maxLines = 1,
                trailingIcon = {
                    IconButton(
                        onClick = {
                            var target = urlInput.trim()
                            if (!target.startsWith("http://") && !target.startsWith("https://")) {
                                target = "https://$target"
                            }
                            loadedUrl = target
                            urlInput = target
                            keyboardController?.hide()
                        }
                    ) {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Ir", modifier = Modifier.size(16.dp))
                    }
                },
                shape = RoundedCornerShape(12.dp),
                textStyle = LocalTextStyle.current.copy(fontSize = 11.sp),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    focusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        var target = urlInput.trim()
                        if (!target.startsWith("http://") && !target.startsWith("https://")) {
                            target = "https://$target"
                        }
                        loadedUrl = target
                        urlInput = target
                        keyboardController?.hide()
                    }
                )
            )
            
            Spacer(modifier = Modifier.width(6.dp))

            // Quick shortcut cards for fast user navigation
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(
                    Pair("W", "https://pt.wikipedia.org"),
                    Pair("D", "https://duckduckgo.com")
                ).forEach { (label, shortcutUrl) ->
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .clickable {
                                loadedUrl = shortcutUrl
                                urlInput = shortcutUrl
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
            }
        }

        // Web view container frame
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White)
        ) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                if (url != null) {
                                    urlInput = url
                                }
                            }
                        }
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            useWideViewPort = true
                            loadWithOverviewMode = true
                        }
                    }
                },
                update = { webView ->
                    webView.loadUrl(loadedUrl)
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

// ==========================================
// SUB-WIDGET 3: PERSISTENT ROOM NOTES
// ==========================================

@Composable
fun NotesPersistenceWidget(viewModel: MultitaskViewModel) {
    val notesList by viewModel.notes.collectAsState()
    
    var isCreating by remember { mutableStateOf(false) }
    var noteTitle by remember { mutableStateOf("") }
    var noteBody by remember { mutableStateOf("") }
    
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Notas Persistidas (Room)",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary
            )

            Button(
                onClick = {
                    if (isCreating) {
                        // Save process
                        if (noteTitle.isNotBlank() || noteBody.isNotBlank()) {
                            viewModel.addNote(
                                title = noteTitle.ifBlank { "Sem Título" },
                                content = noteBody
                            )
                        }
                        // Reset forms
                        noteTitle = ""
                        noteBody = ""
                        isCreating = false
                        keyboardController?.hide()
                    } else {
                        isCreating = true
                    }
                },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCreating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                ),
                modifier = Modifier.height(26.dp)
            ) {
                Icon(
                    imageVector = if (isCreating) Icons.Default.Save else Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isCreating) "Salvar" else "Nova Nota", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }

        Divider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.surfaceVariant)

        if (isCreating) {
            // Note edit details form
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = noteTitle,
                    onValueChange = { noteTitle = it },
                    placeholder = { Text("Título do plano...", fontSize = 11.sp) },
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(fontSize = 11.sp),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                )

                OutlinedTextField(
                    value = noteBody,
                    onValueChange = { noteBody = it },
                    placeholder = { Text("Digite anotações ou códigos importantes aqui...", fontSize = 11.sp) },
                    textStyle = LocalTextStyle.current.copy(fontSize = 11.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                
                TextButton(
                    onClick = {
                        isCreating = false
                        noteTitle = ""
                        noteBody = ""
                        keyboardController?.hide()
                    },
                    modifier = Modifier.align(Alignment.End).height(24.dp)
                ) {
                    Text("Cancelar", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                }
            }
        } else {
            // Check list empty state
            if (notesList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Nenhum lembrete no momento.",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.outline,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "Toque em 'Nova Nota' acima para persistir dados.",
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(notesList) { note ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                                    Text(note.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(note.content, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(
                                    onClick = { viewModel.deleteNote(note.id) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Deletar lembrete",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SUB-WIDGET 4: MATH CALCULATOR
// ==========================================

@Composable
fun CalculatorWidget() {
    var display by remember { mutableStateOf("") }
    var expression by remember { mutableStateOf("") }
    
    val buttons = listOf(
        listOf("7", "8", "9", "/"),
        listOf("4", "5", "6", "*"),
        listOf("1", "2", "3", "-"),
        listOf("C", "0", "=", "+")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Calculator screen
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.35f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                Text(expression, fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                Text(
                    display.ifEmpty { "0" },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Keys grid
        Column(
            modifier = Modifier.weight(0.65f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            buttons.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    row.forEach { char ->
                        val isOperator = char in listOf("+", "-", "*", "/", "=")
                        val isClear = char == "C"
                        
                        Button(
                            onClick = {
                                when (char) {
                                    "C" -> {
                                        display = ""
                                        expression = ""
                                    }
                                    "=" -> {
                                        try {
                                            if (expression.isNotEmpty() && display.isNotEmpty()) {
                                                val solved = evaluateSimpleArithmetic(expression + display)
                                                expression = ""
                                                display = solved
                                            }
                                        } catch (e: Exception) {
                                            display = "Erro"
                                        }
                                    }
                                    "+", "-", "*", "/" -> {
                                        if (display.isNotEmpty()) {
                                            expression = display + char
                                            display = ""
                                        }
                                    }
                                    else -> {
                                        if (display == "Erro") display = ""
                                        display += char
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when {
                                    isClear -> MaterialTheme.colorScheme.errorContainer
                                    isOperator -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceColorAtElevation(6.dp)
                                },
                                contentColor = when {
                                    isClear -> MaterialTheme.colorScheme.onErrorContainer
                                    isOperator -> MaterialTheme.colorScheme.onPrimaryContainer
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                            )
                        ) {
                            Text(char, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// Incredibly lightweight utility to parse and compute single-operator formula expressions without external libraries
fun evaluateSimpleArithmetic(expr: String): String {
    try {
        val operators = listOf('+', '-', '*', '/')
        val operator = expr.firstOrNull { it in operators } ?: return expr
        val splitVal = expr.split(operator)
        if (splitVal.size != 2) return expr
        val val1 = splitVal[0].toDoubleOrNull() ?: 0.0
        val val2 = splitVal[1].toDoubleOrNull() ?: 0.0
        
        val result = when (operator) {
            '+' -> val1 + val2
            '-' -> val1 - val2
            '*' -> val1 * val2
            '/' -> if (val2 != 0.0) val1 / val2 else Double.NaN
            else -> 0.0
        }
        
        return if (result.isNaN()) {
            "Erro"
        } else if (result % 1 == 0.0) {
            result.toInt().toString()
        } else {
            String.format("%.2f", result)
        }
    } catch(e: Exception) {
        return "Erro"
    }
}

// ==========================================
// SUB-WIDGET 5: BRUSH PAINT CANVAS DRAWING
// ==========================================

@Composable
fun DrawingCanvasWidget() {
    val lines = remember { mutableStateListOf<StrokeLine>() }
    var currentColor by remember { mutableStateOf(Color(0xFF6650a4)) }
    var currentWidth by remember { mutableStateOf(8f) }
    
    val swatchColors = listOf(
        Color(0xFF6650a4), // Purple
        Color(0xFF03DAC5), // Teal
        Color(0xFFE91E63), // Pink
        Color(0xFFFF9800), // Orange
        Color(0xFF3F51B5), // Indigo
        Color(0xFF4CAF50)  // Green
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(6.dp)
    ) {
        // Toolbar controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                swatchColors.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(color)
                            .clickable { currentColor = color }
                            .padding(2.dp)
                    ) {
                        if (currentColor == color) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.6f))
                            )
                        }
                    }
                }
            }
            
            // Clear canvas button
            Button(
                onClick = { lines.clear() },
                contentPadding = PaddingValues(horizontal = 6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.height(24.dp)
            ) {
                Text("Limpar", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }

        // Drawpad surface
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            val p = Path().apply { moveTo(startOffset.x, startOffset.y) }
                            lines.add(StrokeLine(p, currentColor, currentWidth))
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val line = lines.lastOrNull()
                            line?.path?.lineTo(change.position.x, change.position.y)
                            // trigger simple recomposition forcing trigger
                            if (line != null) {
                                val idx = lines.indexOf(line)
                                if (idx != -1) {
                                    lines[idx] = line.copy()
                                }
                            }
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                lines.forEach { strokeLine ->
                    drawPath(
                        path = strokeLine.path,
                        color = strokeLine.color,
                        style = Stroke(width = strokeLine.width, cap = StrokeCap.Round)
                    )
                }
            }
            
            if (lines.isEmpty()) {
                Text(
                    "Use o dedo para desenhar algo aqui \ud83e\udded",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

// ==========================================
// TAB 2: TASKS & RAM BACKGROUND MANAGER
// ==========================================

@Composable
fun TaskManagerTab(viewModel: MultitaskViewModel) {
    val context = LocalContext.current
    val backgroundApps by viewModel.backgroundApps.collectAsState()
    val totalDeviceRAM by viewModel.totalDeviceRAM.collectAsState()
    val usedDeviceRAM by viewModel.usedDeviceRAM.collectAsState()
    val isCleaning by viewModel.isCleaning.collectAsState()
    val cleanedMemoryMB by viewModel.cleanedMemoryMB.collectAsState()
    val pinnedApps by viewModel.pinnedApps.collectAsState()
    
    // Rotating loading helper
    val infiniteTransition = rememberInfiniteTransition()
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        
        // RAM usage indicator card
        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Status do Sistema - Memória RAM",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(120.dp)
                    ) {
                        val ramPercentage = usedDeviceRAM.toFloat() / totalDeviceRAM.toFloat()
                        
                        CircularProgressIndicator(
                            progress = { 1f },
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            strokeWidth = 10.dp,
                        )

                        CircularProgressIndicator(
                            progress = { ramPercentage },
                            modifier = Modifier.fillMaxSize(),
                            color = if (ramPercentage > 0.82f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            strokeWidth = 10.dp,
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${(ramPercentage * 100).toInt()}%",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Em Uso",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Total", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            Text("${totalDeviceRAM} MB", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Usado", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            Text("${usedDeviceRAM} MB", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Livre", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            Text("${totalDeviceRAM - usedDeviceRAM} MB", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Clean action button
                    Button(
                        onClick = { viewModel.optimizeMemory() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("ram_optimize_button"),
                        enabled = !isCleaning
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(18.dp)
                                    .rotate(if (isCleaning) angle else 0f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isCleaning) "Otimizando e limpando processos..." else "Acelerar Celular (Limpar RAM)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    // Success alert message below button
                    AnimatedVisibility(visible = cleanedMemoryMB > 0 && !isCleaning) {
                        Text(
                            text = "✨ Excelente! ${cleanedMemoryMB} MB de RAM foram limpos de processos em segundo plano!",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 10.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
        
        // Memory Optimization Suggestion Card
        val highRamApps = backgroundApps.filter { it.ramUsageMB > 300 }
        if (highRamApps.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Sugestão de Otimização de Memória",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Os seguintes aplicativos estão com Alto Consumo de RAM e podem ser encerrados para acelerar seu celular:",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            highRamApps.forEach { app ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Memory,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            app.label,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            "(${app.ramUsageMB} MB)",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                    TextButton(
                                        onClick = { viewModel.removeAppFromBackground(app.pid) },
                                        contentPadding = PaddingValues(0.dp),
                                        modifier = Modifier.height(24.dp)
                                    ) {
                                        Text("Fechar", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        
        // Background list title
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Processos em Execução (${backgroundApps.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.outline
                )
                if (backgroundApps.isNotEmpty()) {
                    TextButton(
                        onClick = { viewModel.clearAllBackgroundApps() },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Fechar todos",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Fechar Todos", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Running processes cards
        items(backgroundApps) { app ->
            val isPinned = pinnedApps.any { it.packageName == app.packageName }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (app.isSimulated) MaterialTheme.colorScheme.secondaryContainer 
                                    else MaterialTheme.colorScheme.primaryContainer
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (app.isSimulated) Icons.Default.DashboardCustomize else Icons.Default.Android,
                                contentDescription = null,
                                tint = if (app.isSimulated) MaterialTheme.colorScheme.onSecondaryContainer 
                                       else MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = app.label,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (app.ramUsageMB > 300) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(MaterialTheme.colorScheme.errorContainer)
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Alto Consumo",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "PID: ${app.pid} | ${app.ramUsageMB} MB de RAM",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Quick Action Buttons
                        if (!app.isSimulated) {
                            Button(
                                onClick = { viewModel.launchDeviceApp(context, app.packageName) },
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text("Abrir", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        
                        // Pin/Unpin button
                        IconButton(
                            onClick = { viewModel.togglePinApp(app) },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PushPin,
                                contentDescription = if (isPinned) "Desafixar" else "Fixar na barra",
                                tint = if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        
                        IconButton(
                            onClick = { viewModel.removeAppFromBackground(app.pid) },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Fechar processo",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB 3: TUTORIAL / SECURITY SCREEN PINNING
// ==========================================

@Composable
fun TutorialTab() {
    val context = LocalContext.current
    
    val steps = listOf(
        Pair(
            "1. Ativar Fixação de Tela do Android",
            "Vá nas Configurações do Celular -> Segurança e Privacidade -> Mais Configurações de Segurança -> Ative a opção 'Fixação de Aplicativo' (ou Screen Pinning)."
        ),
        Pair(
            "2. Selecionar o App Recente",
            "Abra a tela de 'Aplicativos Recentes' deslizando de baixo para cima e segurando no meio, ou tocando no botão quadrado da sua barra de navegação."
        ),
        Pair(
            "3. Ativar o Alfinete (Fixar)",
            "Toque no ícone redondo do aplicativo no topo do cartão do app recente e selecione 'Fixar' (Pin). O app ficará travado na tela!"
        ),
        Pair(
            "4. Como Desafixar do Dispositivo",
            "Para sair e desbloquear o aplicativo, pressione os botões Voltar (Triângulo) e Recentes (Quadrado) juntos por 2 segundos."
        ),
        Pair(
            "5. Divisão de Tela Nativa (Split)",
            "Pelo mesmo menu ao clicar no ícone do aplicativo nos 'Recentes', selecione 'Dividir Tela' para escolher outro app do sistema e usá-los simultaneamente!"
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Educational Intro Card
        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "O que é 'Fixar Aplicativo'?",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Text(
                        "Desta forma, você impede que terceiros bisbilhotem outras partes do seu telefone. " +
                        "Isso 'trava' (fixa) o app na tela e só permite usar outro ao digitar a senha do celular. " +
                        "Isso é extremamente útil ao emprestar o celular para alguém jogar ou ver um vídeo!",
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Action launch triggers
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Atalhos de Ajustes do Sistema",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { 
                                try {
                                    context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                } catch(e: Exception) {
                                    // Fallback to general settings
                                    context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(40.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Abrir Segurança", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { 
                                try {
                                    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                } catch(e: Exception) {
                                    context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(40.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Text("Acessibilidade", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Step list
        items(steps) { (title, subtitle) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = subtitle,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}
