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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.siagasatwa.core.model.ResponseTeam
import id.siagasatwa.core.model.UserAccount
import id.siagasatwa.core.ui.component.FieldBorder
import id.siagasatwa.core.ui.component.LabeledField
import id.siagasatwa.core.ui.component.formatRelative
import id.siagasatwa.core.ui.theme.ActionPink
import id.siagasatwa.core.ui.theme.ForestGreen
import id.siagasatwa.core.ui.theme.Ink
import id.siagasatwa.core.ui.theme.InkMuted
import id.siagasatwa.core.ui.theme.Outline
import id.siagasatwa.core.ui.theme.PinkDeep
import id.siagasatwa.core.ui.theme.SiagaTheme
import id.siagasatwa.core.ui.theme.SurfaceMuted
import id.siagasatwa.core.ui.theme.TintPink
import id.siagasatwa.core.ui.theme.TintSage

private val Muted = Color(0xFF53564E)
private val HeaderCard = Color(0xFF376849)

/** 18 — Akun Petugas: profil (18B Edit), posisi GPS, kelola tim respons (18C Tambah), keluar. */
@Composable
fun OfficerAccountScreen(onLoggedOut: () -> Unit, viewModel: OfficerAccountViewModel = hiltViewModel()) {
    val user by viewModel.user.collectAsStateWithLifecycle()
    val teams by viewModel.teams.collectAsStateWithLifecycle()
    val gpsLabel by viewModel.gpsLabel.collectAsStateWithLifecycle()
    val gpsUpdatedAt by viewModel.gpsUpdatedAt.collectAsStateWithLifecycle()

    var confirm by remember { mutableStateOf(false) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showAddTeam by remember { mutableStateOf(false) }
    var editingTeam by remember { mutableStateOf<ResponseTeam?>(null) }
    var deletingTeam by remember { mutableStateOf<ResponseTeam?>(null) }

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
                    "SIAGASATWA · PETUGAS",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    color = Color(0xFFA5D1B5),
                )
                Text("Akun Petugas", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            }
            Row(
                Modifier.fillMaxWidth().background(HeaderCard, RoundedCornerShape(20.dp)).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(Modifier.size(48.dp).background(TintSage, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                    Text(user?.initials ?: "BK", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = ForestGreen)
                }
                Column(Modifier.weight(1f)) {
                    Text(user?.name ?: "Petugas BKSDA", style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp), color = Color.White)
                    Text(
                        user?.domicile?.ifBlank { null } ?: user?.email?.ifBlank { null } ?: "Wilayah belum diisi",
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
                        .clickable(role = Role.Button) { showEditProfile = true }
                        .padding(horizontal = 18.dp, vertical = 9.dp),
                )
            }
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(22.dp)).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Posisi GPS petugas", style = MaterialTheme.typography.titleSmall, color = Ink)
                    Text(
                        listOfNotNull(
                            gpsLabel ?: "Mencari lokasi…",
                            gpsUpdatedAt?.let { formatRelative(it) },
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                    )
                }
                OutlinedButton(
                    onClick = viewModel::refreshLocation,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, Outline),
                ) {
                    Text("Perbarui", style = MaterialTheme.typography.labelMedium, color = Ink)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("TIM RESPONS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = InkMuted)
                    Text(
                        "+ Tambah tim",
                        style = MaterialTheme.typography.labelMedium.copy(textDecoration = TextDecoration.Underline),
                        color = PinkDeep,
                        modifier = Modifier.clickable(role = Role.Button) { showAddTeam = true }.padding(vertical = 4.dp),
                    )
                }
                Column(
                    Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(22.dp)).padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    if (teams.isEmpty()) {
                        Text(
                            "Belum ada tim respons. Tekan \"+ Tambah tim\" untuk membuat tim baru.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                            modifier = Modifier.padding(vertical = 12.dp),
                        )
                    }
                    teams.forEachIndexed { idx, team ->
                        if (idx > 0) HorizontalDivider(color = Color(0xFFE8EAE2))
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable(role = Role.Button) { editingTeam = team }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(Modifier.size(40.dp).background(SurfaceMuted, CircleShape), contentAlignment = Alignment.Center) {
                                Text(team.code, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = Ink)
                            }
                            Column(Modifier.weight(1f)) {
                                Text(team.label, style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp), color = Ink)
                                Text(
                                    team.accountEmail?.takeIf { it.isNotBlank() } ?: team.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted,
                                )
                            }
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = InkMuted)
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { confirm = true },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = CircleShape,
                border = BorderStroke(1.dp, Outline),
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = SiagaTheme.status.darurat),
            ) {
                Text("Keluar dari akun", style = MaterialTheme.typography.titleSmall, color = SiagaTheme.status.darurat)
            }
        }
    }

    if (showEditProfile) {
        EditOfficerProfileSheet(
            user = user,
            onDismiss = { showEditProfile = false },
            onSave = { name, phone, domicile ->
                viewModel.updateProfile(name, phone, domicile)
                showEditProfile = false
            },
        )
    }
    if (showAddTeam) {
        AddTeamSheet(
            onDismiss = { showAddTeam = false },
            onSave = { name, detail, email, useGps ->
                viewModel.addTeam(name, detail, email, useGps)
                showAddTeam = false
            },
        )
    }
    editingTeam?.let { target ->
        EditTeamSheet(
            team = target,
            onDismiss = { editingTeam = null },
            onDelete = { editingTeam = null; deletingTeam = target },
            onSave = { name, detail, email, locAction ->
                viewModel.updateTeam(target.id, name, detail, email, locAction)
                editingTeam = null
            },
        )
    }
    deletingTeam?.let { target ->
        AlertDialog(
            containerColor = Color.White,
            onDismissRequest = { deletingTeam = null },
            title = { Text("Hapus ${target.label}?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "Tim ini akan dihapus dari daftar penugasan. Laporan lama yang sudah ditugaskan tetap tersimpan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.removeTeam(target.id); deletingTeam = null }) {
                    Text("Hapus", color = PinkDeep, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { deletingTeam = null }) { Text("Batal", color = Ink) } },
        )
    }
    if (confirm) {
        AlertDialog(
            containerColor = Color.White,
            onDismissRequest = { confirm = false },
            title = { Text(style = MaterialTheme.typography.titleLarge, text = "Keluar dari akun petugas?") },
            confirmButton = { TextButton(onClick = { confirm = false; viewModel.logout(onLoggedOut) }) { Text("Keluar", color = PinkDeep) } },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Batal", color = Ink) } },
        )
    }
}

