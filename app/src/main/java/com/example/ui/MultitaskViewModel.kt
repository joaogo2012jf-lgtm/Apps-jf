package com.example.ui

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiApi
import com.example.data.AppDatabase
import com.example.data.Note
import com.example.data.NoteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import okhttp3.internal.format
import kotlin.random.Random

enum class WidgetType(val displayName: String, val iconName: String) {
    GEMINI_CHAT("Copiloto AI (Gemini)", "chat"),
    BROWSER("Navegador Web", "web"),
    NOTES("Bloco de Notas", "notes"),
    CALCULATOR("Calculadora", "calculate"),
    SKETCHPAD("Lousa de Desenho", "brush")
}

data class AppInfo(
    val label: String,
    val packageName: String,
    val isSimulated: Boolean,
    val ramUsageMB: Int,
    val pid: Int,
    val isActive: Boolean
)

data class ChatMessage(
    val sender: String, // "USER" or "AI"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

class MultitaskViewModel(application: Application) : AndroidViewModel(application) {
    private val TAG = "MultitaskViewModel"
    
    // Database Reference
    private val database = AppDatabase.getDatabase(application)
    private val databaseRepository = NoteRepository(database.noteDao())
    
    // Expose notes list to UI
    val notes: StateFlow<List<Note>> = databaseRepository.allNotes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Current Split Screen Layout Apps
    private val _topApp = MutableStateFlow(WidgetType.GEMINI_CHAT)
    val topApp: StateFlow<WidgetType> = _topApp.asStateFlow()

    private val _bottomApp = MutableStateFlow(WidgetType.NOTES)
    val bottomApp: StateFlow<WidgetType> = _bottomApp.asStateFlow()

    // Background apps list (both simulated of big social apps + real installed ones)
    private val _backgroundApps = MutableStateFlow<List<AppInfo>>(emptyList())
    val backgroundApps: StateFlow<List<AppInfo>> = _backgroundApps.asStateFlow()

    // Pinned apps in the bottom navigation bar (max 2)
    private val _pinnedApps = MutableStateFlow<List<AppInfo>>(emptyList())
    val pinnedApps: StateFlow<List<AppInfo>> = _pinnedApps.asStateFlow()

    // RAM stats
    private val _totalDeviceRAM = MutableStateFlow(4096) // MB fallback
    val totalDeviceRAM: StateFlow<Int> = _totalDeviceRAM.asStateFlow()

    private val _usedDeviceRAM = MutableStateFlow(2450) // MB fallback
    val usedDeviceRAM: StateFlow<Int> = _usedDeviceRAM.asStateFlow()

    // RAM Optimization scanner animation state
    private val _isCleaning = MutableStateFlow(false)
    val isCleaning: StateFlow<Boolean> = _isCleaning.asStateFlow()

    private val _cleanedMemoryMB = MutableStateFlow(0)
    val cleanedMemoryMB: StateFlow<Int> = _cleanedMemoryMB.asStateFlow()

    // Gemini chatbot messaging state
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(listOf(
        ChatMessage("AI", "Olá! Eu sou seu Copiloto de Multitarefa. Me pergunte qualquer coisa sobre como fixar aplicativos na tela ou de produtividade! \ud83d\ude80")
    ))
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isGeminiLoading = MutableStateFlow(false)
    val isGeminiLoading: StateFlow<Boolean> = _isGeminiLoading.asStateFlow()

    init {
        loadRAMStatistics()
        loadInstalledAndSimulatedApps()
    }

    // Toggle widget types in Split-screen
    fun setTopApp(type: WidgetType) {
        _topApp.value = type
    }

    fun setBottomApp(type: WidgetType) {
        _bottomApp.value = type
    }

    fun swapApps() {
        val temp = _topApp.value
        _topApp.value = _bottomApp.value
        _bottomApp.value = temp
    }

    // Fetch real device RAM & set background tasks simulation
    private fun loadRAMStatistics() {
        try {
            val activityManager = getApplication<Application>().getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val memoryInfo = ActivityManager.MemoryInfo()
            activityManager.getMemoryInfo(memoryInfo)
            
            val total = (memoryInfo.totalMem / 1024 / 1024).toInt()
            val avail = (memoryInfo.availMem / 1024 / 1024).toInt()
            
            _totalDeviceRAM.value = total
            _usedDeviceRAM.value = total - avail
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load real RAM stats", e)
        }
    }

    private fun loadInstalledAndSimulatedApps() {
        viewModelScope.launch {
            val list = mutableListOf<AppInfo>()
            
            // Add classic background simulation processes
            val simulatedTeasers = listOf(
                Pair("Instagram", "com.instagram.android"),
                Pair("WhatsApp", "com.whatsapp"),
                Pair("YouTube", "com.google.android.youtube"),
                Pair("Spotify", "com.spotify.music"),
                Pair("Google Maps", "com.google.android.apps.maps")
            )
            
            for (teaser in simulatedTeasers) {
                list.add(
                    AppInfo(
                        label = teaser.first,
                        packageName = teaser.second,
                        isSimulated = true,
                        ramUsageMB = Random.nextInt(120, 580),
                        pid = Random.nextInt(1000, 9999),
                        isActive = true
                    )
                )
            }

            // Read some real installed system/user apps
            try {
                val pm = getApplication<Application>().packageManager
                val intent = Intent(Intent.ACTION_MAIN, null).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                }
                
                val resolveInfos = pm.queryIntentActivities(intent, 0)
                var count = 0
                for (info in resolveInfos) {
                    val packageName = info.activityInfo.packageName
                    // Skip our own app
                    if (packageName == getApplication<Application>().packageName) continue
                    
                    val label = info.loadLabel(pm).toString()
                    list.add(
                        AppInfo(
                            label = label,
                            packageName = packageName,
                            isSimulated = false,
                            ramUsageMB = Random.nextInt(45, 180),
                            pid = Random.nextInt(1000, 9999),
                            isActive = true
                        )
                    )
                    count++
                    if (count >= 10) break // limit to keep layout fresh
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed loading real installed apps info", e)
            }

            _backgroundApps.value = list
        }
    }

    // Launch installed app on the device
    fun launchDeviceApp(context: Context, packageName: String) {
        try {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed launching app: $packageName", e)
        }
    }

    // Remove single app from recent items simulation
    fun removeAppFromBackground(pid: Int) {
        val currentList = _backgroundApps.value.toMutableList()
        val index = currentList.indexOfFirst { it.pid == pid }
        if (index != -1) {
            val removed = currentList.removeAt(index)
            _backgroundApps.value = currentList
            
            // Re-sync pinned lists if we also deleted it from background
            val currentPinned = _pinnedApps.value.toMutableList()
            if (currentPinned.any { it.pid == pid }) {
                currentPinned.removeAll { it.pid == pid }
                _pinnedApps.value = currentPinned
            }

            // Adjust RAM usage accordingly
            val expectedUsed = _usedDeviceRAM.value - removed.ramUsageMB
            _usedDeviceRAM.value = if (expectedUsed > 0) expectedUsed else 1024
        }
    }

    // Toggle pin app to bottom navigation bar or quick dock
    fun togglePinApp(app: AppInfo) {
        val current = _pinnedApps.value.toMutableList()
        val index = current.indexOfFirst { it.packageName == app.packageName }
        if (index != -1) {
            current.removeAt(index)
        } else {
            if (current.size >= 2) {
                // Keep max 2 pinned apps by removing the oldest first
                current.removeAt(0)
            }
            current.add(app)
        }
        _pinnedApps.value = current
    }

    // Clear all background apps at once
    fun clearAllBackgroundApps() {
        _backgroundApps.value = emptyList()
        _pinnedApps.value = emptyList() // clear pinned apps as well since they are closed
        _usedDeviceRAM.value = 1024 // reset to baseline RAM usage
    }

    // Comprehensive simulated RAM sweeping animation & optimize
    fun optimizeMemory() {
        if (_isCleaning.value) return
        
        viewModelScope.launch {
            _isCleaning.value = true
            _cleanedMemoryMB.value = 0
            
            // Simulate scanning and sweeping RAM with progressive delay
            delay(1200)
            
            val activeSimulatedApps = _backgroundApps.value.filter { it.isSimulated }
            var totalFreed = 0
            val newList = _backgroundApps.value.map { app ->
                if (app.isSimulated) {
                    totalFreed += app.ramUsageMB
                    app.copy(isActive = false, ramUsageMB = 0)
                } else {
                    app
                }
            }.filter { it.ramUsageMB > 0 || !it.isSimulated } // keep real launcher links or non-mock apps
            
            delay(1300) // visual flow
            
            _backgroundApps.value = newList
            _cleanedMemoryMB.value = totalFreed
            
            // Re-evaluate RAM stats
            val targetUsed = _usedDeviceRAM.value - totalFreed
            _usedDeviceRAM.value = if (targetUsed > 512) targetUsed else 980
            
            _isCleaning.value = false
        }
    }

    // Bloco de Notas actions
    fun addNote(title: String, content: String) {
        viewModelScope.launch(Dispatchers.IO) {
            databaseRepository.insert(Note(title = title, content = content))
        }
    }

    fun deleteNote(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            databaseRepository.deleteById(id)
        }
    }

    // Gemini Chat actions
    fun sendGeminiMessage(text: String) {
        if (text.isBlank() || _isGeminiLoading.value) return

        val userMsg = ChatMessage("USER", text)
        val currentMsgs = _chatMessages.value.toMutableList()
        currentMsgs.add(userMsg)
        _chatMessages.value = currentMsgs
        
        _isGeminiLoading.value = true

        viewModelScope.launch {
            val systemInstructions = "Você é um assistente integrado em um aplicativo de simulação e aprendizado sobre Recursos de Multitarefa e Divisão de Tela no Android. Dê respostas amigáveis, práticas e diretas em português sobre atalhos do Android, divisão de tela, fixação de aplicativos, otimização de RAM ou técnicas de produtividade com foco em tela dupla."
            
            val aiResponse = GeminiApi.generateContent(text, systemInstructions)
            
            val aiMsg = ChatMessage("AI", aiResponse)
            val updatedMsgs = _chatMessages.value.toMutableList()
            updatedMsgs.add(aiMsg)
            _chatMessages.value = updatedMsgs
            
            _isGeminiLoading.value = false
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            ChatMessage("AI", "Histórico de bate-papo redefinido! Tem mais alguma dúvida sobre multitarefa no Android? \ud83e\udde0")
        )
    }
}
