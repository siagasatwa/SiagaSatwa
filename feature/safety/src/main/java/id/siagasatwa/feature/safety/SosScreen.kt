package id.siagasatwa.feature.safety

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.siagasatwa.core.data.domain.Regions
import id.siagasatwa.core.data.repository.NearestOfficer
import id.siagasatwa.core.data.repository.OfficerRepository
import id.siagasatwa.core.data.repository.SosRepository
import id.siagasatwa.core.location.GeoMath
import id.siagasatwa.core.location.LocationProvider
import id.siagasatwa.core.model.GeoPoint
import id.siagasatwa.core.ui.component.StatusArt
import id.siagasatwa.core.ui.component.StatusIllustration
import id.siagasatwa.core.ui.component.formatCoord
import id.siagasatwa.core.ui.theme.Divider
import id.siagasatwa.core.ui.theme.InkMuted
import id.siagasatwa.core.ui.theme.SiagaTheme
import id.siagasatwa.core.ui.theme.SurfaceMuted
import id.siagasatwa.core.ui.theme.TintPink
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SosPhase {
    data object Idle : SosPhase
    data class Countdown(val secondsLeft: Int) : SosPhase
    data object Sending : SosPhase
    data class Sent(val point: GeoPoint, val delivered: Boolean) : SosPhase
}

/** F10: tahan 3 detik → hitung mundur 10 detik dengan tombol Batal → lokasi terkirim. */
@HiltViewModel
class SosViewModel @Inject constructor(
    private val sos: SosRepository,
    private val location: LocationProvider,
    private val officerRepository: OfficerRepository,
) : ViewModel() {
    private val _phase = MutableStateFlow<SosPhase>(SosPhase.Idle)
    val phase = _phase.asStateFlow()

    private val _nearestOfficer = MutableStateFlow<NearestOfficer?>(null)
    val nearestOfficer = _nearestOfficer.asStateFlow()

    private val _searchingOfficer = MutableStateFlow(false)
    val searchingOfficer = _searchingOfficer.asStateFlow()

    private var job: Job? = null

    init {
        refreshNearestOfficer()
    }

    fun refreshNearestOfficer(onResult: ((NearestOfficer?) -> Unit)? = null) = viewModelScope.launch {
        _searchingOfficer.value = true
        val point = runCatching { location.current() }.getOrNull()
        val nearest = officerRepository.findNearestCallableOfficer(point)
        _nearestOfficer.value = nearest
        _searchingOfficer.value = false
        onResult?.invoke(nearest)
    }

    fun startCountdown() {
        if (_phase.value != SosPhase.Idle) return
        job = viewModelScope.launch {
            for (s in 10 downTo 1) {
                _phase.value = SosPhase.Countdown(s)
                delay(1_000)
            }
            _phase.value = SosPhase.Sending
            val point = location.current()
            val delivered = sos.send(point)
            _phase.value = SosPhase.Sent(point, delivered)
        }
    }

    fun cancel() {
        job?.cancel()
        _phase.value = SosPhase.Idle
    }
}

