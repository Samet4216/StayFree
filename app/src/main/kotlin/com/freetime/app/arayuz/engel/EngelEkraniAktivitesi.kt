package com.freetime.app.arayuz.engel

import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Browser
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freetime.app.veri.EngelAksiyonu
import com.freetime.app.veri.EngelKarari
import com.freetime.app.veri.EngelOlayi
import com.freetime.app.veri.VeriDeposu
import com.freetime.app.servis.ErisilebilirlikServisi
import com.freetime.app.veri.KuralHedefTuru
import com.freetime.app.veri.UygulamaTemasi
import com.freetime.app.servis.GizliSekmeBildirimDinleyici
import com.freetime.app.arayuz.bilesenler.CamKart
import com.freetime.app.arayuz.bilesenler.HapEtiket
import com.freetime.app.arayuz.bilesenler.IkincilButon
import com.freetime.app.arayuz.bilesenler.AnaVurguButonu
import com.freetime.app.arayuz.bilesenler.TemaArkaPlanDekoru
import com.freetime.app.arayuz.tema.ArkaPlanEngel
import com.freetime.app.arayuz.tema.HafifCerceve
import com.freetime.app.arayuz.tema.Zumrut
import com.freetime.app.arayuz.tema.FreeTimeTemasi
import com.freetime.app.arayuz.tema.YuzeyKarti
import com.freetime.app.arayuz.tema.MetinSoluk
import com.freetime.app.arayuz.tema.MetinAna
import com.freetime.app.arayuz.tema.MetinIkincil
import kotlinx.coroutines.delay

