package com.freefcc.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private val BgTop = Color(0xFF0B111A)
private val BgBottom = Color(0xFF131D2B)
private val GlassCard = Color(0xCC1B2635)
private val GlassBorder = Color(0x33FFFFFF)
private val MintGreen = Color(0xFF5EEAD4)
private val MintDarkText = Color(0xFF042F2E)
private val SkyBlue = Color(0xFF38BDF8)
private val TextPrimary = Color(0xFFF1F5F9)
private val TextSecondary = Color(0xFF94A3B8)
private val DangerRed = Color(0xFFF87171)

class MainActivity : ComponentActivity() {
    private val viewModel: FccViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.init()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(background = BgTop, surface = GlassCard)) {
                val state by viewModel.state.collectAsStateWithLifecycle()
                IhaFccScreen(state = state, vm = viewModel)
            }
        }
    }
}

@Composable
fun IhaFccScreen(state: AppState, vm: FccViewModel) {
    var showUpdateDialog by remember { mutableStateOf(false) }
    var showLogsDialog by remember { mutableStateOf(false) }
    var manualInput by remember(state.manualSerial) { mutableStateOf(state.manualSerial) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgTop, BgBottom)))
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "İHAFCC",
                        color = TextPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "v${FccViewModel.APP_VERSION}",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(GlassCard)
                        .border(1.dp, GlassBorder, RoundedCornerShape(50))
                        .clickable(enabled = !state.isHardwareBusy) { vm.connect() }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(if (state.isConnected) MintGreen else DangerRed)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (state.isConnected) "Kumanda Bağlandı" else "Bağlı Değil (Yenile)",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Yenile",
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { showUpdateDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (state.updateAvailable) MintGreen else GlassBorder),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = GlassCard),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = null,
                            tint = if (state.updateAvailable) MintGreen else TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (state.updateAvailable) "Güncelleme Var" else "Güncelleme",
                            color = if (state.updateAvailable) MintGreen else TextPrimary,
                            fontSize = 13.sp
                        )
                    }

                    Button(
                        onClick = { vm.launchDjiFly() },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SkyBlue),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FlightTakeoff,
                            contentDescription = null,
                            tint = Color(0xFF082F49),
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "DJI Fly Aç",
                            color = Color(0xFF082F49),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            GlassPanel(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1.4f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "FCC Güç Yönetimi",
                                color = TextPrimary,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (state.isFccEnabled) Color(0x335EEAD4) else Color(0x22FFFFFF))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (state.isFccEnabled) "FCC Aktif • Koruma Açık" else "CE Modu",
                                    color = if (state.isFccEnabled) MintGreen else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        if (state.message.isNotEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = state.message,
                                color = TextSecondary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = { vm.enableFcc() },
                                enabled = !state.isBusy && !state.isHardwareBusy,
                                modifier = Modifier.weight(1f).height(46.dp),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MintGreen)
                            ) {
                                Text(
                                    text = if (state.isBusy) "Uygulanıyor..." else "FCC Aktif Et",
                                    color = MintDarkText,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = { vm.disableFcc() },
                                enabled = !state.isBusy && !state.isHardwareBusy,
                                modifier = Modifier.weight(1f).height(46.dp),
                                shape = RoundedCornerShape(24.dp),
                                border = BorderStroke(1.dp, GlassBorder),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0x33FFFFFF))
                            ) {
                                Text(
                                    text = "CE Moduna Dön",
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        if (state.isBusy || state.is4gBusy) {
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { state.busyProgress },
                                modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                                color = MintGreen,
                                trackColor = Color(0x22FFFFFF)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .padding(horizontal = 18.dp)
                            .width(1.dp)
                            .height(74.dp)
                            .background(GlassBorder)
                    )

                    Row(
                        modifier = Modifier.weight(0.6f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Otomatik FCC", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text("Açılışta uygula", color = TextSecondary, fontSize = 11.sp)
                        }
                        Switch(
                            checked = state.autoFcc,
                            onCheckedChange = { vm.toggleAutoFcc() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = MintGreen
                            )
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassPanel(modifier = Modifier.weight(1.25f).fillMaxHeight()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CellTower, null, tint = SkyBlue, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("4G Hücresel Modül", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedTextField(
                            value = manualInput,
                            onValueChange = {
                                manualInput = it
                                vm.setManualSerial(it)
                            },
                            placeholder = {
                                Text(
                                    text = if (state.aircraftSerial.isNotEmpty()) state.aircraftSerial else "Manuel Seri No (Opsiyonel)",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            },
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(color = TextPrimary, fontSize = 12.sp),
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SkyBlue,
                                unfocusedBorderColor = GlassBorder
                            )
                        )

                        if (state.fourGMessage.isNotEmpty()) {
                            Text(
                                text = state.fourGMessage,
                                color = SkyBlue,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { vm.probeSerial() },
                                enabled = !state.isProbingSerial && !state.isHardwareBusy,
                                modifier = Modifier.weight(1f).height(40.dp),
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, GlassBorder),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text(
                                    text = if (state.isProbingSerial) "Okunuyor..." else "Seri No Oku",
                                    color = TextPrimary,
                                    fontSize = 12.sp
                                )
                            }

                            Button(
                                onClick = { vm.send4gActivationFrames() },
                                enabled = !state.is4gBusy && !state.isHardwareBusy,
                                modifier = Modifier.weight(1f).height(40.dp),
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SkyBlue),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text(
                                    text = if (state.is4gBusy) "Gönderiliyor..." else "4G Aktif Et",
                                    color = Color(0xFF082F49),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                GlassPanel(modifier = Modifier.weight(0.9f).fillMaxHeight()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Kol Işıkları (LED)", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Icon(Icons.Rounded.LightMode, null, tint = MintGreen, modifier = Modifier.size(18.dp))
                        }

                        Text(
                            text = if (state.ledStatus.isNotEmpty()) "Durum: ${state.ledStatus}" else "DJI Fly açıkken kol ışıklarını kontrol eder.",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { vm.setLed(true) },
                                enabled = !state.isLedBusy,
                                modifier = Modifier.weight(1f).height(42.dp),
                                shape = RoundedCornerShape(21.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0x445EEAD4))
                            ) {
                                Text("LED Aç", color = MintGreen, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { vm.setLed(false) },
                                enabled = !state.isLedBusy,
                                modifier = Modifier.weight(1f).height(42.dp),
                                shape = RoundedCornerShape(21.dp),
                                border = BorderStroke(1.dp, GlassBorder)
                            ) {
                                Text("LED Kapat", color = TextPrimary, fontSize = 13.sp)
                            }
                        }
                    }
                }

                GlassPanel(modifier = Modifier.weight(0.95f).fillMaxHeight()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Cihaz Bilgisi", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            OutlinedButton(
                                onClick = { vm.queryDeviceInfo() },
                                enabled = !state.isQueryingInfo && !state.isHardwareBusy,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, GlassBorder),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text(if (state.isQueryingInfo) "..." else "Sorgula", color = TextPrimary, fontSize = 11.sp)
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Model: ${state.controllerModel.ifEmpty { "Bilinmiyor" }}", color = TextSecondary, fontSize = 12.sp)
                            Text(
                                text = state.deviceInfo.lines().firstOrNull { it.startsWith("Firmware") } ?: "Yazılım: Sorgulanmadı",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Seri No: ${state.aircraftSerial.ifEmpty { "-" }}",
                                color = MintGreen,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        TextButton(
                            onClick = { showLogsDialog = true },
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Icon(Icons.Rounded.Terminal, null, tint = SkyBlue, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("İşlem Kayıtlarını Gör (${state.logMessages.size})", color = SkyBlue, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }

    if (showUpdateDialog) {
        AlertDialog(
            onDismissRequest = { showUpdateDialog = false },
            containerColor = Color(0xFF151F2E),
            title = { Text("İHAFCC Güncelleme", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Mevcut Sürüm: v${FccViewModel.APP_VERSION}", color = TextSecondary, fontSize = 13.sp)
                    when {
                        state.isCheckingUpdate -> Text("GitHub deposu kontrol ediliyor...", color = SkyBlue)
                        state.updateAvailable && state.updateInfo != null -> {
                            Text("Yeni sürüm bulundu: v${state.updateInfo.version}", color = MintGreen, fontWeight = FontWeight.Bold)
                            if (state.isDownloadingUpdate) {
                                LinearProgressIndicator(progress = { state.updateDownloadProgress }, color = MintGreen)
                            }
                        }
                        else -> Text("Uygulama güncel veya yeni sürüm bulunamadı.", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                when {
                    state.isUpdateDownloaded -> Button(onClick = { vm.installUpdate() }) { Text("Kur") }
                    state.updateAvailable -> Button(
                        onClick = { vm.downloadUpdate() },
                        enabled = !state.isDownloadingUpdate
                    ) { Text("İndir") }
                    else -> Button(
                        onClick = { vm.checkForUpdates(force = true) },
                        enabled = !state.isCheckingUpdate
                    ) { Text("Kontrol Et") }
                }
            },
            dismissButton = {
                TextButton(onClick = { showUpdateDialog = false }) { Text("Kapat", color = TextSecondary) }
            }
        )
    }

    if (showLogsDialog) {
        AlertDialog(
            onDismissRequest = { showLogsDialog = false },
            containerColor = Color(0xFF151F2E),
            title = { Text("İşlem Günlüğü", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(modifier = Modifier.height(220.dp).fillMaxWidth()) {
                    items(state.logMessages) { line ->
                        Text(line, color = TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLogsDialog = false }) { Text("Kapat", color = SkyBlue) }
            }
        )
    }
}

@Composable
private fun GlassPanel(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(GlassCard)
            .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        content()
    }
}
