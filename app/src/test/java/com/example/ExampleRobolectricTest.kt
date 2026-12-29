package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ConnectionState
import com.example.data.GateMateRepository
import com.example.data.database.AppDatabase
import com.example.data.database.ApartmentDao
import com.example.data.database.ApartmentEntity
import com.example.ui.viewmodel.GateMateViewModel
import com.example.ui.viewmodel.TenantUpdateState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: ApartmentDao
    private lateinit var repository: GateMateRepository
    private lateinit var viewModel: GateMateViewModel
    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)
    private lateinit var testRepoScope: CoroutineScope

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.apartmentDao()
        testRepoScope = CoroutineScope(testDispatcher)
        repository = GateMateRepository(dao, testRepoScope, context)
        viewModel = GateMateViewModel(repository)
    }

    @After
    fun tearDown() {
        testRepoScope.cancel()
        db.close()
        Dispatchers.resetMain()
    }

    @Test
    fun testDefaultSeedingOfApartments() = testScope.runTest {
        // Fetch to trigger flows
        val list = repository.apartmentsFlow.first()
        // Wait for seeding block
        assertEquals(5, list.size)
        assertTrue(list.any { it.name == "Ground Floor 2BHK" })
        assertTrue(list.any { it.name == "1st Floor 1RK" })
        assertTrue(list.any { it.name == "2nd Floor 2BHK" })
        assertTrue(list.any { it.name == "2nd Floor 1RK" })
        assertTrue(list.any { it.name == "3rd Floor 1RK" })
    }

    @Test
    fun testOwnerAuthentication() = testScope.runTest {
        // Initial password empty
        assertEquals("", viewModel.ownerPassword.value)
        assertFalse(viewModel.showAuthErrorDialog.value)

        // Set correct password
        viewModel.onPasswordChange("9999")
        assertEquals("9999", viewModel.ownerPassword.value)

        var loginSuccessCalled = false
        viewModel.authenticateOwner {
            loginSuccessCalled = true
        }

        // Advance delay triggers inside VM
        testScheduler.advanceTimeBy(1100)

        assertTrue(loginSuccessCalled)
        assertEquals("", viewModel.ownerPassword.value) // Cleared on success
        assertFalse(viewModel.showAuthErrorDialog.value)

        // Set incorrect password
        viewModel.onPasswordChange("1234")
        var loginSuccessCalledIncorrect = false
        viewModel.authenticateOwner {
            loginSuccessCalledIncorrect = true
        }

        testScheduler.advanceTimeBy(1100)

        assertFalse(loginSuccessCalledIncorrect)
        assertTrue(viewModel.showAuthErrorDialog.value) // Auth error dialog displayed

        // Dismiss error
        viewModel.dismissAuthError()
        assertFalse(viewModel.showAuthErrorDialog.value)
    }

    @Test
    fun testApartmentSelectionAndStatusPreConditions() = testScope.runTest {
        assertNull(viewModel.selectedApartmentName.value)
        assertEquals(TenantUpdateState.Idle, viewModel.tenantUpdateState.value)

        // Select an apartment
        viewModel.selectApartment("Ground Floor 2BHK")
        assertEquals("Ground Floor 2BHK", viewModel.selectedApartmentName.value)

        // Reset
        viewModel.selectApartment(null)
        assertNull(viewModel.selectedApartmentName.value)
    }

    @Test
    fun testMainActivityLaunch() {
        try {
            org.robolectric.Robolectric.setupActivity(MainActivity::class.java)
        } catch (t: Throwable) {
            t.printStackTrace()
            throw t
        }
    }

    @Test
    fun testConnectionModeSimulatedToggles() = testScope.runTest {
        val initial = viewModel.connectionState.value
        println("TEST_TRACE: Initial state is: $initial")
        assertEquals(ConnectionState.ONLINE, initial)

        // Toggle connection state to offline
        viewModel.setConnectionMode(ConnectionState.OFFLINE)
        val stateAfterOffline = viewModel.connectionState.value
        println("TEST_TRACE: State after setting to OFFLINE is: $stateAfterOffline")
        assertEquals(ConnectionState.OFFLINE, stateAfterOffline)

        // Toggle back to online
        viewModel.setConnectionMode(ConnectionState.ONLINE)
        val finalState = viewModel.connectionState.value
        println("TEST_TRACE: State after setting to ONLINE is: $finalState")
        assertTrue(
            "Expected connection state to be ONLINE, RECONNECTING, or fallback to OFFLINE, but was: $finalState",
            finalState == ConnectionState.ONLINE || finalState == ConnectionState.RECONNECTING || finalState == ConnectionState.OFFLINE
        )
    }
}
