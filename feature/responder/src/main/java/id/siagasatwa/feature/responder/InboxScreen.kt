package id.siagasatwa.feature.responder

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.siagasatwa.core.data.domain.Regions
import id.siagasatwa.core.location.GeoMath
import id.siagasatwa.core.model.GeoPoint
import id.siagasatwa.core.model.Report
import id.siagasatwa.core.model.RiskLevel
import id.siagasatwa.core.model.SosEvent
import id.siagasatwa.core.ui.component.appearIn
import id.siagasatwa.core.ui.component.formatRelative
import id.siagasatwa.core.ui.component.riskColor
import id.siagasatwa.core.ui.theme.ActionPink
import id.siagasatwa.core.ui.theme.ForestGreen
import id.siagasatwa.core.ui.theme.Ink
import id.siagasatwa.core.ui.theme.InkMuted
import id.siagasatwa.core.ui.theme.PinkDeep
import id.siagasatwa.core.ui.theme.SiagaTheme
import id.siagasatwa.core.ui.theme.SurfaceMuted
import id.siagasatwa.feature.map.OfficerMap
import id.siagasatwa.feature.map.toPin

/** 12 — Inbox Petugas: diurutkan menurut level triase; SOS aktif di paling atas. */
@Composable
fun InboxScreen(
    mapsEnabled: Boolean,
    onOpenMap: (filter: String?, focusId: String?) -> Unit,
    onOpenReport: (String) -> Unit,
    onAssign: (String) -> Unit,
    viewModel: InboxViewModel = hiltViewModel(),
) {
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val sos by viewModel.sos.collectAsStateWithLifecycle()
    val teams by viewModel.teams.collectAsStateWithLifecycle()
    val me by viewModel.me.collectAsStateWithLifecycle()
    val undo by viewModel.undo.collectAsStateWithLifecycle()
    var rejecting by remember { mutableStateOf<Report?>(null) }
    var showNotifications by remember { mutableStateOf(false) }

    val urgentReports = reports.filter { it.isOpen && it.riskLevel == RiskLevel.DARURAT }
    val otherReports = reports.filterNot { it.isOpen && it.riskLevel == RiskLevel.DARURAT }
    val hasNotif = sos.isNotEmpty() || reports.any { it.status in actionableStatuses }

    Box(Modifier.fillMaxSize().background(SurfaceMuted)) {
        Column(Modifier.fillMaxSize()) {
            InboxHeader(
                reports = reports,
                hasNotif = hasNotif,
                onNotifications = { showNotifications = true },
            )
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(top = 14.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Column(
                        Modifier.padding(horizontal = 16.dp).fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color.White)
                            .clickable(role = Role.Button, onClickLabel = "Buka peta penuh") { onOpenMap(null, null) }.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Peta laporan sekitar", style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp), color = Ink)
                            Text(
                                "Buka peta",
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp, textDecoration = TextDecoration.Underline),
                                color = PinkDeep,
                            )
                        }
                        OfficerMap(
                            pins = reports.filter { it.isOpen }.map { it.toPin() } +
                                sos.map { it.toPin() } +
                                teams.mapNotNull { it.toPin() },
                            me = me,
                            fallbackCenter = GeoPoint(Regions.DEMO.settlementLat, Regions.DEMO.settlementLng),
                            mapsEnabled = mapsEnabled,
                            interactive = false,
                            modifier = Modifier.fillMaxWidth().height(126.dp).clip(RoundedCornerShape(16.dp)),
                        )
                    }
                }
                if (sos.isNotEmpty() || urgentReports.isNotEmpty()) {
                    item {
                        Text(
                            "PERLU TINDAKAN SEGERA",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkMuted,
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp),
                        )
                    }
                    itemsIndexed(sos, key = { _, e -> "sos-${e.id}" }) { i, e ->
                        CompactSosCard(
                            e = e,
                            me = me,
                            onClick = { onOpenMap("SOS", e.id) },
                            modifier = Modifier.animateItem().appearIn(i).padding(horizontal = 16.dp),
                        )
                    }
                    itemsIndexed(urgentReports, key = { _, r -> r.id }) { i, r ->
                        UrgentReportCard(
                            r = r,
                            onClick = { onOpenReport(r.id) },
                            modifier = Modifier.animateItem().appearIn(sos.size + i).padding(horizontal = 16.dp),
                        )
                    }
                }
                if (otherReports.isNotEmpty()) {
                    item {
                        Text(
                            "LAPORAN LAINNYA",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkMuted,
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp),
                        )
                    }
                    itemsIndexed(otherReports, key = { _, r -> r.id }) { i, r ->
                        OtherReportCard(
                            r = r,
                            onClick = { onOpenReport(r.id) },
                            modifier = Modifier.animateItem().appearIn(i).padding(horizontal = 16.dp),
                        )
                    }
                }
                if (reports.isEmpty() && sos.isEmpty()) {
                    item { Text("Belum ada laporan masuk.", style = MaterialTheme.typography.bodyMedium, color = InkMuted, modifier = Modifier.padding(24.dp)) }
                }
            }
        }
        UndoBar(undo, viewModel::undo, viewModel::dismissUndo, Modifier.align(Alignment.BottomCenter))
    }
    if (showNotifications) {
        OfficerNotificationsSheet(
            sos = sos,
            reports = reports,
            onDismiss = { showNotifications = false },
            onOpenSos = { id -> onOpenMap("SOS", id) },
            onOpenReport = onOpenReport,
        )
    }
    rejecting?.let { r ->
        RejectDialog(r, onDismiss = { rejecting = null }, onReject = { reason -> viewModel.reject(r, reason); rejecting = null })
    }
}

