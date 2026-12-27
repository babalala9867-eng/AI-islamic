package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.LocalPreferences
import com.example.core.VoiceManager
import com.example.core.configureAppCheck
import com.example.data.AppLanguage
import com.example.data.AppTranslations
import com.example.data.FirestoreRepository
import com.example.data.IslamicAiRepository
import com.example.data.Madhhab
import com.example.data.UserSettings
import com.example.data.signOutUser
import com.example.ui.components.NavigationDrawerContent
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShamelaLibraryScreen
import com.example.ui.screens.VoiceCallScreen
import com.example.ui.theme.AIIslamTheme
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.ConversationsUiState
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

private enum class AppScreen {
    CHAT,
    LIBRARY,
    BOOKMARKS,
    SETTINGS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // MUST execute before setContent, ViewModels, or any Firebase operation.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            AIIslamRoot()
        }
    }
}

@Composable
private fun AIIslamRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val localPrefs = remember(context) { LocalPreferences(context.applicationContext) }
    val preAuthSettings by localPrefs.settingsFlow.collectAsStateWithLifecycle(initialValue = UserSettings())

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        val lang = AppLanguage.fromCode(preAuthSettings.languageCode)
        val strings = AppTranslations.forLanguage(lang)
        AIIslamTheme(
            themeMode = ThemeMode.fromId(preAuthSettings.themeMode),
            accentPalette = AccentPalette.fromId(preAuthSettings.accentPalette),
            fontScale = preAuthSettings.fontScale.toFloat(),
            isRtl = lang.isRtl
        ) {
            AuthScreen(
                selectedLanguage = lang,
                strings = strings,
                onLanguageSelected = { newLang ->
                    scope.launch {
                        localPrefs.save(preAuthSettings.copy(languageCode = newLang.code))
                    }
                },
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                }
            )
        }
    } else {
        val uid = user.uid
        key(uid) {
            val viewModel: MainViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val appCtx = context.applicationContext
                        MainViewModel(
                            appContext = appCtx,
                            firestoreRepo = FirestoreRepository(appCtx),
                            localPrefs = LocalPreferences(appCtx),
                            aiRepo = IslamicAiRepository(),
                            voiceManager = VoiceManager(appCtx)
                        )
                    }
                }
            )
            AuthenticatedAppContent(
                viewModel = viewModel,
                userName = user.displayName.orEmpty(),
                userEmail = user.email.orEmpty(),
                onSignedOut = { currentUser = null }
            )
        }
    }
}

