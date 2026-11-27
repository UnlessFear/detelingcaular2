package com.alchemist.detailing.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.alchemist.detailing.data.AppDatabase
import com.alchemist.detailing.data.ChemicalEntity
import com.alchemist.detailing.data.HistoryEntity
import com.alchemist.detailing.repository.AlchemistRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.round

enum class RatioMode { RATIO, PERCENT }
enum class CalcMode { TOTAL, WATER_PLUS }

data class CalculatorUiState(
    val volumeMlInput: String = "1000",
    val selectedPresetMl: Double? = 1000.0,
    val ratioPresets: List<String> = listOf("1:1", "1:3", "1:4", "1:5", "1:10", "1:15", "1:20", "1:50", "1:100"),
    val selectedRatioPreset: String = "1:10",
    val customRatioX: String = "10",
    val percentInput: String = "5",
    val ratioMode: RatioMode = RatioMode.RATIO,
    val calcMode: CalcMode = CalcMode.TOTAL,
    val foamMode: Boolean = false,
    val foamPir: String = "10",
    val selectedChemicalId: Long? = null,
    val concentrateMl: Double = 0.0,
    val waterMl: Double = 0.0,
    val totalMl: Double = 0.0,
    val effectiveRatioLabel: String = "1:10",
    val costTenge: Double = 0.0,
    val canDeduct: Boolean = false,
    val warning: String? = null
)

data class ShelfUiState(
    val selectedCategory: String = "???",
    val categories: List<String> = listOf(
        "???",
        "1-? ???? (??????????)",
        "2-? ???? (??????)",
        "????? / ?????",
        "????? / APC",
        "??????",
        "?????? / ???? / ?????????"
    )
)

class AlchemistViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.get(application)
    private val repo = AlchemistRepository(db.chemicalDao(), db.historyDao())

    val chemicals: StateFlow<List<ChemicalEntity>> = repo.chemicals.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val history: StateFlow<List<HistoryEntity>> = repo.history.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    private val _calc = MutableStateFlow(CalculatorUiState())
    val calc: StateFlow<CalculatorUiState> = combine(_calc, chemicals) { state, chems ->
        recalculate(state, chems)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), recalculate(_calc.value, emptyList()))

    private val _shelf = MutableStateFlow(ShelfUiState())
    val shelf: StateFlow<ShelfUiState> = _shelf

    fun setVolumePreset(ml: Double) {
        _calc.value = _calc.value.copy(volumeMlInput = ml.toInt().toString(), selectedPresetMl = ml)
    }

    fun setVolumeInput(value: String) {
        val filtered = value.filter { it.isDigit() || it == '.' || it == ',' }.replace(',', '.')
        _calc.value = _calc.value.copy(volumeMlInput = filtered, selectedPresetMl = null)
    }

    fun setRatioPreset(preset: String) {
        _calc.value = _calc.value.copy(selectedRatioPreset = preset, ratioMode = RatioMode.RATIO)
    }

    fun setCustomRatioX(value: String) {
        val filtered = value.filter { it.isDigit() || it == '.' || it == ',' }.replace(',', '.')
        _calc.value = _calc.value.copy(customRatioX = filtered, selectedRatioPreset = "", ratioMode = RatioMode.RATIO)
    }

    fun setPercent(value: String) {
        val filtered = value.filter { it.isDigit() || it == '.' || it == ',' }.replace(',', '.')
        _calc.value = _calc.value.copy(percentInput = filtered, ratioMode = RatioMode.PERCENT)
    }

    fun setRatioMode(mode: RatioMode) {
        _calc.value = _calc.value.copy(ratioMode = mode)
    }

    fun setCalcMode(mode: CalcMode) {
        _calc.value = _calc.value.copy(calcMode = mode)
    }

    fun toggleFoamMode(enabled: Boolean) {
        _calc.value = _calc.value.copy(foamMode = enabled)
    }

    fun setFoamPir(value: String) {
        val filtered = value.filter { it.isDigit() || it == '.' || it == ',' }.replace(',', '.')
        _calc.value = _calc.value.copy(foamPir = filtered)
    }

    fun selectChemical(id: Long?) {
        val chem = chemicals.value.find { it.id == id }
        if (chem == null) {
            _calc.value = _calc.value.copy(selectedChemicalId = null)
            return
        }
        val ratio = chem.defaultRatio.trim()
        val next = when {
            ratio.equals("READY", true) -> _calc.value.copy(selectedChemicalId = id, ratioMode = RatioMode.RATIO, selectedRatioPreset = "1:1", customRatioX = "0")
            ratio.endsWith("%") -> _calc.value.copy(selectedChemicalId = id, ratioMode = RatioMode.PERCENT, percentInput = ratio.removeSuffix("%").trim())
            ratio.startsWith("1:") -> _calc.value.copy(selectedChemicalId = id, ratioMode = RatioMode.RATIO, selectedRatioPreset = ratio, customRatioX = ratio.removePrefix("1:"))
            else -> _calc.value.copy(selectedChemicalId = id)
        }
        _calc.value = next
    }

    fun deductCurrentMix() {
        val state = calc.value
        val chemId = state.selectedChemicalId ?: return
        val chem = chemicals.value.find { it.id == chemId } ?: return
        if (state.concentrateMl <= 0.0) return
        viewModelScope.launch {
            val history = HistoryEntity(
                timestamp = System.currentTimeMillis(),
                chemicalId = chem.id,
                chemicalName = "${chem.brand} ${chem.name}",
                totalVolumeMl = round1(state.totalMl),
                ratio = state.effectiveRatioLabel,
                concentrateMl = round1(state.concentrateMl),
                waterMl = round1(state.waterMl),
                costTenge = round2(state.costTenge)
            )
            repo.consumeFromChemical(chem.id, state.concentrateMl, history)
        }
    }

    fun addHistoryOnly() {
        val state = calc.value
        if (state.totalMl <= 0.0) return
        viewModelScope.launch {
            val chem = state.selectedChemicalId?.let { id -> chemicals.value.find { it.id == id } }
            repo.addHistory(
                HistoryEntity(
                    timestamp = System.currentTimeMillis(),
                    chemicalId = chem?.id,
                    chemicalName = chem?.let { "${it.brand} ${it.name}" } ?: "?????? ?????",
                    totalVolumeMl = round1(state.totalMl),
                    ratio = state.effectiveRatioLabel,
                    concentrateMl = round1(state.concentrateMl),
                    waterMl = round1(state.waterMl),
                    costTenge = round2(state.costTenge)
                )
            )
        }
    }

    fun clearHistory() {
        viewModelScope.launch { repo.clearHistory() }
    }

    fun setShelfCategory(category: String) {
        _shelf.value = _shelf.value.copy(selectedCategory = category)
    }

    fun addChemical(name: String, brand: String, category: String, volumeMl: Double, remainingMl: Double, priceTenge: Double, ratio: String) {
        viewModelScope.launch {
            repo.addChemical(
                ChemicalEntity(
                    name = name.trim(),
                    brand = brand.trim(),
                    category = category,
                    volumeMl = volumeMl,
                    remainingMl = remainingMl.coerceIn(0.0, volumeMl),
                    priceTenge = priceTenge,
                    defaultRatio = ratio.trim().ifBlank { "1:10" }
                )
            )
        }
    }

    fun updateChemical(entity: ChemicalEntity) {
        viewModelScope.launch { repo.updateChemical(entity) }
    }

    fun deleteChemical(entity: ChemicalEntity) {
        viewModelScope.launch { repo.deleteChemical(entity) }
    }

    fun refillChemical(entity: ChemicalEntity, addMl: Double) {
        val newRemaining = (entity.remainingMl + addMl).coerceAtMost(entity.volumeMl * 2) // allow overfill? better cap to volumeMl*1.5? no, cap to volumeMl+add but sensible; use volumeMl as canister size
        viewModelScope.launch {
            repo.updateChemical(entity.copy(remainingMl = newRemaining.coerceAtLeast(0.0)))
        }
    }

    private fun recalculate(state: CalculatorUiState, chems: List<ChemicalEntity>): CalculatorUiState {
        val inputMl = state.volumeMlInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
        val selectedChem = state.selectedChemicalId?.let { id -> chems.find { it.id == id } }
        val ratioX = parseRatioX(state)
        val pir = state.foamPir.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
        val foamFactor = if (state.foamMode) (1.0 + pir) else 1.0
        val effectiveX = ratioX * foamFactor

        var concentrate = 0.0
        var water = 0.0
        var total = 0.0
        var warning: String? = null

        if (selectedChem != null && selectedChem.defaultRatio.equals("READY", true) && !state.foamMode) {
            total = inputMl
            concentrate = inputMl
            water = 0.0
        } else if (inputMl > 0.0 && effectiveX >= 0.0) {
            if (state.calcMode == CalcMode.TOTAL) {
                total = inputMl
                if (effectiveX == 0.0) {
                    concentrate = total
                    water = 0.0
                } else {
                    concentrate = total / (1.0 + effectiveX)
                    water = total - concentrate
                }
            } else {
                water = inputMl
                concentrate = if (effectiveX == 0.0) 0.0 else water / effectiveX
                total = water + concentrate
            }
        }

        val cost = selectedChem?.let {
            if (it.volumeMl > 0) (it.priceTenge / it.volumeMl) * concentrate else 0.0
        } ?: 0.0

        if (selectedChem != null && concentrate > selectedChem.remainingMl + 0.001) {
            warning = "?? ??????? ???????????: ????? ${fmtMl(concentrate)}, ? ??????? ${fmtMl(selectedChem.remainingMl)}"
        }

        val ratioLabel = buildRatioLabel(state, ratioX, pir)

        return state.copy(
            concentrateMl = concentrate,
            waterMl = water,
            totalMl = total,
            effectiveRatioLabel = ratioLabel,
            costTenge = cost,
            canDeduct = selectedChem != null && concentrate > 0.0,
            warning = warning
        )
    }

    private fun parseRatioX(state: CalculatorUiState): Double {
        if (state.ratioMode == RatioMode.PERCENT) {
            val p = state.percentInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            if (p == 0.0) return Double.POSITIVE_INFINITY
            return (100.0 / p) - 1.0
        }
        val raw = if (state.selectedRatioPreset.startsWith("1:")) state.selectedRatioPreset.removePrefix("1:") else state.customRatioX
        return raw.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    }

    private fun buildRatioLabel(state: CalculatorUiState, ratioX: Double, pir: Double): String {
        val base = when {
            state.selectedChemicalId != null && chemicals.value.find { it.id == state.selectedChemicalId }?.defaultRatio.equals("READY", true) && !state.foamMode && state.ratioMode == RatioMode.RATIO && state.selectedRatioPreset == "1:1" && state.customRatioX == "0" -> "???????"
            state.ratioMode == RatioMode.PERCENT -> "${trimNum(state.percentInput.toDoubleOrNull() ?: 0.0)}%"
            else -> "1:${trimNum(ratioX)}"
        }
        return if (state.foamMode) "$base ? ?????? 1:${trimNum(pir)}" else base
    }

    companion object {
        fun round1(v: Double): Double = round(v * 10.0) / 10.0
        fun round2(v: Double): Double = round(v * 100.0) / 100.0
        fun trimNum(v: Double): String {
            val r = round1(v)
            return if (r == r.toLong().toDouble()) r.toLong().toString() else r.toString()
        }
        fun round05(v: Double): Double = round(v * 2.0) / 2.0
        fun fmtMl(v: Double): String {
            val r = round05(v)
            return if (r >= 1000.0) {
                val l = round1(r / 1000.0)
                "${trimNum(l)} ?"
            } else {
                "${trimNum(r)} ??"
            }
        }
    }
}
