package com.ferhatsanli.comapp

import com.ferhatsanli.comapp.ui.glass.GlassSectionHeader
import com.ferhatsanli.comapp.ui.glass.GlassIconAction
import androidx.compose.material.icons.filled.Add
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import com.ferhatsanli.comapp.ui.glass.GlassTextField
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.scaleOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.height
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.Image
import android.util.Base64
import android.graphics.BitmapFactory
import android.content.Intent
import android.content.Context
import android.content.res.Configuration
import java.util.Locale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.annotation.StringRes
import android.content.res.Resources
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.Canvas
import com.ferhatsanli.comapp.ui.glass.GlassContentButton
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import kotlin.math.roundToInt
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.google.firebase.database.ServerValue
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.ferhatsanli.comapp.ui.glass.GlassBottomNavItem
import com.ferhatsanli.comapp.ui.glass.GlassButton
import com.ferhatsanli.comapp.ui.glass.GlassCard
import com.ferhatsanli.comapp.ui.glass.GlassChip
import com.ferhatsanli.comapp.ui.glass.GlassColors
import com.ferhatsanli.comapp.ui.glass.GlassCommandCard
import com.ferhatsanli.comapp.ui.glass.GlassFolderRow
import com.ferhatsanli.comapp.ui.glass.GlassIconButton
import com.ferhatsanli.comapp.ui.glass.GlassFieldShape
import com.ferhatsanli.comapp.ui.glass.GlassNavSurface
import com.ferhatsanli.comapp.ui.glass.CommandLight
import com.ferhatsanli.comapp.ui.glass.CommandStatusLight
import com.ferhatsanli.comapp.ui.glass.GlassProgressBar
import com.ferhatsanli.comapp.ui.glass.ChartPoint
import com.ferhatsanli.comapp.ui.glass.GlassLineChart
import com.ferhatsanli.comapp.ui.glass.GlassSwitchRow
import com.ferhatsanli.comapp.ui.glass.GlassScreen
import com.ferhatsanli.comapp.ui.glass.LocalGlassPalette
import com.ferhatsanli.comapp.ui.glass.ReorderableColumn
import com.ferhatsanli.comapp.ui.glass.drawCommandsIcon
import com.ferhatsanli.comapp.ui.glass.drawSettingsIcon
import com.ferhatsanli.comapp.ui.glass.drawDownloadIcon
import com.ferhatsanli.comapp.ui.glass.drawNetworkIcon
import com.ferhatsanli.comapp.ui.glass.drawNextTrackIcon
import com.ferhatsanli.comapp.ui.glass.drawPlayPauseIcon
import com.ferhatsanli.comapp.ui.glass.drawPreviousTrackIcon
import com.ferhatsanli.comapp.ui.glass.drawPowerIcon
import com.ferhatsanli.comapp.ui.glass.drawReorderIcon
import com.ferhatsanli.comapp.ui.glass.glassTextFieldColors
import com.ferhatsanli.comapp.ui.theme.ComAppTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private data class SleepRequest(val minutes: Int?)

private data class NetworkDevice(val mac: String, val ip: String, val name: String)

/**
 * What a card is for, which decides where it goes in landscape:
 * - [INTERACTIVE]: something to tap, type into or switch (a command, a setting). Shown in the
 *   left pane, in the open category.
 * - [INFO]: only shows information. Never in the left pane: the category lists a button for
 *   it there, and the card itself opens in the right pane, under the connection card.
 *
 * Every new card gets one of these - decide it when the card is made.
 */
private enum class CardKind { INTERACTIVE, INFO }

/** Every card that can be moved around in reorder mode; the names are what gets saved. */
private enum class CardId(val kind: CardKind, val capability: String? = null, val developerOnly: Boolean = false) {
    PING(CardKind.INTERACTIVE),
    SPEAK(CardKind.INTERACTIVE, "speak"),
    MEDIA(CardKind.INTERACTIVE, "media"),
    APPS(CardKind.INTERACTIVE, "apps"),
    // Sleep, Restart and Shutdown in one card; each part hides when the computer can't do it.
    POWER_CONTROLS(CardKind.INTERACTIVE, "shutdown"),
    POWER_MODE(CardKind.INTERACTIVE, "powerMode"),
    SCAN(CardKind.INTERACTIVE, "scan"),
    DEVICES(CardKind.INFO, "scan"),
    DOWNLOAD_ADD(CardKind.INTERACTIVE, "downloads"),
    DOWNLOAD_LIST(CardKind.INFO, "downloads"),
    DOWNLOAD_LIMIT(CardKind.INTERACTIVE, "downloads"),
    CONSOLE(CardKind.INTERACTIVE), // the Console category has its own tool list in landscape
    TAILSCALE(CardKind.INTERACTIVE, "tailscale"),
    SYSTEM_UPDATE(CardKind.INTERACTIVE, "systemUpdate"),
    // Developer Mode only; it says itself when the computer has no adb (AdbCard.kt).
    ADB(CardKind.INTERACTIVE, developerOnly = true),
    POWER_HISTORY(CardKind.INFO, "powerHistory"),
    RECENT_COMMANDS(CardKind.INFO), // Console: in landscape it's one of the Console tools
}

/**
 * Card groups, in their default order. The user can reorder both the categories and the cards
 * inside each one; [cards] is only the starting order.
 */
private enum class Category(
    @StringRes val label: Int,
    @StringRes val contents: Int,
    val accent: Color,
    val cards: List<CardId>,
    val icon: DrawScope.(Color) -> Unit,
) {
    COMMANDS(
        R.string.cat_commands,
        R.string.cat_commands_sub,
        GlassColors.Blue,
        listOf(CardId.SPEAK, CardId.MEDIA, CardId.APPS, CardId.SYSTEM_UPDATE, CardId.ADB),
        { tint -> drawCommandsIcon(tint) },
    ),
    POWER(
        R.string.cat_power,
        R.string.cat_power_sub,
        GlassColors.Amber,
        listOf(CardId.POWER_CONTROLS, CardId.POWER_MODE, CardId.POWER_HISTORY),
        { tint -> drawPowerIcon(tint) },
    ),
    NETWORK(
        R.string.cat_network,
        R.string.cat_network_sub,
        GlassColors.Neutral,
        listOf(CardId.PING, CardId.SCAN, CardId.TAILSCALE, CardId.DEVICES),
        { tint -> drawNetworkIcon(tint) },
    ),
    DOWNLOADS(
        R.string.cat_downloads,
        R.string.cat_downloads_sub,
        GlassColors.Indigo,
        listOf(CardId.DOWNLOAD_ADD, CardId.DOWNLOAD_LIST, CardId.DOWNLOAD_LIMIT),
        { tint -> drawDownloadIcon(tint) },
    ),
    // Settings is a tab like the others; it shows SettingsContent instead of cards. (The Console
    // it replaced in the bar now slides up from under the bar, in Developer Mode.)
    SETTINGS(
        R.string.settings_title, R.string.cat_settings_sub, GlassColors.Violet, emptyList(),
        { tint -> drawSettingsIcon(tint) },
    ),
}

/**
 * What's open in the landscape right pane besides the usual info cards: one info card of the
 * open category (on top of them). The connection card stays above all of it.
 */
private sealed interface RightPaneView {
    data class Info(val card: CardId) : RightPaneView
}

/** Where the Speak language choice is kept on the phone. */
private const val SPEECH_PREFS = "speech"
private const val APPS_PREFS = "apps"
private const val SETTINGS_PREFS = "settings"

/** The two editable rows of the Apps card. */
internal enum class AppSection { FAVORITES, RECENT }
private const val SPEECH_LANGUAGE_KEY = "language"

/** How long to wait for the keyboard to slide in before scrolling the Speak field above it. */
private const val SPEAK_FIELD_SCROLL_DELAY_MILLIS = 300L
// How long the slider keeps showing a sent volume while waiting for the agent to report it.
private const val VOLUME_CONFIRM_TIMEOUT_MILLIS = 8_000L
// How long the status light stays green or red before it fades out.
private const val COMMAND_LIGHT_HOLD_MILLIS = 2_000L
private const val APP_GRID_COLUMNS = 4
// How long a tile removed from Recent takes to fade out before the row closes up.
private const val RECENT_REMOVE_MILLIS = 180L
// The Rules accept device names up to this long.
private const val MAX_DEVICE_NAME_LENGTH = 60

/** Key of the category order in [CardOrderStore]; each category's cards are saved under its name. */
private const val CATEGORY_ORDER_KEY = "categories"

/** One entry of /downloads/latest (see the agent's downloads.py). */
private data class DownloadItem(
    val id: String,
    val name: String,
    val kind: String,
    val state: String,
    val totalBytes: Long,
    val doneBytes: Long,
    val downBps: Long,
    val upBps: Long,
    val etaSec: Long?,
    val error: String?,
)

private data class PowerSnapshot(
    val reportedAt: Long?,
    val usagePercent: Double?,
    val tempC: Long?,
    val packageWatts: Double?,
    val coreFreqMhz: List<Long>,
    val batteryPercent: Long?,
    val fanRpm: Long?,
    val ecTempC: Long?,
    val powerMode: String?,
    val tailscale: String?,
    /** ON while the graphical desktop runs; OFF in text mode (power save). */
    val desktop: String?,
    /** A Mac kept awake by `caffeinate` (null where the agent doesn't report it). */
    val caffeinate: Boolean? = null,
    /** The computer's IPv4 address on its local network (null when it has none or an older agent). */
    val lanIp: String? = null,
)

/** One /power/history sample: CPU usage (%) and package power (W), either may be missing. */
private data class PowerSample(val timeMs: Long, val cpu: Float?, val watts: Float?)

/** The ranges the Power history charts can show. */
private enum class HistoryRange(val label: String, val millis: Long) {
    HOUR("1 h", 60 * 60_000L),
    SIX_HOURS("6 h", 6 * 60 * 60_000L),
    DAY("24 h", 24 * 60 * 60_000L),
}

/** How long the Apply button keeps its light while waiting for the server to pick up the new limit. */
private const val LIMIT_APPLY_WAIT_MILLIS = 30_000L

// Rough, all-in Dutch household electricity price (energy tax + VAT included),
// checked 2026-10-27 against the daily average on energievergelijk.nl. This is
// only for a ballpark "what does this cost" estimate next to the live reading,
// not a real tariff — edit this constant if you want a sharper number.
private const val ELECTRICITY_PRICE_EUR_PER_KWH = 0.324

private const val PENDING_WARNING_MILLIS = 15_000L

// Portrait tab swipe: a drag over this share of the screen width, or a fling faster than this,
// switches to the neighbouring tab. While dragging, the cards follow the finger at a reduced
// rate (less at the first/last tab, where there is nothing to switch to).
private const val TAB_SWIPE_DISTANCE_FRACTION = 0.22f
private const val TAB_SWIPE_VELOCITY_DP_PER_S = 400f
private const val TAB_SWIPE_FOLLOW = 0.35f
private const val TAB_SWIPE_FOLLOW_AT_EDGE = 0.12f

/** Log lines the Console shows at first, and how many more each "Show more" adds. */
private const val CONSOLE_PAGE_ENTRIES = 10

/** Running downloads first, finished ones last. */
private fun downloadStateOrder(state: String): Int = when (state) {
    "DOWNLOADING" -> 0
    "SEEDING" -> 1
    "QUEUED" -> 2
    "PAUSED" -> 3
    "FAILED" -> 4
    else -> 5
}

/** The last characters of a Firebase push ID - enough to tell commands apart in the log. */
private fun shortId(id: String): String = id.takeLast(6)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (AppLog.init(this)) {
            AppLog.info("App", "Started v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
        }
        enableEdgeToEdge()
        // A rotation recreates the activity with the same intent - it was already handled.
        if (savedInstanceState == null) IncomingDownloads.accept(this, intent)
        val auth = FirebaseAuth.getInstance()
        // The database address comes from google-services.json.
        val database = FirebaseDatabase.getInstance()
        setContent {
            ComAppTheme {
                GlassScreen {
                    ComAppScreen(auth = auth, database = database)
                }
            }
        }
    }

    // A realtime connection counts toward the Firebase plan's limit: hold it only on screen.
    override fun onStart() {
        super.onStart()
        FirebaseDatabase.getInstance().goOnline()
    }

    override fun onStop() {
        FirebaseDatabase.getInstance().goOffline()
        super.onStop()
    }

    // singleTask: a link shared while the app is already open arrives here.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        IncomingDownloads.accept(this, intent)
    }
}