@Composable
fun SosScreen(viewModel: SosViewModel = hiltViewModel()) {
    val phase by viewModel.phase.collectAsStateWithLifecycle()
    val nearestOfficer by viewModel.nearestOfficer.collectAsStateWithLifecycle()
    val searchingOfficer by viewModel.searchingOfficer.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showNoNumberDialog by remember { mutableStateOf(false) }

    // Getar berulang tiap detik selama hitung mundur 10 detik, lalu getar konfirmasi saat terkirim.
    LaunchedEffect(phase) {
        when (phase) {
            is SosPhase.Countdown -> vibrateOnce(context, 420L)
            is SosPhase.Sent -> vibratePattern(context, longArrayOf(0, 260, 120, 420))
            else -> Unit
        }
    }
    DisposableEffect(Unit) {
        onDispose { cancelVibration(context) }
    }

    Box(Modifier.fillMaxSize().background(Color.White)) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 14.dp)) {
                Text("Kontak Darurat", style = MaterialTheme.typography.headlineMedium)
                Text("Terancam satwa? Tahan tombol SOS untuk mengirim lokasimu.", style = MaterialTheme.typography.bodySmall, color = InkMuted)
            }
            HorizontalDivider(color = Divider)
            Box(
                Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 22.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    HoldToSosButton(
                        onTriggered = viewModel::startCountdown,
                        onHoldPulse = { vibrateOnce(context, 45L) },
                    )
                    Text(
                        "Lokasi terkirim ke petugas dan kontak daruratmu.\nAda 10 detik untuk membatalkan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = {
                            val readyPhone = nearestOfficer?.officer?.callablePhone
                            if (readyPhone != null) {
                                runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$readyPhone"))) }
                            } else {
                                viewModel.refreshNearestOfficer { found ->
                                    val phone = found?.officer?.callablePhone
                                    if (phone != null) {
                                        runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))) }
                                    } else {
                                        showNoNumberDialog = true
                                    }
                                }
                            }
                        },
                        enabled = !searchingOfficer,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SiagaTheme.status.darurat,
                            contentColor = Color.White,
                        ),
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("  PANGGIL DARURAT", style = MaterialTheme.typography.labelLarge)
                    }
                    nearestOfficer?.let { found ->
                        val o = found.officer
                        val dist = found.distanceM?.let { " · ${GeoMath.formatDistance(it)}" }.orEmpty()
                        Text(
                            "Petugas terdekat: ${o.name}$dist",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                            color = InkMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        when (val p = phase) {
            is SosPhase.Countdown -> CountdownOverlay(p.secondsLeft, onCancel = { cancelVibration(context); viewModel.cancel() })
            SosPhase.Sending -> CountdownOverlay(0, onCancel = {})
            is SosPhase.Sent -> SentOverlay(p, onClose = { cancelVibration(context); viewModel.cancel() })
            SosPhase.Idle -> Unit
        }
    }

    if (showNoNumberDialog) {
        AlertDialog(
            containerColor = Color.White,
            onDismissRequest = { showNoNumberDialog = false },
            title = { Text("Nomor petugas belum tersedia", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "Belum ada petugas terdekat yang mengisi nomor telepon di profilnya. Gunakan tombol tahan SOS 3 detik untuk mengirim lokasimu langsung ke posko petugas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                )
            },
            confirmButton = {
                TextButton(onClick = { showNoNumberDialog = false }) {
                    Text("Tutup", color = SiagaTheme.status.daruratText, fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}

@Composable
private fun HoldToSosButton(
    onTriggered: () -> Unit,
    onHoldPulse: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val red = SiagaTheme.status.darurat
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            Modifier
                .size(178.dp)
                .background(Color(0xFFF8E8E6), CircleShape)
                .semantics {
                    contentDescription = "SOS. Tahan 3 detik untuk mengirim lokasi."
                    onLongClick(label = "Kirim SOS") { onTriggered(); true }
                }
                .pointerInput(Unit) {
                    detectTapGestures(onPress = {
                        val pulseJob = scope.launch {
                            repeat(10) {
                                onHoldPulse()
                                delay(300)
                            }
                        }
                        val anim = scope.launch {
                            progress.snapTo(0f)
                            progress.animateTo(1f, tween(3_000, easing = LinearEasing))
                            pulseJob.cancel()
                            onTriggered()
                        }
                        tryAwaitRelease()
                        pulseJob.cancel()
                        if (progress.value < 1f) anim.cancel()
                        scope.launch { progress.snapTo(0f) }
                    })
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(152.dp).background(Color(0xFFF1D2CE), CircleShape))
            Canvas(Modifier.size(164.dp)) {
                val stroke = 6.dp.toPx()
                if (progress.value > 0f) {
                    drawArc(
                        color = red,
                        startAngle = -90f,
                        sweepAngle = 360f * progress.value,
                        useCenter = false,
                        topLeft = Offset(stroke / 2, stroke / 2),
                        size = Size(size.width - stroke, size.height - stroke),
                        style = Stroke(stroke, cap = StrokeCap.Round),
                    )
                }
            }
            Box(Modifier.size(124.dp).background(red, CircleShape), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(width = 12.dp, height = 72.dp)) {
                    val barW = size.width
                    val barH = size.height * 0.68f
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(0f, 0f),
                        size = Size(barW, barH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(barW / 2, barW / 2),
                    )
                    drawCircle(
                        color = Color.White,
                        radius = barW / 2,
                        center = Offset(size.width / 2, size.height - barW / 2),
                    )
                }
            }
        }
        Text(
            if (progress.value > 0f) "Terus tahan…" else "Tahan 3 detik",
            style = MaterialTheme.typography.titleSmall,
            color = Color(0xFF2C2A29),
        )
    }
}

@Composable
private fun CountdownOverlay(seconds: Int, onCancel: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(SiagaTheme.status.darurat).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("SOS AKAN TERKIRIM", color = Color.White, style = MaterialTheme.typography.labelLarge)
        Text(if (seconds > 0) seconds.toString() else "…", color = Color.White, fontSize = 120.sp, fontWeight = FontWeight.ExtraBold)
        Text("Lokasimu akan dikirim ke petugas dan kontak darurat.", color = Color.White, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
        Button(
            onClick = onCancel,
            enabled = seconds > 0,
            modifier = Modifier.padding(top = 32.dp).fillMaxWidth().height(72.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = SiagaTheme.status.daruratText),
        ) { Text("BATAL", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold) }
    }
}

@Composable
private fun SentOverlay(p: SosPhase.Sent, onClose: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Color.White).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        StatusIllustration(StatusArt.SOS, Modifier.size(200.dp, 167.dp))
        Text(if (p.delivered) "SOS terkirim" else "SOS tersimpan", style = MaterialTheme.typography.headlineMedium)
        Text(
            (if (p.delivered) "Petugas dan kontak darurat menerima lokasimu: " else "Belum ada sinyal, SOS dikirim ulang otomatis. Lokasimu: ") +
                "${formatCoord(p.point.lat)}, ${formatCoord(p.point.lng)}. Tetap tenang dan jauhi satwa.",
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted,
            textAlign = TextAlign.Center,
        )
        OutlinedButton(onClick = onClose, shape = CircleShape, modifier = Modifier.height(54.dp)) { Text("Tutup") }
    }
}

private fun vibratorOf(context: Context): Vibrator? = runCatching {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }
}.getOrNull()

private fun vibrateOnce(context: Context, durationMs: Long) {
    runCatching {
        val v = vibratorOf(context) ?: return
        if (!v.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            v.vibrate(durationMs)
        }
    }
}

private fun vibratePattern(context: Context, timings: LongArray) {
    runCatching {
        val v = vibratorOf(context) ?: return
        if (!v.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createWaveform(timings, -1))
        } else {
            @Suppress("DEPRECATION")
            v.vibrate(timings, -1)
        }
    }
}

private fun cancelVibration(context: Context) {
    runCatching { vibratorOf(context)?.cancel() }
}
