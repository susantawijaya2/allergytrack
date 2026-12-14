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

enum class SaveResult { SAVED, UPDATED, EDIT_COPIED, DELETED, FAILED, UPDATE_FAILED, DELETE_FAILED, NOT_FOUND }

class DiaryViewModel(private val dao: AllergyRecordDao, private val onLocalCommit: () -> Unit = {}) : ViewModel() {
    var formState by mutableStateOf(AllergyFormState())
        private set
    var isSaving by mutableStateOf(false)
        private set
    var saveResult by mutableStateOf<SaveResult?>(null)
        private set
    var lastSavedId by mutableStateOf<Long?>(null)
        private set
    var lastSavedFoodName by mutableStateOf("")
        private set
    var editingId by mutableStateOf<Long?>(null)
        private set
    private var editingMutationId: String? = null

    fun updateForm(state: AllergyFormState) { if (!isSaving) formState = state }
    fun resetForm() { if (!isSaving) formState = AllergyFormState() }
    fun consumeSaveResult() { saveResult = null }

    fun beginCreate() {
        if (isSaving) return
        if (editingId != null) {
            editingId = null
            editingMutationId = null
            formState = AllergyFormState()
        }
    }

    fun beginEdit(record: AllergyRecord) {
        if (isSaving || editingId == record.id) return
        editingId = record.id
        editingMutationId = record.mutationId
        formState = record.toFormState()
    }

    fun cancelEdit() {
        if (isSaving) return
        editingId = null
        editingMutationId = null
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
                val id = dao.insert(validated.toEntity())
                runCatching(onLocalCommit)
                lastSavedId = id
                lastSavedFoodName = validated.namaMakanan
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
        val expectedMutationId = editingMutationId
        if (isSaving) return
        val (validated, valid) = AllergyValidator.validate(formState)
        formState = validated
        if (!valid) return
        isSaving = true
        saveResult = null
        viewModelScope.launch {
            try {
                val draft = validated.toEntity().copy(id = id)
                val affected = if (expectedMutationId != null) dao.updateFromDraft(draft, expectedMutationId) else dao.update(draft)
                if (affected == 1 || affected == 2) {
                    runCatching(onLocalCommit)
                    editingId = null
                    editingMutationId = null
                    formState = AllergyFormState()
                    saveResult = if (affected == 2) SaveResult.EDIT_COPIED else SaveResult.UPDATED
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
                    runCatching(onLocalCommit)
                    if (editingId == id) {
                        editingId = null
                        editingMutationId = null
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
