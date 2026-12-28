package id.web.izs.sshclient.ui.screens

import android.app.Activity
import android.content.ClipData
import android.graphics.Rect
import android.view.ViewTreeObserver
import android.view.inputmethod.InputMethodManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PowerOff
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import id.web.izs.sshclient.ui.AuthPrompt
import id.web.izs.sshclient.ui.UsernamePrompt
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import id.web.izs.sshclient.core.config.TabLocation
import id.web.izs.sshclient.core.config.RawConfigStore
import id.web.izs.sshclient.core.config.effectiveTabLocation
import id.web.izs.sshclient.core.config.ignoreEncryptedValue
import id.web.izs.sshclient.core.config.parseSchemeSource
import id.web.izs.sshclient.core.config.parseSchemeJson
import id.web.izs.sshclient.core.config.parseTabSource
import id.web.izs.sshclient.core.config.resolveActiveScheme
import id.web.izs.sshclient.core.config.isFallbackScheme
import id.web.izs.sshclient.core.config.IZS_DEFAULT_LIGHT_SCHEME
import id.web.izs.sshclient.core.config.resolveTabLocation
import id.web.izs.sshclient.core.config.resolveTerminalFont
import id.web.izs.sshclient.core.config.schemeColorArgb
import id.web.izs.sshclient.core.ssh.SftpTransferManager
import id.web.izs.sshclient.core.ssh.SshConnector
import id.web.izs.sshclient.core.term.TerminalInput
import id.web.izs.sshclient.core.term.KeyStep
import id.web.izs.sshclient.core.term.loadKeyLayout
import id.web.izs.sshclient.core.term.stepBytes
import id.web.izs.sshclient.ui.AppState
import id.web.izs.sshclient.ui.SshSessionViewModel
import id.web.izs.sshclient.ui.rememberAppDarkTheme
import id.web.izs.sshclient.ui.schemeToAppColorScheme
import androidx.compose.material3.ColorScheme
import id.web.izs.sshclient.ui.components.SessionTabDrawerContent
import id.web.izs.sshclient.ui.components.SessionTabStrip
import id.web.izs.sshclient.ui.components.TabDrawerFrame
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Pure half of the desktop BaseTerminalTab.paste funnel (unit-tested):
 * newline fold, replace-newlines, and the single-trailing-newline strip.
 * [isMultiline] drives the warn-dialog gate in [TerminalScreen].
 */
internal data class PastePrepared(val data: String, val isMultiline: Boolean)

internal fun preparePaste(raw: String, replaceNewlines: Boolean, trim: Boolean): PastePrepared {
    // 0. Fold to CR (Termux parity: text.replaceAll("\r?\n", "\r")).
    var data = raw.replace("\r\n", "\r").replace("\n", "\r")
    // 1. Replace line breaks with spaces (single-line terminals).
    if (replaceNewlines) {
        data = data.replace(Regex("[\\r\\n]+"), " ")
    }
    // 2. Single trailing newline strip, desktop-exact
    // (baseTerminalTab checks '\n' only — after the fold above none is
    // left, so a lone trailing '\r' still counts as multiline below and
    // shows the dialog, exactly like desktop).
    if (trim && data.indexOf('\n') == data.length - 1) {
        data = data.dropLast(1)
    }
    if (data.isEmpty()) return PastePrepared("", false)
    return PastePrepared(data, data.any { it == '\r' || it == '\n' })
}

/**
 * Pure step-4 trim of the paste funnel (unit-tested): trailing whitespace
 * always, leading whitespace only for single-line pastes.
 */
internal fun trimPasted(data: String): String {
    var out = data.trimEnd('\r', '\n', ' ', '\t')
    if (out.none { it == '\r' || it == '\n' }) {
        out = out.trimStart(' ', '\t')
    }
    return out
}

/**
 * A real interactive SSH shell: xterm-256color PTY + VT100 emulator grid.
 * Direct typing is primary (soft keyboard streams raw keystrokes, so vim
 * and htop work); the old command box stays as an option via the toggle.
 *
 * Multi-session: the PTY lives in [SshSessionViewModel] (survives rotation
 * and navigation). This composable only observes the handle. Back never
 * closes the connection — only the explicit disconnect control does.
 *
 * Lazy unlock: a locked vault prompts for the passphrase before connecting,
 * then connects automatically.
 */
