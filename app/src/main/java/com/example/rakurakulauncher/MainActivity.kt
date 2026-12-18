package com.example.rakurakulauncher

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.rakurakulauncher.data.ProfileRepository
import com.example.rakurakulauncher.model.LaunchType
import com.example.rakurakulauncher.model.OneTouchContact
import com.example.rakurakulauncher.model.TileItem
import com.example.rakurakulauncher.ui.admin.AdminScreen
import com.example.rakurakulauncher.ui.admin.PinDialog
import com.example.rakurakulauncher.ui.components.RakurakuConfirmDialog
import com.example.rakurakulauncher.ui.dummy.ExternalAppHandler
import com.example.rakurakulauncher.ui.dummy.GenericDummyScreen
import com.example.rakurakulauncher.ui.dummy.LoanMatchingDummyScreen
import com.example.rakurakulauncher.ui.dummy.PermissionDummyScreen
import com.example.rakurakulauncher.ui.dummy.PlayStoreDummyScreen
import com.example.rakurakulauncher.ui.dummy.PropertySurveyGovScreen
import com.example.rakurakulauncher.ui.dummy.PropertySurveyPrivateScreen
import com.example.rakurakulauncher.ui.dummy.RestrictedBrowserDummyScreen
import com.example.rakurakulauncher.ui.home.HomeScreen
import com.example.rakurakulauncher.ui.home.TimeLockScreen
import com.example.rakurakulauncher.ui.theme.RakurakuColors
import com.example.rakurakulauncher.ui.theme.RakurakuLauncherTheme
import kotlinx.coroutines.delay

private sealed class AppRoute {
    data object Home : AppRoute()
    data object Admin : AppRoute()
    data class DummyTarget(val tile: TileItem) : AppRoute()
    data class DialConfirmSuccess(val title: String, val phoneNumber: String) : AppRoute()
    data class PlayStoreDummy(val packageName: String) : AppRoute()
}

class MainActivity : ComponentActivity() {

    private var returnHomeTrigger by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 白背景の画面なので、ステータスバー／ナビゲーションバーのアイコンは常に濃色にする
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        val repository = ProfileRepository(applicationContext)

        setContent {
            RakurakuLauncherTheme {
                RakurakuLauncherApp(
                    repository = repository,
                    returnHomeTrigger = returnHomeTrigger
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // 外部アプリから戻ってきたら必ずランチャーのホームに戻る
        returnHomeTrigger++
    }
}

@Composable
private fun RakurakuLauncherApp(
    repository: ProfileRepository,
    returnHomeTrigger: Int
) {
    val context = LocalContext.current

    var currentProfileId by remember { mutableStateOf(repository.getCurrentProfileId()) }
    var currentProfile by remember(currentProfileId) {
        mutableStateOf(repository.loadProfile(currentProfileId))
    }
    var allProfiles by remember { mutableStateOf(repository.getAllProfiles()) }
    var currentPin by remember { mutableStateOf(repository.getAdminPin()) }
    var route by remember { mutableStateOf<AppRoute>(AppRoute.Home) }

    // 利用時間カウント
    var usedMinutesToday by remember(currentProfileId) {
        mutableIntStateOf(repository.getUsedMinutesToday(currentProfileId))
    }
    var lockReason by remember(currentProfile) {
        mutableStateOf(repository.checkTimeLockReason(currentProfile))
    }

    // 外部アプリから戻ったときにホームへ戻す
    LaunchedEffect(returnHomeTrigger) {
        if (returnHomeTrigger > 0 && route is AppRoute.PlayStoreDummy) {
            route = AppRoute.Home
        } else if (returnHomeTrigger > 0 && route !is AppRoute.Admin) {
            route = AppRoute.Home
        }
        lockReason = repository.checkTimeLockReason(currentProfile)
    }

    // 10秒ごとに利用時間を計測し、制限超過ならロック画面へ
    LaunchedEffect(currentProfileId, currentProfile.timeLimit) {
        while (true) {
            delay(10_000L)
            if (currentProfile.timeLimit.enabled && lockReason == null && route !is AppRoute.Admin) {
                repository.addUsageSeconds(currentProfileId, 10)
                usedMinutesToday = repository.getUsedMinutesToday(currentProfileId)
                lockReason = repository.checkTimeLockReason(currentProfile)
            }
        }
    }

    // ダイアログ状態
    var showAdminPinDialog by remember { mutableStateOf(false) }
    var showTimeUnlockPinDialog by remember { mutableStateOf(false) }
    var pendingCallContact by remember { mutableStateOf<OneTouchContact?>(null) }
    var pendingCallTile by remember { mutableStateOf<TileItem?>(null) }
    var pendingSosTile by remember { mutableStateOf<TileItem?>(null) }
    var pendingExternalInstallPkg by remember { mutableStateOf<String?>(null) }
    var pendingParentApprovalTile by remember { mutableStateOf<TileItem?>(null) }

    // 権限状態
    var hasCallPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasContactsPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
        )
    }