@Composable
private fun ComAppScreen(auth: FirebaseAuth, database: FirebaseDatabase) {
    var user by remember { mutableStateOf(auth.currentUser) }
    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { user = it.currentUser }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val signedIn = user
    if (signedIn == null) {
        SignInScreen(auth)
    } else {
        SignedInScreen(user = signedIn, auth = auth, database = database)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PingScreen(user: FirebaseUser, device: Device, database: FirebaseDatabase, onDeviceMenu: () -> Unit) {
    // Everything about this computer lives under one node (docs/data-model.md).
    val dataPath = Devices.dataPath(user.uid, device.id)
    fun dataRef(path: String): DatabaseReference = database.getReference("$dataPath/$path")

    var connected by remember { mutableStateOf<Boolean?>(null) }
    var commandId by remember { mutableStateOf<String?>(null) }
    var commandStatus by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var errorCode by remember { mutableStateOf<String?>(null) }
    var sending by remember { mutableStateOf(false) }
    var commandAction by remember { mutableStateOf(PingProtocol.ACTION) }
    var speakText by rememberSaveable { mutableStateOf("") }
    var sleepRequest by remember { mutableStateOf<SleepRequest?>(null) }
    var shutdownRequested by remember { mutableStateOf(false) }
    var restartRequested by remember { mutableStateOf(false) }
    var cancelUpdateRequested by remember { mutableStateOf(false) }
    var agentUpdateRequested by remember { mutableStateOf(false) }
    // Update server app: how the last one ended (a result or an error code), and the version
    // it started from, so the card can say when the new version has come up.
    var agentUpdateOutcome by remember { mutableStateOf<String?>(null) }
    var agentUpdateFrom by remember { mutableStateOf<String?>(null) }
    // ADB card: how the last ADB_CONNECT ended, with adb's own last line.
    var adbOutcome by remember { mutableStateOf<AdbConnect.Outcome?>(null) }
    var updateLogOpen by rememberSaveable { mutableStateOf(false) }
    // Caffeinate: what the switch was just set to, until the agent reports the real state.
    var caffeinateWanted by remember { mutableStateOf<Boolean?>(null) }
    var requestedPowerMode by remember { mutableStateOf<String?>(null) }
    // Portrait: which bottom-nav tab is active.
    var selectedCategory by rememberSaveable { mutableStateOf(Category.COMMANDS) }
    // How far the tab content is pulled sideways by a swipe that's still in progress.
    val tabSwipeOffset = remember { Animatable(0f) }
    // Landscape: the category "folder" that's open in the left pane, or null for the category
    // list itself. [openProgress] is 1 when that folder is fully on screen and 0 when it's slid
    // away to the right; dragging it with a swipe-back gesture moves it in between.
    var openCategory by rememberSaveable { mutableStateOf<Category?>(null) }
    // Console: show only warnings and errors.
    var consoleErrorsOnly by rememberSaveable { mutableStateOf(false) }
    // Landscape: the open category's info card shown in the right pane, if any.
    var openInfoCard by rememberSaveable { mutableStateOf<CardId?>(null) }

    // Reorder mode, and the user's saved order of categories and of the cards in each one.
    val context = LocalContext.current
    // Texts in the app's language; log lines always use [englishRes], so the Console stays English.
    val res = context.resources
    val englishRes = remember(context) {
        context.createConfigurationContext(Configuration(context.resources.configuration).apply { setLocale(Locale.ENGLISH) })
            .resources
    }
    val focusManager = LocalFocusManager.current
    val orderStore = remember { CardOrderStore(context) }
    // Apps: what the computer can open, and what was opened lately (remembered per computer).
    var serverApps by remember { mutableStateOf<List<ServerApp>?>(null) }
    var appQuery by remember { mutableStateOf("") }
    var showAllApps by remember { mutableStateOf(false) }
    // Editing Favorites or Recent: each app gets a red ✕; a tapped one fades out, then leaves.
    var editingSection by remember { mutableStateOf<AppSection?>(null) }
    var removingApps by remember { mutableStateOf(emptySet<String>()) } // "SECTION:bundleId"
    // Favorites: the user's own deck of apps for this computer, and how many rows it has.
    val settingsPrefs = remember { context.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE) }
    var favoriteRows by remember {
        mutableStateOf(FavoriteApps.clampRows(settingsPrefs.getInt("favoriteRows", FavoriteApps.DEFAULT_ROWS)))
    }
    var pickingFavorite by remember { mutableStateOf(false) }
    // Settings, which slides up from under the bottom bar.
    // The Console (Developer Mode): slides up from under the bottom bar.
    val consoleSheet = rememberSettingsSheetState()
    // The small pill on the bottom bar: swipe up (or tap) for the Console.
    val consoleHandle: @Composable () -> Unit = {
        SheetHandle(
            description = stringResource(R.string.console_handle),
            openLabel = stringResource(R.string.console_open),
            onOpen = consoleSheet::open,
        )
    }

    val appsPrefs = remember { context.getSharedPreferences(APPS_PREFS, Context.MODE_PRIVATE) }
    var recentApps by remember(device.id) {
        mutableStateOf(ServerApps.decode(appsPrefs.getString("recent.${device.id}", null)))
    }
    var favoriteApps by remember(device.id) {
        mutableStateOf(ServerApps.decode(appsPrefs.getString("favorites.${device.id}", null), limit = FavoriteApps.MAX_ROWS * APPS_PER_ROW))
    }
    // Speak: the language the laptop reads the text in, remembered on the phone.
    val speechPrefs = remember { context.getSharedPreferences(SPEECH_PREFS, Context.MODE_PRIVATE) }
    var speakLanguage by remember {
        mutableStateOf(
            if (speechPrefs.getString(SPEECH_LANGUAGE_KEY, null) == PingProtocol.LANGUAGE_EN) {
                PingProtocol.LANGUAGE_EN
            } else {
                PingProtocol.LANGUAGE_TR
            },
        )
    }
    val savedOrders = remember { orderStore.load() }
    var reordering by remember { mutableStateOf(false) }
    var categoryOrder by remember {
        mutableStateOf(CardOrder.apply(savedOrders[CATEGORY_ORDER_KEY], Category.entries.toList()) { it.name })
    }
    // Developer Mode (Settings) shows the Console, the Realtime Database and Latest command cards
    // and the version under the computer's name; off, the app shows only what a user needs.
    var developerMode by remember { mutableStateOf(settingsPrefs.getBoolean("developerMode", false)) }
    // Queue until awake (Commands tab): stays on until turned off, across app restarts.
    var queueOn by remember { mutableStateOf(QueueSwitch.load(settingsPrefs)) }
    val shownCategories = categoryOrder
    val cardOrders = remember {
        mutableStateMapOf<Category, List<CardId>>().apply {
            Category.entries.forEach { category ->
                // Before 2.2 Sleep and Shutdown were two cards; the merged one takes Sleep's place.
                val saved = savedOrders[category.name]?.map { if (it == "SLEEP") CardId.POWER_CONTROLS.name else it }
                put(category, CardOrder.apply(saved, category.cards) { it.name })
            }
        }
    }
    val openProgress = remember { Animatable(if (openCategory != null) 1f else 0f) }
    LaunchedEffect(developerMode) {
        // Turned off while the Console was up: put it away.
        if (!developerMode) consoleSheet.close()
    }
    var sleepHours by rememberSaveable { mutableStateOf("0") }
    var sleepMinutes by rememberSaveable { mutableStateOf("30") }
    var networkDevices by remember { mutableStateOf<List<NetworkDevice>>(emptyList()) }
    // The user's own names for devices, by MAC (long press a device in "On the network").
    var deviceNames by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var renaming by remember { mutableStateOf<NetworkDevice?>(null) }
    var networkScannedAt by remember { mutableStateOf<Long?>(null) }
    var powerSnapshot by remember { mutableStateOf<PowerSnapshot?>(null) }
    // Media: the output volume the agent last reported (null until it has), and the slider's
    // position while the user drags it.
    var mediaVolume by remember { mutableStateOf<Int?>(null) }
    var mediaMuted by remember { mutableStateOf(false) }
    var volumeDraft by remember { mutableStateOf<Float?>(null) }
    // The value the finger left the slider at: shown (instead of the last report) until the agent
    // reports it, and sent as soon as no other command is in flight.
    var volumeTarget by remember { mutableStateOf<Int?>(null) }
    var volumeSent by remember { mutableStateOf<Int?>(null) }
    // Downloads: the server computer's report, the saved speed limit, and the limit picked but not applied yet.
    var downloadItems by remember { mutableStateOf<List<DownloadItem>>(emptyList()) }
    var downloadsReportedAt by remember { mutableStateOf<Long?>(null) }
    var appliedLimitMbps by remember { mutableStateOf<Int?>(null) }
    var savedLimitMbps by remember { mutableStateOf<Int?>(null) }
    var chosenLimitMbps by rememberSaveable { mutableStateOf<Int?>(null) }
    var applyingLimit by remember { mutableStateOf(false) }
    // The limit was saved and the server hasn't confirmed it yet (lights the Apply button).
    var limitPending by remember { mutableStateOf(false) }
    // Which button sent the command that's on its way, so only that one shows the light.
    var activeButton by remember { mutableStateOf<String?>(null) }
    // Tailscale: the state asked for while its command is on its way.
    var requestedTailscale by remember { mutableStateOf<Boolean?>(null) }
    var powerHistory by remember { mutableStateOf<List<PowerSample>>(emptyList()) }
    var historyRange by rememberSaveable { mutableStateOf(HistoryRange.SIX_HOURS) }
    var systemUpdate by remember { mutableStateOf<SystemUpdateStatus?>(null) }
    // Power save sleep cycle (/power/cycle) and the interval picked on the Power mode card.
    var sleepCycle by remember { mutableStateOf<SleepCycleStatus?>(null) }
    var savedSleepInterval by remember { mutableStateOf<Int?>(null) }
    // A clock for "next wake" and "should have woken" lines; ticks every 30 s.
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    // Console: how many log lines are shown (10 more per "Show more"); back to 10 on a new start.
    var consoleShown by rememberSaveable { mutableIntStateOf(CONSOLE_PAGE_ENTRIES) }
    // Console: the phone's latest commands, newest first, and which ones are opened up.
    var recentCommands by remember { mutableStateOf<List<RecentCommand>>(emptyList()) }
    val expandedCommands = remember { mutableStateMapOf<String, Boolean>() }
    var downloadLink by rememberSaveable { mutableStateOf("") }
    val incomingDownload by IncomingDownloads.pending
    val sleepTotal = (sleepHours.toIntOrNull() ?: 0) * 60 + (sleepMinutes.toIntOrNull() ?: 0)
    val sleepTotalValid = sleepTotal in 1..PingProtocol.MAX_SLEEP_MINUTES
    var refreshing by remember { mutableStateOf(false) }
    val pullState = rememberPullToRefreshState()
    val scope = rememberCoroutineScope()
    // A command is on its way or being carried out by the agent.
    val commandPending = sending || commandStatus == "PENDING" || commandStatus == "PROCESSING"
    // While the server computer sleeps, commands wait in the queue - several may be sent, and
    // they all run at the next wake-up.
    val serverAsleep = sleepCycle?.sleeping == true
    // The light under the bottom bar: orange while a command is on its way, then green or red
    // for two seconds, then it fades out.
    var commandLight by remember { mutableStateOf(CommandLight.OFF) }
    LaunchedEffect(commandPending, commandStatus) {
        commandLight = CommandLightRules.next(commandLight, commandPending, commandStatus)
    }
    LaunchedEffect(commandLight) {
        if (commandLight == CommandLight.SUCCESS || commandLight == CommandLight.FAILED) {
            delay(COMMAND_LIGHT_HOLD_MILLIS)
            commandLight = CommandLight.OFF
        }
    }
    val canSend = QueueSwitch.canSend(connected, sending, commandStatus, serverAsleep, queueOn)

    // Pull-to-refresh: drop and re-open the Realtime Database connection, then wait until
    // it reports connected again (or give up after a few seconds).
    fun refreshConnection() {
        if (refreshing) return
        scope.launch {
            refreshing = true
            error = null
            database.goOffline()
            database.goOnline()
            delay(700)
            withTimeoutOrNull(8_000) { snapshotFlow { connected }.first { it == true } }
            refreshing = false
        }
    }

    // Landscape drill-down: going into a category slides its cards in from the right; going
    // back slides them out to the right again and the category list returns from the left.
    fun openCategoryFolder(category: Category) {
        openInfoCard = null
        openCategory = category
        selectedCategory = category // keep portrait's tab in sync if the phone is rotated
        scope.launch { openProgress.animateTo(1f, tween(durationMillis = 300)) }
    }

    // Portrait: step to the next (+1) or previous (-1) tab, in the user's category order.
    fun switchTab(step: Int) {
        val target = shownCategories.indexOf(selectedCategory) + step
        if (target in shownCategories.indices) selectedCategory = shownCategories[target]
    }

    fun saveOrders() {
        orderStore.save(
            mapOf(CATEGORY_ORDER_KEY to categoryOrder.map { it.name }) +
                cardOrders.map { (category, cards) -> category.name to cards.map { it.name } },
        )
    }

    // Entering reorder mode drops the keyboard (nothing inside a card can be typed into while
    // reordering); leaving it saves the order on the phone.
    fun toggleReordering() {
        if (reordering) {
            reordering = false
            saveOrders()
        } else {
            focusManager.clearFocus()
            reordering = true
            AppLog.info("Layout", "Reorder mode on")
        }
    }

    fun closeCategoryFolder() {
        openInfoCard = null
        scope.launch {
            openProgress.animateTo(0f, tween(durationMillis = 250))
            openCategory = null
        }
    }

    // [upload], if given, is written to uploads/<commandId> first; the Rules only accept a
    // torrent-file command once its upload is there.
    fun sendCommand(action: String, payload: Map<String, Any>, upload: Map<String, Any>? = null) {
        val newCommand = dataRef("commands").push()
        val id = newCommand.key
        if (id == null) {
            error = res.getString(R.string.err_no_command_id)
            AppLog.error("Command", "$action: Could not allocate a command ID.")
        } else {
            commandStatus = null
            errorCode = null
            error = null
            sending = true
            val onFailure = { exception: Exception ->
                sending = false
                error = exception.localizedMessage ?: res.getString(R.string.err_send_failed, action)
                AppLog.error("Command", "$action could not be sent: ${exception.localizedMessage}")
            }
            val queued = queueOn
            val writeCommand = {
                newCommand.setValue(QueueSwitch.mark(payload, queued))
                    .addOnSuccessListener {
                        sending = false
                        commandAction = action
                        commandId = id
                        commandStatus = "PENDING"
                        AppLog.info(
                            "Command",
                            "$action sent (${shortId(id)}), " + if (queued) "queued until the computer wakes" else "waiting for the agent",
                        )
                    }
                    .addOnFailureListener { exception -> onFailure(exception) }
            }
            if (upload == null) {
                writeCommand()
            } else {
                dataRef("uploads").child(id).setValue(upload)
                    .addOnSuccessListener { writeCommand() }
                    .addOnFailureListener { exception -> onFailure(exception) }
            }
        }
    }

    fun sendDownload(request: DownloadRequest) {
        AppLog.info("Downloads", "Asking the server computer to download \"${request.displayName}\" (${request.source})")
        sendCommand(
            DownloadProtocol.ACTION,
            DownloadProtocol.command(request),
            DownloadProtocol.upload(request),
        )
    }

    fun applyDownloadLimit(mbps: Int) {
        applyingLimit = true
        dataRef("settings/downloadLimitMbps").setValue(mbps)
            .addOnSuccessListener {
                applyingLimit = false
                limitPending = true
                AppLog.info("Downloads", "Speed limit set to ${DownloadProtocol.limitLabel(englishRes, mbps)}")
            }
            .addOnFailureListener { exception ->
                applyingLimit = false
                error = exception.localizedMessage ?: res.getString(R.string.err_save_limit)
                AppLog.error("Downloads", "Could not save the speed limit: ${exception.localizedMessage}")
            }
    }

    fun saveSleepInterval(minutes: Int) {
        dataRef(SleepCycle.SETTINGS_PATH).setValue(minutes)
            .addOnSuccessListener {
                AppLog.info("Power", "Power save checks every $minutes min (from the next sleep on)")
            }
            .addOnFailureListener { exception ->
                error = exception.localizedMessage ?: res.getString(R.string.err_save_interval)
                AppLog.error("Power", "Could not save the sleep interval: ${exception.localizedMessage}")
            }
    }

    DisposableEffect(database) {
        val connectionRef = database.getReference(".info/connected")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val now = snapshot.getValue(Boolean::class.java) ?: false
                if (now != connected) {
                    // The very first "false" at startup is just "not connected yet" - not news.
                    if (now) {
                        AppLog.info("Connection", "Connected to Firebase")
                    } else if (connected == true) {
                        AppLog.warn("Connection", "Lost the connection to Firebase")
                    }
                }
                connected = now
            }

            override fun onCancelled(databaseError: DatabaseError) {
                connected = false
                error = databaseError.message
                AppLog.error("Connection", "Connection listener cancelled: ${databaseError.message}")
            }
        }
        connectionRef.addValueEventListener(listener)
        onDispose { connectionRef.removeEventListener(listener) }
    }

    DisposableEffect(database, commandId) {
        val id = commandId
        if (id == null) {
            onDispose { }
        } else {
            val commandRef = dataRef("commands").child(id)
            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (!snapshot.exists()) return
                    val newStatus = snapshot.child("status").getValue(String::class.java)
                    val newErrorCode = snapshot.child("errorCode").getValue(String::class.java)
                    if (newStatus != commandStatus) {
                        val what = "$commandAction (${shortId(id)})"
                        when (newStatus) {
                            "PROCESSING" -> AppLog.info("Command", "$what picked up by the agent")
                            "SUCCESS" -> AppLog.info(
                                "Command",
                                "$what succeeded: ${snapshot.child("result").getValue(String::class.java)}",
                            )
                            "FAILED" -> AppLog.error("Command", "$what failed: ${newErrorCode ?: "no error code"}")
                            else -> Unit
                        }
                    }
                    commandStatus = newStatus
                    errorCode = newErrorCode
                    error = null
                    val adbAction = commandAction == AdbConnect.ACTION || commandAction == AdbConnect.RESTART_ACTION ||
                        commandAction == AdbConnect.PAIR_ACTION
                    if (adbAction && (newStatus == "SUCCESS" || newStatus == "FAILED")) {
                        adbOutcome = AdbConnect.Outcome(
                            success = newStatus == "SUCCESS",
                            errorCode = newErrorCode,
                            detail = snapshot.child("detail").getValue(String::class.java),
                            action = commandAction,
                        )
                    }
                    if (commandAction == PingProtocol.AGENT_UPDATE_ACTION) {
                        when (newStatus) {
                            "SUCCESS" -> agentUpdateOutcome = snapshot.child("result").getValue(String::class.java)
                            "FAILED" -> agentUpdateOutcome = newErrorCode ?: "AGENT_ERROR"
                            else -> Unit
                        }
                    }
                }

                override fun onCancelled(databaseError: DatabaseError) {
                    error = res.getString(R.string.err_follow_command, databaseError.message)
                    AppLog.error("Command", "Could not observe command: ${databaseError.message}")
                }
            }
            commandRef.addValueEventListener(listener)
            onDispose { commandRef.removeEventListener(listener) }
        }
    }

    DisposableEffect(database) {
        val appsRef = dataRef("apps/latest/items")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                serverApps = if (!snapshot.exists()) {
                    null
                } else {
                    snapshot.children.mapNotNull { child ->
                        val key = child.key ?: return@mapNotNull null
                        val bundleId = child.child("bundleId").getValue(String::class.java) ?: return@mapNotNull null
                        val name = child.child("name").getValue(String::class.java) ?: return@mapNotNull null
                        ServerApp(key, bundleId, name, child.child("icon").getValue(String::class.java))
                    }
                }
            }

            override fun onCancelled(databaseError: DatabaseError) {
                AppLog.warn("Apps", "Could not read the app list: ${databaseError.message}")
            }
        }
        appsRef.addValueEventListener(listener)
        onDispose { appsRef.removeEventListener(listener) }
    }

    DisposableEffect(database) {
        val namesRef = dataRef("network/aliases")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                deviceNames = snapshot.children.mapNotNull { child ->
                    val mac = child.key ?: return@mapNotNull null
                    val name = child.getValue(String::class.java) ?: return@mapNotNull null
                    mac to name
                }.toMap()
            }

            override fun onCancelled(databaseError: DatabaseError) {
                AppLog.warn("Network", "Could not read the device names: ${databaseError.message}")
            }
        }
        namesRef.addValueEventListener(listener)
        onDispose { namesRef.removeEventListener(listener) }
    }

    DisposableEffect(database) {
        val networkRef = dataRef("network/latest")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                networkScannedAt = snapshot.child("scannedAt").getValue(Long::class.java)
                networkDevices = snapshot.child("devices").children.mapNotNull { device ->
                    val mac = device.key ?: return@mapNotNull null
                    val ip = device.child("ip").getValue(String::class.java) ?: return@mapNotNull null
                    val name = device.child("name").getValue(String::class.java) ?: return@mapNotNull null
                    NetworkDevice(mac = mac, ip = ip, name = name)
                }.sortedBy { it.name.lowercase() }
            }

            override fun onCancelled(databaseError: DatabaseError) {
                // Leave the last known device list visible; this is a read-only side panel.
                AppLog.warn("Network", "Could not read the device list: ${databaseError.message}")
            }
        }
        networkRef.addValueEventListener(listener)
        onDispose { networkRef.removeEventListener(listener) }
    }

    DisposableEffect(database) {
        val powerRef = dataRef("power/latest")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) return
                val cpu = snapshot.child("cpu")
                val system = snapshot.child("system")
                powerSnapshot = PowerSnapshot(
                    reportedAt = snapshot.child("reportedAt").getValue(Long::class.java),
                    usagePercent = cpu.child("usagePercent").getValue(Double::class.java),
                    tempC = cpu.child("tempC").getValue(Long::class.java),
                    packageWatts = cpu.child("packageWatts").getValue(Double::class.java),
                    coreFreqMhz = cpu.child("coreFreqMhz").children.mapNotNull {
                        it.getValue(Long::class.java)
                    },
                    batteryPercent = snapshot.child("battery/percent").getValue(Long::class.java),
                    fanRpm = system.child("fanRpm").getValue(Long::class.java),
                    ecTempC = system.child("ecTempC").getValue(Long::class.java),
                    powerMode = snapshot.child("powerMode").getValue(String::class.java),
                    tailscale = snapshot.child("tailscale").getValue(String::class.java),
                    caffeinate = snapshot.child("caffeinate").getValue(Boolean::class.java),
                    desktop = snapshot.child("desktop").getValue(String::class.java),
                    lanIp = snapshot.child("network/lanIp").getValue(String::class.java),
                )
            }

            override fun onCancelled(databaseError: DatabaseError) {
                // Leave the last known snapshot visible; this is a read-only side panel.
                AppLog.warn("Power", "Could not read the power report: ${databaseError.message}")
            }
        }
        powerRef.addValueEventListener(listener)
        onDispose { powerRef.removeEventListener(listener) }
    }

    // Presence for the agent's window: online while the app is on screen and connected; offline
    // when it goes to the background, and Firebase marks it offline itself if the connection drops.
    val lifecycle = (LocalContext.current as? LifecycleOwner)?.lifecycle
    DisposableEffect(database, lifecycle, connected == true) {
        val presence = dataRef("phone")
        fun state(online: Boolean) = mapOf("online" to online, "lastSeen" to ServerValue.TIMESTAMP)
        fun goOnline() {
            presence.onDisconnect().setValue(state(false))
            presence.setValue(state(true))
        }
        fun goOffline() {
            presence.setValue(state(false))
            presence.onDisconnect().cancel()
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> goOnline()
                Lifecycle.Event.ON_STOP -> goOffline()
                else -> Unit
            }
        }
        lifecycle?.addObserver(observer) // calls ON_START at once if the app is already on screen
        onDispose {
            lifecycle?.removeObserver(observer)
            goOffline()
        }
    }

    DisposableEffect(database) {
        val mediaRef = dataRef("media/latest")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) return
                mediaVolume = snapshot.child("volume").getValue(Long::class.java)?.toInt()?.coerceIn(0, 100)
                mediaMuted = snapshot.child("muted").getValue(Boolean::class.java) == true
            }

            override fun onCancelled(databaseError: DatabaseError) {
                AppLog.warn("Media", "Could not read the volume: ${databaseError.message}")
            }
        }
        mediaRef.addValueEventListener(listener)
        onDispose { mediaRef.removeEventListener(listener) }
    }

    // This computer's latest commands, for the Console's "Recent commands" (push IDs are in
    // time order, so the last few by key are the newest).
    DisposableEffect(database, user.uid) {
        val recentQuery = dataRef("commands").limitToLast(RecentCommands.SHOWN)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                recentCommands = snapshot.children.mapNotNull { child ->
                    val id = child.key ?: return@mapNotNull null
                    val fields = child.children.associate { (it.key ?: "") to it.value }
                    RecentCommand(
                        id = id,
                        action = fields["action"] as? String ?: return@mapNotNull null,
                        status = fields["status"] as? String ?: "UNKNOWN",
                        result = fields["result"] as? String,
                        errorCode = fields["errorCode"] as? String,
                        sentAtMs = RecentCommands.pushIdTimeMs(id),
                        details = RecentCommands.details(fields),
                        queued = RecentCommands.queued(fields),
                    )
                }.sortedByDescending { it.id }
            }

            override fun onCancelled(databaseError: DatabaseError) {
                AppLog.warn("Console", "Could not read the recent commands: ${databaseError.message}")
            }
        }
        recentQuery.addValueEventListener(listener)
        onDispose { recentQuery.removeEventListener(listener) }
    }

    DisposableEffect(database) {
        val cycleRef = dataRef(SleepCycle.STATUS_PATH)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val previous = sleepCycle
                val status = snapshot.child("state").getValue(String::class.java)?.let { state ->
                    SleepCycleStatus(
                        state = state,
                        intervalMinutes = snapshot.child("intervalMinutes").getValue(Long::class.java)?.toInt()
                            ?: SleepCycle.DEFAULT_INTERVAL,
                        nextWakeAt = snapshot.child("nextWakeAt").getValue(Long::class.java),
                        hold = snapshot.child("hold").getValue(String::class.java),
                        updatedAt = snapshot.child("updatedAt").getValue(Long::class.java),
                        detail = snapshot.child("detail").getValue(String::class.java),
                    )
                }
                sleepCycle = status
                if (status != null) {
                    SleepCycle.logLine(previous, status, System.currentTimeMillis())?.let { line ->
                        if (status.hold == "ALARM_FAILED" || status.hold == "SUSPEND_FAILED") {
                            AppLog.warn("Power", line)
                        } else {
                            AppLog.info("Power", line)
                        }
                    }
                }
            }

            override fun onCancelled(databaseError: DatabaseError) {
                AppLog.warn("Power", "Could not read the sleep cycle: ${databaseError.message}")
            }
        }
        cycleRef.addValueEventListener(listener)
        onDispose { cycleRef.removeEventListener(listener) }
    }

    DisposableEffect(database) {
        val intervalRef = dataRef(SleepCycle.SETTINGS_PATH)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                savedSleepInterval = SleepCycle.parseInterval(snapshot.value)
            }

            override fun onCancelled(databaseError: DatabaseError) {
                AppLog.warn("Power", "Could not read the sleep interval: ${databaseError.message}")
            }
        }
        intervalRef.addValueEventListener(listener)
        onDispose { intervalRef.removeEventListener(listener) }
    }

    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(30_000)
        }
    }

    // Power save without any /power/cycle: the agent is too old to sleep, or the Rules don't let
    // it publish. Say so once, a minute after the mode shows up, instead of leaving no trace.
    val reportedMode = powerSnapshot?.powerMode
    LaunchedEffect(reportedMode, sleepCycle == null) {
        if (reportedMode == PingProtocol.MODE_POWERSAVE && sleepCycle == null) {
            delay(60_000)
            AppLog.warn(
                "Power",
                "Power save is on, but the server computer reports no sleep cycle - update the agent " +
                    "(update.sh) and deploy the Rules (firebase deploy --only database).",
            )
        }
    }

    // The last day of power samples for the Power history charts.
    DisposableEffect(database) {
        val since = System.currentTimeMillis() - HistoryRange.DAY.millis
        val historyQuery = dataRef("power/history").orderByKey().startAt(since.toString())
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                powerHistory = snapshot.children.mapNotNull { sample ->
                    val time = sample.key?.toLongOrNull() ?: return@mapNotNull null
                    PowerSample(
                        timeMs = time,
                        cpu = sample.child("cpu").getValue(Double::class.java)?.toFloat(),
                        watts = sample.child("w").getValue(Double::class.java)?.toFloat(),
                    )
                }.sortedBy { it.timeMs }
            }

            override fun onCancelled(databaseError: DatabaseError) {
                AppLog.warn("Power", "Could not read the power history: ${databaseError.message}")
            }
        }
        historyQuery.addValueEventListener(listener)
        onDispose { historyQuery.removeEventListener(listener) }
    }

    DisposableEffect(database) {
        val updateRef = dataRef("system/update")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) {
                    systemUpdate = null
                    return
                }
                val previous = systemUpdate
                val status = SystemUpdateStatus(
                    state = snapshot.child("state").getValue(String::class.java) ?: return,
                    phase = snapshot.child("phase").getValue(String::class.java) ?: "REFRESHING",
                    percent = snapshot.child("percent").getValue(Long::class.java)?.toInt() ?: 0,
                    done = snapshot.child("done").getValue(Long::class.java)?.toInt() ?: 0,
                    total = snapshot.child("total").getValue(Long::class.java)?.toInt() ?: 0,
                    packages = snapshot.child("packages").getValue(Long::class.java)?.toInt() ?: 0,
                    startedAt = snapshot.child("startedAt").getValue(Long::class.java),
                    finishedAt = snapshot.child("finishedAt").getValue(Long::class.java),
                    error = snapshot.child("error").getValue(String::class.java),
                    rebootRecommended = snapshot.child("rebootRecommended").getValue(Boolean::class.java),
                    macos = device.platform == "macos",
                    log = snapshot.child("log").getValue(String::class.java),
                    outputAt = snapshot.child("outputAt").getValue(Long::class.java),
                )
                systemUpdate = status
                // Console: the update's own output as it arrives, and every change of step.
                if (previous == null || previous.phase != status.phase || previous.state != status.state) {
                    if (status.running) AppLog.info("Update", status.describe(englishRes))
                }
                // An old, finished run's output stays on its card instead of filling the Console at start.
                if (previous != null || status.running) {
                    for (line in SystemUpdateStatus.newLines(previous?.logLines.orEmpty(), status.logLines)) {
                        AppLog.info("Update", line)
                    }
                }
                if (previous?.running == true && !status.running) {
                    AppLog.info("Update", status.describe(englishRes))
                }
            }

            override fun onCancelled(databaseError: DatabaseError) {
                AppLog.warn("Update", "Could not read the system update status: ${databaseError.message}")
            }
        }
        updateRef.addValueEventListener(listener)
        onDispose { updateRef.removeEventListener(listener) }
    }

    // The Apply button's light: until the server reports the new limit, or 30 s at most.
    LaunchedEffect(limitPending, appliedLimitMbps, savedLimitMbps) {
        if (!limitPending) return@LaunchedEffect
        if (appliedLimitMbps != null && appliedLimitMbps == savedLimitMbps) {
            limitPending = false
        } else {
            delay(LIMIT_APPLY_WAIT_MILLIS)
            limitPending = false
        }
    }

    // The Tailscale switch shows the asked-for state only while its command is on its way.
    LaunchedEffect(commandPending) {
        if (!commandPending) requestedTailscale = null
    }

    DisposableEffect(database) {
        val downloadsRef = dataRef("downloads/latest")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                downloadsReportedAt = snapshot.child("reportedAt").getValue(Long::class.java)
                appliedLimitMbps = snapshot.child("appliedLimitMbps").getValue(Long::class.java)?.toInt()
                downloadItems = snapshot.child("items").children.mapNotNull { item ->
                    val id = item.key ?: return@mapNotNull null
                    DownloadItem(
                        id = id,
                        name = item.child("name").getValue(String::class.java) ?: return@mapNotNull null,
                        kind = item.child("kind").getValue(String::class.java) ?: "URL",
                        state = item.child("state").getValue(String::class.java) ?: return@mapNotNull null,
                        totalBytes = item.child("totalBytes").getValue(Long::class.java) ?: 0L,
                        doneBytes = item.child("doneBytes").getValue(Long::class.java) ?: 0L,
                        downBps = item.child("downBps").getValue(Long::class.java) ?: 0L,
                        upBps = item.child("upBps").getValue(Long::class.java) ?: 0L,
                        etaSec = item.child("etaSec").getValue(Long::class.java),
                        error = item.child("error").getValue(String::class.java),
                    )
                }.sortedWith(compareBy({ downloadStateOrder(it.state) }, { it.name.lowercase() }))
            }

            override fun onCancelled(databaseError: DatabaseError) {
                AppLog.warn("Downloads", "Could not read the download list: ${databaseError.message}")
            }
        }
        downloadsRef.addValueEventListener(listener)
        onDispose { downloadsRef.removeEventListener(listener) }
    }

    DisposableEffect(database) {
        val limitRef = dataRef("settings/downloadLimitMbps")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // Nothing saved yet means the agent's default - the same one.
                savedLimitMbps = DownloadProtocol.parseLimit(snapshot.value)
            }

            override fun onCancelled(databaseError: DatabaseError) {
                AppLog.warn("Downloads", "Could not read the speed limit: ${databaseError.message}")
            }
        }
        limitRef.addValueEventListener(listener)
        onDispose { limitRef.removeEventListener(listener) }
    }

    // A command that nobody picks up is the classic "agent not running / outdated" symptom -
    // say so instead of leaving only "Waiting for the agent" on screen.
    LaunchedEffect(commandId, commandStatus) {
        val id = commandId
        if (id != null && commandStatus == "PENDING") {
            delay(PENDING_WARNING_MILLIS)
            if (sleepCycle?.sleeping == true || queueOn) {
                // Expected: it runs at the next wake-up.
                AppLog.info("Command", "$commandAction (${shortId(id)}) queued until the server computer wakes up")
                return@LaunchedEffect
            }
            AppLog.warn(
                "Command",
                "$commandAction (${shortId(id)}) still PENDING after ${PENDING_WARNING_MILLIS / 1000} s - " +
                    "the agent hasn't picked it up. Is it running, and is it the latest version?",
            )
        }
    }

    // Queue switch on: Sleep, Shutdown and Restart say they run as soon as the computer wakes,
    // and their confirm button reads "Queue".
    val queuedPowerText: @Composable (String) -> String = { action ->
        if (QueueSwitch.confirmsPower(action, queueOn)) "\n\n" + stringResource(R.string.queue_power_text) else ""
    }
    val powerConfirmLabel: @Composable (String, Int) -> String = { action, label ->
        stringResource(if (QueueSwitch.confirmsPower(action, queueOn)) R.string.queue_action else label)
    }

    val request = sleepRequest
    if (request != null) {
        AlertDialog(
            onDismissRequest = { sleepRequest = null },
            title = { Text(stringResource(R.string.sleep_title)) },
            text = {
                val sleepText = if (request.minutes == null) {
                    stringResource(R.string.sleep_text_morning)
                } else {
                    stringResource(R.string.sleep_text_for, PingProtocol.formatDuration(res, request.minutes))
                }
                Text(sleepText + queuedPowerText(PingProtocol.SLEEP_ACTION))
            },
            confirmButton = {
                TextButton(onClick = {
                    sleepRequest = null
                    sendCommand(
                        PingProtocol.SLEEP_ACTION,
                        PingProtocol.sleepCommand(request.minutes),
                    )
                }) { Text(powerConfirmLabel(PingProtocol.SLEEP_ACTION, R.string.sleep_action)) }
            },
            dismissButton = {
                TextButton(onClick = { sleepRequest = null }) { Text(stringResource(R.string.common_cancel)) }
            },
        )
    }

    // Picking a .torrent inside the app is already an explicit choice, so it's sent right away.
    val torrentPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val request = IncomingDownloads.readTorrent(context, uri)
            if (request != null) sendDownload(request) else error = res.getString(R.string.dl_not_torrent)
        }
    }

    // Anything arriving from another app waits for an explicit "Download".
    incomingDownload?.let { incoming ->
        val what = when (incoming.source) {
            DownloadProtocol.SOURCE_MAGNET -> stringResource(R.string.dl_kind_magnet)
            DownloadProtocol.SOURCE_TORRENT_FILE -> stringResource(R.string.dl_kind_torrent)
            else -> stringResource(R.string.dl_kind_link, (incoming.url ?: "").take(160))
        }
        AlertDialog(
            onDismissRequest = {
                IncomingDownloads.pending.value = null
                AppLog.info("Downloads", "Cancelled \"${incoming.displayName}\"")
            },
            title = { Text(stringResource(R.string.dl_confirm_title)) },
            text = {
                Text(
                    "\"${incoming.displayName}\"\n$what" +
                        if (canSend) "" else "\n\n" + stringResource(R.string.dl_not_ready),
                )
            },
            confirmButton = {
                TextButton(
                    enabled = canSend,
                    onClick = {
                        IncomingDownloads.pending.value = null
                        activeButton = null
                        sendDownload(incoming)
                        selectedCategory = Category.DOWNLOADS
                        if (openCategory != null) openCategoryFolder(Category.DOWNLOADS)
                    },
                ) { Text(stringResource(R.string.dl_action)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    IncomingDownloads.pending.value = null
                    AppLog.info("Downloads", "Cancelled \"${incoming.displayName}\"")
                }) { Text(stringResource(R.string.common_cancel)) }
            },
        )
    }

    if (shutdownRequested) {
        AlertDialog(
            onDismissRequest = { shutdownRequested = false },
            title = { Text(stringResource(R.string.sd_title)) },
            text = {
                Text(
                    stringResource(R.string.sd_text) + queuedPowerText(PingProtocol.SHUTDOWN_ACTION),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    shutdownRequested = false
                    activeButton = "shutdown"
                    sendCommand(
                        PingProtocol.SHUTDOWN_ACTION,
                        PingProtocol.shutdownCommand(),
                    )
                }) { Text(powerConfirmLabel(PingProtocol.SHUTDOWN_ACTION, R.string.sd_action), color = GlassColors.Red) }
            },
            dismissButton = {
                TextButton(onClick = { shutdownRequested = false }) { Text(stringResource(R.string.common_cancel)) }
            },
        )
    }

    if (pickingFavorite) {
        FavoritePicker(
            apps = serverApps.orEmpty(),
            favorites = favoriteApps,
            onPick = { app ->
                pickingFavorite = false
                favoriteApps = FavoriteApps.toggle(favoriteApps, app.bundleId, favoriteRows * APPS_PER_ROW).first
                appsPrefs.edit().putString("favorites.${device.id}", ServerApps.encode(favoriteApps)).apply()
                AppLog.info("Apps", "Added ${app.name} to Favorites")
            },
            onDismiss = { pickingFavorite = false },
        )
    }

    renaming?.let { device ->
        var newName by remember(device.mac) { mutableStateOf(deviceNames[device.mac].orEmpty()) }
        val nameRef = dataRef("network/aliases/${device.mac}")
        fun finish(value: String?) {
            renaming = null
            nameRef.setValue(value)
                .addOnSuccessListener {
                    AppLog.info("Network", if (value == null) "Name removed from ${device.mac}" else "Named ${device.mac} \"$value\"")
                }
                .addOnFailureListener { exception ->
                    error = exception.localizedMessage ?: res.getString(R.string.err_save_name)
                    AppLog.error("Network", "Could not save the name of ${device.mac}: $error")
                }
        }
        AlertDialog(
            onDismissRequest = { renaming = null },
            title = { Text(stringResource(R.string.name_device_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "${device.mac.replace('-', ':')} · ${device.ip}",
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalGlassPalette.current.inkMuted,
                    )
                    GlassTextField(
                        value = newName,
                        onValueChange = { value -> if (value.length <= MAX_DEVICE_NAME_LENGTH) newName = value.replace('\n', ' ') },
                        label = stringResource(R.string.name_label),
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                TextButton(enabled = newName.isNotBlank(), onClick = { finish(newName.trim()) }) { Text(stringResource(R.string.common_save)) }
            },
            dismissButton = {
                Row {
                    if (deviceNames.containsKey(device.mac)) {
                        TextButton(onClick = { finish(null) }) { Text(stringResource(R.string.name_remove), color = GlassColors.Red) }
                    }
                    TextButton(onClick = { renaming = null }) { Text(stringResource(R.string.common_cancel)) }
                }
            },
        )
    }

    if (restartRequested) {
        AlertDialog(
            onDismissRequest = { restartRequested = false },
            title = { Text(stringResource(R.string.rs_title)) },
            text = {
                val macNote = if (device.platform == "macos") " " + stringResource(R.string.rs_text_mac) else ""
                Text(stringResource(R.string.rs_text) + macNote + queuedPowerText(PingProtocol.RESTART_ACTION))
            },
            confirmButton = {
                TextButton(onClick = {
                    restartRequested = false
                    activeButton = "restart"
                    sendCommand(PingProtocol.RESTART_ACTION, PingProtocol.restartCommand())
                }) { Text(powerConfirmLabel(PingProtocol.RESTART_ACTION, R.string.rs_action), color = GlassColors.Amber) }
            },
            dismissButton = {
                TextButton(onClick = { restartRequested = false }) { Text(stringResource(R.string.common_cancel)) }
            },
        )
    }

    if (agentUpdateRequested) {
        AlertDialog(
            onDismissRequest = { agentUpdateRequested = false },
            title = { Text(stringResource(R.string.upd_app_title)) },
            text = { Text(stringResource(R.string.upd_app_text)) },
            confirmButton = {
                TextButton(onClick = {
                    agentUpdateRequested = false
                    activeButton = "agentUpdate"
                    agentUpdateOutcome = null
                    agentUpdateFrom = device.agentVersion
                    AppLog.info("Update", "Server app update requested (now ${device.agentVersion ?: "?"})")
                    sendCommand(PingProtocol.AGENT_UPDATE_ACTION, PingProtocol.agentUpdateCommand())
                }) { Text(stringResource(R.string.upd_button)) }
            },
            dismissButton = {
                TextButton(onClick = { agentUpdateRequested = false }) { Text(stringResource(R.string.common_cancel)) }
            },
        )
    }

    if (cancelUpdateRequested) {
        AlertDialog(
            onDismissRequest = { cancelUpdateRequested = false },
            title = { Text(stringResource(R.string.uc_title)) },
            text = {
                Text(
                    stringResource(R.string.uc_text),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    cancelUpdateRequested = false
                    activeButton = "updateCancel"
                    AppLog.info("Update", "Cancel requested")
                    sendCommand(PingProtocol.SYSTEM_UPDATE_CANCEL_ACTION, PingProtocol.systemUpdateCancelCommand())
                }) { Text(stringResource(R.string.uc_action), color = GlassColors.Red) }
            },
            dismissButton = {
                TextButton(onClick = { cancelUpdateRequested = false }) { Text(stringResource(R.string.uc_keep)) }
            },
        )
    }

    // Shared pieces of content: extracted so portrait (one scrolling column) and landscape
    // (a controls strip + a separate full-height "monitor" pane) can arrange the exact same
    // cards differently without duplicating any of them.
    val reorderButton: @Composable () -> Unit = {
        GlassIconButton(
            description = if (reordering) stringResource(R.string.reorder_finish) else stringResource(R.string.reorder),
            onClick = { toggleReordering() },
            active = reordering,
        ) { tint -> drawReorderIcon(tint) }
    }

    val reorderHint: @Composable () -> Unit = {
        if (reordering) {
            Text(
                stringResource(R.string.reorder_hint),
                style = MaterialTheme.typography.bodySmall,
                color = LocalGlassPalette.current.inkMuted,
            )
        }
    }

    val header: @Composable () -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    device.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    listOfNotNull(Devices.platformLabel(device.platform), device.hostname, device.osVersion)
                        .joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalGlassPalette.current.inkMuted,
                )
                if (developerMode) {
                    Text(
                        "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.labelSmall,
                        color = LocalGlassPalette.current.inkFaint,
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                reorderButton()
                GlassChip(stringResource(R.string.computers_title), onClick = onDeviceMenu)
            }
        }
    }

    val connectionCardContent: @Composable () -> Unit = {
        GlassCard(Modifier.fillMaxWidth(), accent = connectionColor(connected), cornerRadius = 22.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(10.dp)
                        .background(connectionColor(connected), CircleShape),
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = when (connected) {
                        true -> "Realtime Database: connected"
                        false -> "Realtime Database: disconnected (pull down to retry)"
                        null -> "Realtime Database: checking connection…"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                )
            }
            SleepCycle.summary(sleepCycle, nowMs)?.let { line ->
                val cycle = sleepCycle
                val asleep = cycle?.sleeping == true
                // The status tag stays on the first line; a long reason (who is logged in, from
                // where) wraps onto more lines next to it instead of being cut off.
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        if (asleep) "[SLEEPING]" else if (cycle?.running == true) "[AWAKE]" else "[ON]",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = FontFamily.Monospace,
                        color = when {
                            cycle != null && SleepCycle.overdue(cycle, nowMs) -> GlassColors.Red
                            asleep -> GlassColors.Violet
                            else -> GlassColors.Green
                        },
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = line.removePrefix("Server computer: "),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalGlassPalette.current.inkMuted,
                    )
                }
            }
        }
    }

    val pingCard: @Composable () -> Unit = {
        GlassCommandCard(
            title = stringResource(R.string.ping_title),
            tag = PingProtocol.ACTION,
            description = stringResource(R.string.ping_desc),
            accent = GlassColors.Blue,
        ) {
            GlassButton(
                text = stringResource(R.string.ping_send),
                accent = GlassColors.Blue,
                enabled = canSend,
                loading = sending && commandAction == PingProtocol.ACTION,
                working = activeButton == "ping" && commandPending,
                onClick = {
                    activeButton = "ping"
                    sendCommand(PingProtocol.ACTION, PingProtocol.pendingCommand())
                },
            )
        }
    }

    // Speak: one line of text (Enter sends it), and a flag button next to the SPEAK tag that
    // switches the language the laptop reads it in. While typing, the field is scrolled up above the keyboard.
    val speakCard: @Composable () -> Unit = {
        val english = speakLanguage == PingProtocol.LANGUAGE_EN
        val sendSpeak = {
            if (canSend && speakText.isNotBlank()) {
                activeButton = "speak"
                sendCommand(
                    PingProtocol.SPEAK_ACTION,
                    PingProtocol.speakCommand(speakText.trim(), speakLanguage),
                )
            }
        }
        val speakField = remember { BringIntoViewRequester() }
        var speakFocused by remember { mutableStateOf(false) }
        val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)
        LaunchedEffect(speakFocused, imeBottom > 0) {
            if (speakFocused) {
                delay(SPEAK_FIELD_SCROLL_DELAY_MILLIS) // let the keyboard finish sliding in
                speakField.bringIntoView()
            }
        }
        GlassCommandCard(
            title = stringResource(R.string.speak_title),
            tag = PingProtocol.SPEAK_ACTION,
            description = stringResource(R.string.speak_desc),
            accent = GlassColors.Indigo,
            headerAction = {
                GlassContentButton(
                    description = if (english) {
                        stringResource(R.string.speak_lang_en)
                    } else {
                        stringResource(R.string.speak_lang_tr)
                    },
                    onClick = {
                        val next = if (english) PingProtocol.LANGUAGE_TR else PingProtocol.LANGUAGE_EN
                        speakLanguage = next
                        speechPrefs.edit().putString(SPEECH_LANGUAGE_KEY, next).apply()
                        AppLog.info("Speak", "Language set to ${if (next == PingProtocol.LANGUAGE_EN) "English" else "Turkish"}")
                    },
                ) {
                    Text(if (english) "\uD83C\uDDEC\uD83C\uDDE7" else "\uD83C\uDDF9\uD83C\uDDF7", fontSize = 18.sp)
                }
            },
        ) {
            GlassTextField(
                value = speakText,
                onValueChange = { value ->
                    // One line only: a pasted line break becomes a space.
                    val line = value.replace('\n', ' ').replace('\r', ' ')
                    if (line.length <= PingProtocol.MAX_SPEAK_LENGTH) speakText = line
                },
                label = if (english) stringResource(R.string.speak_label_en) else stringResource(R.string.speak_label_tr),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { sendSpeak() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewRequester(speakField)
                    .onFocusChanged { speakFocused = it.isFocused },
            )
            Text(
                "${speakText.length}/${PingProtocol.MAX_SPEAK_LENGTH}",
                style = MaterialTheme.typography.labelSmall,
                color = LocalGlassPalette.current.inkFaint,
            )
            GlassButton(
                text = stringResource(R.string.speak_send),
                accent = GlassColors.Indigo,
                enabled = canSend && speakText.isNotBlank(),
                loading = sending && commandAction == PingProtocol.SPEAK_ACTION,
                working = activeButton == "speak" && commandPending,
                onClick = { sendSpeak() },
            )
        }
    }

    // Apps: a Launchpad-like grid of the computer's apps; tapping one opens it there.
    val appsCard: @Composable () -> Unit = {
        val palette = LocalGlassPalette.current
        fun openApp(app: ServerApp) {
            if (!canSend) return
            activeButton = "app-${app.bundleId}"
            recentApps = ServerApps.opened(recentApps, app.bundleId)
            appsPrefs.edit().putString("recent.${device.id}", ServerApps.encode(recentApps)).apply()
            AppLog.info("Apps", "Opening ${app.name}")
            sendCommand(PingProtocol.OPEN_APP_ACTION, PingProtocol.openAppCommand(app.bundleId))
        }

        fun saveFavorites() {
            appsPrefs.edit().putString("favorites.${device.id}", ServerApps.encode(favoriteApps)).apply()
        }

        fun removeFrom(section: AppSection, app: ServerApp) {
            val key = "$section:${app.bundleId}"
            if (key in removingApps) return
            removingApps = removingApps + key
            scope.launch {
                delay(RECENT_REMOVE_MILLIS) // let the tile fade out first
                when (section) {
                    AppSection.RECENT -> {
                        recentApps = ServerApps.removed(recentApps, app.bundleId)
                        appsPrefs.edit().putString("recent.${device.id}", ServerApps.encode(recentApps)).apply()
                        if (recentApps.isEmpty()) editingSection = null
                    }
                    AppSection.FAVORITES -> {
                        favoriteApps = ServerApps.removed(favoriteApps, app.bundleId)
                        saveFavorites()
                        if (favoriteApps.isEmpty()) editingSection = null
                    }
                }
                removingApps = removingApps - key
                AppLog.info("Apps", "Removed ${app.name} from ${section.name.lowercase().replaceFirstChar { it.uppercase() }}")
            }
        }

        // Press and hold any app to pin it to Favorites (or unpin it).
        fun toggleFavorite(app: ServerApp) {
            val (updated, change) = FavoriteApps.toggle(favoriteApps, app.bundleId, favoriteRows * APPS_PER_ROW)
            favoriteApps = updated
            saveFavorites()
            val message = when (change) {
                FavoriteApps.Change.ADDED -> res.getString(R.string.fav_added, app.name)
                FavoriteApps.Change.REMOVED -> res.getString(R.string.fav_removed, app.name)
                FavoriteApps.Change.FULL -> res.getString(R.string.fav_full)
            }
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }

        @Composable
        fun appGrid(list: List<ServerApp>, section: AppSection? = null, addSlots: Int = 0) {
            val cells: List<ServerApp?> = list + List(addSlots) { null } // null: an empty "+" slot
            cells.chunked(APP_GRID_COLUMNS).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { app ->
                        if (app == null) {
                            AddAppSlot(onClick = { pickingFavorite = true }, modifier = Modifier.weight(1f))
                        } else {
                            AppTile(
                                app = app,
                                enabled = canSend,
                                working = activeButton == "app-${app.bundleId}" && commandPending,
                                onClick = { openApp(app) },
                                onLongClick = { toggleFavorite(app) },
                                longClickLabel = if (app.bundleId in favoriteApps) stringResource(R.string.fav_remove_label) else stringResource(R.string.fav_add_label),
                                editing = section != null && editingSection == section,
                                removing = section != null && "$section:${app.bundleId}" in removingApps,
                                onRemove = { section?.let { removeFrom(it, app) } },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    repeat(APP_GRID_COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }

        GlassCommandCard(
            title = stringResource(R.string.settings_apps),
            tag = PingProtocol.OPEN_APP_ACTION,
            description = stringResource(R.string.apps_desc),
            accent = GlassColors.Indigo,
        ) {
            val all = serverApps
            if (all == null) {
                Text(
                    stringResource(R.string.apps_waiting),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkMuted,
                )
            } else {
                GlassTextField(
                    value = appQuery,
                    onValueChange = {
                        appQuery = it.take(60)
                        editingSection = null // searching hides Favorites and Recent
                    },
                    placeholder = pluralStringResource(R.plurals.apps_search, all.size, all.size),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    clearDescription = stringResource(R.string.search_clear),
                )
                if (appQuery.isBlank()) {
                    // A pencil at the card's right edge edits a row; it turns into a check mark.
                    @Composable
                    fun editAction(section: AppSection, what: String) {
                        val editing = editingSection == section
                        GlassIconAction(
                            if (editing) Icons.Outlined.Check else Icons.Outlined.Edit,
                            if (editing) stringResource(R.string.common_done) else what,
                            onClick = { editingSection = if (editing) null else section },
                        )
                    }

                    // Favorites: a fixed deck of rows x 4; empty places are "+" slots.
                    val capacity = favoriteRows * APPS_PER_ROW
                    val favorites = FavoriteApps.shown(all, favoriteApps)
                    val deck = favorites.take(capacity)
                    GlassSectionHeader(stringResource(R.string.apps_favorites), action = if (deck.isNotEmpty()) {
                        { editAction(AppSection.FAVORITES, stringResource(R.string.apps_edit_favorites)) }
                    } else {
                        null
                    })
                    appGrid(
                        deck,
                        section = AppSection.FAVORITES,
                        addSlots = if (editingSection == AppSection.FAVORITES) 0 else capacity - deck.size,
                    )
                    if (favorites.size > capacity) {
                        Text(
                            pluralStringResource(R.plurals.apps_more_dont_fit, favorites.size - capacity, favorites.size - capacity),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkMuted,
                        )
                    }

                    val recent = ServerApps.recent(all, recentApps).take(APP_GRID_COLUMNS)
                    if (recent.isNotEmpty()) {
                        GlassSectionHeader(stringResource(R.string.apps_recent), action = { editAction(AppSection.RECENT, stringResource(R.string.apps_edit_recent)) })
                        appGrid(recent, section = AppSection.RECENT)
                    }
                    GlassSectionHeader(stringResource(R.string.apps_all))
                    val sorted = ServerApps.search(all, "")
                    appGrid(if (showAllApps) sorted else sorted.take(ServerApps.COLLAPSED_COUNT))
                    if (sorted.size > ServerApps.COLLAPSED_COUNT) {
                        TextButton(onClick = { showAllApps = !showAllApps }) {
                            Text(if (showAllApps) stringResource(R.string.apps_show_fewer) else pluralStringResource(R.plurals.apps_show_all, sorted.size, sorted.size))
                        }
                    }
                } else {
                    val matches = ServerApps.search(all, appQuery)
                    if (matches.isEmpty()) {
                        Text(stringResource(R.string.apps_no_match, appQuery.trim()), style = MaterialTheme.typography.bodySmall,
                            color = palette.inkMuted)
                    } else {
                        appGrid(matches)
                    }
                }
            }
            Text(
                stringResource(R.string.apps_hold_hint),
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkFaint,
            )
            TextButton(
                enabled = canSend,
                onClick = {
                    activeButton = "apps-refresh"
                    sendCommand(PingProtocol.LIST_APPS_ACTION, PingProtocol.listAppsCommand())
                },
            ) { Text(stringResource(R.string.apps_refresh)) }
        }
    }

    // Media: previous / play-pause / next for whatever is playing on the computer, and its
    // output volume. The slider sends one VOLUME command when the finger lifts.
    val mediaCard: @Composable () -> Unit = {
        val sendMedia = { kind: String, button: String, volume: Int? ->
            if (canSend) {
                activeButton = button
                sendCommand(PingProtocol.MEDIA_ACTION, PingProtocol.mediaCommand(kind, volume))
            }
        }
        GlassCommandCard(
            title = stringResource(R.string.media_title),
            tag = PingProtocol.MEDIA_ACTION,
            description = stringResource(R.string.media_desc),
            accent = GlassColors.Violet,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf<Triple<String, String, DrawScope.(Color) -> Unit>>(
                    Triple(PingProtocol.MEDIA_PREVIOUS, stringResource(R.string.media_previous), { drawPreviousTrackIcon(it) }),
                    Triple(PingProtocol.MEDIA_PLAY_PAUSE, stringResource(R.string.media_play_pause), { drawPlayPauseIcon(it) }),
                    Triple(PingProtocol.MEDIA_NEXT, stringResource(R.string.media_next), { drawNextTrackIcon(it) }),
                ).forEach { (kind, label, icon) ->
                    val button = "media-$kind"
                    GlassButton(
                        text = label,
                        icon = icon,
                        accent = GlassColors.Violet,
                        enabled = canSend,
                        working = activeButton == button && commandPending,
                        onClick = { sendMedia(kind, button, null) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            LaunchedEffect(volumeTarget, canSend) {
                val target = volumeTarget
                if (target != null && canSend && target != volumeSent) {
                    volumeSent = target
                    sendMedia(PingProtocol.MEDIA_VOLUME, "media-volume", target)
                }
            }
            LaunchedEffect(mediaVolume) {
                if (mediaVolume != null && mediaVolume == volumeTarget) volumeTarget = null
            }
            LaunchedEffect(volumeSent) {
                // No report for it (failed, or an output the Mac can't set): show the real volume again.
                delay(VOLUME_CONFIRM_TIMEOUT_MILLIS)
                if (volumeTarget != null && volumeTarget == volumeSent) volumeTarget = null
            }
            val shown = volumeDraft ?: volumeTarget?.toFloat() ?: mediaVolume?.toFloat() ?: 0f
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.media_volume), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text(
                    when {
                        volumeDraft != null || volumeTarget != null -> stringResource(R.string.media_percent, shown.roundToInt())
                        mediaVolume == null -> stringResource(R.string.media_not_reported)
                        mediaMuted -> stringResource(R.string.media_muted, mediaVolume ?: 0)
                        else -> stringResource(R.string.media_percent, mediaVolume ?: 0)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = LocalGlassPalette.current.inkMuted,
                )
            }
            val outputVolumeLabel = stringResource(R.string.media_output_volume)
            Slider(
                value = shown,
                onValueChange = { volumeDraft = it },
                // Nothing is sent while the finger moves; only where it is lifted.
                onValueChangeFinished = {
                    volumeDraft?.roundToInt()?.let { value ->
                        if (value != (volumeTarget ?: mediaVolume)) {
                            volumeTarget = value
                            volumeSent = null
                        }
                    }
                    volumeDraft = null
                },
                valueRange = 0f..100f,
                // Stays usable while a command is in flight; the new value waits for its turn.
                enabled = connected == true,
                colors = SliderDefaults.colors(
                    thumbColor = GlassColors.Violet,
                    activeTrackColor = GlassColors.Violet,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = outputVolumeLabel },
            )
        }
    }

    // Power: Sleep (until morning or for a set time), then Restart and Shut down side by side.
    val powerControlsCard: @Composable () -> Unit = {
        // In power save the server computer already sleeps between checks on its own.
        val cycleRuns = sleepCycle?.running == true
        val canSleep = device.supports("sleep")
        val canRestart = device.supports("restart")
        val palette = LocalGlassPalette.current
        GlassCommandCard(
            title = stringResource(R.string.cat_power),
            tag = stringResource(R.string.tag_power),
            description = when {
                serverAsleep -> stringResource(R.string.power_asleep_hint)
                cycleRuns -> stringResource(R.string.power_cycle_hint)
                else -> stringResource(R.string.power_hint)
            },
            accent = GlassColors.Violet,
        ) {
            if (canSleep) {
                GlassButton(
                    text = stringResource(R.string.sleep_until_morning),
                    accent = GlassColors.Violet,
                    enabled = canSend && !cycleRuns,
                    working = activeButton == "sleep-morning" && commandPending,
                    onClick = {
                        activeButton = "sleep-morning"
                        sleepRequest = SleepRequest(null)
                    },
                )
                Text(
                    stringResource(R.string.sleep_set_time),
                    style = MaterialTheme.typography.labelLarge,
                    color = LocalGlassPalette.current.inkMuted,
                )
                val chipScroll = rememberScrollState()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalEdgeFade(chipScroll)
                        .horizontalScroll(chipScroll),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(2, 10, 30, 60, 120).forEach { minutes ->
                        GlassChip(
                            text = PingProtocol.formatDuration(res, minutes),
                            onClick = {
                                sleepHours = (minutes / 60).toString()
                                sleepMinutes = (minutes % 60).toString()
                            },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassTextField(
                        value = sleepHours,
                        onValueChange = { value ->
                            if (value.length <= 2 && value.all { it.isDigit() }) sleepHours = value
                        },
                        label = stringResource(R.string.common_hours),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        clearable = false,
                    )
                    GlassTextField(
                        value = sleepMinutes,
                        onValueChange = { value ->
                            if (value.length <= 2 && value.all { it.isDigit() }) sleepMinutes = value
                        },
                        label = stringResource(R.string.common_minutes),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        clearable = false,
                    )
                }
                GlassButton(
                    text = if (sleepTotalValid) {
                        stringResource(R.string.sleep_for, PingProtocol.formatDuration(res, sleepTotal))
                    } else {
                        stringResource(R.string.sleep_range)
                    },
                    accent = GlassColors.Violet,
                    prominent = false,
                    enabled = canSend && sleepTotalValid && !cycleRuns,
                    working = activeButton == "sleep-timed" && commandPending,
                    onClick = {
                        activeButton = "sleep-timed"
                        sleepRequest = SleepRequest(sleepTotal)
                    },
                )
            }
            if (device.supports("caffeinate")) {
                val reported = powerSnapshot?.caffeinate
                LaunchedEffect(reported, commandPending) {
                    // The report (or a finished command) settles the switch.
                    if (!commandPending && (reported == caffeinateWanted || commandStatus == "FAILED")) caffeinateWanted = null
                }
                GlassSwitchRow(
                    title = stringResource(R.string.caffeinate_title),
                    subtitle = stringResource(R.string.caffeinate_help),
                    checked = caffeinateWanted ?: (reported == true),
                    enabled = canSend,
                    working = activeButton == "caffeinate" && commandPending,
                    accent = GlassColors.Amber,
                    onCheckedChange = { on ->
                        caffeinateWanted = on
                        activeButton = "caffeinate"
                        AppLog.info("Power", "Caffeinate ${if (on) "on" else "off"} requested")
                        sendCommand(PingProtocol.CAFFEINATE_ACTION, PingProtocol.caffeinateCommand(on))
                    },
                )
            }
            Text(
                stringResource(R.string.restart_or_shutdown),
                style = MaterialTheme.typography.labelLarge,
                color = palette.inkMuted,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (canRestart) {
                    GlassButton(
                        text = stringResource(R.string.rs_action),
                        accent = GlassColors.Amber,
                        enabled = canSend && !serverAsleep,
                        loading = sending && commandAction == PingProtocol.RESTART_ACTION,
                        working = activeButton == "restart" && commandPending,
                        onClick = { restartRequested = true },
                        modifier = Modifier.weight(1f),
                    )
                }
                GlassButton(
                    text = stringResource(R.string.sd_action),
                    accent = GlassColors.Red,
                    enabled = canSend && !serverAsleep,
                    loading = sending && commandAction == PingProtocol.SHUTDOWN_ACTION,
                    working = activeButton == "shutdown" && commandPending,
                    onClick = { shutdownRequested = true },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    val scanCard: @Composable () -> Unit = {
        GlassCommandCard(
            title = stringResource(R.string.scan_title),
            tag = PingProtocol.SCAN_ACTION,
            description = stringResource(R.string.scan_desc),
            accent = GlassColors.Neutral,
        ) {
            GlassButton(
                text = stringResource(R.string.scan_send),
                accent = GlassColors.Neutral,
                enabled = canSend,
                loading = sending && commandAction == PingProtocol.SCAN_ACTION,
                working = activeButton == "scan" && commandPending,
                onClick = {
                    activeButton = "scan"
                    sendCommand(PingProtocol.SCAN_ACTION, PingProtocol.scanCommand())
                },
            )
        }
    }

    val powerModeCard: @Composable () -> Unit = {
        val busy = commandAction == PingProtocol.POWER_MODE_ACTION &&
            (sending || commandStatus in setOf("PENDING", "PROCESSING"))
        val currentMode = powerSnapshot?.powerMode
        GlassCommandCard(
            title = stringResource(R.string.pm_title),
            tag = PingProtocol.POWER_MODE_ACTION,
            description = stringResource(R.string.pm_desc),
            accent = GlassColors.Amber,
        ) {
            // The current mode is shown in the "System Info" card; here it only decides
            // which button looks pressed-in (prominent).
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassButton(
                    text = stringResource(R.string.pm_performance),
                    modifier = Modifier.weight(1f),
                    accent = GlassColors.Blue,
                    prominent = currentMode == PingProtocol.MODE_PERFORMANCE,
                    enabled = canSend && !busy,
                    loading = sending && requestedPowerMode == PingProtocol.MODE_PERFORMANCE,
                    working = busy && requestedPowerMode == PingProtocol.MODE_PERFORMANCE,
                    onClick = {
                        activeButton = null
                        requestedPowerMode = PingProtocol.MODE_PERFORMANCE
                        sendCommand(
                            PingProtocol.POWER_MODE_ACTION,
                            PingProtocol.powerModeCommand(PingProtocol.MODE_PERFORMANCE),
                        )
                    },
                )
                GlassButton(
                    text = stringResource(R.string.pm_powersave),
                    modifier = Modifier.weight(1f),
                    accent = GlassColors.Amber,
                    prominent = currentMode == PingProtocol.MODE_POWERSAVE,
                    enabled = canSend && !busy,
                    loading = sending && requestedPowerMode == PingProtocol.MODE_POWERSAVE,
                    working = busy && requestedPowerMode == PingProtocol.MODE_POWERSAVE,
                    onClick = {
                        activeButton = null
                        requestedPowerMode = PingProtocol.MODE_POWERSAVE
                        sendCommand(
                            PingProtocol.POWER_MODE_ACTION,
                            PingProtocol.powerModeCommand(PingProtocol.MODE_POWERSAVE),
                        )
                    },
                )
            }
            Text(
                stringResource(R.string.pm_interval),
                style = MaterialTheme.typography.labelLarge,
                color = LocalGlassPalette.current.inkMuted,
            )
            val chosenInterval = savedSleepInterval ?: SleepCycle.DEFAULT_INTERVAL
            val intervalScroll = rememberScrollState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalEdgeFade(intervalScroll)
                    .horizontalScroll(intervalScroll),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SleepCycle.INTERVALS.forEach { minutes ->
                    GlassChip(
                        text = stringResource(R.string.duration_min, minutes),
                        selected = minutes == chosenInterval,
                        accent = GlassColors.Amber,
                        onClick = { if (minutes != savedSleepInterval) saveSleepInterval(minutes) },
                    )
                }
            }
            if (sleepCycle?.sleeping == true && sleepCycle?.intervalMinutes != chosenInterval) {
                Text(
                    stringResource(R.string.pm_interval_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalGlassPalette.current.inkFaint,
                )
            }
        }
    }

    val networkCard: @Composable () -> Unit = {
        if (networkDevices.isNotEmpty()) {
            val clipboard = LocalClipboardManager.current
            val context = LocalContext.current
            GlassCard(Modifier.fillMaxWidth(), accent = GlassColors.Neutral, cornerRadius = 22.dp) {
                Text(
                    stringResource(R.string.on_network),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                networkScannedAt?.let { scannedAt ->
                    Text(
                        stringResource(R.string.last_scan, formatRelativeTime(res, scannedAt)),
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalGlassPalette.current.inkMuted,
                    )
                }
                Text(
                    stringResource(R.string.devices_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = LocalGlassPalette.current.inkFaint,
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    networkDevices
                        .map { device -> device to (deviceNames[device.mac] ?: device.name) }
                        .sortedWith(compareBy({ it.second == "Unknown" }, { it.second.lowercase() }))
                        .forEach { (device, shownName) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .combinedClickable(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(device.ip))
                                            Toast.makeText(context, context.getString(R.string.common_copied, device.ip), Toast.LENGTH_SHORT).show()
                                        },
                                        onLongClickLabel = stringResource(R.string.name_device_title),
                                        onLongClick = { renaming = device },
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(shownName, fontWeight = FontWeight.Medium)
                                    // The MAC tells unnamed devices apart.
                                    Text(
                                        device.mac.replace('-', ':'),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LocalGlassPalette.current.inkFaint,
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    device.ip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LocalGlassPalette.current.inkFaint,
                                )
                            }
                        }
                }
            }
        }
    }

    // Portrait: a fixed bottom navigation bar, pinned outside the scrolling content.
    val bottomNav: @Composable () -> Unit = {
        // In Developer Mode, swiping up on the bar (or tapping its handle) brings the Console up.
        GlassNavSurface(Modifier.fillMaxWidth().then(if (developerMode) Modifier.swipeUpToOpen(consoleSheet) else Modifier)) {
            // The glass runs on behind the system navigation bar; the tabs and the light stay above it.
            Column(
                Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars),
            ) {
                if (developerMode) consoleHandle() else Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, top = 0.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    shownCategories.forEach { category ->
                        GlassBottomNavItem(
                            label = stringResource(category.label),
                            selected = selectedCategory == category,
                            accent = category.accent,
                            onClick = { selectedCategory = category },
                            modifier = Modifier.weight(1f),
                            icon = category.icon,
                        )
                    }
                }
                CommandStatusLight(commandLight)
            }
        }
    }

    // Console: the app's own event log (see AppLog), newest first, for spotting and sharing
    // errors. "Copy all" puts every saved entry on the clipboard, ready to paste into a chat.
    // Console: the last few commands sent from this phone. Each line shows only the action;
    // tapping it opens the details (when, status, result, its text or settings).
    val recentCommandsCard: @Composable () -> Unit = {
        val palette = LocalGlassPalette.current
        val timeFormat = remember { java.text.SimpleDateFormat("d MMM HH:mm:ss", java.util.Locale.getDefault()) }
        // Every command that hasn't finished, not only the last few shown, for "Cancel all".
        var unfinished by remember { mutableStateOf<List<String>>(emptyList()) }
        DisposableEffect(database, user.uid) {
            val commandsRef = dataRef("commands")
            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    unfinished = RecentCommands.unfinished(
                        snapshot.children.associate { (it.key ?: "") to it.child("status").getValue(String::class.java) },
                    )
                }

                override fun onCancelled(databaseError: DatabaseError) {
                    AppLog.warn("Console", "Could not read the unfinished commands: ${databaseError.message}")
                }
            }
            commandsRef.addValueEventListener(listener)
            onDispose { commandsRef.removeEventListener(listener) }
        }
        fun cancelCommand(id: String) {
            dataRef("commands").child(id).updateChildren(RecentCommands.cancelUpdate())
                .addOnSuccessListener { AppLog.info("Console", "Cancelled command ${shortId(id)}") }
                .addOnFailureListener { exception ->
                    // Most often it finished in the meantime; the Rules then refuse the cancel.
                    AppLog.warn("Console", "Could not cancel ${shortId(id)}: ${exception.localizedMessage}")
                }
        }
        GlassCard(Modifier.fillMaxWidth(), accent = GlassColors.Green, cornerRadius = 22.dp) {
            Text(
                "Recent commands",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                "The last ${RecentCommands.SHOWN} sent from this phone · tap one for details",
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkMuted,
            )
            CancelAllUnfinished(unfinished.size) {
                AppLog.info("Console", "Cancelling ${unfinished.size} unfinished command(s)")
                unfinished.forEach(::cancelCommand)
            }
            if (recentCommands.isEmpty()) {
                Text("No commands yet.", style = MaterialTheme.typography.bodySmall, color = palette.inkFaint)
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                recentCommands.forEach { command ->
                    val open = expandedCommands[command.id] == true
                    val color = statusColor(command.status)
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.chipFill)
                            .clickable { expandedCommands[command.id] = !open }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(color, CircleShape),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                command.action,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f),
                            )
                            if (RecentCommands.showsQueuedMark(command)) {
                                Text(
                                    stringResource(R.string.queue_mark),
                                    color = GlassColors.Orange,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    modifier = Modifier.padding(end = 8.dp),
                                )
                            }
                            Text(if (open) "▴" else "▾", color = palette.inkMuted)
                        }
                        AnimatedVisibility(visible = open) {
                            Column(
                                Modifier.padding(start = 18.dp, top = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                val rows = buildList {
                                    command.sentAtMs?.let {
                                        add("Sent" to "${timeFormat.format(java.util.Date(it))} (${formatRelativeTime(englishRes, it)})")
                                    }
                                    add("Status" to RecentCommands.outcome(command))
                                    (PingProtocol.describeError(englishRes, command.errorCode, command.action)
                                        ?: DownloadProtocol.describeError(englishRes, command.errorCode))?.let { add("Why" to it) }
                                    addAll(command.details)
                                    add("ID" to command.id)
                                }
                                rows.forEach { (label, value) ->
                                    Row {
                                        Text(
                                            label,
                                            color = palette.inkMuted,
                                            fontSize = 12.sp,
                                            modifier = Modifier.width(64.dp),
                                        )
                                        Text(value, color = palette.ink, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                    }
                                }
                                CancelCommand(command, ::cancelCommand)
                            }
                        }
                    }
                }
            }
        }
    }

    val consoleCard: @Composable () -> Unit = {
        val clipboard = LocalClipboardManager.current
        val context = LocalContext.current
        val palette = LocalGlassPalette.current
        val all = AppLog.entries
        val newestFirst = all.asReversed().filter { !consoleErrorsOnly || it.level != LogLevel.INFO }
        val shown = newestFirst.take(consoleShown)
        // "Clear" needs a second tap within a few seconds, so a stray tap can't wipe the log.
        var confirmClear by remember { mutableStateOf(false) }
        LaunchedEffect(confirmClear) {
            if (confirmClear) {
                delay(3_000)
                confirmClear = false
            }
        }
        GlassCard(Modifier.fillMaxWidth(), accent = GlassColors.Green, cornerRadius = 22.dp) {
            Text(
                "Console",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                "${all.size} events saved · newest first · tap a line to copy it",
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkMuted,
            )
            val actionScroll = rememberScrollState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalEdgeFade(actionScroll)
                    .horizontalScroll(actionScroll),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GlassChip(
                    text = if (consoleErrorsOnly) "Show all" else "Warnings & errors",
                    onClick = { consoleErrorsOnly = !consoleErrorsOnly },
                )
                GlassChip(
                    text = "Copy all",
                    onClick = {
                        val header = "ComApp v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) - " +
                            "${all.size} log entries, oldest first"
                        val body = all.joinToString(separator = "\n") { LogFormat.format(it) }
                        clipboard.setText(AnnotatedString("$header\n$body"))
                        Toast.makeText(context, "Copied ${all.size} log entries", Toast.LENGTH_SHORT).show()
                    },
                )
                GlassChip(
                    text = if (confirmClear) "Tap again to clear" else "Clear",
                    onClick = {
                        if (confirmClear) {
                            AppLog.clear()
                            confirmClear = false
                        } else {
                            confirmClear = true
                        }
                    },
                )
            }
            if (shown.isEmpty()) {
                Text(
                    if (consoleErrorsOnly) "No warnings or errors." else "No events yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkFaint,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                shown.forEach { entry ->
                    val levelColor = when (entry.level) {
                        LogLevel.INFO -> palette.inkMuted
                        LogLevel.WARN -> GlassColors.Amber
                        LogLevel.ERROR -> GlassColors.Red
                    }
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                clipboard.setText(AnnotatedString(LogFormat.format(entry)))
                                Toast.makeText(context, "Copied this line", Toast.LENGTH_SHORT).show()
                            }
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                    ) {
                        Text(
                            "${LogFormat.timeOfDay(entry)}  ${entry.level.name}  ${entry.tag}",
                            color = levelColor,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            entry.message,
                            color = palette.ink,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
            if (newestFirst.size > shown.size) {
                // A plain text button, like "Show more" under a list in most apps.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${shown.size} of ${newestFirst.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkFaint,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { consoleShown += CONSOLE_PAGE_ENTRIES }) {
                        Text(
                            "Show ${minOf(CONSOLE_PAGE_ENTRIES, newestFirst.size - shown.size)} more",
                            color = GlassColors.Green,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }

    // The cards inside one category - shared by portrait's bottom-nav tabs and landscape's
    // open folder, so both show exactly the same cards.
    val downloadAddCard: @Composable () -> Unit = {
        val linkRequest = DownloadProtocol.findLink(downloadLink.trim())
        GlassCommandCard(
            title = stringResource(R.string.dl_add_title),
            tag = DownloadProtocol.ACTION,
            description = stringResource(R.string.dl_add_desc),
            accent = GlassColors.Indigo,
        ) {
            GlassButton(
                text = stringResource(R.string.dl_choose_torrent),
                accent = GlassColors.Indigo,
                enabled = canSend,
                loading = sending && commandAction == DownloadProtocol.ACTION && activeButton == "torrent",
                working = activeButton == "torrent" && commandPending,
                onClick = {
                    activeButton = "torrent"
                    torrentPicker.launch(arrayOf("application/x-bittorrent", "application/octet-stream"))
                },
            )
            GlassTextField(
                value = downloadLink,
                onValueChange = { if (it.length <= DownloadProtocol.MAX_URL_LENGTH) downloadLink = it },
                label = stringResource(R.string.dl_link_label),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth(),
                clearDescription = stringResource(R.string.dl_link_clear),
            )
            if (downloadLink.isNotBlank() && linkRequest == null) {
                Text(
                    stringResource(R.string.dl_bad_link),
                    style = MaterialTheme.typography.bodySmall,
                    color = GlassColors.Red,
                )
            }
            GlassButton(
                text = stringResource(R.string.download_on_server),
                accent = GlassColors.Indigo,
                prominent = false,
                enabled = canSend && linkRequest != null,
                working = activeButton == "download-link" && commandPending,
                onClick = {
                    linkRequest?.let {
                        activeButton = "download-link"
                        sendDownload(it)
                        downloadLink = ""
                    }
                },
            )
        }
    }

    val downloadListCard: @Composable () -> Unit = {
        val palette = LocalGlassPalette.current
        GlassCard(Modifier.fillMaxWidth(), accent = GlassColors.Indigo, cornerRadius = 22.dp) {
            Text(
                stringResource(R.string.dl_list_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                downloadsReportedAt?.let { stringResource(R.string.dl_updated, formatRelativeTime(res, it)) } ?: stringResource(R.string.dl_waiting_first),
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkMuted,
            )
            if (downloadItems.isEmpty()) {
                Text(stringResource(R.string.dl_none), style = MaterialTheme.typography.bodySmall, color = palette.inkFaint)
            }
            downloadItems.forEach { item ->
                val stateColor = when (item.state) {
                    "DOWNLOADING" -> GlassColors.Indigo
                    "SEEDING", "COMPLETE" -> GlassColors.Green
                    "FAILED" -> GlassColors.Red
                    else -> palette.inkMuted
                }
                val detail = when (item.state) {
                    "DOWNLOADING" -> buildString {
                        val done = DownloadProtocol.formatBytes(item.doneBytes)
                        append(
                            if (item.totalBytes > 0) {
                                res.getString(R.string.dl_of, done, DownloadProtocol.formatBytes(item.totalBytes))
                            } else {
                                done
                            },
                        )
                        append(" · ").append(DownloadProtocol.formatSpeed(item.downBps))
                        item.etaSec?.let { append(" · ").append(res.getString(R.string.dl_left, DownloadProtocol.formatEta(res, it))) }
                    }
                    "SEEDING" -> stringResource(R.string.dl_seeding, DownloadProtocol.formatBytes(item.totalBytes), DownloadProtocol.formatSpeed(item.upBps))
                    "COMPLETE" -> stringResource(R.string.dl_complete, DownloadProtocol.formatBytes(item.totalBytes))
                    "FAILED" -> DownloadProtocol.describeItemError(res, item.error)
                    "QUEUED" -> stringResource(R.string.dl_queued_wait)
                    else -> DownloadProtocol.stateLabel(res, item.state)
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            item.name,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            DownloadProtocol.stateLabel(res, item.state),
                            style = MaterialTheme.typography.labelSmall,
                            color = stateColor,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    if (item.totalBytes > 0 && item.state != "FAILED") {
                        GlassProgressBar(
                            fraction = item.doneBytes.toFloat() / item.totalBytes.toFloat(),
                            accent = stateColor,
                        )
                    }
                    Text(
                        (if (item.kind == "TORRENT") "Torrent · " else "Link · ") + detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkMuted,
                    )
                }
            }
        }
    }

    val downloadLimitCard: @Composable () -> Unit = {
        val saved = savedLimitMbps
        val chosen = chosenLimitMbps ?: saved ?: DownloadProtocol.DEFAULT_LIMIT_MBPS
        val applied = appliedLimitMbps
        GlassCommandCard(
            title = stringResource(R.string.sl_title),
            tag = stringResource(R.string.tag_setting),
            description = stringResource(R.string.sl_desc),
            accent = GlassColors.Indigo,
        ) {
            val limitScroll = rememberScrollState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalEdgeFade(limitScroll)
                    .horizontalScroll(limitScroll),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DownloadProtocol.LIMIT_PRESETS_MBPS.forEach { mbps ->
                    GlassChip(
                        text = DownloadProtocol.limitLabel(res, mbps),
                        selected = chosen == mbps,
                        accent = GlassColors.Indigo,
                        onClick = { chosenLimitMbps = mbps },
                    )
                }
            }
            GlassButton(
                text = if (chosen == saved) stringResource(R.string.sl_applied) else stringResource(R.string.sl_apply, DownloadProtocol.limitLabel(res, chosen)),
                accent = GlassColors.Indigo,
                enabled = connected == true && chosen != saved && !applyingLimit,
                loading = applyingLimit,
                working = limitPending,
                onClick = { applyDownloadLimit(chosen) },
            )
            Text(
                if (applied == null) {
                    stringResource(R.string.sl_not_reported)
                } else if (applied == saved) {
                    stringResource(R.string.sl_using, DownloadProtocol.limitLabel(res, applied))
                } else {
                    stringResource(R.string.sl_still, DownloadProtocol.limitLabel(res, applied))
                },
                style = MaterialTheme.typography.bodySmall,
                color = LocalGlassPalette.current.inkMuted,
            )
        }
    }

    // Tailscale on the server computer: the switch follows what the agent last reported, and
    // shows the asked-for position (with the running light) while the change is on its way.
    val tailscaleRow: @Composable () -> Unit = {
        val reported = powerSnapshot?.tailscale
        val switching = commandPending && requestedTailscale != null
        val on = requestedTailscale ?: (reported == "RUNNING" || reported == "STARTING")
        val note = when {
            switching -> if (on) stringResource(R.string.ts_turning_on) else stringResource(R.string.ts_turning_off)
            reported == "NOT_INSTALLED" -> "Not installed on the server computer"
            reported == "NEEDS_LOGIN" -> "Needs a login on the server computer"
            reported == null -> stringResource(R.string.waiting_report)
            else -> null
        }
        GlassSwitchRow(
            title = "Tailscale",
            subtitle = note,
            checked = on,
            enabled = canSend && reported != null && reported != "NOT_INSTALLED",
            working = switching,
            accent = GlassColors.Blue,
            onCheckedChange = { wanted ->
                activeButton = null
                requestedTailscale = wanted
                AppLog.info("Tailscale", if (wanted) "Turning on" else "Turning off")
                sendCommand(PingProtocol.TAILSCALE_ACTION, PingProtocol.tailscaleCommand(wanted))
            },
        )
    }

    // Update server system: installs every available update (dnf upgrade) without a password;
    // the thin bar under the button follows the agent's progress report.
    val systemUpdateCard: @Composable () -> Unit = {
        val status = systemUpdate
        val palette = LocalGlassPalette.current
        GlassCommandCard(
            title = stringResource(R.string.upd_title),
            tag = stringResource(R.string.tag_update),
            description = if (device.platform == "macos") {
                stringResource(R.string.upd_desc_mac)
            } else {
                stringResource(R.string.upd_desc_linux)
            },
            accent = GlassColors.Green,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassButton(
                        text = stringResource(R.string.upd_button),
                        modifier = Modifier.weight(1f),
                        accent = GlassColors.Green,
                        enabled = canSend && status?.running != true,
                        loading = sending && activeButton == "update",
                        working = activeButton == "update" && commandPending,
                        onClick = {
                            activeButton = "update"
                            AppLog.info("Update", "System update requested")
                            sendCommand(PingProtocol.SYSTEM_UPDATE_ACTION, PingProtocol.systemUpdateCommand())
                        },
                    )
                    if (status?.running == true && device.reports("updateCancel")) {
                        GlassButton(
                            text = stringResource(R.string.common_cancel),
                            modifier = Modifier.weight(1f),
                            accent = GlassColors.Red,
                            prominent = false,
                            enabled = canSend,
                            loading = sending && activeButton == "updateCancel",
                            working = activeButton == "updateCancel" && commandPending,
                            onClick = { cancelUpdateRequested = true },
                        )
                    }
                }
                GlassProgressBar(
                    fraction = status?.fraction ?: 0f,
                    accent = if (status?.state == "FAILED") GlassColors.Red else GlassColors.Green,
                )
            }
            Text(
                when {
                    status == null -> stringResource(R.string.upd_none)
                    status.running -> status.describe(res)
                    else -> status.describe(res) +
                        (status.finishedAt?.let { " · ${formatRelativeTime(res, it)}" } ?: "")
                },
                style = MaterialTheme.typography.bodySmall,
                color = when {
                    status?.cancelled == true -> palette.inkMuted
                    status?.state == "FAILED" -> GlassColors.Red
                    else -> palette.inkMuted
                },
            )
            status?.stallMinutes(nowMs)?.let { minutes ->
                Text(
                    stringResource(R.string.upd_stall, minutes.toInt()),
                    style = MaterialTheme.typography.bodySmall,
                    color = GlassColors.Amber,
                )
            }
            val logLines = status?.logLines.orEmpty()
            if (logLines.isNotEmpty()) {
                Text(
                    pluralStringResource(
                        if (updateLogOpen) R.plurals.upd_hide_output else R.plurals.upd_show_output,
                        logLines.size,
                        logLines.size,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = GlassColors.Green,
                    maxLines = 1,
                    modifier = Modifier
                        .clickable { updateLogOpen = !updateLogOpen }
                        .padding(vertical = 4.dp),
                )
                if (updateLogOpen) {
                    Text(
                        logLines.joinToString("\n"),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = palette.inkMuted,
                    )
                    status?.outputAt?.let {
                        Text(
                            stringResource(R.string.upd_last_output, formatRelativeTime(res, it)),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.inkMuted,
                        )
                    }
                }
            }
            if (status?.state == "DONE" && status.rebootRecommended == true && device.supports("restart")) {
                GlassButton(
                    text = stringResource(R.string.restart_now),
                    accent = GlassColors.Amber,
                    prominent = false,
                    enabled = canSend && !serverAsleep,
                    working = activeButton == "restart" && commandPending,
                    onClick = { restartRequested = true },
                )
            }
            if (!device.reports("agentUpdate") && device.supports("agentUpdate")) {
                // An agent older than 2.11 doesn't know AGENT_UPDATE and would leave it pending.
                Text(
                    stringResource(R.string.upd_app_old_agent),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkMuted,
                )
            }
            if (device.reports("agentUpdate")) {
                // Update server app: the agent's own code, from the checkout it was installed from.
                GlassButton(
                    text = stringResource(R.string.upd_app_button),
                    accent = GlassColors.Indigo,
                    prominent = false,
                    enabled = canSend && !serverAsleep,
                    loading = sending && activeButton == "agentUpdate",
                    working = activeButton == "agentUpdate" && commandPending,
                    onClick = { agentUpdateRequested = true },
                )
                val note = when (agentUpdateOutcome) {
                    null -> null
                    "AGENT_UPDATING" -> if (agentUpdateFrom != null && device.agentVersion != null && device.agentVersion != agentUpdateFrom) {
                        stringResource(R.string.upd_app_done, device.agentVersion.orEmpty())
                    } else {
                        stringResource(R.string.upd_app_updating)
                    }
                    "AGENT_UP_TO_DATE" -> stringResource(R.string.upd_app_current, device.agentVersion ?: "?")
                    "NEEDS_INSTALL" -> stringResource(R.string.upd_app_needs_install)
                    "UPDATE_FAILED" -> stringResource(R.string.upd_app_failed)
                    "NOT_PERMITTED" -> stringResource(R.string.upd_app_not_permitted)
                    else -> stringResource(R.string.upd_app_error)
                }
                note?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (agentUpdateOutcome in setOf("AGENT_UPDATING", "AGENT_UP_TO_DATE")) palette.inkMuted else GlassColors.Amber,
                    )
                }
            }
        }
    }

    // Power history: CPU usage and package power over the last hour, 6 hours or day, from the
    // agent's once-a-minute samples.
    val powerHistoryCard: @Composable () -> Unit = {
        val palette = LocalGlassPalette.current
        val now = powerHistory.lastOrNull()?.timeMs?.coerceAtLeast(System.currentTimeMillis())
            ?: System.currentTimeMillis()
        val start = now - historyRange.millis
        val timeFormat = remember { java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()) }
        val startLabel = timeFormat.format(java.util.Date(start))
        GlassCard(Modifier.fillMaxWidth(), accent = GlassColors.Amber, cornerRadius = 22.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.hist_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HistoryRange.entries.forEach { range ->
                        GlassChip(
                            text = range.label,
                            selected = historyRange == range,
                            accent = GlassColors.Amber,
                            onClick = { historyRange = range },
                        )
                    }
                }
            }
            GlassLineChart(
                title = stringResource(R.string.hist_cpu),
                points = powerHistory.mapNotNull { sample -> sample.cpu?.let { ChartPoint(sample.timeMs, it) } },
                startMs = start,
                endMs = now,
                accent = GlassColors.Blue,
                format = { "${"%.0f".format(it)}%" },
                startLabel = startLabel,
                endLabel = stringResource(R.string.common_now),
                fixedMax = 100f,
            )
            GlassLineChart(
                title = stringResource(R.string.hist_power),
                points = powerHistory.mapNotNull { sample -> sample.watts?.let { ChartPoint(sample.timeMs, it) } },
                startMs = start,
                endMs = now,
                accent = GlassColors.Amber,
                format = { "${"%.1f".format(it)} W" },
                startLabel = startLabel,
                endLabel = stringResource(R.string.common_now),
            )
            Text(
                stringResource(R.string.hist_note),
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkFaint,
            )
        }
    }

    // The cards a category shows now: Developer Mode's own cards only while it is on.
    fun visibleCards(category: Category): List<CardId> =
        (cardOrders[category] ?: category.cards).filter { developerMode || !it.developerOnly }

    val adbCard: @Composable () -> Unit = {
        AdbCard(
            serverName = device.name,
            capabilities = device.capabilities,
            wifiIp = rememberWifiIpv4(),
            canSend = canSend && !serverAsleep,
            loading = sending && activeButton == "adb",
            working = activeButton == "adb" && commandPending,
            outcome = adbOutcome,
            onConnect = { command ->
                activeButton = "adb"
                adbOutcome = null
                AppLog.info("ADB", "Asking the server to connect to ${command["host"]}:${command["connectPort"]}")
                sendCommand(AdbConnect.ACTION, command)
            },
            pairLoading = sending && activeButton == "adbPair",
            pairWorking = activeButton == "adbPair" && commandPending,
            onPair = { command ->
                activeButton = "adbPair"
                adbOutcome = null
                AppLog.info("ADB", "Asking the server to pair with ${command["host"]}:${command["pairPort"]}")
                sendCommand(AdbConnect.PAIR_ACTION, command)
            },
            restartWorking = activeButton == "adbRestart" && commandPending,
            onRestart = {
                activeButton = "adbRestart"
                adbOutcome = null
                AppLog.info("ADB", "Asking the server to restart its adb server")
                sendCommand(AdbConnect.RESTART_ACTION, AdbConnect.restartCommand())
            },
        )
    }

    val cardContent: @Composable (CardId) -> Unit = { id ->
        if (!device.supports(id.capability)) {
            // The agent on this computer said it cannot do this (see Device.supports).
            GlassCard(Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                Text(
                    id.name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    stringResource(R.string.not_available_on, Devices.platformLabel(device.platform)),
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalGlassPalette.current.inkMuted,
                )
            }
        } else when (id) {
            CardId.PING -> pingCard()
            CardId.SPEAK -> speakCard()
            CardId.MEDIA -> mediaCard()
            CardId.APPS -> appsCard()
            CardId.POWER_CONTROLS -> powerControlsCard()
            CardId.POWER_MODE -> powerModeCard()
            CardId.SCAN -> scanCard()
            CardId.DEVICES -> networkCard()
            CardId.DOWNLOAD_ADD -> downloadAddCard()
            CardId.DOWNLOAD_LIST -> downloadListCard()
            CardId.DOWNLOAD_LIMIT -> downloadLimitCard()
            CardId.CONSOLE -> consoleCard()
            CardId.TAILSCALE -> tailscaleRow()
            CardId.SYSTEM_UPDATE -> systemUpdateCard()
            CardId.ADB -> adbCard()
            CardId.POWER_HISTORY -> powerHistoryCard()
            CardId.RECENT_COMMANDS -> recentCommandsCard()
        }
    }

    // What the Settings tab shows and changes.
    val settingsModel = SettingsModel(
        favoriteRows = favoriteRows,
        onFavoriteRows = { rows ->
            favoriteRows = FavoriteApps.clampRows(rows)
            settingsPrefs.edit().putInt("favoriteRows", favoriteRows).apply()
            AppLog.info("Settings", "Favorite rows set to $favoriteRows")
        },
        deviceNameCount = deviceNames.size,
        onImportNames = { names, done ->
            // One multi-path write: every name lands, or none does (the Rules check each).
            dataRef("network/aliases").updateChildren(names.mapValues { it.value as Any })
                .addOnSuccessListener {
                    AppLog.info("Network", "Imported ${names.size} device names")
                    done(Result.success(names.size))
                }
                .addOnFailureListener { exception ->
                    AppLog.error("Network", "Could not import device names: ${exception.localizedMessage}")
                    done(Result.failure(exception))
                }
        },
        appVersion = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
        computerName = device.name,
        serverVersion = device.agentVersion,
        developerMode = developerMode,
        onDeveloperMode = { on ->
            developerMode = on
            settingsPrefs.edit().putBoolean("developerMode", on).apply()
            AppLog.info("Settings", "Developer Mode " + if (on) "on" else "off")
        },
        language = AppLanguage.current(context),
        onLanguage = { language ->
            AppLog.info("Settings", "Language set to ${language.name}")
            AppLanguage.apply(context, language)
        },
    )

    // Commands tab, above the cards: Queue until awake, with an orange warning line while on.
    val queueSwitch: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            GlassSwitchRow(
                title = stringResource(R.string.queue_switch),
                checked = queueOn,
                onCheckedChange = { on ->
                    queueOn = on
                    QueueSwitch.save(settingsPrefs, on)
                    AppLog.info("Commands", "Queue until awake " + if (on) "on" else "off")
                },
                accent = GlassColors.Orange,
            )
            if (queueOn) {
                Text(
                    stringResource(R.string.queue_warning),
                    style = MaterialTheme.typography.bodySmall,
                    color = GlassColors.Orange,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }

    val categoryCards: @Composable (Category) -> Unit = categoryCards@{ category ->
        if (category == Category.SETTINGS) {
            SettingsContent(settingsModel)
            return@categoryCards
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            reorderHint()
            if (category == Category.COMMANDS) queueSwitch()
            val shown = visibleCards(category)
            ReorderableColumn(
                items = shown,
                itemKey = { it },
                enabled = reordering,
                onMove = { from, to ->
                    cardOrders[category] = CardOrder.moveShown(cardOrders[category] ?: category.cards, shown, from, to)
                },
                modifier = Modifier.fillMaxWidth(),
                accent = category.accent,
            ) { id -> cardContent(id) }
        }
    }

    // Portrait: switching bottom-nav tabs slides the cards sideways - a tab further right
    // slides in from the right, one further left slides in from the left.
    val categoryContent: @Composable () -> Unit = {
        AnimatedContent(
            targetState = selectedCategory,
            transitionSpec = {
                val forward = shownCategories.indexOf(targetState) > shownCategories.indexOf(initialState)
                (
                    slideInHorizontally(initialOffsetX = { width -> if (forward) width else -width }) +
                        fadeIn()
                    ) togetherWith (
                    slideOutHorizontally(targetOffsetX = { width -> if (forward) -width else width }) +
                        fadeOut()
                    )
            },
            label = "category",
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { translationX = tabSwipeOffset.value },
        ) { category ->
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                categoryCards(category)
            }
        }
    }

    // Landscape: the button in a category's left pane that opens one of its info cards on the
    // right - its title and a short line about what's in it; null hides the button.
    fun infoButton(id: CardId): Pair<String, String>? = when (id) {
        CardId.DEVICES -> if (networkDevices.isEmpty()) {
            null
        } else {
            res.getString(R.string.on_network) to
                res.getQuantityString(R.plurals.devices_found, networkDevices.size, networkDevices.size)
        }
        CardId.DOWNLOAD_LIST -> {
            val active = downloadItems.count { it.state == "DOWNLOADING" || it.state == "QUEUED" }
            res.getString(R.string.dl_list_title) to when {
                downloadItems.isEmpty() -> res.getString(R.string.dl_none_short)
                active > 0 -> res.getString(R.string.dl_active, active, downloadItems.size)
                else -> res.getString(R.string.dl_in_list, downloadItems.size)
            }
        }
        CardId.POWER_HISTORY -> res.getString(R.string.hist_title) to res.getString(R.string.hist_summary)
        else -> null
    }

    // Landscape folder of a category: its interactive cards (in the user's order, reorderable),
    // then a button for each info card, which opens that card in the right pane.
    val landscapeFolder: @Composable (Category) -> Unit = { category ->
        val cards = visibleCards(category)
        val interactive = cards.filter { it.kind == CardKind.INTERACTIVE }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            reorderHint()
            if (category == Category.COMMANDS) queueSwitch()
            ReorderableColumn(
                items = interactive,
                itemKey = { it },
                enabled = reordering,
                onMove = { from, to ->
                    // Move within the full order, so the info and hidden cards keep their places.
                    cardOrders[category] = CardOrder.moveShown(cardOrders[category] ?: category.cards, interactive, from, to)
                },
                modifier = Modifier.fillMaxWidth(),
                accent = category.accent,
            ) { id -> cardContent(id) }
            cards.filter { it.kind == CardKind.INFO }.forEach { id ->
                infoButton(id)?.let { (title, subtitle) ->
                    GlassFolderRow(
                        title = title,
                        subtitle = subtitle,
                        accent = category.accent,
                        selected = openInfoCard == id,
                        onClick = { openInfoCard = if (openInfoCard == id) null else id },
                    )
                }
            }
        }
    }

    // Landscape: the left pane works like browsing folders. At the root it lists only the
    // categories; opening one slides its cards in from the right over the list. Going back -
    // the "‹ Categories" chip, the system back button, or a left-to-right swipe anywhere on
    // the pane (Telegram-style, it follows the finger) - slides them out to the right again.
    val landscapeNavigator: @Composable () -> Unit = {
        val velocityTracker = remember { VelocityTracker() }
        Box(
            Modifier
                .fillMaxHeight()
                .width(300.dp)
                .clipToBounds()
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { velocityTracker.resetTracking() },
                        onDragEnd = {
                            if (openCategory != null) {
                                val velocityX = velocityTracker.calculateVelocity().x
                                if (velocityX > 800f || openProgress.value < 0.6f) {
                                    closeCategoryFolder()
                                } else {
                                    scope.launch { openProgress.animateTo(1f, tween(durationMillis = 200)) }
                                }
                            }
                        },
                        onDragCancel = {
                            if (openCategory != null) {
                                scope.launch { openProgress.animateTo(1f, tween(durationMillis = 200)) }
                            }
                        },
                    ) { change, dragAmount ->
                        if (openCategory != null) {
                            change.consume()
                            velocityTracker.addPosition(change.uptimeMillis, change.position)
                            val paneWidth = size.width.toFloat().coerceAtLeast(1f)
                            val next = (openProgress.value - dragAmount / paneWidth).coerceIn(0f, 1f)
                            scope.launch { openProgress.snapTo(next) }
                        }
                    }
                },
        ) {
            // Root level: just the category "folders". It drifts a little to the left and fades
            // out while a folder is open, like the previous screen in a navigation stack.
            val listScroll = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = -0.3f * openProgress.value * size.width
                        alpha = 1f - openProgress.value
                    }
                    .verticalEdgeFade(listScroll)
                    .verticalScroll(listScroll)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                header()
                Text(
                    stringResource(R.string.categories),
                    style = MaterialTheme.typography.labelLarge,
                    color = LocalGlassPalette.current.inkMuted,
                )
                reorderHint()
                ReorderableColumn(
                    items = shownCategories,
                    itemKey = { it },
                    enabled = reordering,
                    onMove = { from, to ->
                        // Hidden categories keep their place at the end of the saved order.
                        val moved = shownCategories.toMutableList().apply { add(to, removeAt(from)) }
                        categoryOrder = moved + categoryOrder.filter { it !in moved }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { category ->
                    GlassFolderRow(
                        title = stringResource(category.label),
                        subtitle = stringResource(category.contents),
                        accent = category.accent,
                        // The list is invisible (alpha 0) while a folder is open; don't let a
                        // tap on that invisible list open another one underneath.
                        onClick = { if (openCategory == null) openCategoryFolder(category) },
                    )
                }
            }

            // One level deeper: the open category's cards, on top of the list.
            openCategory?.let { category ->
                key(category) {
                    val folderScroll = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { translationX = (1f - openProgress.value) * size.width }
                            .verticalEdgeFade(folderScroll)
                            .verticalScroll(folderScroll)
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GlassChip("‹  " + stringResource(R.string.categories), onClick = { closeCategoryFolder() })
                            Spacer(Modifier.width(12.dp))
                            Text(
                                stringResource(category.label),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            // The header (and its reorder button) isn't on screen inside a
                            // folder, so the folder bar carries its own - when there are at
                            // least two cards here to reorder. Settings has no cards.
                            val interactiveCount = visibleCards(category).count { it.kind == CardKind.INTERACTIVE }
                            if (category != Category.SETTINGS && interactiveCount >= 2) reorderButton()
                        }
                        if (category == Category.SETTINGS) SettingsContent(settingsModel) else landscapeFolder(category)
                    }
                }
            }
        }
    }

    // Tapping anywhere on System Info asks the agent for a fresh report; a spinner sits in the
    // card's corner until the agent has published it.
    val systemInfoCard: @Composable () -> Unit = {
        powerSnapshot?.let { power ->
            val palette = LocalGlassPalette.current
            val refreshingInfo = commandAction == PingProtocol.SYSTEM_INFO_ACTION &&
                (sending || commandStatus == "PENDING" || commandStatus == "PROCESSING")
            GlassCard(
                Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        when {
                            refreshingInfo -> Unit
                            canSend -> {
                                AppLog.info("System info", "Refresh requested")
                                sendCommand(
                                    PingProtocol.SYSTEM_INFO_ACTION,
                                    PingProtocol.systemInfoCommand(),
                                )
                            }
                            else -> Toast.makeText(
                                context,
                                res.getString(R.string.cant_refresh),
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                    },
                accent = GlassColors.Amber,
                cornerRadius = 22.dp,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.sysinfo_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    AnimatedVisibility(visible = refreshingInfo, enter = fadeIn(), exit = fadeOut()) {
                        // Same look as the pull-to-refresh spinner: a small round chip with a
                        // spinning arc inside.
                        Box(
                            Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(palette.baseMid, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = GlassColors.Amber,
                            )
                        }
                    }
                }
                Text(
                    buildString {
                        power.reportedAt?.let { append(res.getString(R.string.si_last_report, formatRelativeTime(res, it))).append(" · ") }
                        append(res.getString(if (refreshingInfo) R.string.si_refreshing else R.string.si_tap_refresh))
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkMuted,
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    power.powerMode?.let {
                        val label = when (it) {
                            PingProtocol.MODE_POWERSAVE -> stringResource(R.string.pm_powersave)
                            PingProtocol.MODE_PERFORMANCE -> stringResource(R.string.pm_performance)
                            else -> stringResource(R.string.common_unknown)
                        }
                        Text(stringResource(R.string.si_power_mode, label), fontWeight = FontWeight.Medium)
                    }
                    power.lanIp?.let { ip ->
                        // Its own tap target: copies the address instead of refreshing the card.
                        val clipboard = LocalClipboardManager.current
                        Text(
                            stringResource(R.string.si_lan_ip, ip),
                            modifier = Modifier.clickable(onClickLabel = stringResource(R.string.si_copy_ip)) {
                                clipboard.setText(AnnotatedString(ip))
                                Toast.makeText(context, res.getString(R.string.common_copied, ip), Toast.LENGTH_SHORT).show()
                            },
                        )
                    }
                    power.usagePercent?.let { Text(stringResource(R.string.si_cpu_usage, "%.1f".format(it))) }
                    power.tempC?.let { Text(stringResource(R.string.si_cpu_temp, it.toString())) }
                    power.packageWatts?.let { watts ->
                        Text(stringResource(R.string.si_package_power, "%.1f".format(watts)))
                        val costPerHourEur = watts / 1000.0 * ELECTRICITY_PRICE_EUR_PER_KWH
                        Text(
                            stringResource(R.string.si_cost, "%.2f".format(costPerHourEur * 100), "%.2f".format(costPerHourEur * 24)),
                            style = MaterialTheme.typography.bodySmall,
                            color = LocalGlassPalette.current.inkMuted,
                        )
                    }
                    if (power.coreFreqMhz.isNotEmpty()) {
                        val avgGhz = power.coreFreqMhz.average() / 1000
                        Text(
                            stringResource(R.string.si_freq, "%.1f".format(avgGhz), power.coreFreqMhz.size.toString()),
                        )
                    }
                    power.batteryPercent?.let { Text(stringResource(R.string.si_battery, it.toString())) }
                    power.fanRpm?.let { Text(stringResource(R.string.si_fan, it.toString())) }
                    power.ecTempC?.let { Text(stringResource(R.string.si_ec_temp, it.toString())) }
                    PingProtocol.tailscaleLabel(res, power.tailscale)?.let { Text(stringResource(R.string.si_tailscale, it)) }
                    when (power.desktop) {
                        "ON" -> Text(stringResource(R.string.si_desktop_on))
                        "OFF" -> Text(stringResource(R.string.si_desktop_off))
                        else -> Unit
                    }
                }
                Text(
                    stringResource(R.string.si_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = LocalGlassPalette.current.inkFaint,
                )
            }
        }
    }

    val latestCommandCardContent: @Composable () -> Unit = {
        if (commandId != null) {
            GlassCard(Modifier.fillMaxWidth(), accent = statusColor(commandStatus), cornerRadius = 22.dp) {
                Text(
                    "Latest command",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("ID: $commandId", style = MaterialTheme.typography.bodySmall)
                    Text("Action: $commandAction")
                    Text("Status: ${commandStatus ?: if (sending) "SENDING" else "WAITING"}")
                    if (commandStatus == "FAILED" && errorCode != null) {
                        Text("Error: $errorCode", color = MaterialTheme.colorScheme.error)
                        (PingProtocol.describeError(englishRes, errorCode, commandAction) ?: DownloadProtocol.describeError(englishRes, errorCode))?.let {
                            Text(it, color = MaterialTheme.colorScheme.error)
                        }
                    }
                    if (commandStatus == "PENDING") {
                        Text(SleepCycle.queuedLine(sleepCycle, nowMs) ?: "Waiting for the agent.")
                    }
                    if (commandStatus == "PROCESSING") {
                        Text("The agent is processing this $commandAction.")
                    }
                    if (commandStatus == "SUCCESS") {
                        Text(
                            when (commandAction) {
                                PingProtocol.SPEAK_ACTION -> "The agent spoke your text."
                                PingProtocol.SLEEP_ACTION -> "The computer is going to sleep."
                                PingProtocol.SCAN_ACTION -> "Network scan complete."
                                PingProtocol.SHUTDOWN_ACTION -> "The computer is powering off now."
                                PingProtocol.POWER_MODE_ACTION -> "Power mode updated."
                                PingProtocol.SYSTEM_INFO_ACTION -> "System info refreshed."
                                PingProtocol.TAILSCALE_ACTION -> "Tailscale switched."
                                PingProtocol.SYSTEM_UPDATE_ACTION -> "Update started - follow it on the Update server system card."
                                PingProtocol.SYSTEM_UPDATE_CANCEL_ACTION -> "Update cancelled."
                                AdbConnect.ACTION -> "adb on the server is connected to this phone."
                                AdbConnect.RESTART_ACTION -> "adb server restarted on the server."
                                AdbConnect.PAIR_ACTION -> "adb on the server is paired with this phone."
                                DownloadProtocol.ACTION -> "Download started on the server computer - follow it under Downloads."
                                else -> "PONG received from the agent."
                            },
                        )
                    }
                }
            }
        }
    }

    // Developer Mode only (Settings).
    val connectionCard: @Composable () -> Unit = { if (developerMode) connectionCardContent() }
    val latestCommandCard: @Composable () -> Unit = { if (developerMode) latestCommandCardContent() }

    val errorText: @Composable () -> Unit = {
        if (error != null) {
            Text(error!!, color = MaterialTheme.colorScheme.error)
        }
    }

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    // System back (button or edge gesture) closes an open landscape folder before it would
    // leave the app.
    BackHandler(enabled = isLandscape && openCategory != null) { closeCategoryFolder() }
    // Declared after the folder handler, so while reordering, back ends reorder mode first.
    BackHandler(enabled = reordering) { toggleReordering() }
    DisposableEffect(Unit) {
        // Rotating or leaving the screen mid-reorder still keeps the order.
        onDispose { if (reordering) saveOrders() }
    }

    // A thin vertical gradient standing in for a hard divider between side-by-side panes.
    val verticalDivider: @Composable () -> Unit = {
        Box(
            Modifier
                .fillMaxHeight()
                .width(1.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            LocalGlassPalette.current.inkFaint.copy(alpha = 0.35f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
    }

    // A Box, so Settings can slide over the whole screen.
    Box(Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            contentColor = LocalGlassPalette.current.ink,
            bottomBar = {
                if (isLandscape) {
                    // No tab bar in landscape: the handle sits over the light at the bottom edge.
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .then(if (developerMode) Modifier.swipeUpToOpen(consoleSheet) else Modifier)
                            .windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        if (developerMode) consoleHandle()
                        CommandStatusLight(commandLight)
                    }
                } else {
                    bottomNav()
                }
            },
        ) { padding ->
            PullToRefreshBox(
                isRefreshing = refreshing,
                onRefresh = { refreshConnection() },
                state = pullState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    // The keyboard isn't part of the Scaffold's padding (the app draws edge to edge),
                    // so the content shrinks above it here - otherwise a text field near the bottom
                    // ends up hidden behind the keyboard.
                    .consumeWindowInsets(padding)
                    .imePadding(),
                indicator = {
                    PullToRefreshDefaults.Indicator(
                        state = pullState,
                        isRefreshing = refreshing,
                        modifier = Modifier.align(Alignment.TopCenter),
                        containerColor = LocalGlassPalette.current.baseMid,
                        color = GlassColors.Blue,
                    )
                },
            ) {
                if (isLandscape) {
                    // Left: the folder-style category navigator (categories -> cards). Right: a
                    // full-height "monitor" pane with everything that's read rather than tapped.
                    // Each pane scrolls on its own.
                    Row(Modifier.fillMaxSize()) {
                        landscapeNavigator()
                        verticalDivider()
                        val infoScroll = rememberScrollState()
                        // An info card of the open category, while one is open.
                        val openCategoryCards = openCategory?.let { cardOrders[it] ?: it.cards }.orEmpty()
                        val rightPaneTool: RightPaneView? = when {
                            openInfoCard != null && openInfoCard in openCategoryCards -> RightPaneView.Info(openInfoCard!!)
                            else -> null
                        }
                        LaunchedEffect(rightPaneTool) { infoScroll.scrollTo(0) }
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(1f)
                                .verticalEdgeFade(infoScroll)
                                .verticalScroll(infoScroll)
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            // Always first, whatever opens below it: is the database reachable?
                            connectionCard()
                            AnimatedContent(
                                targetState = rightPaneTool,
                                transitionSpec = {
                                    fadeIn(tween(durationMillis = 220)) togetherWith fadeOut(tween(durationMillis = 150))
                                },
                                label = "rightPane",
                                modifier = Modifier.fillMaxWidth(),
                            ) { tool ->
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    val infoCards: @Composable () -> Unit = {
                                        systemInfoCard()
                                        latestCommandCard()
                                        errorText()
                                    }
                                    when (tool) {
                                        // The opened info card goes first; the usual ones stay below it.
                                        is RightPaneView.Info -> {
                                            cardContent(tool.card)
                                            infoCards()
                                        }
                                        null -> infoCards()
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val portraitScroll = rememberScrollState()
                    val swipeTracker = remember { VelocityTracker() }
                    var swipeDrag by remember { mutableFloatStateOf(0f) }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            // Swipe left/right anywhere to change tab. Vertical drags still scroll
                            // (the scroll claims them first), and horizontally scrolling rows inside
                            // cards keep their own swipes. Keyed on the tabs: a gesture
                            // handler started with an older list (before the tabs changed)
                            // would never reach a tab added since.
                            .pointerInput(shownCategories) {
                                detectHorizontalDragGestures(
                                    onDragStart = {
                                        swipeTracker.resetTracking()
                                        swipeDrag = 0f
                                    },
                                    onDragEnd = {
                                        val velocityX = swipeTracker.calculateVelocity().x
                                        val flingVelocity = TAB_SWIPE_VELOCITY_DP_PER_S.dp.toPx()
                                        val distance = size.width * TAB_SWIPE_DISTANCE_FRACTION
                                        val step = when {
                                            velocityX < -flingVelocity -> 1
                                            velocityX > flingVelocity -> -1
                                            swipeDrag < -distance -> 1
                                            swipeDrag > distance -> -1
                                            else -> 0
                                        }
                                        if (step != 0) switchTab(step)
                                        swipeDrag = 0f
                                        scope.launch { tabSwipeOffset.animateTo(0f, tween(durationMillis = 250)) }
                                    },
                                    onDragCancel = {
                                        swipeDrag = 0f
                                        scope.launch { tabSwipeOffset.animateTo(0f, tween(durationMillis = 200)) }
                                    },
                                ) { change, dragAmount ->
                                    change.consume()
                                    swipeTracker.addPosition(change.uptimeMillis, change.position)
                                    swipeDrag += dragAmount
                                    val index = shownCategories.indexOf(selectedCategory)
                                    val hasNeighbour = if (swipeDrag < 0f) index < shownCategories.lastIndex else index > 0
                                    val follow = if (hasNeighbour) TAB_SWIPE_FOLLOW else TAB_SWIPE_FOLLOW_AT_EDGE
                                    val offset = swipeDrag * follow
                                    scope.launch { tabSwipeOffset.snapTo(offset) }
                                }
                            }
                            .verticalEdgeFade(portraitScroll)
                            .verticalScroll(portraitScroll)
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        header()
                        connectionCard()
                        categoryContent()
                        // Settings is about the app, not the computer: no System Info under it.
                        if (selectedCategory != Category.SETTINGS) {
                            systemInfoCard()
                            latestCommandCard()
                        }
                        errorText()
                    }
                }
            }
        }

        // The Console (Developer Mode): over everything, sliding up from under the bottom bar.
        if (developerMode) {
            SlideUpSheet(
                state = consoleSheet,
                title = stringResource(R.string.cat_console),
                closeDescription = stringResource(R.string.console_close),
            ) {
                consoleCard()
                recentCommandsCard()
            }
        }
    }
}

private fun connectionColor(connected: Boolean?): Color = when (connected) {
    true -> GlassColors.Green
    false -> GlassColors.Red
    null -> GlassColors.Amber
}

private fun statusColor(status: String?): Color = when (status) {
    "SUCCESS" -> GlassColors.Green
    "FAILED" -> GlassColors.Red
    RecentCommands.CANCELLED -> GlassColors.Neutral
    else -> GlassColors.Amber
}

private fun formatRelativeTime(res: Resources, epochMillis: Long): String {
    val seconds = (System.currentTimeMillis() - epochMillis) / 1000
    return when {
        seconds < 60 -> res.getString(R.string.time_just_now)
        seconds < 3_600 -> res.getString(R.string.time_min_ago, (seconds / 60).toInt())
        seconds < 86_400 -> res.getString(R.string.time_h_ago, (seconds / 3_600).toInt())
        else -> res.getString(R.string.time_d_ago, (seconds / 86_400).toInt())
    }
}

// A true alpha fade at the edges of a scrollable area (masking what's actually drawn, via
// BlendMode.DstIn) rather than painting an approximate-color overlay on top - so it looks right
// no matter what's behind it. Each edge only fades while there is more content hidden that way.
// CompositingStrategy.Offscreen renders the content to a buffer first so the mask only cuts into
// this content, not whatever is drawn behind it in the rest of the screen.
//
// ORDER MATTERS: put these BEFORE .verticalScroll()/.horizontalScroll() in the chain. Placed
// after, they'd wrap the full (unclipped, scrolled) content instead of the visible viewport,
// and the fades would sit off-screen at the content's own top/bottom.

private fun Modifier.verticalEdgeFade(state: ScrollState, edgeSize: Dp = 32.dp): Modifier =
    graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen).drawWithContent {
        drawContent()
        val fadePx = edgeSize.toPx().coerceAtMost(size.height / 2f)
        if (state.value > 0) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color.Black),
                    startY = 0f,
                    endY = fadePx,
                ),
                blendMode = BlendMode.DstIn,
            )
        }
        if (state.value < state.maxValue) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Black, Color.Transparent),
                    startY = size.height - fadePx,
                    endY = size.height,
                ),
                blendMode = BlendMode.DstIn,
            )
        }
    }

