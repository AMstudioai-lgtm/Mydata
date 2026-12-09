package com.example

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.auth.AuthState
import com.example.data.update.UpdateInfo
import com.example.di.AppContainer
import com.example.ui.auth.AuthScreen
import com.example.ui.shell.Shell
import com.example.ui.shell.VoileOuvertureIntro
import com.example.ui.theme.AppTheme
import com.example.ui.theme.ModeTheme
import com.example.ui.theme.fondApplication
import com.example.ui.update.UpdateDialog
import com.example.viewmodel.AuthViewModel
import com.example.viewmodel.JournalViewModel
import com.example.viewmodel.SyncViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val prefsApplication = getSharedPreferences(NOM_PREFS_APP, MODE_PRIVATE)
        val themeInitial = ModeTheme.depuisCle(
            prefsApplication.getString(CLE_MODE_THEME, ModeTheme.CLAIR.clePreference)
        )
        appliquerBarresSysteme(themeInitial)
        super.onCreate(savedInstanceState)

        val app = application as MyApp
        val container = app.container

        val authViewModel: AuthViewModel by viewModels {
            AuthViewModel.Factory(container.authService)
        }

        setContent {
            val authState by authViewModel.authState.collectAsStateWithLifecycle()
            val isAuthSubmitting by authViewModel.isSubmitting.collectAsStateWithLifecycle()
            val authErrorMessage by authViewModel.errorMessage.collectAsStateWithLifecycle()
            var allowOfflineMode by rememberSaveable { mutableStateOf(false) }
            var introTerminee by rememberSaveable { mutableStateOf(false) }
            var contenuRevele by rememberSaveable { mutableStateOf(false) }
            var ecranConnexionOuvert by rememberSaveable { mutableStateOf(false) }
            var modeTheme by remember { mutableStateOf(themeInitial) }
            var themeApplique by remember { mutableStateOf(themeInitial) }

            LaunchedEffect(modeTheme) {
                if (modeTheme != themeApplique) {
                    themeApplique = modeTheme
                    appliquerBarresSysteme(modeTheme)
                }
            }

            // Reconnexion silencieuse Google via Credential Manager dès le démarrage si déconnecté.
            LaunchedEffect(authState) {
                if (authState is AuthState.LoggedOut) {
                    authViewModel.attemptSilentSignIn(this@MainActivity)
                } else if (authState is AuthState.LoggedIn) {
                    allowOfflineMode = false
                }
            }

            // Vérification de mise à jour au premier lancement uniquement (hors thread UI).
            var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
            var updateDismissed by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                updateInfo = withContext(Dispatchers.IO) {
                    container.updateChecker.check(BuildConfig.VERSION_NAME)
                }
            }

            AppTheme(modeTheme = modeTheme) {
                Box(modifier = Modifier.fillMaxSize()) {
                    val loggedInState = authState as? AuthState.LoggedIn
                    if (authState is AuthState.Loading && !introTerminee && !allowOfflineMode) {
                        Box(modifier = Modifier.fillMaxSize().fondApplication())
                    } else if (loggedInState == null && !allowOfflineMode) {
                        LaunchedEffect(contenuRevele) {
                            if (contenuRevele) {
                                ecranConnexionOuvert = true
                            }
                        }
                        val animerEntreeConnexion = rememberSaveable { !introTerminee }
                        val isConfigured = authViewModel.isAuthConfigured
                        AuthScreen(
                            authState = authState,
                            isSubmitting = isAuthSubmitting,
                            errorMessage = authErrorMessage,
                            onGoogleSignIn = { authViewModel.signInWithGoogle(this@MainActivity) },
                            isAuthConfigured = isConfigured,
                            onContinueOffline = { allowOfflineMode = true },
                            animerEntree = animerEntreeConnexion,
                            revelerContenu = contenuRevele
                        )
                    } else {
                        val animerEntreeAccueil = rememberSaveable {
                            !introTerminee && !ecranConnexionOuvert
                        }
                        val uid = loggedInState?.session?.userId
                        key(uid ?: "offline") {
                            AuthenticatedWorkspace(
                                userId = uid,
                                authState = authState,
                                isAuthSubmitting = isAuthSubmitting,
                                authErrorMessage = authErrorMessage,
                                container = container,
                                syncPrefs = prefsApplication,
                                modeTheme = modeTheme,
                                onModeThemeChange = { nouveauTheme ->
                                    prefsApplication.edit()
                                        .putString(CLE_MODE_THEME, nouveauTheme.clePreference)
                                        .apply()
                                    modeTheme = nouveauTheme
                                },
                                onGoogleSignIn = { authViewModel.signInWithGoogle(this@MainActivity) },
                                onSignOut = {
                                    allowOfflineMode = false
                                    authViewModel.signOut(this@MainActivity)
                                },
                                animerEntree = animerEntreeAccueil,
                                revelerContenu = contenuRevele
                            )
                        }
                    }

                    if (!introTerminee) {
                        VoileOuvertureIntro(
                            pretPourRevelation = authState !is AuthState.Loading,
                            onDeclencherRevelation = { contenuRevele = true },
                            onIntroTerminee = { introTerminee = true }
                        )
                    }

                    val pendingUpdate = updateInfo
                    if (pendingUpdate != null && !updateDismissed && introTerminee) {
                        UpdateDialog(
                            info = pendingUpdate,
                            onDownload = {
                                updateDismissed = true
                                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(pendingUpdate.url)))
                            },
                            onDismiss = { updateDismissed = true }
                        )
                    }
                }
            }
        }
    }

    private fun appliquerBarresSysteme(modeTheme: ModeTheme) {
        if (modeTheme == ModeTheme.NOIR) {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
            )
        } else {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.WHITE),
                navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.WHITE)
            )
        }
    }

    private companion object {
        const val NOM_PREFS_APP = "myapp_sync_prefs"
        const val CLE_MODE_THEME = "theme_mode"
    }
}