    val callPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCallPermission = granted }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasContactsPermission = granted }

    // ランチャーのホームでは端末のBackボタンで抜けないように制御
    BackHandler(enabled = route !is AppRoute.Home) {
        route = AppRoute.Home
    }
    BackHandler(enabled = route is AppRoute.Home) {
        // ホーム画面のトップなので何もしない（キオスク/ランチャー維持）
    }

    fun executeTileAction(tile: TileItem) {
        // 許可リストにないアプリは起動しない
        if (!repository.isTileAllowed(currentProfile, tile)) return

        when (tile.launchType) {
            LaunchType.PHONE_DIAL -> {
                pendingCallTile = tile
            }
            LaunchType.EMERGENCY_SOS -> {
                pendingSosTile = tile
            }
            LaunchType.EXTERNAL_APP -> {
                if (ExternalAppHandler.isPackageInstalled(context, tile.packageName)) {
                    ExternalAppHandler.launchExternalApp(context, tile.packageName)
                } else {
                    pendingExternalInstallPkg = tile.packageName
                }
            }
            LaunchType.INTERNAL_DUMMY -> {
                route = AppRoute.DummyTarget(tile)
            }
        }
    }

    // 全画面共通でステータスバー／ナビゲーションバーと重ならないようにする
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RakurakuColors.BackgroundWhite)
            .systemBarsPadding()
    ) {
        if (lockReason != null && route !is AppRoute.Admin) {
            TimeLockScreen(
                reason = lockReason!!,
                onUnlockWithPinClick = { showTimeUnlockPinDialog = true }
            )
        } else {
            when (val currentRoute = route) {
                is AppRoute.Home -> {
                    val allowedTiles = repository.getAllowedTiles(currentProfile)
                    HomeScreen(
                        profile = currentProfile,
                        allowedTiles = allowedTiles,
                        usedMinutesToday = usedMinutesToday,
                        onTileClick = { tile ->
                            if (tile.requiresParentApproval) {
                                pendingParentApprovalTile = tile
                            } else {
                                executeTileAction(tile)
                            }
                        },
                        onOneTouchClick = { contact ->
                            pendingCallContact = contact
                        },
                        onAdminGearClick = {
                            showAdminPinDialog = true
                        }
                    )
                }

                is AppRoute.Admin -> {
                    AdminScreen(
                        currentProfile = currentProfile,
                        allProfiles = allProfiles,
                        currentPin = currentPin,
                        usedMinutesToday = usedMinutesToday,
                        onSwitchProfile = { newId ->
                            repository.setCurrentProfileId(newId)
                            currentProfileId = newId
                            currentProfile = repository.loadProfile(newId)
                            usedMinutesToday = repository.getUsedMinutesToday(newId)
                            lockReason = repository.checkTimeLockReason(currentProfile)
                        },
                        onUpdateProfile = { updated ->
                            repository.saveProfileOverride(updated)
                            currentProfile = updated
                            allProfiles = repository.getAllProfiles()
                            lockReason = repository.checkTimeLockReason(updated)
                        },
                        onResetProfileToDefault = { id ->
                            val reset = repository.resetProfileToDefault(id)
                            currentProfile = reset
                            allProfiles = repository.getAllProfiles()
                            lockReason = repository.checkTimeLockReason(reset)
                        },
                        onResetTodayUsage = { id ->
                            repository.resetTodayUsage(id)
                            usedMinutesToday = 0
                            lockReason = repository.checkTimeLockReason(currentProfile)
                        },
                        onChangePin = { newPin ->
                            repository.setAdminPin(newPin)
                            currentPin = newPin
                        },
                        onReturnHome = { route = AppRoute.Home }
                    )
                }

                is AppRoute.DummyTarget -> {
                    val tile = currentRoute.tile
                    when (tile.targetScreen) {
                        "loan_matching" -> LoanMatchingDummyScreen(
                            onReturnHome = { route = AppRoute.Home }
                        )
                        "property_survey_private" -> PropertySurveyPrivateScreen(
                            onReturnHome = { route = AppRoute.Home }
                        )
                        "property_survey_gov" -> PropertySurveyGovScreen(
                            repository = repository,
                            onReturnHome = { route = AppRoute.Home }
                        )
                        "camera_screen" -> PermissionDummyScreen(
                            title = tile.title,
                            permissionLabel = "カメラ",
                            isGranted = hasCameraPermission,
                            onRequestPermission = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                            grantedContentText = "カメラ権限は許可済みです。\n原型ではここでカメラアプリが起動します。",
                            onReturnHome = { route = AppRoute.Home }
                        )
                        "contacts_screen" -> PermissionDummyScreen(
                            title = tile.title,
                            permissionLabel = "連絡先読み取り",
                            isGranted = hasContactsPermission,
                            onRequestPermission = { contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS) },
                            grantedContentText = "連絡先権限は許可済みです。\n登録済みの連絡先一覧が表示されます（ダミー）。",
                            onReturnHome = { route = AppRoute.Home }
                        )
                        "browser_restricted" -> RestrictedBrowserDummyScreen(
                            expectedPin = currentPin,
                            onReturnHome = { route = AppRoute.Home }
                        )
                        "location_check" -> GenericDummyScreen(
                            title = tile.title,
                            description = "現在地確認（ダミー表示）\n\n現在地: 埼玉県蕨市中央付近\n最終更新: ただいま\n\n※保護者と安全に共有されています。",
                            onReturnHome = { route = AppRoute.Home }
                        )
                        "friends_monitored" -> GenericDummyScreen(
                            title = tile.title,
                            description = "LINE（中学生モード・ダミー表示）\n\n友だち追加は可能ですが、保護者画面から友だち一覧を確認できます。",
                            onReturnHome = { route = AppRoute.Home }
                        )
                        else -> GenericDummyScreen(
                            title = tile.title,
                            onReturnHome = { route = AppRoute.Home }
                        )
                    }
                }

                is AppRoute.DialConfirmSuccess -> {
                    PermissionDummyScreen(
                        title = "${currentRoute.title} 発信",
                        permissionLabel = "電話発信",
                        isGranted = hasCallPermission,
                        onRequestPermission = { callPermissionLauncher.launch(Manifest.permission.CALL_PHONE) },
                        grantedContentText = "発信先: ${currentRoute.title}\n番号: ${currentRoute.phoneNumber}\n\n※原型のため実際の発信は行わずダミー画面を表示しています。",
                        onReturnHome = { route = AppRoute.Home }
                    )
                }

                is AppRoute.PlayStoreDummy -> {
                    PlayStoreDummyScreen(
                        packageName = currentRoute.packageName,
                        onOpenRealPlayStore = {
                            ExternalAppHandler.openPlayStorePage(context, currentRoute.packageName)
                        },
                        onReturnHome = { route = AppRoute.Home }
                    )
                }
            }
        }
    }

    // --- 確認ダイアログ & PINダイアログ群 ---

    if (showAdminPinDialog) {
        PinDialog(
            title = "管理者モード PIN",
            subtitle = "4桁のPINを入力してください (初期値: 0000)",
            expectedPin = currentPin,
            onSuccess = {
                showAdminPinDialog = false
                route = AppRoute.Admin
            },
            onDismiss = { showAdminPinDialog = false }
        )
    }

    if (showTimeUnlockPinDialog) {
        PinDialog(
            title = "利用制限の解除",
            subtitle = "保護者・管理者PINで30分間延長します",
            expectedPin = currentPin,
            onSuccess = {
                showTimeUnlockPinDialog = false
                repository.temporarilyUnlock(30)
                lockReason = null
            },
            onDismiss = { showTimeUnlockPinDialog = false }
        )
    }

    pendingParentApprovalTile?.let { tile ->
        PinDialog(
            title = "保護者PIN確認",
            subtitle = "「${tile.title}」を開くには保護者のPINが必要です",
            expectedPin = currentPin,
            onSuccess = {
                pendingParentApprovalTile = null
                executeTileAction(tile)
            },
            onDismiss = { pendingParentApprovalTile = null }
        )
    }

    pendingCallContact?.let { contact ->
        RakurakuConfirmDialog(
            title = "電話の確認",
            message = "${contact.name}さんに電話しますか？\n(${contact.phoneNumber})",
            confirmText = "はい (電話する)",
            dismissText = "いいえ",
            onConfirm = {
                pendingCallContact = null
                route = AppRoute.DialConfirmSuccess(contact.name, contact.phoneNumber)
            },
            onDismiss = { pendingCallContact = null }
        )
    }

    pendingCallTile?.let { tile ->
        RakurakuConfirmDialog(
            title = "電話の確認",
            message = "「${tile.title}」を開いて電話をかけますか？",
            confirmText = "はい",
            dismissText = "いいえ",
            onConfirm = {
                pendingCallTile = null
                route = AppRoute.DialConfirmSuccess(tile.title, "ダイヤル画面")
            },
            onDismiss = { pendingCallTile = null }
        )
    }

    pendingSosTile?.let { tile ->
        RakurakuConfirmDialog(
            title = "緊急・呼び出し確認",
            message = "「${tile.title}」を実行しますか？",
            confirmText = "はい (実行する)",
            dismissText = "いいえ",
            confirmColor = RakurakuColors.AlertRed,
            onConfirm = {
                pendingSosTile = null
                route = AppRoute.DummyTarget(tile)
            },
            onDismiss = { pendingSosTile = null }
        )
    }

    pendingExternalInstallPkg?.let { pkg ->
        RakurakuConfirmDialog(
            title = "アプリ未インストール",
            message = "このアプリはまだ入っていません。\nインストールしますか？\n($pkg)",
            confirmText = "はい",
            dismissText = "いいえ",
            onConfirm = {
                pendingExternalInstallPkg = null
                route = AppRoute.PlayStoreDummy(pkg)
            },
            onDismiss = { pendingExternalInstallPkg = null }
        )
    }
}
