package pk.edu.mnsuam.kissan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import pk.edu.mnsuam.kissan.data.AreaUnit
import pk.edu.mnsuam.kissan.data.PesticideCalculator
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val colors = if (isSystemInDarkTheme()) {
                darkColorScheme(primary = Color(0xFF81C784), primaryContainer = Color(0xFF1B5E20))
            } else {
                lightColorScheme(primary = Color(0xFF1B5E20), primaryContainer = Color(0xFFC8E6C9))
            }
            MaterialTheme(colorScheme = colors) {
                DoseCalculatorScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DoseCalculatorScreen() {
    var areaInput by rememberSaveable { mutableStateOf("4.0") }
    var selectedUnitName by rememberSaveable { mutableStateOf(AreaUnit.ACRE.name) }
    var selectedPresetId by rememberSaveable { mutableStateOf(PesticideCalculator.presets.first().id) }
    var tankCapInput by rememberSaveable { mutableStateOf("20") }
    var customDoseInput by rememberSaveable { mutableStateOf("") }
    var urduLabels by rememberSaveable { mutableStateOf(false) }

    val selectedUnit = AreaUnit.valueOf(selectedUnitName)
    val selectedPreset = PesticideCalculator.presets.firstOrNull { it.id == selectedPresetId }
        ?: PesticideCalculator.presets.first()

    val areaError = PesticideCalculator.validateArea(areaInput, selectedUnit)
    val tankError = PesticideCalculator.validateTankCapacity(tankCapInput)
    val customDoseError = PesticideCalculator.validateCustomDose(customDoseInput)

    val result = if (areaError == null && tankError == null && customDoseError == null) {
        val areaVal = areaInput.toDouble()
        val tankVal = tankCapInput.toDouble()
        val customVal = if (customDoseInput.isBlank()) null else customDoseInput.toDouble()
        PesticideCalculator.calculate(areaVal, selectedUnit, selectedPreset, tankVal, customVal)
    } else null

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            if (urduLabels) "آف لائن ڈوز کیلکولیٹر" else "Offline Dose Calculator",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (urduLabels) "OEL • رقبہ تبدیلی اور ٹینک مکس حساب" else "OEL • Unit Conversion & Tank Mix Helper",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                },
                actions = {
                    TextButton(onClick = { urduLabels = !urduLabels }) {
                        Text(if (urduLabels) "EN" else "اردو")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = areaInput,
                    onValueChange = { areaInput = PesticideCalculator.sanitizeDecimal(it) },
                    label = {
                        Text(
                            if (urduLabels) "کھیت کا رقبہ (${selectedUnit.label})" else "Field Area (${selectedUnit.label})"
                        )
                    },
                    isError = areaError != null,
                    supportingText = { if (areaError != null) Text(areaError) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AreaUnit.entries.forEach { u ->
                        FilterChip(
                            selected = selectedUnit == u,
                            onClick = { selectedUnitName = u.name },
                            label = { Text(u.label) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = tankCapInput,
                        onValueChange = { tankCapInput = PesticideCalculator.sanitizeDecimal(it) },
                        label = { Text(if (urduLabels) "ٹینکی (لیٹر)" else "Tank Capacity (L)") },
                        isError = tankError != null,
                        supportingText = { if (tankError != null) Text(tankError) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = customDoseInput,
                        onValueChange = { customDoseInput = PesticideCalculator.sanitizeDecimal(it) },
                        label = { Text(if (urduLabels) "مخصوص مقدار (اختیاری)" else "Custom mL/acre (opt.)") },
                        placeholder = { Text("${selectedPreset.doseMlPerAcre.toInt()}") },
                        isError = customDoseError != null,
                        supportingText = { if (customDoseError != null) Text(customDoseError) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (urduLabels) "رجسٹرڈ زہر منتخب کریں" else "Registered Active Ingredient",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    TextButton(onClick = {
                        areaInput = "4.0"
                        selectedUnitName = AreaUnit.ACRE.name
                        tankCapInput = "20"
                        customDoseInput = ""
                        selectedPresetId = PesticideCalculator.presets.first().id
                    }) {
                        Text(if (urduLabels) "ری سیٹ" else "Reset")
                    }
                }
            }
            items(PesticideCalculator.presets, key = { it.id }) { p ->
                val isSelected = selectedPreset.id == p.id
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(p.name, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("${p.targetPest} • ${p.crop}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                "Rate: ${p.doseMlPerAcre.toInt()} mL/acre • Water: ${p.sprayVolumeLitersPerAcre.toInt()} L/acre • PHI: ${p.preHarvestIntervalDays} days",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        if (isSelected) {
                            Button(onClick = {}, modifier = Modifier.heightIn(min = 48.dp)) {
                                Text(if (urduLabels) "منتخب" else "Selected")
                            }
                        } else {
                            OutlinedButton(
                                onClick = { selectedPresetId = p.id },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) { Text(if (urduLabels) "منتخب کریں" else "Select") }
                        }
                    }
                }
            }
            item {
                Surface(
                    color = if (result != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            if (urduLabels) "حساب کا نتیجہ (100% آف لائن)" else "Calculation Result (100% Offline)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (result == null) {
                            Text(
                                if (urduLabels) "درست مثبت قدریں درج کریں۔" else "Fix the highlighted validation errors above to calculate.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        } else {
                            val activeRate = if (customDoseInput.isBlank()) selectedPreset.doseMlPerAcre else customDoseInput.toDouble()
                            Text(
                                String.format(
                                    Locale.US,
                                    "Unit Conversions:\n• %.3f Acres  • %.3f Hectares\n• %.2f Kanals  • %.1f Marlas",
                                    result.areaInAcres, result.areaInHectares, result.areaInKanals, result.areaInMarlas
                                ),
                                style = MaterialTheme.typography.bodySmall
                            )
                            HorizontalDivider()
                            Text(String.format(Locale.US, "Applied Dose Rate: %.1f mL/acre%s", activeRate, if (customDoseInput.isBlank()) " (preset)" else " (custom)"))
                            Text(String.format(Locale.US, "Total Product Needed: %.1f mL (%.3f L)", result.totalProductMl, result.totalProductLiters), fontWeight = FontWeight.SemiBold)
                            Text(String.format(Locale.US, "Total Spray Water: %.1f L", result.totalWaterLiters))
                            Text(String.format(Locale.US, "Knapsack Tanks Needed: %d tank(s) × %.1f L", result.numberOfTanks, result.tankCapacityLiters))
                            Text(
                                String.format(Locale.US, "Mix Per Tank: %.1f mL product", result.mlPerTank),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            HorizontalDivider()
                            Text(
                                if (urduLabels) {
                                    "حفاظتی تنبیہ: سپرے کے دوران حفاظتی لباس پہنیں اور برداشت سے قبل ${selectedPreset.preHarvestIntervalDays} دن انتظار کریں۔"
                                } else {
                                    "Safety Reminder: Verify the official Punjab Agriculture label before spraying, wear PPE, and observe the ${selectedPreset.preHarvestIntervalDays}-day Pre-Harvest Interval (PHI)."
                                },
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }
}
