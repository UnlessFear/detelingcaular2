package com.alchemist.detailing.ui.screens

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alchemist.detailing.ui.theme.Amber
import com.alchemist.detailing.ui.theme.CardDark
import com.alchemist.detailing.ui.theme.CardDark2
import com.alchemist.detailing.ui.theme.Danger
import com.alchemist.detailing.ui.theme.Graphite
import com.alchemist.detailing.ui.theme.NeonCyan
import com.alchemist.detailing.ui.theme.TextPrimary
import com.alchemist.detailing.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuideScreen() {
    val scroll = rememberScrollState()
    Column(
        Modifier.fillMaxSize().background(Graphite).verticalScroll(scroll).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("????????? ? ???????", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        TimerCard()
        PhCard()
        ChecklistCard()
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun TimerCard() {
    val context = LocalContext.current
    var selectedSeconds by remember { mutableIntStateOf(180) }
    var remaining by remember { mutableIntStateOf(180) }
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(running, remaining) {
        if (running && remaining > 0) {
            delay(1000)
            remaining -= 1
        } else if (running && remaining <= 0) {
            running = false
            finished = true
            playTimerAlert(context)
        }
    }

    SectionCardGuide("?????? ???????? ?????") {
        Text("?? ??????? ??????? ????????? ?? ???. ????????? ?????? ????? ?????????.", color = TextSecondary)
        Spacer(Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(60, 120, 180, 300).forEach { sec ->
                val selected = selectedSeconds == sec
                FilterChip(
                    selected = selected,
                    onClick = {
                        selectedSeconds = sec
                        remaining = sec
                        running = false
                        finished = false
                    },
                    label = { Text("${sec / 60} ???") },
                    colors = chipColors(selected)
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            formatTime(remaining),
            style = MaterialTheme.typography.headlineLarge,
            color = if (finished) Danger else NeonCyan,
            fontWeight = FontWeight.Bold
        )
        if (finished) {
            Text("????? ?????! ?????? ??????.", color = Danger, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { if (remaining <= 0) remaining = selectedSeconds; finished = false; running = true },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black)
            ) { Text(if (running) "????..." else "?????") }
            Button(
                onClick = { running = false },
                colors = ButtonDefaults.buttonColors(containerColor = CardDark2, contentColor = TextPrimary)
            ) { Text("?????") }
            Button(
                onClick = { running = false; finished = false; remaining = selectedSeconds },
                colors = ButtonDefaults.buttonColors(containerColor = CardDark2, contentColor = TextPrimary)
            ) { Text("?????") }
        }
    }
}

@Composable
fun PhCard() {
    SectionCardGuide("??????? pH ? ?????????????") {
        PhRow("????????? (pH 1?5)", "?????, ?????, ????????, ??????????? ???????????.", "????, ????? ??????, ??????????? ??????, ??????? ?????. ?? ??????.", Danger)
        Spacer(Modifier.height(8.dp))
        PhRow("??????????? (pH 6?8)", "?????? ?????, ?????????? ????????, ?????????? ????.", "?????? ?????????; ?????????? ???????? ??? ????/??????????.", NeonCyan)
        Spacer(Modifier.height(8.dp))
        PhRow("???????? (pH 9?14)", "??????????, ?????????, ???, ???????? ??????.", "??????????, ??????, ????????????? ????????, ?????????????? ????, ??????? ?????.", Amber)
    }
}

@Composable
fun PhRow(title: String, use: String, danger: String, accent: Color) {
    Card(colors = CardDefaults.cardColors(containerColor = CardDark2), shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            Text(title, color = accent, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("??????????: $use", color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
            Text("?????????: $danger", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun ChecklistCard() {
    val items = listOf(
        "???????? ????? ? ???????? ? ????",
        "????? ?????? ????? ????? ?????? ????",
        "??????? 1-? ???? ????? ?????, ?? ?????? ?????????",
        "????????? 1?3 ??? ? ????? ????? ?????? ????",
        "??????? ??????? ????? ?????? ??? ? ?????",
        "???????? ????????? ?? ?????? ??????? ???? ?????",
        "????? ??????? ? ??????? ??????/???? ??? ?????????????",
        "???????? ???????????/????????, ?? ????????? ?????"
    )
    val checked = remember { mutableStateListOf<Boolean>().apply { repeat(items.size) { add(false) } } }
    SectionCardGuide("???-???? ?????????? ?????") {
        items.forEachIndexed { index, item ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = checked[index],
                    onCheckedChange = { checked[index] = it },
                    colors = CheckboxDefaults.colors(checkedColor = NeonCyan, uncheckedColor = TextSecondary, checkmarkColor = Color.Black)
                )
                Text(item, color = if (checked[index]) TextSecondary else TextPrimary, modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(6.dp))
        Button(onClick = { for (i in checked.indices) checked[i] = false }, colors = ButtonDefaults.buttonColors(containerColor = CardDark2, contentColor = TextPrimary)) {
            Text("???????? ???-????")
        }
    }
}

@Composable
fun SectionCardGuide(title: String, content: @Composable () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = CardDark), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = NeonCyan)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

private fun formatTime(totalSeconds: Int): String {
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return "%02d:%02d".format(m, s)
}

private fun playTimerAlert(context: Context) {
    try {
        val tone = ToneGenerator(AudioManager.STREAM_ALARM, 100)
        tone.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 800)
    } catch (_: Exception) { }
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(800, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(800)
        }
    } catch (_: Exception) { }
}