@Composable
private fun AuthenticatedWorkspace(
    userId: String?,
    authState: AuthState,
    isAuthSubmitting: Boolean,
    authErrorMessage: String?,
    container: AppContainer,
    syncPrefs: android.content.SharedPreferences,
    modeTheme: ModeTheme,
    onModeThemeChange: (ModeTheme) -> Unit,
    onGoogleSignIn: () -> Unit,
    onSignOut: () -> Unit,
    animerEntree: Boolean = false,
    revelerContenu: Boolean = true
) {
    val workspaceKey = userId ?: "offline"
    val journalViewModel: JournalViewModel = viewModel(
        key = "journal_$workspaceKey",
        factory = JournalViewModel.Factory(container.journalRepository, container.backupManager)
    )
    val syncViewModel: SyncViewModel = viewModel(
        key = "sync_$workspaceKey",
        factory = SyncViewModel.Factory(container.syncRepository)
    )

    val journals by journalViewModel.journals.collectAsStateWithLifecycle()
    val selectedJournal by journalViewModel.selectedJournal.collectAsStateWithLifecycle()
    val properties by journalViewModel.properties.collectAsStateWithLifecycle()
    val rows by journalViewModel.rows.collectAsStateWithLifecycle()
    val selectedRowForDetail by journalViewModel.selectedRowForDetail.collectAsStateWithLifecycle()

    val syncStatus by syncViewModel.status.collectAsStateWithLifecycle()
    val syncOutcome by syncViewModel.lastOutcome.collectAsStateWithLifecycle()
    val isSyncAvailable by syncViewModel.isAvailable.collectAsStateWithLifecycle()

    val trashedJournals by journalViewModel.trashedJournals.collectAsStateWithLifecycle()
    val trashedRows by journalViewModel.trashedRows.collectAsStateWithLifecycle()
    val backupFeedback by journalViewModel.backupFeedback.collectAsStateWithLifecycle()

    var isAutoSyncEnabled by remember {
        mutableStateOf(syncPrefs.getBoolean("auto_sync", true))
    }

    // Propage l'UID authentifié au ViewModel local et rattache les éventuelles données orphelines,
    // puis déclenche la synchronisation Firestore initiale.
    LaunchedEffect(userId) {
        journalViewModel.setCurrentUser(userId)
        if (userId != null) {
            container.journalRepository.adoptOrphans(userId)
            if (isAutoSyncEnabled) {
                syncViewModel.syncNow()
            }
        }
    }

    Shell(
        journals = journals,
        selectedJournal = selectedJournal,
        properties = properties,
        rows = rows,
        selectedRowForDetail = selectedRowForDetail,
        authState = authState,
        isAuthSubmitting = isAuthSubmitting,
        authErrorMessage = authErrorMessage,
        onSelectJournal = { id -> journalViewModel.selectJournal(id) },
        onCreateJournal = { journalViewModel.createJournal() },
        onDeleteJournal = { id -> journalViewModel.deleteJournal(id) },
        onRenameJournal = { id, name -> journalViewModel.renameJournal(id, name) },
        onAddProperty = { name, kind, options, format ->
            journalViewModel.addProperty(name, kind, options, format)
        },
        onDeleteProperty = { propId -> journalViewModel.deleteProperty(propId) },
        onUpdateProperty = { propId, name, kind, options, format ->
            journalViewModel.updateProperty(propId, name, kind, options, format)
        },
        onMoveProperty = { propId, delta -> journalViewModel.moveProperty(propId, delta) },
        onMovePropertyToFront = { propId -> journalViewModel.movePropertyToFront(propId) },
        onMovePropertyToBack = { propId -> journalViewModel.movePropertyToBack(propId) },
        onOpenRow = { row -> journalViewModel.openRowDetail(row.id) },
        onCloseRowDetail = { journalViewModel.closeRowDetail() },
        onAddRow = { journalViewModel.addRow() },
        onUpdateCell = { rowId, propId, value ->
            journalViewModel.updateCell(rowId, propId, value)
        },
        onDeleteRow = { rowId -> journalViewModel.deleteRow(rowId) },
        onGoogleSignIn = onGoogleSignIn,
        onSignOut = onSignOut,
        syncStatus = syncStatus,
        syncOutcome = syncOutcome,
        isSyncAvailable = isSyncAvailable,
        onSync = { syncViewModel.syncNow() },
        onDismissSyncFeedback = { syncViewModel.clearFeedback() },
        trashedJournals = trashedJournals,
        trashedRows = trashedRows,
        onRestoreJournal = { id -> journalViewModel.restoreJournal(id) },
        onPurgeJournal = { id -> journalViewModel.purgeJournal(id) },
        onRestoreRow = { id -> journalViewModel.restoreRow(id) },
        onPurgeRow = { id -> journalViewModel.purgeRow(id) },
        backupFeedback = backupFeedback,
        onExportBackup = { uri -> journalViewModel.exportBackup(uri) },
        onImportBackup = { uri -> journalViewModel.importBackup(uri) },
        onClearBackupFeedback = { journalViewModel.clearBackupFeedback() },
        isAutoSyncEnabled = isAutoSyncEnabled,
        onAutoSyncChange = { enabled ->
            syncPrefs.edit().putBoolean("auto_sync", enabled).apply()
            isAutoSyncEnabled = enabled
        },
        modeTheme = modeTheme,
        onModeThemeChange = onModeThemeChange,
        animerEntree = animerEntree,
        revelerContenu = revelerContenu
    )
}
