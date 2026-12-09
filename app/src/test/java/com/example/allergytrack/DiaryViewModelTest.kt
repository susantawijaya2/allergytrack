package com.example.allergytrack

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.allergytrack.data.AllergyRecordDao
import com.example.allergytrack.data.AllergyRecordEntity
import com.example.allergytrack.model.AllergyFormState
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

    private class DelayedDao : AllergyRecordDao {
        var calls = 0
        val reply = CompletableDeferred<Long>()
        override fun observeAll() = flowOf(emptyList<AllergyRecordEntity>())
        override suspend fun insert(record: AllergyRecordEntity): Long { calls++; return reply.await() }
    }
}