@Composable
private fun AuthenticatedAppContent(
    viewModel: MainViewModel,
    userName: String,
    userEmail: String,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val conversationsState by viewModel.conversationsState.collectAsStateWithLifecycle()
    val activeConversationId by viewModel.activeConversationId.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGenerating.collectAsStateWithLifecycle()
    val streamingText by viewModel.streamingText.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val attachedImage by viewModel.attachedImage.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val bookmarksLoading by viewModel.bookmarksLoading.collectAsStateWithLifecycle()

    val isListeningVoice by viewModel.voiceManager.isListening.collectAsStateWithLifecycle()
    val speakingMessageId by viewModel.voiceManager.speakingMessageId.collectAsStateWithLifecycle()
    val voiceAmplitude by viewModel.voiceManager.amplitude.collectAsStateWithLifecycle()
    val partialTranscript by viewModel.voiceManager.partialTranscript.collectAsStateWithLifecycle()
    val voiceIsFallback by viewModel.voiceManager.voiceIsFallback.collectAsStateWithLifecycle()

    val voiceCallActive by viewModel.voiceCallActive.collectAsStateWithLifecycle()
    val voiceCallPhase by viewModel.voiceCallPhase.collectAsStateWithLifecycle()
    val voiceUserTranscript by viewModel.voiceUserTranscript.collectAsStateWithLifecycle()
    val voiceAiTranscript by viewModel.voiceAiTranscript.collectAsStateWithLifecycle()
    val voiceCallError by viewModel.voiceCallError.collectAsStateWithLifecycle()

    val language = AppLanguage.fromCode(settings.languageCode)
    val strings = remember(language) { AppTranslations.forLanguage(language) }
    val themeMode = ThemeMode.fromId(settings.themeMode)
    val accentPalette = AccentPalette.fromId(settings.accentPalette)
    val activeMadhhab = Madhhab.fromId(settings.madhhab)

    LaunchedEffect(language) {
        viewModel.voiceManager.checkVoiceSupport(language)
    }

    var currentScreen by remember { mutableStateOf(AppScreen.CHAT) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    val conversations = (conversationsState as? ConversationsUiState.Success)?.items.orEmpty()

    AIIslamTheme(
        themeMode = themeMode,
        accentPalette = accentPalette,
        fontScale = settings.fontScale.toFloat(),
        isRtl = language.isRtl
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = currentScreen == AppScreen.CHAT && !voiceCallActive,
                drawerContent = {
                    NavigationDrawerContent(
                        conversations = conversations,
                        activeConversationId = activeConversationId,
                        activeBooksCount = settings.selectedShamelaBooks.size,
                        userName = userName,
                        userEmail = userEmail,
                        strings = strings,
                        onNewChat = {
                            scope.launch { drawerState.close() }
                            viewModel.startNewChat()
                            currentScreen = AppScreen.CHAT
                        },
                        onSelectConversation = { id ->
                            scope.launch { drawerState.close() }
                            viewModel.selectConversation(id)
                            currentScreen = AppScreen.CHAT
                        },
                        onTogglePin = viewModel::togglePin,
                        onDeleteConversation = viewModel::deleteConversation,
                        onOpenLibrary = {
                            scope.launch { drawerState.close() }
                            currentScreen = AppScreen.LIBRARY
                        },
                        onOpenBookmarks = {
                            scope.launch { drawerState.close() }
                            currentScreen = AppScreen.BOOKMARKS
                        },
                        onOpenSettings = {
                            scope.launch { drawerState.close() }
                            currentScreen = AppScreen.SETTINGS
                        }
                    )
                }
            ) {
                when (currentScreen) {
                    AppScreen.CHAT -> ChatScreen(
                        messages = messages,
                        streamingText = streamingText,
                        isGenerating = isGenerating,
                        isListeningVoice = isListeningVoice && !voiceCallActive,
                        speakingMessageId = speakingMessageId,
                        attachedImage = attachedImage,
                        activeBooksCount = settings.selectedShamelaBooks.size,
                        activeMadhhab = activeMadhhab,
                        errorMessage = errorMessage,
                        strings = strings,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onNewChat = viewModel::startNewChat,
                        onOpenLibrary = { currentScreen = AppScreen.LIBRARY },
                        onOpenVoiceCall = viewModel::startVoiceCall,
                        onOpenSettings = { currentScreen = AppScreen.SETTINGS },
                        onSendMessage = { viewModel.sendMessage(it) },
                        onStopGeneration = viewModel::stopGeneration,
                        onAttachImageUri = viewModel::attachImageUri,
                        onClearAttachedImage = viewModel::clearAttachedImage,
                        onStartVoiceInput = { onRes, onErr ->
                            viewModel.voiceManager.startListening(language, onRes, onErr)
                        },
                        onStopVoiceInput = { viewModel.voiceManager.stopListening() },
                        onSpeakMessage = viewModel::speakMessage,
                        onToggleBookmark = viewModel::toggleBookmark,
                        onRegenerate = viewModel::regenerateLastReply,
                        onDismissError = viewModel::dismissError,
                        onShowLocalMessage = { msg ->
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        }
                    )

                    AppScreen.LIBRARY -> ShamelaLibraryScreen(
                        selectedBookIds = settings.selectedShamelaBooks,
                        language = language,
                        strings = strings,
                        onToggleBook = viewModel::toggleShamelaBook,
                        onAskPrompt = { prompt ->
                            currentScreen = AppScreen.CHAT
                            viewModel.sendMessage(prompt)
                        },
                        onBack = { currentScreen = AppScreen.CHAT }
                    )

                    AppScreen.BOOKMARKS -> BookmarksScreen(
                        bookmarks = bookmarks,
                        isLoading = bookmarksLoading,
                        strings = strings,
                        onRefresh = viewModel::refreshBookmarks,
                        onOpenConversation = { convId ->
                            viewModel.selectConversation(convId)
                            currentScreen = AppScreen.CHAT
                        },
                        onRemoveBookmark = viewModel::toggleBookmark,
                        onSpeak = viewModel::speakMessage,
                        onBack = { currentScreen = AppScreen.CHAT }
                    )

                    AppScreen.SETTINGS -> SettingsScreen(
                        settings = settings,
                        strings = strings,
                        userName = userName,
                        userEmail = userEmail,
                        voiceIsFallback = voiceIsFallback,
                        onUpdateSettings = viewModel::updateSettings,
                        onOpenLibrary = { currentScreen = AppScreen.LIBRARY },
                        onTestVoice = viewModel::testVoice,
                        onClearAllChats = viewModel::clearAllChats,
                        onSignOut = {
                            viewModel.endVoiceCall()
                            signOutUser(
                                credentialManager = credentialManager,
                                scope = scope,
                                onComplete = onSignedOut
                            )
                        },
                        onBack = { currentScreen = AppScreen.CHAT }
                    )
                }
            }

            // Full-screen Voice Call overlay
            AnimatedVisibility(
                visible = voiceCallActive,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                VoiceCallScreen(
                    phase = voiceCallPhase,
                    amplitude = voiceAmplitude,
                    partialTranscript = partialTranscript,
                    userTranscript = voiceUserTranscript,
                    aiTranscript = voiceAiTranscript,
                    errorMessage = voiceCallError,
                    language = language,
                    strings = strings,
                    onTapOrb = { viewModel.beginVoiceCallListening() },
                    onToggleMute = viewModel::toggleVoiceCallMute,
                    onInterrupt = viewModel::interruptVoiceCall,
                    onEndCall = viewModel::endVoiceCall
                )
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 110.dp)
            )
        }
    }
}
