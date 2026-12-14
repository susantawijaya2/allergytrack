package com.example.allergytrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.allergytrack.ui.components.AllergyPrimaryButton
import com.example.allergytrack.ui.components.AllergyScreenBackground
import com.example.allergytrack.ui.theme.AllergyColors

private val suggestedFoods = listOf("Telur", "Susu", "Udang", "Kacang", "Ikan", "Gandum")

@Composable
fun ProfileSetupScreen(
    initialName: String,
    initialFoods: Set<String>,
    onSave: (String, Set<String>) -> Unit,
    onBack: () -> Unit
) {
    var nickname by rememberSaveable { mutableStateOf(initialName) }
    var selected by rememberSaveable { mutableStateOf(initialFoods.toList()) }
    var custom by rememberSaveable { mutableStateOf("") }
    var showCustom by rememberSaveable { mutableStateOf(false) }
    AllergyScreenBackground {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            SecondaryHeader("Tentang kamu", "Buat diary terasa lebih personal.", onBack)
            Spacer(Modifier.height(32.dp))
            OutlinedTextField(
                value = nickname, onValueChange = { nickname = it.take(40) },
                label = { Text("Nama panggilan") }, modifier = Modifier.fillMaxWidth(),
                singleLine = true, shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = AllergyColors.SurfaceSoft,
                    unfocusedContainerColor = AllergyColors.SurfaceSoft
                )
            )
            Spacer(Modifier.height(36.dp))
            Text("Apa yang ingin\nkamu perhatikan?", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(18.dp))
            Text("Opsional. Pilih makanan berdasarkan informasi yang sudah kamu miliki.",
                style = MaterialTheme.typography.bodyMedium, color = AllergyColors.Muted)
            Spacer(Modifier.height(24.dp))
            FoodChoiceGrid(suggestedFoods, selected.toSet()) { food ->
                selected = if (food in selected) selected - food else selected + food
            }
            Spacer(Modifier.height(10.dp))
            TextButton(onClick = { showCustom = !showCustom }) { Text("+ Lainnya") }
            if (showCustom) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(custom, { custom = it.take(40) }, modifier = Modifier.weight(1f),
                        label = { Text("Nama makanan") }, singleLine = true)
                    TextButton(onClick = {
                        if (custom.isNotBlank()) {
                            selected = (selected + custom.trim()).distinct()
                            custom = ""
                        }
                    }) { Text("Tambah") }
                }
            }
            Spacer(Modifier.height(30.dp))
            Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = Color(0xFFFFF0C6),
                border = androidx.compose.foundation.BorderStroke(1.dp, AllergyColors.Border)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Kamu yang memilih", style = MaterialTheme.typography.labelLarge)
                    Text("Daftar ini tidak menetapkan diagnosis alergi.", style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(80.dp))
            AllergyPrimaryButton("Simpan & lanjutkan", { onSave(nickname, selected.toSet()) }, Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun WatchedFoodsScreen(initialFoods: Set<String>, onBack: () -> Unit, onSave: (Set<String>) -> Unit) {
    var selected by rememberSaveable { mutableStateOf(initialFoods.toList()) }
    var custom by rememberSaveable { mutableStateOf("") }
    AllergyScreenBackground {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            SecondaryHeader("Daftar perhatianmu", "Pilihan yang kamu masukkan sendiri.", onBack)
            Spacer(Modifier.height(32.dp))
            SecondaryHero("Makanan yang\nkamu perhatikan.", com.example.allergytrack.R.drawable.illustration_reading_label)
            Spacer(Modifier.height(32.dp))
            FoodChoiceGrid((suggestedFoods + selected).distinct(), selected.toSet()) { food ->
                selected = if (food in selected) selected - food else selected + food
            }
            Spacer(Modifier.height(32.dp))
            OutlinedTextField(custom, { custom = it.take(40) }, modifier = Modifier.fillMaxWidth(),
                label = { Text("Tambahkan pilihan lain") }, singleLine = true,
                trailingIcon = {
                    TextButton(onClick = {
                        if (custom.isNotBlank()) {
                            selected = (selected + custom.trim()).distinct()
                            custom = ""
                        }
                    }) { Text("+") }
                })
            Spacer(Modifier.height(34.dp))
            Text("Daftar ini tidak menentukan diagnosis. Pilihan tidak dihasilkan otomatis dari diary.",
                style = MaterialTheme.typography.bodyMedium, color = AllergyColors.Muted)
            Spacer(Modifier.height(82.dp))
            AllergyPrimaryButton("Simpan pilihan", { onSave(selected.toSet()) }, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun FoodChoiceGrid(foods: List<String>, selected: Set<String>, onToggle: (String) -> Unit) {
    foods.chunked(3).forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            row.forEach { food ->
                FilterChip(selected = food in selected, onClick = { onToggle(food) },
                    label = { Text(food) }, modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(100.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AllergyColors.Primary,
                        selectedLabelColor = Color.White
                    ))
            }
            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}