private fun Modifier.horizontalEdgeFade(state: ScrollState, edgeSize: Dp = 28.dp): Modifier =
    graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen).drawWithContent {
        drawContent()
        val fadePx = edgeSize.toPx().coerceAtMost(size.width / 2f)
        if (state.value > 0) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, Color.Black),
                    startX = 0f,
                    endX = fadePx,
                ),
                blendMode = BlendMode.DstIn,
            )
        }
        if (state.value < state.maxValue) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Black, Color.Transparent),
                    startX = size.width - fadePx,
                    endX = size.width,
                ),
                blendMode = BlendMode.DstIn,
            )
        }
    }

/** One app in the Apps card: its icon and name (up to two lines), Launchpad style. */
@Composable
internal fun AppTile(
    app: ServerApp,
    enabled: Boolean,
    working: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    longClickLabel: String? = null,
    editing: Boolean = false,
    removing: Boolean = false,
    onRemove: () -> Unit = {},
) {
    val palette = LocalGlassPalette.current
    // Fading and shrinking only through graphicsLayer: no relayout while it animates.
    val presence by animateFloatAsState(
        if (removing) 0f else 1f,
        tween(RECENT_REMOVE_MILLIS.toInt()),
        label = "tilePresence",
    )
    Column(
        modifier = modifier
            .graphicsLayer {
                alpha = presence
                scaleX = 0.7f + 0.3f * presence
                scaleY = 0.7f + 0.3f * presence
            }
            .clip(RoundedCornerShape(14.dp))
            // While editing, the tile itself does nothing (only the ✕ does). Holding it works
            // even while the computer can't take commands: it only changes Favorites.
            .combinedClickable(
                enabled = !editing,
                onClickLabel = stringResource(R.string.apps_open, app.name),
                onClick = { if (enabled) onClick() },
                onLongClickLabel = longClickLabel,
                onLongClick = onLongClick,
            )
            .padding(vertical = 6.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            AppIcon(app, Modifier.fillMaxSize())
            if (working) {
                CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = GlassColors.Orange)
            }
            // The red ✕, all at once on every tile: a short fade and pop, nothing more.
            // (Named in full: inside the tile's Column, Kotlin would pick ColumnScope's version.)
            androidx.compose.animation.AnimatedVisibility(
                visible = editing,
                enter = fadeIn(tween(150)) + scaleIn(tween(150), initialScale = 0.5f),
                exit = fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.5f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = (-8).dp, y = (-6).dp),
            ) {
                Box(
                    Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .clickable(enabled = !removing, onClickLabel = stringResource(R.string.apps_remove_recent, app.name), onClick = onRemove),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(GlassColors.Red),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = stringResource(R.string.apps_remove_recent, app.name),
                            tint = Color.White,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            app.name,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = if (enabled) palette.ink else palette.inkFaint,
        )
    }
}