@Composable
fun TerminalScreen(
    state: AppState,
    sessionViewModel: SshSessionViewModel,
    sessionId: String,
    onBack: () -> Unit,
    onOpenSession: (String) -> Unit = {},
    onNewTab: () -> Unit = {},
    onOpenProfile: (String) -> Unit = {},
    onSettings: () -> Unit = {},
    onCloseTab: (String) -> Unit = {},
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val clipboard = LocalClipboard.current
    val keyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    // Registry membership as OBSERVABLE state: Close-all (the home Active
    // card or the service notification action) removes the handle while an
    // open screen still holds it via remember — without the takeIf the
    // screen would show a stale "connected" terminal over a closed shell
    // (the phantom shape this codebase keeps killing). Reuses the closed
    // branch below.
    val registered = sessionViewModel.sessions.containsKey(sessionId)
    val handle = remember(sessionId) { sessionViewModel.get(sessionId) }?.takeIf { registered }
    if (handle == null) {
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("This session is closed.", color = MaterialTheme.colorScheme.error)
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Back") }
        }
        return
    }
    val status by handle.status.collectAsState()
    val stage by handle.stage.collectAsState()
    val failed by handle.failed.collectAsState()
    val hostKeyPrompt by handle.hostKeyPrompt.collectAsState()
    // Desktop prompt-password parity: auth failure (wrong or missing
    // password) offers `Password for user@host` instead of a dead-end card.
    val authPrompt by handle.authPrompt.collectAsState()
    // Desktop username-prompt parity: blank stored user offers
    // `Username for host` before the first transport attempt.
    val usernamePrompt by handle.usernamePrompt.collectAsState()
    val pwSavePending by handle.passwordSavePending.collectAsState()
    val emuVersion by handle.version.collectAsState()
    // Shell presence as OBSERVABLE state: branching on the plain
    // `handle.shell` field subscribes to nothing, so the branch group can
    // keep evaluating a stale null forever (green dot + Disconnected row +
    // dead Reconnect on a perfectly live session). hasShell emits on every
    // assignment, forcing a fresh read.
    val hasShell by handle.hasShell.collectAsState()
    // Offer armed = input stays alive: the "Press any key to reconnect"
    // promise needs reachable keys (tap-to-focus, extra keys, box mode).
    val offerActive by handle.reconnectOffer.collectAsState()
    val inputAlive = hasShell || offerActive
    // Background-transfer presence (the SFTP "dot"): observing the
    // session's manager subscribes this screen, so the slim indicator
    // below appears while transfers run — even with the sheet dismissed
    // and even on a sibling tab's screen for its own transfers.
    val sftpMgr = remember(sessionId) { sessionViewModel.sftpOf(sessionId) }
    val sftpRows by sftpMgr.transfers.collectAsState()
    val sftpRunning = remember(sftpRows) {
        sftpRows.filter { it.status == SftpTransferManager.Status.RUNNING }
    }
    // Tab chrome (desktop appearance.tabsLocation parity): absent key (or an
    // encrypted config, which Android ignores) = OFF = no tab UI at all —
    // unless Settings > Window says this device has its own setting, which
    // wins over YAML. Read every composition (cheap pref reads): returning
    // from Settings must apply without reopening the session.
    val tabLoc = effectiveTabLocation(
        parseTabSource(state.disk.tabSource),
        resolveTabLocation(state.disk.localTabLocation.ifBlank { null }),
        ignoreEncryptedValue(
            state.loaded?.domain?.encrypted == true,
            state.loaded?.unlockRequired == true,
        ),
        state.loaded?.store ?: emptyMap(),
    )
    // Window setting (hide header): read every composition like tabLoc
    // above so returning from Settings applies instantly.
    val hideHeader = state.disk.hideTerminalHeader
    // Which tab's ⋮ menu is open (strip/drawer share one open menu).
    var tabMenuFor by remember { mutableStateOf<String?>(null) }
    // Registry read subscribes this scope: strip/drawer follow open/close.
    val tabs = sessionViewModel.ordered()
    // IME dock height (px): declared up here so the outer Column pads the
    // WHOLE content (grid + strip + extra keys), not just the grid.
    val dockDensity = LocalDensity.current
    var dockPx by remember { mutableFloatStateOf(0f) }
    // Bottom-docked content height (extra keys / box input, px): the
    // floating ⋮ parks above it when anchored bottom-end.
    var dockedBarH by remember { mutableFloatStateOf(0f) }
    val liveProfiles = remember(state.loaded) { state.displayProfiles() }
    fun tabTitleOf(h: id.web.izs.sshclient.ui.SshSessionHandle): String =
        liveProfiles.find { it.id == h.profileId }?.name ?: h.profileSnapshot.name
    // Live color like the title above: the handle snapshot freezes at
    // session creation, so a color set/changed later would never reach
    // the tab colorbar without this.
    fun tabColorOf(h: id.web.izs.sshclient.ui.SshSessionHandle): String? =
        liveProfiles.find { it.id == h.profileId }?.color ?: h.profileSnapshot.color
    var closeTarget by remember { mutableStateOf<String?>(null) }
    // Clipboard paste (desktop BaseTerminalTab.paste parity): pending dialog
    // when `warnOnMultilinePaste` fires for a multiline paste outside the
    // alternate screen. Preview is `data.take(1000)` like desktop.
    var pendingPasteData by remember { mutableStateOf<String?>(null) }
    var pendingPastePreview by remember { mutableStateOf("") }
    // New-tab mode (Settings > Window, device-only): "sheet" opens the
    // quick-pick bottom sheet over this session, "list" goes home.
    var showNewTabSheet by remember { mutableStateOf(false) }
    fun handleNewTab() {
        if (state.disk.newTabMode ==
            id.web.izs.sshclient.data.local.ConfigDisk.MODE_NEW_TAB_SHEET
        ) {
            showNewTabSheet = true
        } else {
            onNewTab()
        }
    }
    // Custom side drawer (not M3): a plain boolean, no direction hacks.
    // Strip scroll is hoisted to the VM (see tabStripScrollPx): each tab is
    // its own destination, so a strip-local state would reset left on switch.
    var drawerOpen by remember { mutableStateOf(false) }
    val stripScroll = remember { ScrollState(sessionViewModel.tabStripScrollPx) }
    LaunchedEffect(stripScroll.value) { sessionViewModel.tabStripScrollPx = stripScroll.value }
    // This screen becoming visible = tab focused: selection + dot clear.
    LaunchedEffect(sessionId) { sessionViewModel.select(sessionId) }
    val profile = remember(state.loaded, handle.profileId) {
        state.displayProfiles().find { it.id == handle.profileId } ?: handle.profileSnapshot
    }
    val locked = state.loaded?.needsPassphrase == true

    val emulator = handle.emulator
    // Scrollback pref (Settings > Terminal): applied live on every
    // composition — deliberately impure, the setter only trims and never
    // triggers recomposition, so there is no loop risk.
    emulator.maxHistory = state.disk.terminalScrollback
    // Color scheme (Settings > Color scheme, profile Colours tab): source
    // priority (synced YAML vs this device) + per-profile override. Applied
    // in an effect (not bare composition like maxHistory above): setPalette
    // also resets the pen, and a bare call would race multi-chunk escape
    // sequences on every version-bump recomposition. Restarting only on
    // scheme change (data-class equals) makes returning from Settings
    // repaint the LIVE session — no reconnect needed (setPalette remaps old
    // cells too, so the whole screen follows the switch, not just new
    // output). The device JSON parses only when its string changes.
    val schemeSource = parseSchemeSource(state.disk.colorSchemeSource)
    val deviceScheme = remember(state.disk.localColorSchemeJson) {
        parseSchemeJson(state.disk.localColorSchemeJson)
    }
    val resolvedScheme = resolveActiveScheme(
        profile.terminalColorScheme,
        state.loaded?.domain?.terminalColorScheme,
        schemeSource,
        deviceScheme,
    )
    // Light-mode default: when NO scheme is set anywhere (system
    // default), the live terminal follows the app theme like the
    // Appearance preview does — light bg in light mode. Any explicit
    // scheme (profile/global/device) wins untouched.
    val displayScheme =
        if (
            !rememberAppDarkTheme(state.themeMode) && isFallbackScheme(
                profile.terminalColorScheme,
                state.loaded?.domain?.terminalColorScheme,
                schemeSource,
                deviceScheme,
            )
        ) {
            IZS_DEFAULT_LIGHT_SCHEME
        } else {
            resolvedScheme
        }
    LaunchedEffect(displayScheme) { emulator.setPalette(displayScheme) }
    // Stage follows the scheme background full-bleed (was pure black):
    // with few rows the grid no longer seams against a black page above
    // and the app surface below. The top bar keeps the themed surface.
    val stageBg = remember(displayScheme) {
        schemeColorArgb(displayScheme.background)?.let { Color(it) } ?: Color.Black
    }
    // Selected tab melts into the grid (desktop tab-header.active parity):
    // same background as the stage, foreground from the scheme.
    val stageFg = remember(displayScheme) {
        schemeColorArgb(displayScheme.foreground)?.let { Color(it) } ?: Color.White
    }
    // The tab bar always stands apart from the terminal: lifted slightly
    // off the scheme background (8% lighter when dark, 7% darker when
    // light) — so even a pure black/white scheme keeps a hairline gap.
    // The selected tab stays = terminal background (melts into the grid).
    val tabBarBg = remember(stageBg, stageFg) {
        if (stageBg.luminance() < 0.5f) Color.White.copy(alpha = 0.08f).compositeOver(stageBg)
        else Color.Black.copy(alpha = 0.07f).compositeOver(stageBg)
    }
    // Per-profile local chrome (follow toggle ON + the profile sets its own
    // scheme): top bar, tab strips/menus, SFTP, extra keys, command box.
    // Shared app + profile lists follow the active non-profile scheme.
    val profileColors: ColorScheme? = remember(state.followColorScheme, profile.terminalColorScheme) {
        if (state.followColorScheme && profile.terminalColorScheme != null) {
            schemeToAppColorScheme(profile.terminalColorScheme)
        } else {
            null
        }
    }
    // Terminal font (`terminal.font` YAML, Settings > Appearance): resolved
    // live so returning from Settings applies instantly. SYSTEM renders
    // the system monospace; SOURCE_CODE_PRO the bundled file. The cell
    // metrics and the canvas share this family, so switching re-measures.
    val termFont = resolveTerminalFont(
        RawConfigStore.terminalFontName(state.loaded?.store ?: emptyMap()),
    )
    val fontFamily = rememberTerminalFontFamily(termFont)
    // Cursor shape + blink (`terminal.cursor`/`cursorBlink` YAML, Settings >
    // Appearance): read live so returning from Settings applies instantly.
    val termCursor = RawConfigStore.terminalCursor(state.loaded?.store ?: emptyMap())
    val termBlink = RawConfigStore.terminalCursorBlink(state.loaded?.store ?: emptyMap())
    // First fit per session is instant; later ones are settle-debounced
    // (see the refit below) so the keyboard animation never reflows.
    var sizedOnce by remember(sessionId) { mutableStateOf(false) }
    // The live socket lives in the handle (rotation-safe). Composition reads
    // go through [hasShell] (observable); event handlers read handle.shell
    // directly (fresh at event time). Never branch composition on the plain
    // field — see hasShell above.
    var boxMode by remember { mutableStateOf(false) }
    var showKeys by remember { mutableStateOf(true) }
    var showMenu by remember { mutableStateOf(false) }
    // Editable extra-keys bar (Settings > Terminal > Extra keys): reloaded
    // on every resume so edits apply without reopening the session.
    var keyLayout by remember { mutableStateOf(loadKeyLayout(state.disk.extraKeysJson)) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) keyLayout = loadKeyLayout(state.disk.extraKeysJson)
        }
        lifecycle.addObserver(obs)
        onDispose { lifecycle.removeObserver(obs) }
    }
    var boxInput by remember { mutableStateOf("") }
    // Hidden pipe state (state-based field, predictions off, Termux-style):
    // display-only — bytes reach the shell as platform events (see
    // SshInputPipe), so this never needs to match the remote line.
    val pipeState = rememberTextFieldState("")
    var fontSp by remember { mutableStateOf(state.disk.terminalFontSp) }
    var ctrlSticky by remember { mutableStateOf(false) }
    var altSticky by remember { mutableStateOf(false) }
    var showUnlock by remember { mutableStateOf(false) }
    var showCloseConfirm by remember { mutableStateOf(false) }
    // Battery-optimization exemption (background survival): offered once on
    // first connect with honest scope — helps Doze/battery savers, cannot
    // stop every OEM task killer. "Later" re-arms for the next connect.
    var showBatteryDialog by remember { mutableStateOf(false) }
    // Notification permission (API 33+): asked once on first connect,
    // BEFORE the battery prompt. The FGS notice is exempt, but without
    // the grant the app-level switch cannot be managed from settings
    // (the FGS notice sinks with it) and the session-lost alert can
    // never show.
    var showNotifDialog by remember { mutableStateOf(false) }
    fun hasNotifPermission(): Boolean =
        android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU ||
            androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS,
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    fun checkBattery() {
        if (state.disk.batteryOptAsked) return
        if (id.web.izs.sshclient.core.session.isBatteryExempt(context)) {
            state.disk.batteryOptAsked = true
            return
        }
        showBatteryDialog = true
    }
    val notifLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission(),
    ) { granted ->
        state.disk.notifAsked = true
        if (granted) {
            // The FGS notice may have been suppressed while ungranted (some
            // OEMs hide even exempt notices): re-mirror so it posts now.
            id.web.izs.sshclient.core.session.SessionService.refresh(
                context,
                sessionViewModel.connectedInfos().map { it.label },
            )
        }
        checkBattery()
    }
    LaunchedEffect(status) {
        if (status != "connected") return@LaunchedEffect
        if (!hasNotifPermission() && !state.disk.notifAsked) {
            showNotifDialog = true
            return@LaunchedEffect
        }
        checkBattery()
    }
    // Deferred vault save of a typed password that connected while locked.
    var pendingPasswordSave by remember { mutableStateOf(false) }
    // The VM raises passwordSavePending only when the save hit a locked
    // vault: route through unlock; otherwise store straight away.
    LaunchedEffect(pwSavePending) {
        if (pwSavePending != null && !pendingPasswordSave) {
            if (state.loaded?.needsPassphrase == true) {
                pendingPasswordSave = true
                showUnlock = true
            } else {
                sessionViewModel.savePendingPassword(sessionId, state)
            }
        }
    }
    // SFTP sheet visibility only — the transfers themselves are owned by
    // the session's SftpTransferManager, so hiding this sheet (back,
    // dismiss, tab switch) never touches a running transfer.
    var showSftp by remember { mutableStateOf(false) }
    var pendingConnect by remember { mutableStateOf(false) }
    // Like the web textarea reset: a submitted line clears the pipe and
    // restarts IME state (composing) with the keyboard staying open.
    val view = LocalView.current
    val imm = remember(context) { context.getSystemService(InputMethodManager::class.java) }
    fun resetImeLine() {
        pipeState.edit { replace(0, length, "") }
        try { imm.restartInput(view) } catch (_: Exception) { }
    }
    fun setFont(v: Float) {
        val c = v.coerceIn(8f, 24f)
        fontSp = c
        state.disk.terminalFontSp = c
    }

    fun doConnect() {
        sessionViewModel.connect(sessionId, state, context.cacheDir)
    }

    fun doConnectWithPassword(password: String, remember: Boolean) {
        sessionViewModel.connectWithPassword(sessionId, state, context.cacheDir, password, remember)
    }

    fun doConnectWithUsername(username: String) {
        sessionViewModel.connectWithUsername(sessionId, state, context.cacheDir, username)
    }

    /**
     * sshTab.recentInputs parity: every outbound byte extends the history
     * the explicit-exit check reads (last char / `exit\r` suffix).
     */
    fun noteInput(text: String) {
        if (text.isEmpty()) return
        handle.recentInputs = (handle.recentInputs + text).takeLast(32)
    }

    /**
     * offerReconnection parity (desktop input$.pipe(first())): while the
     * offer stands and the shell is dead, any input reconnects instead of
     * sending. Returns true when the input was consumed (callers return).
     */
    fun consumeReconnectOffer(): Boolean {
        if (handle.reconnectOffer.value && handle.shell == null) {
            handle.setReconnectOffer(false)
            doConnect()
            return true
        }
        return false
    }

    fun sendRaw(text: String) {
        if (consumeReconnectOffer()) return
        noteInput(text)
        val s = handle.shell ?: return
        scope.launch {
            try {
                withContext(Dispatchers.IO) { s.sendRaw(text) }
            } catch (e: Exception) {
                sessionViewModel.markSendFailed(sessionId, "Send failed: ${e.message}")
            }
        }
    }

    // Mouse reports ride a FIFO: every sendRaw launches its own coroutine,
    // so a motion burst could hit the socket out of order. Unlimited buffer
    // (the gesture thread only ever trySend()s), ONE consumer = byte order.
    val mouseQueue = remember { Channel<ByteArray>(Channel.UNLIMITED) }
    LaunchedEffect(handle) {
        // Drop anything queued for a previous shell (tab switch mid-burst).
        while (mouseQueue.tryReceive().isSuccess) { }
        for (bytes in mouseQueue) {
            val s = handle.shell ?: continue
            try {
                withContext(Dispatchers.IO) { s.sendRawBytes(bytes) }
            } catch (e: Exception) {
                sessionViewModel.markSendFailed(sessionId, "Send failed: ${e.message}")
            }
        }
    }

    // OSC 52: remote copies (opencode's copy, tmux `set-clipboard on`) land
    // in the Android clipboard. feed() runs off the main thread, so the
    // hop through scope covers setClipEntry; unhook on handle swap.
    DisposableEffect(handle) {
        val emulator = handle.emulator
        emulator.onClipboardSet = { text ->
            scope.launch {
                clipboard.setClipEntry(
                    if (text.isNullOrEmpty()) {
                        null
                    } else {
                        ClipEntry(ClipData.newPlainText("terminal", text))
                    },
                )
            }
        }
        onDispose { emulator.onClipboardSet = null }
    }

    /**
     * Termux-like sticky modifiers: typed text goes through CTRL/ALT, then
     * the stickies reset (special-key buttons bypass + reset as well).
     */
    fun sendCooked(text: String) {
        if (text.isEmpty()) return
        sendRaw(TerminalInput.applySticky(text, ctrlSticky, altSticky))
        ctrlSticky = false
        altSticky = false
    }

    /**
     * Extra-key sequences bypass sticky modifiers (CTRL+arrow would corrupt
     * the escape sequence) but still consume them. Sticky applies to
     * keyboard-typed text only.
     */
    fun sendSpecial(seq: String) {
        sendRaw(seq)
        ctrlSticky = false
        altSticky = false
    }

    /**
     * Desktop BaseTerminalTab.paste parity (tabby-terminal
     * baseTerminalTab.component.ts): newline fold, replace-newlines,
     * single-trailing-newline strip, multiline warn outside the alt screen
     * (even a single line with a trailing newline warns, like desktop),
     * trim on the non-warn path, bracketed wrap when the shell opted into
     * ?2004. The dialog-confirmed data goes out as-is (no trim), desktop-exact.
     */
    fun paste(raw: String) {
        // Pasted text is input too (desktop input$ covers it): while the
        // offer stands it reconnects instead of pasting.
        if (consumeReconnectOffer()) return
        if (handle.shell == null) return
        val store = state.loaded?.store ?: emptyMap()
        val doBracketed = RawConfigStore.terminalBracketedPaste(store)
        val doWarn = RawConfigStore.terminalWarnOnMultilinePaste(store)
        val doReplace = RawConfigStore.terminalReplaceNewlinesWithSpacesOnPaste(store)
        val doTrim = RawConfigStore.terminalTrimWhitespaceOnPaste(store)
        val prepared = preparePaste(raw, doReplace, doTrim)
        if (prepared.data.isEmpty()) return
        // 3. Warn multiline (outside the alt screen only, desktop parity).
        val isAlt = emulator.isAlternateScreenActive()
        if (!isAlt && prepared.isMultiline && doWarn) {
            pendingPasteData = prepared.data
            // Preview only: CR renders as a space in Compose Text, so show
            // LF like desktop's detail slice.
            pendingPastePreview = prepared.data.replace("\r\n", "\n").replace("\r", "\n").take(1000)
            return
        }
        // 4. Trim (non-warn path trims here, desktop parity: the `else`
        // branch — skipped for multiline+warn and inside the alt screen).
        var data = prepared.data
        if (doTrim && !isAlt && !(prepared.isMultiline && doWarn)) {
            data = trimPasted(data)
        }
        if (data.isEmpty()) return
        // 5. Bracketed wrap (desktop: config + frontend.supportsBracketedPaste).
        if (doBracketed && emulator.supportsBracketedPaste()) {
            data = "\u001B[200~$data\u001B[201~"
        }
        if (!boxMode) {
            focusRequester.requestFocus()
            keyboard?.show()
        }
        sendRaw(data)
    }

    fun confirmPendingPaste() {
        val data = pendingPasteData ?: return
        pendingPasteData = null
        pendingPastePreview = ""
        if (handle.shell == null || data.isEmpty()) return
        val store = state.loaded?.store ?: emptyMap()
        val doBracketed = RawConfigStore.terminalBracketedPaste(store)
        // Desktop-exact: the confirmed data goes out as-is (only the
        // step-2 strip applied in preparePaste) — no step-4 trim here.
        var out = data
        if (doBracketed && emulator.supportsBracketedPaste()) {
            out = "\u001B[200~$out\u001B[201~"
        }
        if (!boxMode) {
            focusRequester.requestFocus()
            keyboard?.show()
        }
        sendRaw(out)
    }

    /**
     * Staged delivery: a single packet behaves exactly like sendSpecial;
     * multiple packets go out separately with the Settings > Terminal step
     * delay between them, clearing the stickies like any extra-key send.
     * Declared before [sendKeySteps]: local functions must precede use.
     */
    fun sendChunks(s: SshConnector.ShellSession, chunks: List<String>) {
        if (chunks.size == 1) {
            sendSpecial(chunks[0])
            return
        }
        // Multi-packet macros bypass sendRaw: note the whole payload here
        // so the explicit-exit tail sees macro-typed bytes too.
        noteInput(chunks.joinToString(""))
        val gapMs = state.disk.macroStepDelayMs
        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    for ((i, c) in chunks.withIndex()) {
                        if (i > 0 && gapMs > 0) delay(gapMs)
                        s.sendRaw(c)
                    }
                }
                ctrlSticky = false
                altSticky = false
            } catch (e: Exception) {
                sessionViewModel.markSendFailed(sessionId, "Send failed: ${e.message}")
            }
        }
    }

    /**
     * Single funnel for every extra-key/menu payload, as explicit step
     * bytes. Bytes go out staged with a settle delay so each part registers
     * in order (vim `:q!`: ESC, then text, then Enter). A submitted line
     * (CR/LF) resets IME state. UP/DOWN is just ESC[A/B — the shell owns
     * the recalled line and the IME never models it (Termux: backspace
     * sends DEL unconditionally, so any length deletes).
     *
     * Focus/IME policy: the bar never changes the Android keyboard's
     * visibility — its buttons cannot take input focus at all (see
     * ExtraKeyBtn), so the pipe field stays focused and the IME neither
     * auto-opens when it was closed nor collapses when it was open. No
     * requestFocus/show here, ever. Tapping the terminal canvas is the
     * gesture that opens the keyboard (its onTap handler).
     */
    fun sendKeySteps(steps: List<KeyStep>) {
        if (consumeReconnectOffer()) return
        val s = handle.shell ?: return
        val byteSteps = steps.map(::stepBytes).filter { it.isNotEmpty() }
        if (byteSteps.isEmpty()) return
        var submitted = false
        for (b in byteSteps) {
            if (b.any { it == '\r' || it == '\n' }) submitted = true
        }
        if (submitted) resetImeLine()
        sendChunks(s, byteSteps)
    }

    fun acceptHostKey(remember: Boolean) {
        sessionViewModel.acceptHostKey(sessionId, remember, state, context.cacheDir)
    }

    /** Back never closes: the session survives in the registry. */
    fun goBack() {
        onBack()
    }

    /** Explicit disconnect: close the socket, free the slot, leave. */
    fun doDisconnectAndBack() {
        sessionViewModel.close(sessionId)
        onBack()
    }

    /** Abort an in-flight connect (never surfaces as a failure) and leave. */
    fun cancelConnect() {
        sessionViewModel.cancelConnect(sessionId)
        sessionViewModel.close(sessionId)
        onBack()
    }

    /**
     * [alwaysConfirm] is for the status dot: a 32dp invisible tap target
     * next to the title is a mis-tap hazard, and an instant silent kill
     * reads exactly like the phantom-Disconnected bug (green dot frozen +
     * dead Reconnect). The dot always asks; the power button honors
     * warnOnClose like desktop.
     */
    fun requestDisconnect(alwaysConfirm: Boolean = false) {
        // Desktop parity (sshTab): per-profile warnOnClose wins, otherwise
        // the global Settings > SSH toggle (default off). Guards an ACTIVE
        // session only — failed/connecting/closed states close at once.
        val warn = profile.options.warnOnClose
            ?: state.loaded?.domain?.ssh?.warnOnClose
            ?: false
        if (status == "connected" && (alwaysConfirm || warn)) {
            showCloseConfirm = true
        } else {
            doDisconnectAndBack()
        }
    }

    /** Tab × : same warnOnClose gate as disconnect, then the caller closes. */
    fun requestTabClose(sid: String) {
        val target = tabs.find { it.sessionId == sid }
        val live = target?.let { t -> liveProfiles.find { it.id == t.profileId } }
        val warn = live?.options?.warnOnClose
            ?: target?.profileSnapshot?.options?.warnOnClose
            ?: state.loaded?.domain?.ssh?.warnOnClose
            ?: false
        if (warn && target?.isConnected == true) {
            closeTarget = sid
        } else {
            onCloseTab(sid)
        }
    }

    LaunchedEffect(sessionId, state.loaded) {
        if (handle.shell == null && failed == null && hostKeyPrompt == null &&
            usernamePrompt == null && !handle.connecting
        ) {
            if (locked) {
                pendingConnect = true
                showUnlock = true
            } else {
                doConnect()
            }
        }
    }
    // behaviorOnSessionEnd destroy() parity: the ViewModel drops the tab
    // on close/explicit-auto; its screen (if composed) navigates back.
    LaunchedEffect(sessionId) {
        sessionViewModel.tabDestroy.collect { if (it == sessionId) onBack() }
    }
    // No DisposableEffect close: rotation and navigation must NOT kill the
    // PTY. Cleanup happens in SshSessionViewModel.onCleared() (process death)
    // or explicit disconnect above.
    BackHandler { onBack() }
    // Drawer-open press closes the drawer first: registered after the
    // generic handler, so it wins (LIFO) with home as the fallback.
    if (tabLoc.isDrawer) {
        BackHandler(enabled = drawerOpen) { drawerOpen = false }
    }

    // Side tab drawer (left/right): custom frame keeps the screen LTR — no
    // whole-screen RTL mirror. Other modes render the Column directly.
    TabDrawerFrame(
        side = tabLoc,
        open = drawerOpen && tabLoc.isDrawer,
        onClose = { drawerOpen = false },
        drawer = {
            SessionTabDrawerContent(
                sessions = tabs,
                selectedId = sessionId,
                titleOf = ::tabTitleOf,
                colorOf = ::tabColorOf,
                onSelect = { sid ->
                    drawerOpen = false
                    if (sid != sessionId) onOpenSession(sid)
                },
                onCloseRequest = ::requestTabClose,
                onNew = {
                    drawerOpen = false
                    handleNewTab()
                },
                onHome = {
                    drawerOpen = false
                    onBack()
                },
                onSettings = {
                    drawerOpen = false
                    onSettings()
                },
                showOptionsOnSelected = hideHeader,
                tabMenuFor = tabMenuFor,
                // No drawerOpen = false here: the ⋮ menu lives inside the
                // drawer content, closing it would unmount the menu too.
                onOptionsOpen = { tabMenuFor = it },
                onOptionsDismiss = { tabMenuFor = null },
                optionsContent = {
                    SessionOptionsItems(
                        hasShell = hasShell,
                        fontSp = fontSp,
                        showKeys = showKeys,
                        boxMode = boxMode,
                        onDismiss = { tabMenuFor = null },
                        onDisconnect = { requestDisconnect() },
                        onSftp = { showSftp = true },
                        onClear = { emulator.clear(); handle.bumpVersion() },
                        onFontDown = { setFont(fontSp - 1f) },
                        onFontUp = { setFont(fontSp + 1f) },
                        onToggleKeys = { showKeys = !showKeys },
                        onToggleBoxMode = { boxMode = !boxMode },
                        onSettings = onSettings,
                        onHome = { goBack() },
                        showFooter = false,
                    )
                },
            )
        },
    ) {
    // Stage stays full-bleed scheme background, but the top bar now matches every other
    // page (themed surface, back arrow + title) — the slate strip is gone.
    // Back keeps the session alive; the status dot disconnects.
    // Hidden header + tabs off = no chrome at all: the Box overlay below
    // carries a floating ⋮ with the same session menu; the grid keeps
    // full bleed underneath.
    Box(Modifier.fillMaxSize()) {
    // Whole-column dock: on edge-to-edge devices adjustResize no longer
    // shrinks the window, so a grid-only pad leaves the bar under the IME.
    Column(
        Modifier.fillMaxSize().background(stageBg)
            .padding(bottom = with(dockDensity) { dockPx.toDp() }),
    ) {
        // Window > Hide terminal header: the whole bar (back, title,
        // disconnect, box toggle, ⋮) goes away; its options move to the
        // active tab's ⋮ (or a floating ⋮ when tabs are off). System Back
        // still leaves via the BackHandler above, sessions stay alive.
        if (!hideHeader) {
        ProfileChrome(profileColors) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(end = 12.dp, top = 4.dp, bottom = 4.dp),
        ) {
            if (tabLoc.isDrawer) {
                // Drawer mode: the arrow becomes the hamburger that opens
                // the tab drawer on the YAML side. System Back still = home.
                IconButton(onClick = { drawerOpen = true }) {
                    Icon(
                        Icons.Filled.Menu,
                        contentDescription = "Open tabs",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                IconButton(onClick = { onBack() }) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back. Session stays connected.",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }            // Status dot sits on the NAME row so user@host below gets the
            // full width (green = connected, amber = connecting, red =
            // disconnected; tap to disconnect).
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        profile.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    val dot = when (status) {
                        "connected" -> Color(0xFF4CAF50)
                        "connecting…" -> Color(0xFFFFC107)
                        else -> MaterialTheme.colorScheme.error
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(32.dp).clickable(
                            onClick = { requestDisconnect(alwaysConfirm = true) },
                            onClickLabel = "Disconnect",
                        ),
                    ) {
                        Box(Modifier.size(12.dp).background(dot, CircleShape))
                    }
                }
                Text(
                    id.web.izs.sshclient.core.config.SshDefaults.displayQuickName(
                        profile.options.user,
                        profile.options.host,
                        profile.options.port,
                        askUsername = state.isAskUsername(handle.profileId),
                        typedUser = sessionViewModel.typedUsernameOf(sessionId),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            // Explicit disconnect (the status dot does the same): a power
            // icon reads as "kill this session", unlike the ambiguous dot.
            // Back (arrow / system) never disconnects — session stays alive.
            IconButton(onClick = { requestDisconnect() }) {
                Icon(
                    Icons.Filled.PowerOff,
                    contentDescription = "Disconnect",
                    tint = if (status == "connected") MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = { boxMode = !boxMode }) {
                Icon(
                    if (boxMode) Icons.Filled.Terminal else Icons.Filled.Keyboard,
                    contentDescription = if (boxMode) "Switch to direct typing" else "Switch to command box",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        Icons.Filled.MoreVert,
                        contentDescription = "Terminal options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    SessionOptionsItems(
                        hasShell = hasShell,
                        fontSp = fontSp,
                        showKeys = showKeys,
                        boxMode = boxMode,
                        onDismiss = { showMenu = false },
                        onDisconnect = { requestDisconnect() },
                        onSftp = { showSftp = true },
                        onClear = { emulator.clear(); handle.bumpVersion() },
                        onFontDown = { setFont(fontSp - 1f) },
                        onFontUp = { setFont(fontSp + 1f) },
                        onToggleKeys = { showKeys = !showKeys },
                        onToggleBoxMode = { boxMode = !boxMode },
                        onSettings = onSettings,
                        onHome = { goBack() },
                    )
                }
            }
        } // ProfileChrome (per-profile, minimal)
        } // if (!hideHeader)
        }
        // tabsLocation=top: strip under the header, above everything else.
        // Profile-scoped: tab ⋮ menus inherit the session profile scheme.
        if (tabLoc == TabLocation.TOP) {
            ProfileChrome(profileColors) {
            SessionTabStrip(
                sessions = tabs,
                selectedId = sessionId,
                titleOf = ::tabTitleOf,
                colorOf = ::tabColorOf,
                onSelect = { if (it != sessionId) onOpenSession(it) },
                onCloseRequest = ::requestTabClose,
                onNew = ::handleNewTab,
                scroll = stripScroll,
                showOptionsOnSelected = hideHeader,
                tabMenuFor = tabMenuFor,
                onOptionsOpen = { tabMenuFor = it },
                onOptionsDismiss = { tabMenuFor = null },
                containerColor = tabBarBg,
                selectedTabColor = stageBg,
                selectedTabContent = stageFg,
                unselectedTabContent = stageFg.copy(alpha = 0.6f),
                squareMergeBottom = true,
                optionsContent = {
                    SessionOptionsItems(
                        hasShell = hasShell,
                        fontSp = fontSp,
                        showKeys = showKeys,
                        boxMode = boxMode,
                        onDismiss = { tabMenuFor = null },
                        onDisconnect = { requestDisconnect() },
                        onSftp = { showSftp = true },
                        onClear = { emulator.clear(); handle.bumpVersion() },
                        onFontDown = { setFont(fontSp - 1f) },
                        onFontUp = { setFont(fontSp + 1f) },
                        onToggleKeys = { showKeys = !showKeys },
                        onToggleBoxMode = { boxMode = !boxMode },
                        onSettings = onSettings,
                        onHome = { goBack() },
                    )
                },
            )
            } // ProfileChrome (tab ⋮ menus follow profile scheme)
        }
        // Slim tappable transfer row: visible only while THIS session has
        // running transfers. Tap reopens the sheet; it never stops anything.
        if (sftpRunning.isNotEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .clickable { showSftp = true }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        Modifier.size(8.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                    )
                    val label = if (sftpRunning.size == 1) {
                        val t = sftpRunning[0]
                        val arrow = if (t.direction == SftpTransferManager.Direction.DOWNLOAD) "↓" else "↑"
                        val pct = if (t.total > 0) " · ${(100 * t.done / t.total).toInt()}%" else ""
                        "$arrow ${t.name}$pct"
                    } else {
                        "${sftpRunning.size} transfers running"
                    }
                    Text(
                        label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (sftpRunning.size == 1) {
                    val t = sftpRunning[0]
                    if (t.total > 0) {
                        LinearProgressIndicator(
                            progress = { t.done.toFloat() / t.total.toFloat() },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
        if (showNotifDialog) {
            AlertDialog(
                onDismissRequest = {
                    state.disk.notifAsked = true
                    showNotifDialog = false
                    checkBattery()
                },
                title = { Text("Allow session notifications?") },
                text = {
                    Text(
                        "Connected sessions show an ongoing notification with the session count. " +
                            "Android 13 and later needs your permission. " +
                            "Without it, background sessions may stop silently.",
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        showNotifDialog = false
                        notifLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    }) { Text("Allow") }
                },
                dismissButton = {
                    TextButton(onClick = {
                        state.disk.notifAsked = true
                        showNotifDialog = false
                        checkBattery()
                    }) { Text("Later") }
                },
            )
        }
        if (showBatteryDialog) {
            // True when even the fallbacks opened nothing: keep the dialog
            // up with a manual path instead of dying silently (the old bug).
            var batteryStuck by remember { mutableStateOf(false) }
            AlertDialog(
                onDismissRequest = { showBatteryDialog = false },
                title = { Text("Stay connected in the background?") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Android may stop background sessions to save battery. " +
                                "Allowing unrestricted use helps, but some devices may still stop them. " +
                                "Stopped sessions retry once automatically.",
                        )
                        if (batteryStuck) {
                            Text(
                                "The setting could not be opened. Allow it manually in " +
                                    "Settings > Apps > izs SSH > Battery > Unrestricted.",
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        state.disk.batteryOptAsked = true
                        if (id.web.izs.sshclient.core.session.openBatterySettings(context)) {
                            showBatteryDialog = false
                        } else {
                            batteryStuck = true
                        }
                    }) { Text("Allow") }
                },
                dismissButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { showBatteryDialog = false }) {
                            Text("Later")
                        }
                        TextButton(onClick = {
                            state.disk.batteryOptAsked = true
                            showBatteryDialog = false
                        }) { Text("Don't ask again") }
                    }
                },
            )
        }
        if (failed != null) {
            Card(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(failed!!, color = MaterialTheme.colorScheme.error)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            if (state.loaded?.needsPassphrase == true) {
                                pendingConnect = true
                                showUnlock = true
                            } else {
                                doConnect()
                            }
                        }) { Text("Retry") }
                        OutlinedButton(onClick = { doDisconnectAndBack() }) { Text("Close") }
                    }
                }
            }
        } else if (!hasShell && hostKeyPrompt == null) {
            if (status == "connecting…") {
                // Loading row: live step text instead of a spinner (the user sees
                // what is actually happening), Cancel pinned at the far right.
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                ) {
                    Text(
                        stage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(onClick = { cancelConnect() }) { Text("Cancel") }
                }
            } else {
                // Unexpected disconnect (network loss, background kill): kept
                // in the registry (red dot) for reconnect.
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                ) {
                    Text(
                        "Disconnected",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    )
                    Button(onClick = {
                        if (state.loaded?.needsPassphrase == true) {
                            pendingConnect = true
                            showUnlock = true
                        } else {
                            doConnect()
                        }
                    }) { Text("Reconnect") }
                    OutlinedButton(onClick = { doDisconnectAndBack() }) { Text("Close") }
                }
            }
        }
        // Keyboard dock:
        // (1) visualViewport equivalent — decorView.getWindowVisibleDisplayFrame
        //     is the rect that is ACTUALLY visible, immune to SwiftKey's
        //     over-claimed inset when its window is only as tall as the keys.
        //     Trusted (zero shave) when notably smaller than the IME inset.
        // (2) Skip redundant sets.
        // (3) 500ms re-assert safety net while open.
        // (4) Small settle wait in the hot path (no fit-spam: our refit hits
        //     the network via window-change, so no 150/400ms fit retries).
        // No fixed shave: one constant can never fit both an over-claiming
        // keyboard and an accurate one (44dp buried accurate keyboards).
        val imeBottomPx = WindowInsets.ime.getBottom(dockDensity).toFloat()
        val navBottomPx = WindowInsets.navigationBars.getBottom(dockDensity).toFloat()
        val activity = LocalContext.current as? Activity
        var visKbPx by remember { mutableFloatStateOf(0f) }
        DisposableEffect(activity) {
            val decor = activity?.window?.decorView
            if (decor == null) return@DisposableEffect onDispose {}
            val rect = Rect()
            val lis = ViewTreeObserver.OnGlobalLayoutListener {
                decor.getWindowVisibleDisplayFrame(rect)
                val screenH = decor.resources.displayMetrics.heightPixels.toFloat()
                val occluded = screenH - rect.bottom.toFloat()
                // 15% threshold filters the nav bar; below it = no keyboard.
                visKbPx = if (occluded > screenH * 0.15f) occluded else 0f
            }
            decor.viewTreeObserver.addOnGlobalLayoutListener(lis)
            onDispose { decor.viewTreeObserver.removeOnGlobalLayoutListener(lis) }
        }
        LaunchedEffect(imeBottomPx, visKbPx, navBottomPx) {
            // Visible rect notably smaller than claimed inset = true keys.
            val useVis = visKbPx > 0f && visKbPx < imeBottomPx - with(dockDensity) { 10.dp.toPx() }
            // Minus nav bar: MainActivity's Scaffold already pads content by
            // safeDrawing (nav included), so a full-IME dock double-counts
            // it and leaves a black gap between the extra keys and the
            // keyboard. (Termux never hits this: adjustResize puts its
            // ExtraKeysView at the window bottom, measured once by the
            // system instead of stacked manual insets.)
            val target = ((if (useVis) visKbPx else imeBottomPx) - navBottomPx).coerceAtLeast(0f)
            if (target != dockPx) {
                delay(10)
                dockPx = target
            }
            // Safety net: re-assert the dock height periodically.
            while (true) {
                delay(500)
                val t = ((if (useVis) visKbPx else imeBottomPx) - navBottomPx).coerceAtLeast(0f)
                if (t != dockPx) {
                    dockPx = t
                }
            }
        }
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth()
                .background(stageBg)
                .pointerInput(tabLoc, drawerOpen) {
                    // Edge-band fling opens the side drawer. NEVER consumes:
                    // taps, scrollback scrolls and selection drags keep
                    // working untouched. Only the system Back edge (~32dp on
                    // each side) is reserved — the old 25%..75% middle band
                    // forced opens from the middle of the screen. A fast
                    // horizontal fling (not a slow scroll) in the drawer's
                    // opening direction triggers it: rightward for LEFT,
                    // leftward for RIGHT.
                    if (!tabLoc.isDrawer || drawerOpen) return@pointerInput
                    val rightward = tabLoc == TabLocation.LEFT
                    val edgePx = with(dockDensity) { 32.dp.toPx() }
                    val minX = edgePx
                    val maxX = size.width - edgePx
                    val vMin = with(dockDensity) { 500.dp.toPx() }
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        if (down.position.x < minX || down.position.x > maxX) return@awaitEachGesture
                        val tracker = VelocityTracker()
                        var totalX = 0f
                        var totalY = 0f
                        var up = false
                        while (!up) {
                            val ev = awaitPointerEvent()
                            val c = ev.changes.firstOrNull { it.id == down.id }
                            if (c == null || !c.pressed) {
                                up = true
                            } else {
                                totalX += c.position.x - c.previousPosition.x
                                totalY += c.position.y - c.previousPosition.y
                                tracker.addPosition(c.uptimeMillis, c.position)
                                if (ev.changes.all { !it.pressed }) up = true
                            }
                        }
                        val v = try { tracker.calculateVelocity() } catch (_: Exception) {
                            return@awaitEachGesture
                        }
                        val okDir = if (rightward) v.x > vMin && totalX > 0f
                        else v.x < -vMin && totalX < 0f
                        if (okDir && abs(totalX) > abs(totalY) * 1.5f) drawerOpen = true
                    }
                },
        ) {
            // Explicit tick read: the emulator mutates in place, so the tick
            // is what invalidates this scope (belt & suspenders next to key()).
            val tick = emuVersion
            val density = LocalDensity.current
            val (charW, lineH) = rememberTerminalCell(fontSp, fontFamily)
            // Screen-protector edges: keep the outer columns visible.
            val sidePad = 6.dp
            val sidePadPx = with(density) { sidePad.toPx() }

            suspend fun applySize(c: Int, r: Int) {
                emulator.resize(c, r)
                handle.bumpVersion()
                try {
                    withContext(Dispatchers.IO) {
                        handle.shell?.resize(c, r, (c * charW).toInt(), (r * lineH).toInt())
                    }
                } catch (_: Exception) { }
            }
            Column(Modifier.fillMaxSize()) {
                // Fullscreen sizing (vim/htop): the PTY size MUST come from
                // the terminal viewport only — never from the outer box that
                // also holds the bottom tab strip + extra-keys bar. The old
                // code measured the outer BoxWithConstraints, so the server
                // rendered more rows than visible: the bottom rows hid behind
                // the strip/keys (scroll to see bottom = lose the top).
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                    val gridDensity = LocalDensity.current
                    val availW = with(gridDensity) { maxWidth.toPx() }
                    val availH = with(gridDensity) { maxHeight.toPx() }
                    val wantCols = ((availW - sidePadPx * 2) / charW).toInt().coerceIn(20, 256)
                    val wantRows = (availH / lineH).toInt().coerceIn(8, 64)
                    // Refit at SETTLE, never per-frame. Sizes stream every animation
                    // frame while the keyboard slides; reflowing per frame (buffer
                    // rebuild + full Canvas redraw + window-change packet) pegged
                    // the CPU and froze scrolling until settle. Layout (dock height,
                    // viewport, scroll) still tracks live — only the expensive
                    // reflow waits for 150ms quiet.
                    val wantSize = wantCols to wantRows
                    val latestWant by rememberUpdatedState(wantSize)
                    LaunchedEffect(wantSize) {
                        if (sizedOnce) delay(150)
                        val (c, r) = latestWant
                        if (c == emulator.cols && r == emulator.rows) {
                            sizedOnce = true
                            return@LaunchedEffect
                        }
                        applySize(c, r)
                        sizedOnce = true
                    }
                    LaunchedEffect(status) {
                        // Fresh shells start at 80x24: correct the server at once.
                        // Keyed on status (shell itself is not observable): fires on
                        // connect and on rotate-while-connected via refit above.
                        if (status != "connected") return@LaunchedEffect
                        val s = handle.shell ?: return@LaunchedEffect
                        try {
                            withContext(Dispatchers.IO) {
                                s.resize(emulator.cols, emulator.rows, (emulator.cols * charW).toInt(), (emulator.rows * lineH).toInt())
                            }
                        } catch (_: Exception) { }
                    }
                    TerminalView(
                        emulator = emulator,
                        version = tick,
                        fontSp = fontSp,
                        cell = charW to lineH,
                        fontFamily = fontFamily,
                        cursor = termCursor,
                        cursorBlink = termBlink,
                        onTap = {
                            if (!boxMode && inputAlive) {
                                focusRequester.requestFocus()
                                keyboard?.show()
                            }
                        },
                        onCopySelection = { text ->
                            scope.launch {
                                clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("terminal", text)))
                            }
                        },
                        onPasteSelection = { text ->
                            // Desktop parity: same funnel as BaseTerminalTab.paste
                            // (newline fold, replace, trim, warn, bracketed).
                            paste(text)
                        },
                        onMouseReport = { bytes ->
                            // Any input consumes a standing reconnect offer
                            // (then bytes drop until the new shell is up).
                            if (!consumeReconnectOffer()) mouseQueue.trySend(bytes)
                        },
                        sidePadPx = sidePadPx,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                // tabsLocation=bottom: strip between the grid and the extra
                // keys — a layout sibling, so the grid shrinks instead of
                // sliding behind it. Profile-scoped like the top strip.
                if (tabLoc == TabLocation.BOTTOM) {
                    ProfileChrome(profileColors) {
                    SessionTabStrip(
                        sessions = tabs,
                        selectedId = sessionId,
                        titleOf = ::tabTitleOf,
                        colorOf = ::tabColorOf,
                        onSelect = { if (it != sessionId) onOpenSession(it) },
                        onCloseRequest = ::requestTabClose,
                        onNew = ::handleNewTab,
                        scroll = stripScroll,
                        showOptionsOnSelected = hideHeader,
                        tabMenuFor = tabMenuFor,
                        onOptionsOpen = { tabMenuFor = it },
                        onOptionsDismiss = { tabMenuFor = null },
                        containerColor = tabBarBg,
                        selectedTabColor = stageBg,
                        selectedTabContent = stageFg,
                        unselectedTabContent = stageFg.copy(alpha = 0.6f),
                        squareMergeTop = true,
                        optionsContent = {
                            SessionOptionsItems(
                                hasShell = hasShell,
                                fontSp = fontSp,
                                showKeys = showKeys,
                                boxMode = boxMode,
                                onDismiss = { tabMenuFor = null },
                                onDisconnect = { requestDisconnect() },
                                onSftp = { showSftp = true },
                                onClear = { emulator.clear(); handle.bumpVersion() },
                                onFontDown = { setFont(fontSp - 1f) },
                                onFontUp = { setFont(fontSp + 1f) },
                                onToggleKeys = { showKeys = !showKeys },
                                onToggleBoxMode = { boxMode = !boxMode },
                                onSettings = onSettings,
                                onHome = { goBack() },
                            )
                        },
                    )
                    } // ProfileChrome (tab ⋮ menus follow profile scheme)
                }
                // Docked extra-keys bar (user-editable layout, same composable
                // as the editor preview): layout sibling below the grid, so
                // the grid can never slide behind it. Profile-scoped like the
                // top bar: background + key labels follow the session profile
                // scheme, not the global app theme.
                if (!boxMode && showKeys) {
                    ProfileChrome(profileColors) {
                        ExtraKeysBar(
                            layout = keyLayout,
                            enabled = inputAlive,
                            ctrlActive = ctrlSticky,
                            altActive = altSticky,
                            onSendSteps = { sendKeySteps(it) },
                            onRepeatSteps = { sendKeySteps(it) },
                            onToggleCtrl = { ctrlSticky = !ctrlSticky },
                            onToggleAlt = { altSticky = !altSticky },
                            modifier = Modifier.onSizeChanged { dockedBarH = it.height.toFloat() },
                        )
                    }
                }
                if (boxMode) {
                    ProfileChrome(profileColors) {
                        BoxModeBar(
                            boxInput = boxInput,
                            onInput = { boxInput = it },
                            inputAlive = inputAlive,
                            onSend = {
                                // Box send bypasses sendRaw: intercept here.
                                if (consumeReconnectOffer()) {
                                    boxInput = ""
                                } else {
                                    val line = boxInput
                                    boxInput = ""
                                    scope.launch {
                                        try {
                                            withContext(Dispatchers.IO) { handle.shell?.send(line) }
                                        } catch (e: Exception) {
                                            sessionViewModel.markSendFailed(sessionId, "Send failed: ${e.message}")
                                        }
                                    }
                                }
                            },
                            onDocked = { dockedBarH = it },
                        )
                    }
                }
            }
        }
        if (!boxMode) {
            // Hidden pipe: a 1dp state-based field under the platform
            // interceptor (SshInputPipe) — Termux's connection, not the
            // state's: the IME-facing buffer stays empty, commits and
            // deletes reach the shell as events. Enter (Done action or
            // committed newline) sends CR like a terminal. Hardware keys
            // never become connection calls (handled in onKeyEvent below):
            // the two paths are mutually exclusive per press.
            val pipeInterceptor = remember {
                SshInputInterceptor(
                    view,
                    onCommitText = { text, submitted ->
                        if (text.isNotEmpty()) {
                            // Keyboard-driven paste (GBoard/SwiftKey
                            // clipboard): a commit carrying line breaks or
                            // ESC is a paste, not typing — route it through
                            // the desktop paste funnel (fold, replace, trim,
                            // warn, bracketed). Plain typing commits stay on
                            // sendCooked: routing those would trim meaningful
                            // spaces (GBoard's trailing auto-space) and
                            // misfire the multiline dialog.
                            if (text.any { it == '\r' || it == '\n' || it == '\u001B' }) paste(text)
                            else sendCooked(text)
                        }
                        if (submitted) resetImeLine()
                    },
                    onDelete = { n -> repeat(n) { sendRaw(DEL) } },
                    onForwardDelete = { n -> repeat(n) { sendRaw(FWD) } },
                    onSpecial = { seq -> sendSpecial(seq) },
                    onEditorAction = {
                        sendRaw(CR)
                        resetImeLine()
                    },
                )
            }
            InterceptPlatformTextInput(pipeInterceptor) {
                BasicTextField(
                    state = pipeState,
                    keyboardOptions = KeyboardOptions(
                        // Plain text here: the interceptor forces TYPE_NULL
                        // (Termux default — no strip, no composing tricks, no
                        // password-manager overlay, no number row) and keeps
                        // the Done action. Trade-off: gesture/swipe typing is
                        // off in this invisible pipe; tap-typing unaffected.
                        keyboardType = KeyboardType.Text,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Done,
                    ),
                    modifier = Modifier.size(1.dp).focusRequester(focusRequester)
                        .onKeyEvent { ev ->
                            // Hardware keys never become connection calls:
                            // field them here (Termux: onKeyDown). Printable
                            // keys go cooked like typed text; the two paths
                            // (this + the pipe) are mutually exclusive.
                            if (ev.type != KeyEventType.KeyDown) false
                            else when {
                                ev.key == Key.Backspace -> {
                                    sendRaw(DEL)
                                    true
                                }
                                ev.key == Key.Enter || ev.key == Key.NumPadEnter -> {
                                    sendRaw(CR)
                                    resetImeLine()
                                    true
                                }
                                else -> ev.nativeKeyEvent.getUnicodeChar().takeIf { it != 0 }?.let { uni ->
                                    sendCooked(uni.toChar().toString())
                                    true
                                } ?: false
                            }
                    },
                )
            }
        }
    }

    if (showSftp) {
        ProfileChrome(profileColors) {
            SftpSheet(
                sessionViewModel = sessionViewModel,
                sessionId = sessionId,
                onDismiss = { showSftp = false },
            )
        }
    }

    if (showCloseConfirm) {        AlertDialog(
            onDismissRequest = { showCloseConfirm = false },
            title = { Text("Disconnect?") },
            text = { Text("\"${profile.name}\" is still connected.") },
            confirmButton = {
                TextButton(
                    onClick = { showCloseConfirm = false; doDisconnectAndBack() },
                ) { Text("Disconnect", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showCloseConfirm = false }) { Text("Cancel") }
            },
        )
    }

    // Desktop BaseTerminalTab.paste parity: "Paste multiple lines?" warning
    // (detail = data.slice(0,1000), Paste/Cancel), shown outside the alt
    // screen only. Pending data already holds the folded/pre-trimmed text.
    if (pendingPasteData != null) {
        AlertDialog(
            onDismissRequest = {
                pendingPasteData = null
                pendingPastePreview = ""
            },
            title = { Text("Paste multiple lines?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("You are about to paste multiple lines. Continue?")
                    if (pendingPastePreview.isNotEmpty()) {
                        androidx.compose.foundation.layout.Box(
                            Modifier.background(
                                MaterialTheme.colorScheme.surfaceContainerHighest,
                                androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
                            ).padding(8.dp),
                        ) {
                            Text(
                                pendingPastePreview,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { confirmPendingPaste() }) { Text("Paste") }
            },
            dismissButton = {
                TextButton(onClick = {
                    pendingPasteData = null
                    pendingPastePreview = ""
                }) { Text("Cancel") }
            },
        )
    }

    // Desktop hostKeyPromptModal parity: unknown vs changed (MITM warning +
    // previous fingerprint), three actions: remember / once / disconnect.
    hostKeyPrompt?.let { prompt ->
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Host key verification") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (prompt.mismatched) {
                        Text(
                            "Warning: the host key of ${prompt.host}:${prompt.port} has " +
                                "changed since your last visit. This may mean someone is intercepting " +
                                "the connection, or the server was reinstalled.",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            "Last known host key fingerprint",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Text(
                            (prompt.previousDigest ?: "").let { "SHA256:$it" },
                            style = MaterialTheme.typography.bodySmall,
                        )
                    } else {
                        Text(
                            "First connection to ${prompt.host}:${prompt.port}. " +
                                "Check the fingerprint with the server administrator " +
                                "before accepting.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            "Current host key fingerprint",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            prompt.keyType,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (prompt.mismatched) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        "SHA256:${prompt.digest}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            },
            confirmButton = {
                // Desktop stacks all three actions full-width (no side-by-side
                // confirm/dismiss row with its wide gap).
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = { acceptHostKey(true) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = if (prompt.mismatched) ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                        ) else ButtonDefaults.buttonColors(),
                    ) { Text("Accept and remember key") }
                    OutlinedButton(
                        onClick = { acceptHostKey(false) },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Accept just this once") }
                    TextButton(
                        onClick = {
                            sessionViewModel.rejectHostKey(sessionId)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Disconnect", color = MaterialTheme.colorScheme.error) }
                }
            },
            dismissButton = null,
        )
        } // Column — full-bleed stage
        // Floating ⋮ (hidden header + tabs off only): the single surviving
        // chrome, opening the shared session menu. Profile-scoped so the
        // button + menu follow the session profile scheme. Drag it to park
        // it in any corner (bottom parks above the extra keys); the anchor
        // persists in ConfigDisk across restarts. Taps still open the
        // menu — only post-slop drags are consumed.
        if (hideHeader && tabLoc == TabLocation.OFF) {
            ProfileChrome(profileColors) {
            var fabBottom by remember { mutableStateOf(state.disk.fabAtBottom) }
            var fabLeft by remember { mutableStateOf(state.disk.fabAtLeft) }
            var fabDragX by remember { mutableFloatStateOf(0f) }
            var fabDragY by remember { mutableFloatStateOf(0f) }
            val fabSlopPx = with(dockDensity) { 48.dp.toPx() }
            Box(
                modifier = Modifier.fillMaxSize().padding(
                    top = 12.dp,
                    start = 12.dp,
                    end = 12.dp,
                    bottom = with(dockDensity) { (dockPx + dockedBarH).toDp() } + 12.dp,
                ),
                contentAlignment = when {
                    fabBottom && fabLeft -> Alignment.BottomStart
                    fabBottom -> Alignment.BottomEnd
                    fabLeft -> Alignment.TopStart
                    else -> Alignment.TopEnd
                },
            ) {
                var fabMenu by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier.offset { IntOffset(fabDragX.roundToInt(), fabDragY.roundToInt()) }
                        .pointerInput(fabBottom, fabLeft) {
                            detectDragGestures(
                                onDragCancel = { fabDragX = 0f; fabDragY = 0f },
                                onDragEnd = {
                                    if (!fabBottom && fabDragY > fabSlopPx) {
                                        fabBottom = true
                                        state.disk.fabAtBottom = true
                                    } else if (fabBottom && fabDragY < -fabSlopPx) {
                                        fabBottom = false
                                        state.disk.fabAtBottom = false
                                    }
                                    if (!fabLeft && fabDragX < -fabSlopPx) {
                                        fabLeft = true
                                        state.disk.fabAtLeft = true
                                    } else if (fabLeft && fabDragX > fabSlopPx) {
                                        fabLeft = false
                                        state.disk.fabAtLeft = false
                                    }
                                    fabDragX = 0f
                                    fabDragY = 0f
                                },
                            ) { change, dragAmount ->
                                change.consume()
                                fabDragX += dragAmount.x
                                fabDragY += dragAmount.y
                            }
                        },
                ) {
                    SmallFloatingActionButton(onClick = { fabMenu = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Session options")
                    }
                    DropdownMenu(expanded = fabMenu, onDismissRequest = { fabMenu = false }) {
                        SessionOptionsItems(
                            hasShell = hasShell,
                            fontSp = fontSp,
                            showKeys = showKeys,
                            boxMode = boxMode,
                            onDismiss = { fabMenu = false },
                            onDisconnect = { requestDisconnect() },
                            onSftp = { showSftp = true },
                            onClear = { emulator.clear(); handle.bumpVersion() },
                            onFontDown = { setFont(fontSp - 1f) },
                            onFontUp = { setFont(fontSp + 1f) },
                            onToggleKeys = { showKeys = !showKeys },
                            onToggleBoxMode = { boxMode = !boxMode },
                            onSettings = onSettings,
                            onHome = { goBack() },
                        )
                    }
                }
            }
            } // ProfileChrome (floating ⋮ follows profile scheme)
        }
    } // options Box overlay
    } // TabDrawerFrame

    // Tab × with warnOnClose: confirm, then the caller closes + navigates.
    if (closeTarget != null) {
        val targetTitle = tabs.find { it.sessionId == closeTarget }?.let(::tabTitleOf)
        AlertDialog(
            onDismissRequest = { closeTarget = null },
            title = { Text("Close tab?") },
            text = { Text("Close \"${targetTitle ?: "this tab"}\"? This will disconnect it.") },
            confirmButton = {
                TextButton(onClick = {
                    val t = closeTarget
                    closeTarget = null
                    if (t != null) onCloseTab(t)
                }) { Text("Close") }
            },
            dismissButton = {
                TextButton(onClick = { closeTarget = null }) { Text("Cancel") }
            },
        )
    }

    if (showNewTabSheet) {
        // Profile lists follow the active non-profile scheme (root theme) —
        // deliberately outside ProfileChrome (that one is for session chrome).
        NewTabSheet(
            state = state,
            onPick = { pid ->
                showNewTabSheet = false
                onOpenProfile(pid)
            },
            onDismiss = { showNewTabSheet = false },
        )
    }

    if (showUnlock) {
        VaultUnlockDialog(
            state = state,
            onUnlocked = {
                showUnlock = false
                if (pendingPasswordSave) {
                    pendingPasswordSave = false
                    sessionViewModel.savePendingPassword(sessionId, state)
                } else if (pendingConnect) {
                    pendingConnect = false
                    doConnect()
                }
            },
            onNoConfig = {
                showUnlock = false
                pendingConnect = false
                if (pendingPasswordSave) {
                    // Save unlock dismissed: the session is already
                    // connected — the typed password just stays session-only.
                    pendingPasswordSave = false
                    sessionViewModel.savePendingPassword(sessionId, state)
                } else {
                    sessionViewModel.close(sessionId)
                    onBack()
                }
            },
            onDismiss = {
                showUnlock = false
                pendingConnect = false
                if (pendingPasswordSave) {
                    pendingPasswordSave = false
                    sessionViewModel.savePendingPassword(sessionId, state)
                } else {
                    sessionViewModel.close(sessionId)
                    onBack()
                }
            },
            dismissible = true,
        )
    }

    // Desktop prompt-password modal parity (`Password for user@host`).
    authPrompt?.let { prompt ->
        PasswordPromptDialog(
            prompt = prompt,
            vaultPresent = state.loaded?.domain?.vault != null,
            locked = state.loaded?.needsPassphrase == true,
            onConnect = { pw, remember -> doConnectWithPassword(pw, remember) },
            onCancel = { sessionViewModel.cancelAuthPrompt(sessionId, state) },
        )
    }

    // Desktop username-prompt modal parity (`Username for host`).
    usernamePrompt?.let { prompt ->
        UsernamePromptDialog(
            prompt = prompt,
            onConnect = { name -> doConnectWithUsername(name) },
            onCancel = { sessionViewModel.cancelUsernamePrompt(sessionId) },
        )
    }
}

/**
 * Nested per-profile session chrome (follow toggle ON + the profile sets its
 * own scheme): null = follow the shared theme (no nesting). Non-null = this
 * session's chrome (top bar, tab ⋮ menus, SFTP, extra keys, command box)
 * uses the profile colors; outer lists/screens keep the non-profile scheme.
 */
@Composable
private fun ProfileChrome(
    colors: ColorScheme?,
    content: @Composable () -> Unit,
) {
    if (colors != null) MaterialTheme(colorScheme = colors) { content() } else content()
}

/**
 * Command-box bar (boxMode): input + send over the terminal. Reads theme
 * colors explicitly so it follows ProfileChrome (session profile scheme)
 * instead of the ambient root content colors.
 */
@Composable
private fun BoxModeBar(
    boxInput: String,
    onInput: (String) -> Unit,
    inputAlive: Boolean,
    onSend: () -> Unit,
    onDocked: (Float) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth()
            .onSizeChanged { onDocked(it.height.toFloat()) },
        shape = RectangleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column {
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            ) {
                OutlinedTextField(
                    value = boxInput,
                    onValueChange = onInput,
                    label = { Text("$ ") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    enabled = inputAlive,
                )
                IconButton(
                    enabled = inputAlive && boxInput.isNotBlank(),
                    onClick = onSend,
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/**
 * Shared session-options menu items (ColumnScope receiver: DropdownMenuItem
 * needs it). The header ⋮, the active tab's ⋮ (hidden header), and the
 * floating ⋮ (hidden header + tabs off) all render these — one item list,
 * three anchors. [onDisconnect] honors warnOnClose via requestDisconnect;
 * Settings/Profile list cover the header buttons lost in hidden mode.
 */
@Composable
private fun ColumnScope.SessionOptionsItems(
    hasShell: Boolean,
    fontSp: Float,
    showKeys: Boolean,
    boxMode: Boolean,
    onDismiss: () -> Unit,
    onDisconnect: () -> Unit,
    onSftp: () -> Unit,
    onClear: () -> Unit,
    onFontDown: () -> Unit,
    onFontUp: () -> Unit,
    onToggleKeys: () -> Unit,
    onToggleBoxMode: () -> Unit,
    onSettings: () -> Unit,
    onHome: () -> Unit,
    // Drawer ⋮ passes false: the drawer footer already pins Profile list
    // + Settings, so the menu skips its own copies.
    showFooter: Boolean = true,
) {
    DropdownMenuItem(
        text = { Text("Disconnect") },
        onClick = { onDismiss(); onDisconnect() },
    )
    DropdownMenuItem(
        text = { Text("SFTP") },
        enabled = hasShell,
        onClick = { onDismiss(); onSftp() },
    )
    DropdownMenuItem(
        text = { Text("Clear") },
        onClick = { onDismiss(); onClear() },
    )
    DropdownMenuItem(
        text = { Text(if (boxMode) "Switch to direct typing" else "Switch to command box") },
        onClick = { onDismiss(); onToggleBoxMode() },
    )
    DropdownMenuItem(
        text = { Text("Decrease font size") },
        onClick = { onDismiss(); onFontDown() },
    )
    DropdownMenuItem(
        text = { Text("Increase font size") },
        onClick = { onDismiss(); onFontUp() },
    )
    DropdownMenuItem(
        text = { Text(if (showKeys) "Hide extra keys" else "Show extra keys") },
        onClick = { onDismiss(); onToggleKeys() },
    )
    if (showFooter) {
        HorizontalDivider()
        DropdownMenuItem(
            text = { Text("Settings") },
            onClick = { onDismiss(); onSettings() },
        )
        DropdownMenuItem(
            text = { Text("Profile list") },
            onClick = { onDismiss(); onHome() },
        )
    }
}

/**
 * Desktop prompt-password modal parity: `Password for user@host` with the
 * stored password pre-filled and a remember checkbox. Connect retries once
 * with the typed password; success + remember stores it (vault, or the
 * profile literal without one), a failed retry forgets the wrong stored
 * password (desktop total-failure parity). Cancel lands on the error card.
 */
@Composable
private fun PasswordPromptDialog(
    prompt: AuthPrompt,
    vaultPresent: Boolean,
    locked: Boolean,
    onConnect: (password: String, remember: Boolean) -> Unit,
    onCancel: () -> Unit,
) {
    val passwordState = remember(prompt) { TextFieldState(prompt.prefill ?: "") }
    val password = passwordState.text.toString()
    var showPassword by remember(prompt) { mutableStateOf(false) }
    var remember by remember(prompt) { mutableStateOf(true) }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Password for ${prompt.user}@${prompt.host}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(prompt.error, color = MaterialTheme.colorScheme.error)
                OutlinedSecureTextField(
                    state = passwordState,
                    label = { Text("Password") },
                    modifier = Modifier.fillMaxWidth(),
                    textObfuscationMode = if (showPassword) TextObfuscationMode.Visible
                    else TextObfuscationMode.Hidden,
                    // Keep password keyboard (no predictions) even while revealed.
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (showPassword) "Hide password" else "Show password",
                            )
                        }
                    },
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = remember, onCheckedChange = { remember = it })
                    Text("Remember password", modifier = Modifier.weight(1f))
                }
                Text(
                    when {
                        !vaultPresent -> "It will be stored in the profile."
                        locked -> "Unlock the vault after connecting to save it."
                        else -> "It will be saved to the vault."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(
                enabled = password.isNotEmpty(),
                onClick = { onConnect(password, remember) },
            ) { Text("Connect") }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text("Cancel") } },
    )
}

/**
 * Desktop username-prompt modal parity: `Username for host` with a plain
 * text field. Connect retries once with the typed name (session-local, never
 * persisted); Cancel lands on the error card with the cause stated.
 */
@Composable
private fun UsernamePromptDialog(
    prompt: UsernamePrompt,
    onConnect: (username: String) -> Unit,
    onCancel: () -> Unit,
) {
    var username by remember(prompt) { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Username for ${prompt.host}") },
        text = {
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            )
        },
        confirmButton = {
            Button(
                enabled = username.isNotBlank(),
                onClick = { onConnect(username.trim()) },
            ) { Text("Connect") }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text("Cancel") } },
    )
}

// ASCII-safe escape constants (never raw control bytes in source).
private val DEL = 127.toChar().toString()
private val CR = 13.toChar().toString()

/** Forward (rightward) delete: the DEL preset's twin for after-cursor cuts. */
private val FWD = 27.toChar().toString() + "[3~"
