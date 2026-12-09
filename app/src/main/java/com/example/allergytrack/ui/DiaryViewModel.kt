package com.example.allergytrack.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.allergytrack.data.AllergyRecordDao
import com.example.allergytrack.data.toEntity
import com.example.allergytrack.model.AllergyFormState
import com.example.allergytrack.util.AllergyValidator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

enum class SaveResult { SAVED, FAILED }

class DiaryViewModel(private val dao: AllergyRecordDao) : ViewModel() {
    var formState by mutableStateOf(AllergyFormState())
        private set
    var isSaving by mutableStateOf(false)
        private set
    var saveResult by mutableStateOf<SaveResult?>(null)
        private set

    fun updateForm(state: AllergyFormState) { if (!isSaving) formState = state }
    fun resetForm() { if (!isSaving) formState = AllergyFormState() }
    fun consumeSaveResult() { saveResult = null }

    fun save() {
        if (isSaving) return
        val (validated, valid) = AllergyValidator.validate(formState)
        formState = validated
        if (!valid) return
        isSaving = true
        saveResult = null
        viewModelScope.launch {
            try {
                dao.insert(validated.toEntity())
                formState = AllergyFormState()
                saveResult = SaveResult.SAVED
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                saveResult = SaveResult.FAILED
            } finally {
                isSaving = false
            }
        }
    }
}
