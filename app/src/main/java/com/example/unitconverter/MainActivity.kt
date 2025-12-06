package com.example.unitconverter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.unitconverter.ui.theme.UnitConverterTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UnitConverterTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    UnitConverter()
                }
            }
        }
    }
}

@Composable
fun UnitConverter() {
    // 1. STATE: The Source of Truth
    var inputValue by rememberSaveable { mutableStateOf("") }
    var outputValue by rememberSaveable { mutableStateOf("") } // The result

    // State for Input Unit Dropdown
    var inputUnit by rememberSaveable { mutableStateOf("Meters") }
    var inputExpanded by rememberSaveable { mutableStateOf(false) }

    // State for Output Unit Dropdown
    var outputUnit by rememberSaveable { mutableStateOf("Meters") }
    var outputExpanded by rememberSaveable { mutableStateOf(false) }

    // 2. LOGIC: The Math Helper (Conversion Factors)
    val conversionFactor = rememberSaveable { mutableStateOf(1.00) }
    val oConversionFactor = rememberSaveable { mutableStateOf(1.00) }

    // Helper function to calculate (We will write the math logic next)
    fun convertUnits() {
        var inputDouble = inputValue.toDoubleOrNull() ?: 0.0
        when (inputUnit) {
            "Meters" -> {
                conversionFactor.value = 1.00
            }
            "Kilometers" -> {
                conversionFactor.value = 1000.00
            }
            "Millimeters" -> {
                conversionFactor.value = 0.0001
            }
            "Centimeters" -> {
                conversionFactor.value = 0.001
            }
            "Feet" -> {
                conversionFactor.value = 0.3048
            }
            "Inches" -> {
                conversionFactor.value = 0.0254
            }
        }
        when (outputUnit) {
            "Meters" -> {
                oConversionFactor.value = 1.00
            }
            "Kilometers" -> {
                oConversionFactor.value = 0.001
            }
            "Millimeters" -> {
                oConversionFactor.value = 1000.00
            }
            "Centimeters" -> {
                oConversionFactor.value = 100.00
            }
            "Feet" -> {
                oConversionFactor.value = 3.2808
            }
            "Inches" -> {
                oConversionFactor.value = 39.3701
            }
        }
        outputValue = (inputDouble * conversionFactor.value / oConversionFactor.value).toString()

    }

    // 3. UI
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center, // Center everything vertically
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
    ) {
        Text(
            text = "Unit Converter",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = inputValue,
            onValueChange = {
                inputValue = it
                convertUnits() // Calculate instantly when typing
            },
            label = { Text("Enter value") }
        )

        Spacer(modifier = Modifier.padding(16.dp))

            // INPUT UNIT DROPDOWN
            UnitDropDown(
                label = "Input",
                selectedUnit = inputUnit,
                expanded = inputExpanded,
                onExpandChange = { inputExpanded = it },
                onUnitSelected = {
                    inputUnit = it
                    inputExpanded = false
                    // TODO: Update conversionFactor here
                    convertUnits()
                }
            )

            // OUTPUT UNIT DROPDOWN
            UnitDropDown(
                label = "Output",
                selectedUnit = outputUnit,
                expanded = outputExpanded,
                onExpandChange = { outputExpanded = it },
                onUnitSelected = {
                    outputUnit = it
                    outputExpanded = false
                    // TODO: Update oConversionFactor here
                    convertUnits()
                }
            )


        Spacer(modifier = Modifier.padding(16.dp))

        // RESULT TEXT
        Text(
            text = "Result: $outputValue $outputUnit",
            style = MaterialTheme.typography.headlineMedium
        )
    }
}
@Composable
fun UnitDropDown(
    label: String,
    selectedUnit: String,           // Input: Parent tells us what to show
    expanded: Boolean,              // Input: Parent tells us if we are open
    modifier: Modifier = Modifier,
    onExpandChange: (Boolean) -> Unit, // Output: We ask parent to open/close us
    onUnitSelected: (String) -> Unit   // Output: We tell parent what user picked
) {
    val units = listOf("Meters", "Kilometers", "Millimeters", "Feet", "Inches","Centimeters")

    Column {
        OutlinedTextField(
            value = selectedUnit,
            onValueChange = {}, // Read-only
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onExpandChange(true) }, // Report click to parent
            label = { Text(text = label) },
            readOnly = true,
            enabled = false, // Disables the typing cursor but keeps clicks
            colors = androidx.compose.material3.TextFieldDefaults.colors(
                disabledTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                disabledContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                disabledIndicatorColor = androidx.compose.material3.MaterialTheme.colorScheme.outline,
                disabledLabelColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            )
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandChange(false) } // Report close to parent
        ) {
            units.forEach { unit ->
                DropdownMenuItem(
                    text = { Text(text = unit) },
                    onClick = {
                        onUnitSelected(unit) // Report selection to parent
                        onExpandChange(false) // Report close request
                    }
                )
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun UnitConverterPreview() {
    UnitConverterTheme {
        UnitConverter()
    }
}