class EngelEkraniAktivitesi : ComponentActivity() {
    private var currentTargetKey: String? = null
    private var eventTargetType: KuralHedefTuru? = null
    private var eventTargetValue: String = ""
    private var eventDisplayName: String = ""
    private var isPreviewActivity: Boolean = false
    private var exitEventRecorded: Boolean = false
    private var emergencyUnlocking: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )

        val targetKey = intent.getStringExtra(EXTRA_TARGET_KEY) ?: "PREVIEW"
        val targetTypeName = intent.getStringExtra(EXTRA_TARGET_TYPE) ?: KuralHedefTuru.APP.name
        val targetType = runCatching { KuralHedefTuru.valueOf(targetTypeName) }.getOrDefault(KuralHedefTuru.APP)
        val targetValue = intent.getStringExtra(EXTRA_TARGET_VALUE) ?: "preview"
        val displayName = intent.getStringExtra(EXTRA_DISPLAY_NAME) ?: "Uygulama"
        val reasonSubtitle = intent.getStringExtra(EXTRA_REASON_SUBTITLE) ?: "Kural aktif"
        val messageBody = intent.getStringExtra(EXTRA_MESSAGE_BODY)
            ?: "Şu an sadece sıkıldığın için bakıyorsun. Telefonu bırak, nefes al ve hedefine dön."
        val allowEmergency = intent.getBooleanExtra(EXTRA_ALLOW_EMERGENCY, true)
        val todayAttempts = intent.getIntExtra(EXTRA_TODAY_ATTEMPTS, 1)
        val isPreview = intent.getBooleanExtra(EXTRA_IS_PREVIEW, false)
        currentTargetKey = targetKey
        eventTargetType = targetType
        eventTargetValue = targetValue
        eventDisplayName = displayName
        isPreviewActivity = isPreview

        val repo = VeriDeposu.getInstance(this)
        val settings = repo.currentState.settings
        val isDarkTheme = settings.theme == UygulamaTemasi.DARK
        enableEdgeToEdge(
            statusBarStyle = if (isDarkTheme) SystemBarStyle.dark(AndroidColor.TRANSPARENT) else SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = if (isDarkTheme) SystemBarStyle.dark(AndroidColor.TRANSPARENT) else SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
        val usedEmergenciesToday = repo.getTodayEmergencyCount()
        val remainingEmergencies = (settings.emergencyDailyLimit - usedEmergenciesToday).coerceAtLeast(0)

        fun exitToHome() {
            if (!isPreview) {
                repo.recordBlockEvent(
                    EngelOlayi(
                        targetType = targetType,
                        targetValue = targetValue,
                        displayName = displayName,
                        actionTaken = EngelAksiyonu.EXITED
                    )
                )
                exitEventRecorded = true

                if (targetType == KuralHedefTuru.INCOGNITO) {
                    // Layer 1: Trigger Chrome's official close-all-incognito PendingIntent if available
                    val closedViaNotif = GizliSekmeBildirimDinleyici.closeAllChromeIncognitoTabs()

                    // Layer 3 (Guaranteed Normal-Google Reset): Switch Chrome's active tab model
                    // from Incognito back to a Normal Google tab, then return cleanly to Home screen!
                    // That way the next time the user opens Chrome/Google, it ALWAYS opens Normal Google!
                    ErisilebilirlikServisi.suppressIncognitoUntilMs = System.currentTimeMillis() + 3_000L
                    if (!closedViaNotif) {
                        runCatching {
                            val resetChromeIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")).apply {
                                setPackage("com.android.chrome")
                                putExtra(Browser.EXTRA_APPLICATION_ID, "com.freetime.app")
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            startActivity(resetChromeIntent)
                        }
                        Handler(Looper.getMainLooper()).postDelayed({
                            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                                addCategory(Intent.CATEGORY_HOME)
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            runCatching { startActivity(homeIntent) }
                        }, 320L)
                        finish()
                        return
                    }
                }

                val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_HOME)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                startActivity(homeIntent)
            }
            finish()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                exitToHome()
            }
        })

        setContent {
            FreeTimeTemasi(
                theme = settings.theme,
                accentTheme = settings.accentTheme
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    TemaArkaPlanDekoru()
                    InterventionScreen(
                        displayName = displayName,
                        reasonSubtitle = reasonSubtitle,
                        messageBody = messageBody,
                        todayAttempts = todayAttempts,
                        allowEmergency = allowEmergency,
                        remainingEmergencies = remainingEmergencies,
                        waitSeconds = settings.emergencyWaitSeconds,
                        defaultMinutes = settings.emergencyDefaultMinutes,
                        requireReason = settings.requireEmergencyReason,
                        isPreview = isPreview,
                        onExitClick = { exitToHome() },
                        onEmergencyConfirm = { durationMin, reason ->
                            if (!isPreview) {
                                emergencyUnlocking = true
                                repo.grantTemporaryUnlock(
                                    targetKey = targetKey,
                                    targetType = targetType,
                                    targetValue = targetValue,
                                    displayName = displayName,
                                    durationMinutes = durationMin,
                                    reason = reason
                                )
                            }
                            finish()
                        }
                    )
                }
            }

        }
    }

    override fun onStop() {
        super.onStop()
        if (isFinishing && !isPreviewActivity && !exitEventRecorded && !emergencyUnlocking) {
            val targetType = eventTargetType
            if (targetType != null) {
                VeriDeposu.getInstance(this).recordBlockEvent(
                    EngelOlayi(
                        targetType = targetType,
                        targetValue = eventTargetValue,
                        displayName = eventDisplayName,
                        actionTaken = EngelAksiyonu.EXITED
                    )
                )
                exitEventRecorded = true
            }
        }
        if (ErisilebilirlikServisi.activeBlockTargetKey == currentTargetKey) {
            ErisilebilirlikServisi.activeBlockTargetKey = null
        }
    }

    companion object {
        private const val EXTRA_TARGET_KEY = "target_key"
        private const val EXTRA_TARGET_TYPE = "target_type"
        private const val EXTRA_TARGET_VALUE = "target_value"
        private const val EXTRA_DISPLAY_NAME = "display_name"
        private const val EXTRA_REASON_SUBTITLE = "reason_subtitle"
        private const val EXTRA_MESSAGE_BODY = "message_body"
        private const val EXTRA_ALLOW_EMERGENCY = "allow_emergency"
        private const val EXTRA_TODAY_ATTEMPTS = "today_attempts"
        private const val EXTRA_IS_PREVIEW = "is_preview"

        fun launch(context: Context, decision: EngelKarari, isPreview: Boolean = false) {
            val intent = Intent(context, EngelEkraniAktivitesi::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_TARGET_KEY, decision.targetKey)
                putExtra(EXTRA_TARGET_TYPE, decision.targetType.name)
                putExtra(EXTRA_TARGET_VALUE, decision.targetValue)
                putExtra(EXTRA_DISPLAY_NAME, decision.displayName)
                putExtra(EXTRA_REASON_SUBTITLE, decision.reasonSubtitle)
                putExtra(EXTRA_MESSAGE_BODY, decision.messageBody)
                putExtra(EXTRA_ALLOW_EMERGENCY, decision.allowEmergencyUnlock)
                putExtra(EXTRA_TODAY_ATTEMPTS, decision.todayAttempts)
                putExtra(EXTRA_IS_PREVIEW, isPreview)
            }
            if (!isPreview) ErisilebilirlikServisi.activeBlockTargetKey = decision.targetKey
            try {
                context.startActivity(intent)
            } catch (error: Exception) {
                if (ErisilebilirlikServisi.activeBlockTargetKey == decision.targetKey) {
                    ErisilebilirlikServisi.activeBlockTargetKey = null
                }
                throw error
            }
        }
    }
}

