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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.siagasatwa.core.model.Report
import id.siagasatwa.core.model.ReportStatus
import id.siagasatwa.core.model.ResponseTeam
import id.siagasatwa.core.ui.component.animatedTabColor
import id.siagasatwa.core.ui.component.appearIn
import id.siagasatwa.core.ui.component.formatRelative
import id.siagasatwa.core.ui.component.riskColor
import id.siagasatwa.core.ui.component.tabBounce
import id.siagasatwa.core.ui.theme.ActionPink
import id.siagasatwa.core.ui.theme.Divider
import id.siagasatwa.core.ui.theme.ForestGreen
import id.siagasatwa.core.ui.theme.Ink
import id.siagasatwa.core.ui.theme.InkMuted
import id.siagasatwa.core.ui.theme.SiagaTheme
import id.siagasatwa.core.ui.theme.SurfaceMuted

enum class TeamTab { TASKS, MAP, ACCOUNT }

/** Navigasi bawah Tim Lapangan: Tugas, Peta, Akun. */
@Composable
fun TeamBottomBar(current: TeamTab?, onTasks: () -> Unit, onMap: () -> Unit, onAccount: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(Color.White).navigationBarsPadding()) {
        HorizontalDivider(color = Divider)
        Row(Modifier.fillMaxWidth().height(64.dp), verticalAlignment = Alignment.CenterVertically) {
            TeamNavItem(Icons.Rounded.AssignmentTurnedIn, "Tugas", current == TeamTab.TASKS, onTasks, Modifier.weight(1f))
            TeamNavItem(Icons.Rounded.Map, "Peta", current == TeamTab.MAP, onMap, Modifier.weight(1f))
            TeamNavItem(Icons.Rounded.Groups, "Akun", current == TeamTab.ACCOUNT, onAccount, Modifier.weight(1f))
        }
    }
}

@Composable
private fun TeamNavItem(icon: ImageVector, label: String, active: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val color = animatedTabColor(active)
    Column(
        modifier.heightIn(min = 56.dp).clickable(role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.tabBounce(active))
        Text(label, fontSize = 11.sp, style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp), color = color)
    }
}

/** 19 — Daftar Tugas Tim Lapangan (1 Akun = 1 Tim) + 19B Notifikasi Tugas. */
@Composable
fun TeamTasksScreen(
    onOpenTask: (String) -> Unit,
    onOpenMap: (String?) -> Unit,
    viewModel: TeamTasksViewModel = hiltViewModel(),
) {
    val team by viewModel.team.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    var showNotifications by remember { mutableStateOf(false) }

    val counts = tasks.teamCounts()
    val newTasks = tasks.filter { it.status == ReportStatus.HANDLED }
    val activeTasks = tasks.filter { it.status == ReportStatus.EN_ROUTE || it.status == ReportStatus.ON_SITE }
    val doneTasks = tasks.filter { it.status == ReportStatus.CLOSED }

    Column(Modifier.fillMaxSize().background(SurfaceMuted)) {
        TeamHeader(
            team = team,
            counts = counts,
            hasNotif = newTasks.isNotEmpty() || activeTasks.isNotEmpty(),
            onNotifications = { showNotifications = true },
        )
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (newTasks.isNotEmpty()) {
                item {
                    Text(
                        "TUGAS BARU",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = InkMuted,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
                itemsIndexed(newTasks, key = { _, r -> r.id }) { i, r ->
                    NewTaskCard(r, onClick = { onOpenTask(r.id) }, modifier = Modifier.animateItem().appearIn(i).padding(horizontal = 16.dp))
                }
            }
            if (activeTasks.isNotEmpty()) {
                item {
                    Text(
                        "SEDANG BERJALAN",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = InkMuted,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp),
                    )
                }
                itemsIndexed(activeTasks, key = { _, r -> r.id }) { i, r ->
                    CompactTeamTaskRow(
                        report = r,
                        dotColor = SiagaTheme.status.waspada,
                        statusLabel = r.status.label,
                        detail = "${formatRelative(r.occurredAtMillis).removeSuffix(" lalu")} · ${r.locationLabel.removePrefix("Kec. ")}",
                        onClick = { onOpenTask(r.id) },
                        modifier = Modifier.animateItem().appearIn(i).padding(horizontal = 16.dp),
                    )
                }
            }
            if (doneTasks.isNotEmpty()) {
                item {
                    Text(
                        "RIWAYAT SELESAI",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = InkMuted,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp),
                    )
                }
                itemsIndexed(doneTasks, key = { _, r -> r.id }) { i, r ->
                    CompactTeamTaskRow(
                        report = r,
                        dotColor = ForestGreen,
                        statusLabel = "Selesai",
                        detail = listOfNotNull(r.resolutionOutcome?.takeIf { it.isNotBlank() }, formatRelative(r.resolvedAtMillis ?: r.occurredAtMillis)).joinToString(" · "),
                        onClick = { onOpenTask(r.id) },
                        modifier = Modifier.animateItem().appearIn(i).padding(horizontal = 16.dp),
                    )
                }
            }
            if (tasks.isEmpty()) {
                item {
                    Column(
                        Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(24.dp))
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text("Belum ada tugas", style = MaterialTheme.typography.titleMedium, color = Ink)
                        Text(
                            "Tugas yang ditugaskan Petugas Posko untuk tim ini akan muncul otomatis di sini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted,
                        )
                    }
                }
            }
        }
    }

    if (showNotifications) {
        TeamNotificationsSheet(
            newTasks = newTasks,
            activeTasks = activeTasks,
            onDismiss = { showNotifications = false },
            onOpenTask = onOpenTask,
        )
    }
}

