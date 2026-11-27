package com.alchemist.detailing.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alchemist.detailing.data.ChemicalEntity
import com.alchemist.detailing.data.HistoryEntity
import com.alchemist.detailing.ui.theme.Amber
import com.alchemist.detailing.ui.theme.CardDark
import com.alchemist.detailing.ui.theme.CardDark2
import com.alchemist.detailing.ui.theme.Danger
import com.alchemist.detailing.ui.theme.Graphite
import com.alchemist.detailing.ui.theme.NeonCyan
import com.alchemist.detailing.ui.theme.TextPrimary
import com.alchemist.detailing.ui.theme.TextSecondary
import com.alchemist.detailing.viewmodel.AlchemistViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(vm: AlchemistViewModel) {
    val history by vm.history.collectAsState()
    val chemicals by vm.chemicals.collectAsState()
    var confirmClear by remember { mutableStateOf(false) }

    val totalCost = history.sumOf { it.costTenge }
    val avgCost = if (history.isNotEmpty()) totalCost / history.size else 0.0
    val lowStock = chemicals.filter { it.volumeMl > 0 && (it.remainingMl / it.volumeMl) < 0.15 }

    Column(Modifier.fillMaxSize().background(Graphite).padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("??????? ? ???????", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        }
        Spacer(Modifier.height(10.dp))
        Card(colors = CardDefaults.cardColors(containerColor = CardDark), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp)) {
                Text("?????????", color = NeonCyan, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                StatRow("????? ????????? ??????????????? ?????", "${fmtMoney(totalCost)} ?", Amber)
                StatRow("??????? ????????? ??????", "${fmtMoney(avgCost)} ?", NeonCyan)
                Spacer(Modifier.height(8.dp))
                Text("????????????? (< 15%)", color = if (lowStock.isEmpty()) TextSecondary else Danger, fontWeight = FontWeight.SemiBold)
                if (lowStock.isEmpty()) {
                    Text("??? ??????? ? ?????", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                } else {
                    lowStock.forEach { chem ->
                        val pct = ((chem.remainingMl / chem.volumeMl) * 100).toInt()
                        Text("? ${chem.brand} ${chem.name} ? ${fmtMl(chem.remainingMl)} ($pct%)", color = Danger, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { confirmClear = true },
                    colors = ButtonDefaults.buttonColors(containerColor = CardDark2, contentColor = Danger),
                    enabled = history.isNotEmpty()
                ) { Text("???????? ???????") }
            }
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
            items(history, key = { it.id }) { item ->
                HistoryCard(item)
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            containerColor = CardDark,
            title = { Text("???????? ????????", color = TextPrimary) },
            text = { Text("??? ?????? ? ??????? ????? ???????.", color = TextSecondary) },
            confirmButton = { TextButton(onClick = { vm.clearHistory(); confirmClear = false }) { Text("???????", color = Danger) } },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("??????", color = TextSecondary) } }
        )
    }
}

@Composable
fun StatRow(label: String, value: String, accent: Color) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = TextSecondary, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(value, color = accent, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun HistoryCard(item: HistoryEntity) {
    val df = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }
    Card(colors = CardDefaults.cardColors(containerColor = CardDark), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            Text(item.chemicalName, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Text(df.format(Date(item.timestamp)), color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(4.dp))
            Text("?????: ${fmtMl(item.totalVolumeMl)}  ?  ?????????: ${item.ratio}", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
            Text("??????????: ${fmtMl(item.concentrateMl)}  ?  ????: ${fmtMl(item.waterMl)}", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
            Text("?????????????: ${fmtMoney(item.costTenge)} ?", color = Amber, fontWeight = FontWeight.SemiBold)
        }
    }
}