@Composable
private fun InboxHeader(reports: List<Report>, hasNotif: Boolean, onNotifications: () -> Unit) {
    val c = reports.counts()
    Column(
        Modifier
            .fillMaxWidth()
            .background(ForestGreen, RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "PETUGAS BKSDA",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    color = Color(0xFFA5D1B5),
                )
                Text("Inbox Petugas", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            }
            Box {
                IconButton(
                    onClick = onNotifications,
                    modifier = Modifier.size(44.dp).background(Color(0x26FFFFFF), CircleShape),
                ) {
                    Icon(Icons.Rounded.Notifications, contentDescription = "Notifikasi Petugas", tint = Color.White)
                }
                if (hasNotif) {
                    Box(Modifier.align(Alignment.TopEnd).padding(top = 6.dp, end = 6.dp).size(9.dp).background(ActionPink, CircleShape))
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Counter(c.actionable, "Perlu aksi", highlighted = true, modifier = Modifier.weight(1f))
            Counter(c.verified, "Verifikasi", highlighted = false, modifier = Modifier.weight(1f))
            Counter(c.assigned, "Ditugaskan", highlighted = false, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun Counter(n: Int, label: String, highlighted: Boolean, modifier: Modifier) {
    Column(
        modifier
            .background(if (highlighted) Color.White else Color(0x1FFFFFFF), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(n.toString(), style = MaterialTheme.typography.titleLarge, color = if (highlighted) ForestGreen else Color.White)
        Text(
            label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
            color = if (highlighted) ForestGreen else Color(0xFFD9EBD3),
        )
    }
}

@Composable
private fun CompactSosCard(e: SosEvent, me: GeoPoint?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val dist = me?.let { GeoMath.formatDistance(GeoMath.haversineM(it.lat, it.lng, e.lat, e.lng)) + " dari Anda" }
    Row(
        modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(1.dp, Color(0xFFF2B8B0), RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(5.dp).fillMaxHeight().background(SiagaTheme.status.darurat))
        Row(
            Modifier.weight(1f).padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "SOS",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.background(SiagaTheme.status.darurat, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                    Text("${e.userName ?: "Warga"} minta bantuan", style = MaterialTheme.typography.titleSmall, color = Ink)
                }
                Text(
                    listOfNotNull(formatRelative(e.createdAtMillis), dist).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                )
            }
            Box(Modifier.size(34.dp).background(SiagaTheme.status.darurat, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun UrgentReportCard(r: Report, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(5.dp).fillMaxHeight().background(SiagaTheme.status.darurat))
        Row(
            Modifier.weight(1f).padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "DARURAT",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.background(SiagaTheme.status.darurat, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                    Text(r.title, style = MaterialTheme.typography.titleSmall, color = Ink, maxLines = 1)
                }
                Text(
                    "${formatRelative(r.occurredAtMillis)} · ${r.locationLabel.removePrefix("Kec. ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                )
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = SiagaTheme.status.darurat)
        }
    }
}

@Composable
private fun OtherReportCard(r: Report, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(r.title, style = MaterialTheme.typography.titleSmall, color = Ink)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(8.dp).background(riskColor(r.riskLevel), CircleShape))
                Text(
                    r.riskLevel.label,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = riskColor(r.riskLevel),
                )
                Text(
                    "· ${formatRelative(r.occurredAtMillis)} · ${r.locationLabel.removePrefix("Kec. ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                    maxLines = 1,
                )
            }
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = InkMuted)
    }
}
