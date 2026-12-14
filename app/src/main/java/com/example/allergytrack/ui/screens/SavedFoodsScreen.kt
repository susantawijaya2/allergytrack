package com.example.allergytrack.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.allergytrack.data.FoodTemplate
import com.example.allergytrack.model.AllergyRecord
import com.example.allergytrack.ui.components.AllergyCard
import com.example.allergytrack.ui.components.AllergyPrimaryButton
import com.example.allergytrack.ui.components.AllergyScreenBackground
import com.example.allergytrack.ui.theme.AllergyColors

@Composable
fun SavedFoodsScreen(
    records: List<AllergyRecord>,
    savedTemplates: List<FoodTemplate>,
    onSaveTemplate: (FoodTemplate) -> Unit,
    onUse: (String) -> Unit,
    onBack: () -> Unit
) {
    var search by rememberSaveable { mutableStateOf("") }
    var showAdd by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var ingredients by rememberSaveable { mutableStateOf("") }
    val fromDiary = records.distinctBy { it.namaMakanan.lowercase() }
        .map { FoodTemplate(it.namaMakanan, "") }
    val all = (savedTemplates + fromDiary.filterNot { from ->
        savedTemplates.any { it.name.equals(from.name, ignoreCase = true) }
    }).filter { it.name.contains(search, ignoreCase = true) }
    if (showAdd) {
        AlertDialog(onDismissRequest = { showAdd = false },
            title = { Text("Tambah template") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(name, { name = it.take(80) }, label = { Text("Nama makanan") },
                        singleLine = true)
                    OutlinedTextField(ingredients, { ingredients = it.take(300) },
                        label = { Text("Bahan yang diketahui") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) {
                        onSaveTemplate(FoodTemplate(name.trim(), ingredients.trim()))
                        name = ""; ingredients = ""; showAdd = false
                    }
                }, enabled = name.isNotBlank()) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Batal") } })
    }
    AllergyScreenBackground {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            SecondaryHeader("Makanan tersimpan", "Mulai lebih cepat dari template.", onBack)
            Spacer(Modifier.height(32.dp))
            OutlinedTextField(search, { search = it }, label = { Text("Cari template") },
                placeholder = { Text("Nama makanan...") }, modifier = Modifier.fillMaxWidth(),
                singleLine = true)
            Spacer(Modifier.height(36.dp))
            if (all.isEmpty()) {
                Text(if (search.isBlank()) "Belum ada makanan tersimpan."
                    else "Tidak ada template yang cocok.", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(16.dp))
            }
            all.forEach { template ->
                AllergyCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(template.name, style = MaterialTheme.typography.titleLarge)
                        Text(template.ingredients.ifBlank { "Bahan belum ditambahkan" },
                            style = MaterialTheme.typography.bodyMedium, color = AllergyColors.Muted)
                        AllergyPrimaryButton("Gunakan template", { onUse(template.name) },
                            Modifier.fillMaxWidth(0.7f))
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
            Text("Template mengisi nama makanan. Keluhan tetap dicatat untuk setiap kejadian.",
                style = MaterialTheme.typography.bodyMedium, color = AllergyColors.Muted)
            Spacer(Modifier.height(54.dp))
            Surface(onClick = { showAdd = true }, modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                color = AllergyColors.SurfaceSoft) {
                Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Text("+ Tambah template", color = AllergyColors.Ink)
                }
            }
        }
    }
}