@Composable
private fun InterventionScreen(
    displayName: String,
    reasonSubtitle: String,
    messageBody: String,
    todayAttempts: Int,
    allowEmergency: Boolean,
    remainingEmergencies: Int,
    waitSeconds: Int,
    defaultMinutes: Int,
    requireReason: Boolean,
    isPreview: Boolean,
    onExitClick: () -> Unit,
    onEmergencyConfirm: (Int, String) -> Unit
) {
    var emergencyMode by remember { mutableStateOf(false) }
    var countdown by remember { mutableIntStateOf(waitSeconds) }
    var reasonText by remember { mutableStateOf("") }
    var selectedMinutes by remember { mutableIntStateOf(defaultMinutes) }

    LaunchedEffect(emergencyMode) {
        if (emergencyMode) {
            countdown = waitSeconds
            while (countdown > 0) {
                delay(1000L)
                countdown -= 1
            }
        }
    }

    val breatheTransition = rememberInfiniteTransition(label = "zen_nefes")
    val glowAlpha by breatheTransition.animateFloat(
        initialValue = 0.06f,
        targetValue = 0.17f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "zen_hale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ArkaPlanEngel)
            .background(
                Brush.radialGradient(
                    colors = listOf(Zumrut.copy(alpha = glowAlpha), Color.Transparent),
                    radius = 780f
                )
            )
            .imePadding()
            .padding(horizontal = 28.dp, vertical = 48.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = YuzeyKarti,
                    border = BorderStroke(1.dp, HafifCerceve)
                ) {
                    Text(
                        text = if (isPreview) {
                            "$displayName • Önizleme"
                        } else {
                            "$displayName • Bugün $todayAttempts. deneme"
                        },
                        color = MetinIkincil,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = reasonSubtitle,
                    color = MetinSoluk,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                Text(
                    text = "“",
                    fontSize = 46.sp,
                    lineHeight = 40.sp,
                    fontWeight = FontWeight.Light,
                    color = Zumrut.copy(alpha = 0.65f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = messageBody,
                    color = MetinAna,
                    fontSize = 25.sp,
                    lineHeight = 36.sp,
                    letterSpacing = (-0.3).sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(22.dp))
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(3.dp)
                        .background(Zumrut.copy(alpha = 0.7f), RoundedCornerShape(2.dp))
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedVisibility(visible = !emergencyMode) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AnaVurguButonu(
                            text = "Tamam, çıkıyorum",
                            onClick = onExitClick,
                            modifier = Modifier.fillMaxWidth(),
                            height = 56.dp
                        )

                        if (allowEmergency) {
                            Spacer(modifier = Modifier.height(14.dp))
                            if (remainingEmergencies > 0 || isPreview) {
                                TextButton(onClick = { emergencyMode = true }) {
                                    Text(
                                        text = "Acil durum aç ($remainingEmergencies hak kaldı)",
                                        color = MetinSoluk,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            } else {
                                Text(
                                    text = "Bugünkü acil durum hakkın doldu",
                                    color = MetinSoluk,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = emergencyMode) {
                    CamKart(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = 20.dp
                    ) {
                        if (countdown > 0) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Gerçekten açman gerekiyor mu?",
                                    color = MetinIkincil,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "${countdown} sn",
                                    color = Zumrut,
                                    style = MaterialTheme.typography.displaySmall
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                AnaVurguButonu(
                                    text = "Vazgeçtim, çıkıyorum",
                                    onClick = onExitClick,
                                    modifier = Modifier.fillMaxWidth(),
                                    height = 50.dp
                                )
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Geçici Acil Durum İzni",
                                    color = MetinAna,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                if (requireReason) {
                                    OutlinedTextField(
                                        value = reasonText,
                                        onValueChange = { reasonText = it },
                                        placeholder = { Text("Kısaca neden açıyorsun?", color = MetinSoluk) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Zumrut,
                                            unfocusedBorderColor = HafifCerceve,
                                            focusedTextColor = MetinAna,
                                            unfocusedTextColor = MetinAna
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    listOf(2, 5, 10).forEach { min ->
                                        HapEtiket(
                                            text = "$min dk",
                                            selected = selectedMinutes == min,
                                            onClick = { selectedMinutes = min },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                                val canConfirm = !requireReason || reasonText.trim().length >= 3
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    IkincilButon(
                                        text = "Vazgeç",
                                        onClick = onExitClick,
                                        modifier = Modifier.weight(1f),
                                        height = 48.dp
                                    )
                                    AnaVurguButonu(
                                        text = "$selectedMinutes dk Aç",
                                        onClick = { onEmergencyConfirm(selectedMinutes, reasonText.trim()) },
                                        enabled = canConfirm,
                                        modifier = Modifier.weight(1f),
                                        height = 48.dp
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