/** 18B — Bottom sheet Edit Akun Petugas sesuai Figma. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditOfficerProfileSheet(
    user: UserAccount?,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, domicile: String) -> Unit,
) {
    var name by remember { mutableStateOf(user?.name ?: "Petugas BKSDA") }
    var phone by remember { mutableStateOf(user?.phone.orEmpty()) }
    var domicile by remember { mutableStateOf(user?.domicile.orEmpty()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(start = 22.dp, end = 22.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("Edit akun petugas", style = MaterialTheme.typography.titleLarge, color = Ink)
            LabeledField("Nama lengkap", name, { name = it.take(60) }, "Petugas BKSDA")
            LabeledField("No. telepon (untuk panggilan SOS)", phone, { phone = it.take(20) }, "0812 3456 7890", keyboardType = KeyboardType.Phone)
            LabeledField("Wilayah / domisili", domicile, { domicile = it.take(80) }, "Posko Way Kambas")
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlineAction("Batal", onDismiss, Modifier.weight(1f))
                ActionButton("Simpan", ActionPink, Color.White, { onSave(name, phone, domicile) }, Modifier.weight(1f), enabled = name.isNotBlank())
            }
        }
    }
}

/** 18C — Bottom sheet Tambah Tim Respons sesuai Figma. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTeamSheet(
    onDismiss: () -> Unit,
    onSave: (name: String, detail: String, accountEmail: String?, useCurrentGps: Boolean) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var detail by remember { mutableStateOf("") }
    var accountEmail by remember { mutableStateOf("") }
    var useCurrentGps by remember { mutableStateOf(false) }
    val previewCode = remember(name) { ResponseTeam.generateCode(name) }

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
                Text("Tambah tim respons", style = MaterialTheme.typography.titleLarge, color = Ink)
                Box(Modifier.size(40.dp).background(TintSage, CircleShape), contentAlignment = Alignment.Center) {
                    Text(previewCode, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = ForestGreen)
                }
            }
            LabeledField("Nama tim", name, { name = it.take(60) }, "Contoh: Damkar Surabaya", testTag = "team_name")
            LabeledField("Keterangan / anggota", detail, { detail = it.take(80) }, "5 personel · evakuasi reptil", testTag = "team_detail")
            LabeledField("Email akun tim (opsional)", accountEmail, { accountEmail = it.take(100) }, "damkar.sby@email.com", keyboardType = KeyboardType.Email, testTag = "team_email")
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceMuted)
                    .clickable(role = Role.Switch) { useCurrentGps = !useCurrentGps }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Pakai GPS saat ini sebagai posko", style = MaterialTheme.typography.labelMedium, color = Ink)
                    Text("Otomatis terisi saat tim login jika mati", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal), color = InkMuted)
                }
                Switch(
                    checked = useCurrentGps,
                    onCheckedChange = { useCurrentGps = it },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = ActionPink,
                        checkedThumbColor = Color.White,
                        uncheckedTrackColor = Outline,
                        uncheckedThumbColor = Color.White,
                        uncheckedBorderColor = Color.Transparent,
                    ),
                )
            }
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlineAction("Batal", onDismiss, Modifier.weight(1f))
                ActionButton("Simpan tim", ActionPink, Color.White, { onSave(name, detail, accountEmail.trim().ifBlank { null }, useCurrentGps) }, Modifier.weight(1f), enabled = name.isNotBlank())
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditTeamSheet(
    team: ResponseTeam,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onSave: (name: String, detail: String, email: String?, locationAction: TeamLocationAction) -> Unit,
) {
    var name by remember { mutableStateOf(team.label) }
    var detail by remember { mutableStateOf(team.detail) }
    var email by remember { mutableStateOf(team.accountEmail.orEmpty()) }
    var locAction by remember { mutableStateOf(TeamLocationAction.KEEP) }
    val previewCode = remember(name) { if (name.trim() == team.label) team.code else ResponseTeam.generateCode(name) }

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
                Text("Edit tim respons", style = MaterialTheme.typography.titleLarge, color = Ink)
                Box(Modifier.size(40.dp).background(TintSage, CircleShape), contentAlignment = Alignment.Center) {
                    Text(previewCode, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = ForestGreen)
                }
            }
            LabeledField("Nama tim", name, { name = it.take(60) }, "Nama tim", testTag = "edit_team_name")
            LabeledField("Keterangan / anggota", detail, { detail = it.take(80) }, "Keterangan", testTag = "edit_team_detail")
            LabeledField("Email akun tim (opsional)", email, { email = it.take(100) }, "tim.desa@email.com", keyboardType = KeyboardType.Email, testTag = "edit_team_email")
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(SurfaceMuted).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val statusText = when (locAction) {
                    TeamLocationAction.SET_CURRENT_GPS -> "Akan diperbarui ke lokasi GPS saat ini"
                    TeamLocationAction.CLEAR -> "Koordinat posko akan dihapus"
                    TeamLocationAction.KEEP -> if (team.hasLocation) "Posisi tersimpan: ${team.locationLabel ?: "GPS tim"}" else "Belum ada koordinat posko"
                }
                Text("Posisi posko / GPS tim", style = MaterialTheme.typography.labelMedium, color = Ink)
                Text(statusText, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal), color = Muted)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (locAction == TeamLocationAction.SET_CURRENT_GPS) "✓ Pakai GPS ini" else "Pakai GPS saat ini",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(ForestGreen)
                            .clickable(role = Role.Button) {
                                locAction = if (locAction == TeamLocationAction.SET_CURRENT_GPS) TeamLocationAction.KEEP else TeamLocationAction.SET_CURRENT_GPS
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                    if (team.hasLocation) {
                        Text(
                            if (locAction == TeamLocationAction.CLEAR) "✓ Hapus lokasi" else "Hapus lokasi",
                            style = MaterialTheme.typography.labelMedium,
                            color = PinkDeep,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(TintPink)
                                .clickable(role = Role.Button) {
                                    locAction = if (locAction == TeamLocationAction.CLEAR) TeamLocationAction.KEEP else TeamLocationAction.CLEAR
                                }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(0.8f).height(48.dp),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, SiagaTheme.status.darurat),
                ) { Text("Hapus", style = MaterialTheme.typography.labelMedium, color = SiagaTheme.status.darurat) }
                ActionButton("Simpan", ActionPink, Color.White, { onSave(name, detail, email.trim().ifBlank { null }, locAction) }, Modifier.weight(1.2f), enabled = name.isNotBlank())
            }
        }
    }
}
