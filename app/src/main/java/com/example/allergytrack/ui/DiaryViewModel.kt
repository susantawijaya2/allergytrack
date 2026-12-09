package com.example.allergytrack.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.allergytrack.data.AllergyRecordDao
import com.example.allergytrack.data.toEntity
import com.example.allergytrack.model.AllergyFormState
import com.example.allergytrack.model.AllergyRecord
import com.example.allergytrack.model.toFormState
import com.example.allergytrack.util.AllergyValidator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

enum class SaveResult { SAVED, UPDATED, DELETED, FAILED, UPDATE_FAILED, DELETE_FAILED, NOT_FOUND }

class DiaryViewModel(private val dao: AllergyRecordDao) : ViewModel() {
    var formState by mutableStateOf(AllergyFormState())
        private set
    var isSaving by mutableStateOf(false)
        private set
    var saveResult by mutableStateOf<SaveResult?>(null)
        private set
    var editingId by mutableStateOf<Long?>(null)
        private set

    fun updateForm(state: AllergyFormState) { if (!isSaving) formState = state }
    fun resetForm() { if (!isSaving) formState = AllergyFormState() }
    fun consumeSaveResult() { saveResult = null }

    fun beginCreate() {
        if (isSaving) return
        if (editingId != null) {
            editingId = null
            formState = AllergyFormState()
        }
    }

    fun beginEdit(record: AllergyRecord) {
        if (isSaving || editingId == record.id) return
        editingId = record.id
        formState = record.toFormState()
    }

    fun cancelEdit() {
        if (isSaving) return
        editingId = null
        formState = AllergyFormState()
    }

    fun save() {
        if (isSaving || editingId != null) return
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

    fun saveEdit() {
        val id = editingId ?: return
        if (isSaving) return
        val (validated, valid) = AllergyValidator.validate(formState)
        formState = validated
        if (!valid) return
        isSaving = true
        saveResult = null
        viewModelScope.launch {
            try {
                val affected = dao.update(validated.toEntity().copy(id = id))
                if (affected == 1) {
                    editingId = null
                    formState = AllergyFormState()
                    saveResult = SaveResult.UPDATED
                } else {
                    saveResult = SaveResult.NOT_FOUND
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                saveResult = SaveResult.UPDATE_FAILED
            } finally {
                isSaving = false
            }
        }
    }

    fun delete(id: Long) {
        if (isSaving || id <= 0) return
        isSaving = true
        saveResult = null
        viewModelScope.launch {
            try {
                val affected = dao.deleteById(id)
                if (affected == 1) {
                    if (editingId == id) {
                        editingId = null
                        formState = AllergyFormState()
                    }
                    saveResult = SaveResult.DELETED
                } else {
                    saveResult = SaveResult.NOT_FOUND
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                saveResult = SaveResult.DELETE_FAILED
            } finally {
                isSaving = false
            }
        }
    }
}