@Composable
private fun TeamHeader(team: ResponseTeam?, counts: TeamTaskCounts, hasNotif: Boolean, onNotifications: () -> Unit) {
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
                    "TIM LAPANGAN · ${team?.code ?: "TM"}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    color = Color(0xFFA5D1B5),
                )
                Text(team?.label ?: "Tim Lapangan", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            }
            Box {
                IconButton(
                    onClick = onNotifications,
                    modifier = Modifier.size(44.dp).background(Color(0x26FFFFFF), CircleShape),
                ) {
                    Icon(Icons.Rounded.Notifications, contentDescription = "Notifikasi Tugas", tint = Color.White)
                }
                if (hasNotif) {
                    Box(Modifier.align(Alignment.TopEnd).padding(top = 6.dp, end = 6.dp).size(9.dp).background(ActionPink, CircleShape))
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TeamCounter(counts.waiting, "Tugas baru", highlighted = true, modifier = Modifier.weight(1f))
            TeamCounter(counts.inProgress, "Berjalan", highlighted = false, modifier = Modifier.weight(1f))
            TeamCounter(counts.completed, "Selesai", highlighted = false, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun TeamCounter(n: Int, label: String, highlighted: Boolean, modifier: Modifier) {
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
private fun NewTaskCard(r: Report, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val accent = riskColor(r.riskLevel)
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
        Box(Modifier.width(5.dp).fillMaxHeight().background(accent))
        Row(
            Modifier.weight(1f).padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        r.riskLevel.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.background(accent, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                    Text(r.title, style = MaterialTheme.typography.titleSmall, color = Ink, maxLines = 1)
                }
                val firstInstr = r.assignment?.instructions?.firstOrNull()
                Text(
                    listOfNotNull(formatRelative(r.occurredAtMillis), r.locationLabel.removePrefix("Kec. ").takeIf { it.isNotBlank() }, firstInstr).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                    maxLines = 1,
                )
            }
            Box(Modifier.size(34.dp).background(accent, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun CompactTeamTaskRow(
    report: Report,
    dotColor: Color,
    statusLabel: String,
    detail: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
            Text(report.title, style = MaterialTheme.typography.titleSmall, color = Ink)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(8.dp).background(dotColor, CircleShape))
                Text(statusLabel, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = dotColor)
                if (detail.isNotBlank()) {
                    Text("· $detail", style = MaterialTheme.typography.bodySmall, color = InkMuted, maxLines = 1)
                }
            }
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = InkMuted)
    }
}

/** 19B — Bottom sheet Notifikasi Tugas Tim Lapangan sesuai Figma. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TeamNotificationsSheet(
    newTasks: List<Report>,
    activeTasks: List<Report>,
    onDismiss: () -> Unit,
    onOpenTask: (String) -> Unit,
) {
    val total = newTasks.size + activeTasks.size
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Notifikasi Tugas", style = MaterialTheme.typography.titleLarge, color = Ink)
                Text("$total terbaru", style = MaterialTheme.typography.bodySmall, color = InkMuted)
            }
            if (total == 0) {
                Text("Belum ada notifikasi tugas baru.", style = MaterialTheme.typography.bodyMedium, color = InkMuted, modifier = Modifier.padding(vertical = 12.dp))
            }
            newTasks.take(3).forEach { r ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFF2B8B0), RoundedCornerShape(18.dp))
                        .clickable(role = Role.Button) { onDismiss(); onOpenTask(r.id) },
                ) {
                    Box(Modifier.width(5.dp).fillMaxHeight().background(SiagaTheme.status.darurat))
                    Column(Modifier.weight(1f).padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "TUGAS BARU",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.background(SiagaTheme.status.darurat, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                            Text(formatRelative(r.occurredAtMillis), style = MaterialTheme.typography.bodySmall, color = InkMuted)
                        }
                        Text(r.title, style = MaterialTheme.typography.titleSmall, color = Ink)
                        Text("Ditugaskan oleh Petugas Posko · ${r.locationLabel.removePrefix("Kec. ")}", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                    }
                }
            }
            activeTasks.take(3).forEach { r ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(SurfaceMuted)
                        .clickable(role = Role.Button) { onDismiss(); onOpenTask(r.id) }
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(r.status.label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ForestGreen)
                        Text(formatRelative(r.occurredAtMillis), style = MaterialTheme.typography.bodySmall, color = InkMuted)
                    }
                    Text(r.title, style = MaterialTheme.typography.titleSmall, color = Ink)
                    Text("Status diperbarui oleh tim di lapangan", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                }
            }
            OutlineAction("Tutup", onDismiss, Modifier.fillMaxWidth().padding(top = 4.dp))
        }
    }
}
