package com.alchemist.detailing.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alchemist.detailing.data.ChemicalEntity
import com.alchemist.detailing.ui.components.chipColors
import com.alchemist.detailing.ui.components.fieldColors
import com.alchemist.detailing.ui.components.fmtMl
import com.alchemist.detailing.ui.components.fmtMoney
import com.alchemist.detailing.ui.components.switchColors
import com.alchemist.detailing.ui.theme.Amber
import com.alchemist.detailing.ui.theme.CardDark
import com.alchemist.detailing.ui.theme.CardDark2
import com.alchemist.detailing.ui.theme.Danger
import com.alchemist.detailing.ui.theme.Graphite
import com.alchemist.detailing.ui.theme.NeonCyan
import com.alchemist.detailing.ui.theme.TextPrimary
import com.alchemist.detailing.ui.theme.TextSecondary
import com.alchemist.detailing.viewmodel.AlchemistViewModel
import com.alchemist.detailing.viewmodel.CalcMode
import com.alchemist.detailing.viewmodel.RatioMode

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(vm: AlchemistViewModel) {
    val state by vm.calc.collectAsState()
    val chemicals by vm.chemicals.collectAsState()
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Graphite)
            .verticalScroll(scroll)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Калькулятор разбавления", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)

        SectionCard(title = "Тара / объём") {
            val presets = listOf(
                500.0 to "500 мл",
                750.0 to "750 мл",
                1000.0 to "1 л (триггер/пенник)",
                1500.0 to "1.5 л",
                2000.0 to "2 л (помповый)",
                10000.0 to "10 л (ведро)"
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.forEach { (ml, label) ->
                    val selected = state.selectedPresetMl == ml
                    FilterChip(
                        selected = selected,
                        onClick = { vm.setVolumePreset(ml) },
                        label = { Text(label) },
                        colors = chipColors(selected)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = state.volumeMlInput,
                onValueChange = vm::setVolumeInput,
                label = { Text("Свой объём, мл") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors()
            )
        }

        SectionCard(title = "Пропорция разбавления") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.ratioPresets.forEach { preset ->
                    val selected = state.ratioMode == RatioMode.RATIO && state.selectedRatioPreset == preset
                    FilterChip(
                        selected = selected,
                        onClick = { vm.setRatioPreset(preset) },
                        label = { Text(preset) },
                        colors = chipColors(selected)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = state.customRatioX,
                    onValueChange = { vm.setCustomRatioX(it); vm.setRatioMode(RatioMode.RATIO) },
                    label = { Text("1 к X") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = fieldColors()
                )
                OutlinedTextField(
                    value = state.percentInput,
                    onValueChange = { vm.setPercent(it) },
                    label = { Text("Проценты %") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = fieldColors()
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Режим процентов", color = TextSecondary, modifier = Modifier.weight(1f))
                Switch(
                    checked = state.ratioMode == RatioMode.PERCENT,
                    onCheckedChange = { vm.setRatioMode(if (it) RatioMode.PERCENT else RatioMode.RATIO) },
                    colors = switchColors()
                )
            }
        }

        SectionCard(title = "Логика расчёта") {
            val modes = listOf(
                CalcMode.TOTAL to "Общий объём готового раствора",
                CalcMode.WATER_PLUS to "К заданному объёму воды"
            )
            modes.forEach { (mode, label) ->
                val selected = state.calcMode == mode
                FilterChip(
                    selected = selected,
                    onClick = { vm.setCalcMode(mode) },
                    label = { Text(label) },
                    modifier = Modifier.padding(bottom = 6.dp),
                    colors = chipColors(selected)
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Режим пенокомплекта (АВД)", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    Text("Учесть разбавление пистолета-пенника (PIR)", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                }
                Switch(checked = state.foamMode, onCheckedChange = vm::toggleFoamMode, colors = switchColors())
            }
            if (state.foamMode) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.foamPir,
                    onValueChange = vm::setFoamPir,
                    label = { Text("PIR пенника, 1 к X (обычно 10–12)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors()
                )
            }
        }

        SectionCard(title = "Результат") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ResultBlock(
                    title = "КОНЦЕНТРАТ",
                    value = fmtMl(state.concentrateMl),
                    accent = Amber,
                    modifier = Modifier.weight(1f)
                )
                ResultBlock(
                    title = "ВОДА",
                    value = fmtMl(state.waterMl),
                    accent = NeonCyan,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text("Итоговый объём: ${fmtMl(state.totalMl)}  •  Пропорция: ${state.effectiveRatioLabel}", color = TextSecondary)
            Spacer(Modifier.height(10.dp))
            MixVisual(concentrateMl = state.concentrateMl, waterMl = state.waterMl)
            state.warning?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = Danger, style = MaterialTheme.typography.bodyMedium)
            }
        }

        SectionCard(title = "Интеграция с полкой") {
            ChemicalDropdown(
                chemicals = chemicals,
                selectedId = state.selectedChemicalId,
                onSelect = vm::selectChemical
            )
            val selectedChem = chemicals.find { it.id == state.selectedChemicalId }
            if (selectedChem != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "Состав: ${selectedChem.brand} ${selectedChem.name}",
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Остаток: ${fmtMl(selectedChem.remainingMl)} из ${fmtMl(selectedChem.volumeMl)}  •  База: ${selectedChem.defaultRatio}",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Себестоимость замеса: ${fmtMoney(state.costTenge)} ₸",
                    color = Amber,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = vm::deductCurrentMix,
                    enabled = state.canDeduct && state.warning == null,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black)
                ) {
                    Text("Списать расход с полки", fontWeight = FontWeight.Bold)
                }
            } else {
                Spacer(Modifier.height(8.dp))
                Text("Выберите состав, чтобы подставить пропорцию и посчитать себестоимость.", color = TextSecondary)
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = vm::addHistoryOnly,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = CardDark2, contentColor = TextPrimary)
            ) {
                Text("Сохранить замес в историю без списания")
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = CardDark), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = NeonCyan)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
fun ResultBlock(title: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CardDark2)
            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Column {
            Text(title, color = accent, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(value, color = TextPrimary, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun MixVisual(concentrateMl: Double, waterMl: Double) {
    val total = (concentrateMl + waterMl).coerceAtLeast(1.0)
    val concRatio = (concentrateMl / total).toFloat().coerceIn(0f, 1f)
    val waterRatio = (waterMl / total).toFloat().coerceIn(0f, 1f)
    Column {
        Text("Визуальная шкала", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF101010))
                .border(1.dp, Color(0xFF3A3A3A), RoundedCornerShape(16.dp))
        ) {
            Canvas(Modifier.fillMaxSize().padding(10.dp)) {
                val w = size.width
                val h = size.height
                val concH = h * concRatio
                val waterH = h * waterRatio
                if (waterH > 0f) {
                    drawRoundRect(
                        color = NeonCyan.copy(alpha = 0.35f),
                        topLeft = Offset(0f, h - waterH),
                        size = Size(w, waterH),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                }
                if (concH > 0f) {
                    drawRoundRect(
                        color = Amber.copy(alpha = 0.85f),
                        topLeft = Offset(0f, h - waterH - concH),
                        size = Size(w, concH),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                }
            }
            Column(Modifier.align(Alignment.CenterStart).padding(16.dp)) {
                Text("Концентрат", color = Amber, fontWeight = FontWeight.SemiBold)
                Text("Вода", color = NeonCyan, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChemicalDropdown(chemicals: List<ChemicalEntity>, selectedId: Long?, onSelect: (Long?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val selected = chemicals.find { it.id == selectedId }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
        OutlinedTextField(
            value = selected?.let { "${it.brand} ${it.name}" } ?: "Не выбрано (ручной замес)",
            onValueChange = {},
            readOnly = true,
            label = { Text("Состав из Моей полки") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            colors = fieldColors()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text("Не выбрано") }, onClick = { onSelect(null); expanded = false })
            chemicals.forEach { chem ->
                DropdownMenuItem(
                    text = { Text("${chem.brand} ${chem.name} (${chem.defaultRatio})") },
                    onClick = { onSelect(chem.id); expanded = false }
                )
            }
        }
    }
}
