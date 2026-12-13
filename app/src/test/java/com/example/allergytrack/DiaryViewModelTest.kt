package com.example.allergytrack

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.allergytrack.data.AllergyRecordDao
import com.example.allergytrack.data.AllergyRecordEntity
import com.example.allergytrack.model.AllergyFormState
import com.example.allergytrack.model.AllergyRecord
import com.example.allergytrack.ui.DiaryViewModel
import com.example.allergytrack.ui.SaveResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DiaryViewModelTest {
    private val store = ViewModelStore()
    private val dao = DelayedDao()
    private val form = AllergyFormState("09 Des 2026", "08:00", "Roti telur", "Kulit", jamKeluhan = "08:30")
    private val factory = viewModelFactory { initializer { DiaryViewModel(dao) } }
    private fun model() = ViewModelProvider(store, factory)[DiaryViewModel::class.java]
    @Before fun setMain() { Dispatchers.setMain(StandardTestDispatcher()) }
    @After fun clear() { store.clear(); Dispatchers.resetMain() }

    @Test fun pendingSaveRetainsFormAndFinishesAfterUiReacquiresTheModel() = runTest {
        val first = model()
        first.updateForm(form)
        first.save()
        runCurrent()
        val retained = model()
        retained.updateForm(form.copy(namaMakanan = "Edit saat menyimpan"))
        retained.resetForm()
        retained.save()
        runCurrent()
        assertEquals(1, dao.calls)
        assertEquals(form, retained.formState)
        assertTrue(retained.isSaving)
        dao.reply.complete(42L)
        runCurrent()
        assertFalse(retained.isSaving)
        assertEquals(AllergyFormState(), retained.formState)
        assertEquals(SaveResult.SAVED, retained.saveResult)
    }

    @Test fun failedInsertKeepsInputForRetryAndDoesNotReportSuccess() = runTest {
        val model = model()
        model.updateForm(form)
        model.save()
        runCurrent()
        dao.reply.completeExceptionally(java.io.IOException("Disk unavailable"))
        runCurrent()
        assertEquals(form, model.formState)
        assertFalse(model.isSaving)
        assertEquals(SaveResult.FAILED, model.saveResult)
        model.consumeSaveResult()
        assertNull(model.saveResult)
    }

    @Test fun invalidFormNeverReachesTheDatabase() = runTest {
        val model = model()
        model.save()
        runCurrent()
        assertEquals(0, dao.calls)
        assertNotNull(model.formState.namaMakananError)
        assertFalse(model.isSaving)
        assertNull(model.saveResult)
    }

    @Test fun cancellationKeepsInputWithoutTurningItIntoAFailureMessage() = runTest {
        val model = model()
        model.updateForm(form)
        model.save()
        runCurrent()
        dao.reply.completeExceptionally(CancellationException("Cancelled"))
        runCurrent()
        assertEquals(form, model.formState)
        assertFalse(model.isSaving)
        assertNull(model.saveResult)
    }

    @Test fun editKeepsDraftAcrossRecreationAndUpdatesTheOriginalIdOnce() = runTest {
        val first = model()
        val existing = AllergyRecord(73, "09 Des 2026", "08:00", "Mi udang", "Lainnya (Pusing)", "08:30")
        first.beginEdit(existing)
        first.updateForm(first.formState.copy(namaMakanan = "Mi tanpa udang"))
        val retained = model()
        retained.beginEdit(existing)
        assertEquals("Mi tanpa udang", retained.formState.namaMakanan)
        retained.saveEdit()
        runCurrent()
        retained.saveEdit()
        runCurrent()
        assertEquals(1, dao.updateCalls)
        assertEquals(73L, dao.updated?.id)
        assertEquals("Mi tanpa udang", dao.updated?.namaMakanan)
        dao.updateReply.complete(1)
        runCurrent()
        assertEquals(SaveResult.UPDATED, retained.saveResult)
        assertNull(retained.editingId)
        assertEquals(AllergyFormState(), retained.formState)
    }

    @Test fun failedOrMissingUpdatePreservesEditDraft() = runTest {
        val vm = model()
        vm.beginEdit(AllergyRecord(73, "09 Des 2026", "08:00", "Roti", "Kulit", "08:30"))
        vm.saveEdit()
        runCurrent()
        dao.updateReply.complete(0)
        runCurrent()
        assertEquals(SaveResult.NOT_FOUND, vm.saveResult)
        assertEquals(73L, vm.editingId)
        assertEquals("Roti", vm.formState.namaMakanan)
    }

    @Test fun editRetainsItsOriginalMutationAndReportsConflictCopyAsSaved() = runTest {
        var syncCalls = 0
        val vm = DiaryViewModel(dao) { syncCalls++ }
        val opened = AllergyRecord(73, "09 Des 2026", "08:00", "Roti", "Kulit", "08:30", mutationId = "opened-mutation")
        vm.beginEdit(opened)
        vm.updateForm(vm.formState.copy(namaMakanan = "Draf belum selesai"))
        vm.beginEdit(opened.copy(namaMakanan = "Versi cloud", mutationId = "new-mutation"))
        vm.saveEdit()
        runCurrent()
        assertEquals("opened-mutation", dao.expectedMutationId)
        assertEquals("Draf belum selesai", dao.updated?.namaMakanan)
        dao.updateReply.complete(2)
        runCurrent()
        assertEquals(SaveResult.EDIT_COPIED, vm.saveResult)
        assertEquals(1, syncCalls)
        assertNull(vm.editingId)
        assertEquals(AllergyFormState(), vm.formState)
    }

    @Test fun editDatabaseFailureKeepsDraftForRetry() = runTest {
        val vm = model()
        vm.beginEdit(AllergyRecord(73, "09 Des 2026", "08:00", "Roti", "Kulit", "08:30"))
        vm.updateForm(vm.formState.copy(namaMakanan = "Roti gandum"))
        vm.saveEdit()
        runCurrent()
        dao.updateReply.completeExceptionally(java.io.IOException("Disk unavailable"))
        runCurrent()
        assertEquals(SaveResult.UPDATE_FAILED, vm.saveResult)
        assertEquals(73L, vm.editingId)
        assertEquals("Roti gandum", vm.formState.namaMakanan)
        assertFalse(vm.isSaving)
    }

    @Test fun cancelEditAndBeginCreateCannotAccidentallyOverwriteRecord() = runTest {
        val vm = model()
        val existing = AllergyRecord(73, "09 Des 2026", "08:00", "Roti", "Kulit", "08:30")
        vm.beginEdit(existing)
        vm.cancelEdit()
        assertNull(vm.editingId)
        assertEquals(AllergyFormState(), vm.formState)
        vm.beginEdit(existing)
        vm.beginCreate()
        assertNull(vm.editingId)
        assertEquals(AllergyFormState(), vm.formState)
    }

    @Test fun deleteNeedsOneAffectedRowAndIgnoresRepeatedTapWhilePending() = runTest {
        val vm = model()
        vm.delete(73)
        runCurrent()
        vm.delete(73)
        runCurrent()
        assertEquals(1, dao.deleteCalls)
        assertEquals(73L, dao.deletedId)
        dao.deleteReply.complete(1)
        runCurrent()
        assertEquals(SaveResult.DELETED, vm.saveResult)
        assertFalse(vm.isSaving)
    }

    @Test fun missingDeleteDoesNotReportSuccess() = runTest {
        val vm = model()
        vm.delete(999)
        runCurrent()
        dao.deleteReply.complete(0)
        runCurrent()
        assertEquals(SaveResult.NOT_FOUND, vm.saveResult)
    }

    @Test fun deleteDatabaseFailureDoesNotReportSuccess() = runTest {
        val vm = model()
        vm.delete(73)
        runCurrent()
        dao.deleteReply.completeExceptionally(java.io.IOException("Disk unavailable"))
        runCurrent()
        assertEquals(SaveResult.DELETE_FAILED, vm.saveResult)
        assertFalse(vm.isSaving)
    }

    private class DelayedDao : AllergyRecordDao {
        var calls = 0
        val reply = CompletableDeferred<Long>()
        var updateCalls = 0
        var updated: AllergyRecordEntity? = null
        var expectedMutationId: String? = null
        val updateReply = CompletableDeferred<Int>()
        var deleteCalls = 0
        var deletedId: Long? = null
        val deleteReply = CompletableDeferred<Int>()
        override fun observeAll() = flowOf(emptyList<AllergyRecordEntity>())
        override suspend fun pending() = emptyList<AllergyRecordEntity>()
        override fun observePendingCount() = flowOf(0)
        override suspend fun findById(id: Long): AllergyRecordEntity? = error("Unused by this ViewModel fake")
        override suspend fun findByCloudId(cloudId: String): AllergyRecordEntity? = error("Unused by this ViewModel fake")
        override suspend fun writeEntity(record: AllergyRecordEntity): Int = error("Unused by this ViewModel fake")
        override suspend fun insert(record: AllergyRecordEntity): Long { calls++; return reply.await() }
        override suspend fun update(record: AllergyRecordEntity): Int { updateCalls++; updated = record; return updateReply.await() }
        override suspend fun updateFromDraft(record: AllergyRecordEntity, expectedMutationId: String): Int {
            this.expectedMutationId = expectedMutationId
            return update(record)
        }
        override suspend fun deleteById(id: Long): Int { deleteCalls++; deletedId = id; return deleteReply.await() }
    }
}
