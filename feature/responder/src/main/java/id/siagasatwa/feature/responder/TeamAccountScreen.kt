package id.siagasatwa.feature.responder

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.siagasatwa.core.model.ResponseTeam
import id.siagasatwa.core.model.UserAccount
import id.siagasatwa.core.ui.component.LabeledField
import id.siagasatwa.core.ui.component.formatCoord
import id.siagasatwa.core.ui.component.formatRelative
import id.siagasatwa.core.ui.theme.ActionPink
import id.siagasatwa.core.ui.theme.ForestGreen
import id.siagasatwa.core.ui.theme.Ink
import id.siagasatwa.core.ui.theme.InkMuted
import id.siagasatwa.core.ui.theme.Outline
import id.siagasatwa.core.ui.theme.PinkDeep
import id.siagasatwa.core.ui.theme.SiagaTheme
import id.siagasatwa.core.ui.theme.SurfaceMuted
import id.siagasatwa.core.ui.theme.TintSage

private val TeamHeaderCard = Color(0xFF376849)

/** 22 — Akun Tim Lapangan + 22B Edit Akun Tim sesuai Figma. */
@Composable
fun TeamAccountScreen(onLoggedOut: () -> Unit, viewModel: TeamAccountViewModel = hiltViewModel()) {
    val user by viewModel.user.collectAsStateWithLifecycle()
    val team by viewModel.team.collectAsStateWithLifecycle()
    val counts by viewModel.counts.collectAsStateWithLifecycle()
    val updatingLocation by viewModel.updatingLocation.collectAsStateWithLifecycle()
    var confirm by remember { mutableStateOf(false) }
    var showEdit by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(SurfaceMuted)) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(ForestGreen, RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "SIAGASATWA · TIM LAPANGAN",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    color = Color(0xFFA5D1B5),
                )
                Text("Akun Tim", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            }
            Row(
                Modifier.fillMaxWidth().background(TeamHeaderCard, RoundedCornerShape(20.dp)).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(Modifier.size(48.dp).background(TintSage, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                    Text(
                        team?.code ?: user?.initials ?: "TM",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = ForestGreen,
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(team?.label ?: user?.name ?: "Tim Lapangan", style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp), color = Color.White)
                    Text(
                        user?.email ?: team?.accountEmail ?: "—",
                        style = MaterialTheme.typography.bodySmall,
                        color = TintSage,
                    )
                }
                Text(
                    "Edit",
                    style = MaterialTheme.typography.labelMedium,
                    color = ForestGreen,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable(role = Role.Button) { showEdit = true }
                        .padding(horizontal = 18.dp, vertical = 9.dp),
                )
            }
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            val locText = team?.takeIf { it.hasLocation }?.let { t ->
                val label = t.locationLabel ?: "${formatCoord(t.lat!!)}, ${formatCoord(t.lng!!)}"
                val whenText = t.locationUpdatedAtMillis?.let { " · ${formatRelative(it)}" }.orEmpty()
                "$label$whenText"
            } ?: "Belum tercatat"
            Row(
                Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(22.dp)).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Posisi GPS tim", style = MaterialTheme.typography.titleSmall, color = Ink)
                    Text(locText, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                }
                OutlinedButton(
                    onClick = viewModel::updateMyLocation,
                    enabled = !updatingLocation,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, Outline),
                ) {
                    Text(if (updatingLocation) "…" else "Perbarui", style = MaterialTheme.typography.labelMedium, color = Ink)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("IDENTITAS TIM", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = InkMuted)
                Column(
                    Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(22.dp)).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    KeyValueRow("Kode singkat", team?.code ?: "—")
                    KeyValueRow("No. telepon", user?.phone?.ifBlank { null } ?: "Belum diisi")
                    KeyValueRow("Wilayah", user?.domicile?.ifBlank { null } ?: team?.locationLabel ?: "Belum diisi")
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("RINGKASAN TUGAS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = InkMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TeamStat(counts.waiting, "Baru", SiagaTheme.status.darurat, Modifier.weight(1f))
                    TeamStat(counts.inProgress, "Berjalan", ForestGreen, Modifier.weight(1f))
                    TeamStat(counts.completed, "Selesai", Ink, Modifier.weight(1f))
                }
            }

            OutlinedButton(
                onClick = { confirm = true },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = CircleShape,
                border = BorderStroke(1.dp, Outline),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = SiagaTheme.status.darurat),
            ) {
                Text("Keluar dari akun", style = MaterialTheme.typography.titleSmall, color = SiagaTheme.status.darurat)
            }
        }
    }

    if (showEdit) {
        EditTeamAccountSheet(
            user = user,
            team = team,
            onDismiss = { showEdit = false },
            onSave = { name, phone, domicile ->
                viewModel.updateProfile(name, phone, domicile)
                showEdit = false
            },
        )
    }

    if (confirm) {
        AlertDialog(
            containerColor = Color.White,
            onDismissRequest = { confirm = false },
            title = { Text(style = MaterialTheme.typography.titleLarge, text = "Keluar dari akun tim?") },
            confirmButton = { TextButton(onClick = { confirm = false; viewModel.logout(onLoggedOut) }) { Text("Keluar", color = PinkDeep) } },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Batal", color = Ink) } },
        )
    }
}

/** 22B — Bottom sheet Edit Akun Tim sesuai Figma. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditTeamAccountSheet(
    user: UserAccount?,
    team: ResponseTeam?,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, domicile: String) -> Unit,
) {
    var name by remember { mutableStateOf(team?.label ?: user?.name.orEmpty()) }
    var code by remember { mutableStateOf(team?.code.orEmpty()) }
    var phone by remember { mutableStateOf(user?.phone.orEmpty()) }
    var domicile by remember { mutableStateOf(user?.domicile?.ifBlank { null } ?: team?.locationLabel.orEmpty()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(start = 22.dp, end = 22.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Edit akun tim", style = MaterialTheme.typography.titleLarge, color = Ink)
                Box(Modifier.size(40.dp).background(TintSage, CircleShape), contentAlignment = Alignment.Center) {
                    Text(code.ifBlank { "TM" }, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = ForestGreen)
                }
            }
            LabeledField("Nama tim", name, { name = it.take(60) }, "Tim Respon Desa")
            LabeledField("Kode singkat (maks. 4 huruf)", code, { code = it.uppercase().take(4) }, "TR", enabled = false)
            LabeledField("No. telepon", phone, { phone = it.take(20) }, "0812 3456 7890", keyboardType = KeyboardType.Phone)
            LabeledField("Wilayah / domisili", domicile, { domicile = it.take(80) }, "Braja Selebah")
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlineAction("Batal", onDismiss, Modifier.weight(1f))
                ActionButton("Simpan", ActionPink, Color.White, { onSave(name, phone, domicile) }, Modifier.weight(1f), enabled = name.isNotBlank())
            }
        }
    }
}

@Composable
private fun KeyValueRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = InkMuted)
        Text(
            value,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
            color = Ink,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun TeamStat(n: Int, label: String, numberColor: Color, modifier: Modifier) {
    Column(modifier.background(Color.White, RoundedCornerShape(18.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(n.toString(), style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp), color = numberColor)
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal), color = InkMuted)
    }
}