/** An empty place in the Favorites deck: a faint rounded square with a "+" that adds an app. */
@Composable
internal fun AddAppSlot(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val palette = LocalGlassPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClickLabel = stringResource(R.string.apps_add_favorite), onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, palette.ink.copy(alpha = 0.18f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, tint = palette.inkFaint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(stringResource(R.string.apps_add_short), style = MaterialTheme.typography.labelSmall, color = palette.inkFaint)
    }
}

/** Picks an app for the Favorites deck: a search field and the apps not pinned yet. */
@Composable
internal fun FavoritePicker(apps: List<ServerApp>, favorites: List<String>, onPick: (ServerApp) -> Unit, onDismiss: () -> Unit) {
    var query by remember { mutableStateOf("") }
    val choices = remember(apps, favorites, query) {
        ServerApps.search(apps.filter { it.bundleId !in favorites }, query)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.fav_add_label)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassTextField(
                    value = query,
                    onValueChange = { query = it.take(60) },
                    placeholder = stringResource(R.string.apps_search_short),
                    clearDescription = stringResource(R.string.search_clear),
                    modifier = Modifier.fillMaxWidth(),
                )
                LazyColumn(Modifier.heightIn(max = 360.dp)) {
                    items(choices, key = { it.key }) { app ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClickLabel = stringResource(R.string.apps_add_one, app.name)) { onPick(app) }
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AppIcon(app, Modifier.size(32.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(app.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                if (choices.isEmpty()) {
                    Text(
                        if (query.isBlank()) stringResource(R.string.apps_all_favorite) else stringResource(R.string.apps_no_match, query.trim()),
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalGlassPalette.current.inkMuted,
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_close)) } },
    )
}

/** An app's icon (decoded once), or its first letter on a faint square when it has none. */
@Composable
internal fun AppIcon(app: ServerApp, modifier: Modifier = Modifier) {
    val palette = LocalGlassPalette.current
    val icon = remember(app.key, app.icon) {
        app.icon?.let { encoded ->
            runCatching {
                val bytes = Base64.decode(encoded, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }.getOrNull()
        }
    }
    if (icon != null) {
        Image(icon, contentDescription = null, modifier = modifier)
    } else {
        Box(
            modifier
                .clip(RoundedCornerShape(10.dp))
                .background(palette.ink.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(app.name.take(1).uppercase(), style = MaterialTheme.typography.titleMedium)
        }
    }
}
