package com.alchemist.detailing.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alchemist.detailing.data.ChemicalEntity
import com.alchemist.detailing.ui.theme.Amber
import com.alchemist.detailing.ui.theme.CardDark
import com.alchemist.detailing.ui.theme.CardDark2
import com.alchemist.detailing.ui.theme.Danger
import com.alchemist.detailing.ui.theme.Graphite
import com.alchemist.detailing.ui.theme.NeonCyan
import com.alchemist.detailing.ui.theme.TextPrimary
import com.alchemist.detailing.ui.theme.TextSecondary
import com.alchemist.detailing.viewmodel.AlchemistViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShelfScreen(vm: AlchemistViewModel) {
    val chemicals by vm.chemicals.collectAsState()
    val shelf by vm.shelf.collectAsState()
    var showAdd by remember { mutableStateOf(false) }
    var editItem by remember { mutableStateOf<ChemicalEntity?>(null) }
    var refillItem by remember { mutableStateOf<ChemicalEntity?>(null) }

    val filtered = if (shelf.selectedCategory == "???") chemicals else chemicals.filter { it.category == shelf.selectedCategory }

    Column(Modifier.fillMaxSize().background(Graphite).padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("??? ?????", style = MaterialTheme.typography.headlineMedium, color = TextPrimary, modifier = Modifier.weight(1f))
            Button(onClick = { showAdd = true }, colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black)) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text(" ????????")
            }
        }
        Spacer(Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            shelf.categories.forEach { cat ->
                FilterChip(
                    selected = shelf.selectedCategory == cat,
                    onClick = { vm.setShelfCategory(cat) },
                    label = { Text(cat) },
                    colors = chipColors(shelf.selectedCategory == cat)
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
            items(filtered, key = { it.id }) { chem ->
                ChemicalCard(
                    chem = chem,
                    onRefill = { refillItem = chem },
                    onEdit = { editItem = chem },
                    onDelete = { vm.deleteChemical(chem) }
                )
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }

    if (showAdd) {
        ChemicalDialog(
            title = "???????? ??????",
            initial = null,
            categories = shelf.categories.filter { it != "???" },
            onDismiss = { showAdd = false },
            onConfirm = { name, brand, cat, vol, rem, price, ratio ->
                vm.addChemical(name, brand, cat, vol, rem, price, ratio)
                showAdd = false
            }
        )
    }
    editItem?.let { item ->
        ChemicalDialog(
            title = "????????????? ??????",
            initial = item,
            categories = shelf.categories.filter { it != "???" },
            onDismiss = { editItem = null },
            onConfirm = { name, brand, cat, vol, rem, price, ratio ->
                vm.updateChemical(item.copy(name = name, brand = brand, category = cat, volumeMl = vol, remainingMl = rem, priceTenge = price, defaultRatio = ratio))
                editItem = null
            }
        )
    }
    refillItem?.let { item ->
        RefillDialog(
            item = item,
            onDismiss = { refillItem = null },
            onConfirm = { addMl ->
                vm.refillChemical(item, addMl)
                refillItem = null
            }
        )
    }
}

@Composable
fun ChemicalCard(chem: ChemicalEntity, onRefill: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    val progress = if (chem.volumeMl > 0) (chem.remainingMl / chem.volumeMl).toFloat().coerceIn(0f, 1f) else 0f
    val costPer100 = if (chem.volumeMl > 0) (chem.priceTenge / chem.volumeMl) * 100.0 else 0.0
    Card(colors = CardDefaults.cardColors(containerColor = CardDark), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("${chem.brand} ${chem.name}", color = TextPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text(chem.category, color = NeonCyan, style = MaterialTheme.typography.bodyMedium)
                }
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "?????????????", tint = TextSecondary) }
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "???????", tint = Danger) }
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(6.dp)),
                color = if (progress < 0.15f) Danger else Amber,
                trackColor = CardDark2
            )
            Spacer(Modifier.height(4.dp))
            Text("${fmtMl(chem.remainingMl)} / ${fmtMl(chem.volumeMl)}", color = TextSecondary)
            Spacer(Modifier.height(6.dp))
            Text("????: ${fmtMoney(chem.priceTenge)} ?  ?  100 ??: ${fmtMoney(costPer100)} ?  ?  ????: ${chem.defaultRatio}", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Button(onClick = onRefill, colors = ButtonDefaults.buttonColors(containerColor = CardDark2, contentColor = NeonCyan)) {
                Text("+ ????????? ????????")
            }
        }
    }
}

@Composable
fun RefillDialog(item: ChemicalEntity, onDismiss: () -> Unit, onConfirm: (Double) -> Unit) {
    var amount by remember { mutableStateOf(item.volumeMl.toInt().toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = { Text("?????????: ${item.name}", color = TextPrimary) },
        text = {
            Column {
                Text("??????? ?? ???????? ? ????????", color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = amount, onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.replace(',', '.') }, label = { Text("??") }, colors = fieldColors(), singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = { amount.toDoubleOrNull()?.let { onConfirm(it) } }) { Text("?????????", color = NeonCyan) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("??????", color = TextSecondary) } }
    )
}

@Composable
fun ChemicalDialog(
    title: String,
    initial: ChemicalEntity?,
    categories: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Double, Double, Double, String) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var brand by remember { mutableStateOf(initial?.brand ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: (categories.firstOrNull() ?: "1-? ???? (??????????)")) }
    var volume by remember { mutableStateOf(initial?.volumeMl?.toInt()?.toString() ?: "1000") }
    var remaining by remember { mutableStateOf(initial?.remainingMl?.toInt()?.toString() ?: "1000") }
    var price by remember { mutableStateOf(initial?.priceTenge?.toInt()?.toString() ?: "5000") }
    var ratio by remember { mutableStateOf(initial?.defaultRatio ?: "1:10") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = { Text(title, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("?????") }, colors = fieldColors(), singleLine = true)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("????????") }, colors = fieldColors(), singleLine = true)
                CategoryPicker(categories = categories, selected = category, onSelect = { category = it })
                OutlinedTextField(value = volume, onValueChange = { volume = it.filter(Char::isDigit) }, label = { Text("????? ????????, ??") }, colors = fieldColors(), singleLine = true)
                OutlinedTextField(value = remaining, onValueChange = { remaining = it.filter(Char::isDigit) }, label = { Text("???????, ??") }, colors = fieldColors(), singleLine = true)
                OutlinedTextField(value = price, onValueChange = { price = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("???? ???????, ?") }, colors = fieldColors(), singleLine = true)
                OutlinedTextField(value = ratio, onValueChange = { ratio = it }, label = { Text("??????? ????????? (1:10, 5%, READY)") }, colors = fieldColors(), singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val vol = volume.toDoubleOrNull() ?: 0.0
                val rem = remaining.toDoubleOrNull() ?: 0.0
                val pr = price.toDoubleOrNull() ?: 0.0
                if (name.isNotBlank() && brand.isNotBlank() && vol > 0) {
                    onConfirm(name, brand, category, vol, rem, pr, ratio)
                }
            }) { Text("?????????", color = NeonCyan) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("??????", color = TextSecondary) } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryPicker(categories: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column {
        Text("?????????", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(4.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            categories.forEach { cat ->
                FilterChip(selected = cat == selected, onClick = { onSelect(cat) }, label = { Text(cat, maxLines = 1) }, colors = chipColors(cat == selected))
            }
        }
    }
}

private fun String.orElse(fallback: String) = ifBlank { fallback }
