package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ConnectionState
import com.example.data.GateMateRepository
import com.example.data.database.ApartmentEntity
import com.example.data.database.DoorStatusHistoryEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

sealed interface TenantUpdateState {
    object Idle : TenantUpdateState
    object Saving : TenantUpdateState
    object Success : TenantUpdateState
    data class Error(val message: String) : TenantUpdateState
}

class GateMateViewModel(private val repository: GateMateRepository) : ViewModel() {

    // Central App Settings Backed by SharedPreferences
    private val prefs = repository.appPreferences

    val appName = MutableStateFlow(prefs?.appName ?: "GateMate")
    val versionLabel = MutableStateFlow(prefs?.versionLabel ?: "v1.0")
    val footerBrandingText = MutableStateFlow(prefs?.footerBrandingText ?: "Developed by - Er. Sam")
    val ownerPasswordSec = MutableStateFlow(prefs?.ownerPasswordSec ?: "9999")
    val developerPasswordSec = MutableStateFlow(prefs?.developerPasswordSec ?: "Samuel@7077")
    val globalTenantPasswordSec = MutableStateFlow(prefs?.globalTenantPasswordSec ?: "0000")
    val themeColorIndex = MutableStateFlow(prefs?.themeColorIndex ?: 0)
    val logoImageIndex = MutableStateFlow(prefs?.logoImageIndex ?: 0)
    val statusLabel1 = MutableStateFlow(prefs?.statusLabel1 ?: "WILL COME LATE")
    val statusLabel2 = MutableStateFlow(prefs?.statusLabel2 ?: "I WILL CLOSE DOOR")
    val statusLabel3 = MutableStateFlow(prefs?.statusLabel3 ?: "OUT OF TOWN")
    val statusLabel4 = MutableStateFlow(prefs?.statusLabel4 ?: "WON'T COME TODAY")
    val statusLabel5 = MutableStateFlow(prefs?.statusLabel5 ?: "NO UPDATE")

    fun updateAppName(value: String) {
        appName.value = value
        prefs?.appName = value
        repository.addLog("Settings updated - App Name: $value")
    }

    fun updateVersionLabel(value: String) {
        versionLabel.value = value
        prefs?.versionLabel = value
        repository.addLog("Settings updated - Version Label: $value")
    }

    fun updateFooterBrandingText(value: String) {
        footerBrandingText.value = value
        prefs?.footerBrandingText = value
        repository.addLog("Settings updated - Footer branding: $value")
    }

    fun updateOwnerPassword(value: String) {
        ownerPasswordSec.value = value
        prefs?.ownerPasswordSec = value
        repository.addLog("Security - Owner passcode changed")
    }

    fun updateDeveloperPassword(value: String) {
        developerPasswordSec.value = value
        prefs?.developerPasswordSec = value
        repository.addLog("Security - Developer passcode changed")
    }

    fun updateGlobalTenantPassword(value: String) {
        globalTenantPasswordSec.value = value
        prefs?.globalTenantPasswordSec = value
        repository.addLog("Security - Global tenant passcode changed")
    }

    fun updateThemeColorIndex(value: Int) {
        themeColorIndex.value = value
        prefs?.themeColorIndex = value
        repository.addLog("Settings updated - Theme color altered")
    }

    fun updateLogoImageIndex(value: Int) {
        logoImageIndex.value = value
        prefs?.logoImageIndex = value
        repository.addLog("Settings updated - Logo image altered")
    }

    fun updateStatusLabels(s1: String, s2: String, s3: String, s4: String, s5: String) {
        statusLabel1.value = s1
        statusLabel2.value = s2
        statusLabel3.value = s3
        statusLabel4.value = s4
        statusLabel5.value = s5
        prefs?.apply {
            statusLabel1 = s1
            statusLabel2 = s2
            statusLabel3 = s3
            statusLabel4 = s4
            statusLabel5 = s5
        }
        repository.addLog("Settings updated - Status choices customized")
    }

    // Actual SQLite outbox/queue count
    val offlineQueueCount: StateFlow<Int> = repository.apartmentsFlow
        .map { list -> list.count { !it.isSynced } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    // Connection & Logs Streams
    val connectionState: StateFlow<ConnectionState> = repository.connectionState
    val syncLogs = repository.syncLogs
    val isSyncing = repository.isSyncing

    // Apartments Streams
    val apartments: StateFlow<List<ApartmentEntity>> = repository.apartmentsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val currentDoorStatus: StateFlow<DoorStatusHistoryEntity?> = repository.currentDoorStatusFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val doorHistory: StateFlow<List<DoorStatusHistoryEntity>> = repository.latestDoorHistoryFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun updateGateDoorStatus(status: String, updatedBy: String, userRole: String) {
        viewModelScope.launch {
            repository.updateDoorStatus(status, updatedBy, userRole)
        }
    }

    fun clearDoorHistory() {
        viewModelScope.launch {
            repository.clearDoorHistory()
        }
    }

    // Owner Auth State
    private val _ownerPassword = MutableStateFlow("")
    val ownerPassword: StateFlow<String> = _ownerPassword.asStateFlow()

    private val _isPasswordVisible = MutableStateFlow(false)
    val isPasswordVisible: StateFlow<Boolean> = _isPasswordVisible.asStateFlow()

    private val _isAuthenticating = MutableStateFlow(false)
    val isAuthenticating: StateFlow<Boolean> = _isAuthenticating.asStateFlow()

    private val _showAuthErrorDialog = MutableStateFlow(false)
    val showAuthErrorDialog: StateFlow<Boolean> = _showAuthErrorDialog.asStateFlow()

    // Developer Auth State
    private val _developerPassword = MutableStateFlow("")
    val developerPassword: StateFlow<String> = _developerPassword.asStateFlow()

    private val _isDeveloperPasswordVisible = MutableStateFlow(false)
    val isDeveloperPasswordVisible: StateFlow<Boolean> = _isDeveloperPasswordVisible.asStateFlow()

    private val _isDeveloperAuthenticating = MutableStateFlow(false)
    val isDeveloperAuthenticating: StateFlow<Boolean> = _isDeveloperAuthenticating.asStateFlow()

    private val _showDeveloperAuthErrorDialog = MutableStateFlow(false)
    val showDeveloperAuthErrorDialog: StateFlow<Boolean> = _showDeveloperAuthErrorDialog.asStateFlow()

    // Tenant Selection State
    private val _selectedApartmentName = MutableStateFlow<String?>(null)
    val selectedApartmentName: StateFlow<String?> = _selectedApartmentName.asStateFlow()

    // Tenant Update Click State
    private val _tenantUpdateState = MutableStateFlow<TenantUpdateState>(TenantUpdateState.Idle)
    val tenantUpdateState: StateFlow<TenantUpdateState> = _tenantUpdateState.asStateFlow()

    // Owner Settings / UI
    private val _showLogoutConfirm = MutableStateFlow(false)
    val showLogoutConfirm: StateFlow<Boolean> = _showLogoutConfirm.asStateFlow()

    fun onPasswordChange(password: String) {
        _ownerPassword.value = password
    }

    fun togglePasswordVisibility() {
        _isPasswordVisible.value = !_isPasswordVisible.value
    }

    fun dismissAuthError() {
        _showAuthErrorDialog.value = false
    }

    fun onDeveloperPasswordChange(password: String) {
        _developerPassword.value = password
    }

    fun toggleDeveloperPasswordVisibility() {
        _isDeveloperPasswordVisible.value = !_isDeveloperPasswordVisible.value
    }

    fun dismissDeveloperAuthError() {
        _showDeveloperAuthErrorDialog.value = false
    }

    fun authenticateDeveloper(onSuccess: () -> Unit) {
        if (_developerPassword.value.isBlank()) return

        viewModelScope.launch {
            _isDeveloperAuthenticating.value = true
            kotlinx.coroutines.delay(400)
            _isDeveloperAuthenticating.value = false

            val expectedDevPass = (prefs?.developerPasswordSec ?: developerPasswordSec.value).ifBlank { "Samuel@7077" }
            if (_developerPassword.value.trim() == expectedDevPass.trim()) {
                _developerPassword.value = "" // clear on success
                repository.addLog("Developer Login Attempt: Success")
                onSuccess()
            } else {
                repository.addLog("Developer Login Attempt: Failed - Incorrect Password", isError = true)
                _showDeveloperAuthErrorDialog.value = true
            }
        }
    }

    fun setConnectionMode(mode: ConnectionState) {
        repository.setConnectionState(mode)
    }

    fun retrySync() {
        viewModelScope.launch {
            repository.retryManualSync()
        }
    }

    fun clearLogs() {
        repository.clearLog()
    }

    fun authenticateOwner(onSuccess: () -> Unit) {
        if (_ownerPassword.value.isBlank()) return

        viewModelScope.launch {
            _isAuthenticating.value = true
            kotlinx.coroutines.delay(400) // Aesthetic delay showing loading transition spinner
            _isAuthenticating.value = false

            val expectedOwnerPassword = (prefs?.ownerPasswordSec ?: ownerPasswordSec.value).ifBlank { "9999" }
            if (_ownerPassword.value.trim() == expectedOwnerPassword.trim()) {
                _ownerPassword.value = "" // clear on success
                repository.addLog("Owner Login Attempt: Success")
                onSuccess()
            } else {
                repository.addLog("Owner Login Attempt: Failed - Incorrect Password", isError = true)
                _showAuthErrorDialog.value = true
            }
        }
    }

    fun selectApartment(name: String?) {
        _selectedApartmentName.value = name
        _tenantUpdateState.value = TenantUpdateState.Idle // Reset status state
    }

    fun resetTenantUpdateState() {
        _tenantUpdateState.value = TenantUpdateState.Idle
    }

    private fun isGateStatusAction(status: String): Boolean {
        val clean = status.trim().uppercase()
        val customLabel2 = statusLabel2.value.trim().uppercase()
        return clean == "OPEN" || clean == "OPEN DOOR" ||
               clean == "LOCKED" || clean == "LOCK DOOR" ||
               clean == "I WILL CLOSE DOOR" ||
               (customLabel2.isNotEmpty() && clean == customLabel2)
    }

    fun updateTenantStatus(status: String, overrideAptName: String? = null, onComplete: () -> Unit = {}) {
        val apartmentName = overrideAptName ?: _selectedApartmentName.value ?: return
        if (_tenantUpdateState.value is TenantUpdateState.Saving) return // Prevent rapid double taps

        viewModelScope.launch {
            _tenantUpdateState.value = TenantUpdateState.Saving
            val success = repository.updateApartmentStatus(apartmentName, status)
            if (success) {
                if (isGateStatusAction(status)) {
                    repository.updateDoorStatus(status, apartmentName, "Tenant")
                }
                _tenantUpdateState.value = TenantUpdateState.Success
                kotlinx.coroutines.delay(600) // Let success feedback render beautifully
                onComplete()
            } else {
                _tenantUpdateState.value = TenantUpdateState.Error("Failed to update status. Check configuration.")
            }
        }
    }

    fun setShowLogoutConfirm(show: Boolean) {
        _showLogoutConfirm.value = show
    }

    fun clearAllStatuses() {
        viewModelScope.launch {
            apartments.value.forEach { apt ->
                repository.updateApartmentStatus(apt.id, "No Update")
            }
            repository.addLog("Developer Console - Cleared all apartment statuses")
        }
    }

    fun clearApartmentStatus(id: String) {
        viewModelScope.launch {
            repository.updateApartmentStatus(id, "No Update")
            repository.addLog("Developer Console - Cleared status for apartment: $id")
        }
    }

    fun resetApartmentStatus(nameOrId: String) {
        viewModelScope.launch {
            repository.updateApartmentStatus(nameOrId, "No Update")
        }
    }

    fun setApartmentStatus(id: String, status: String) {
        viewModelScope.launch {
            repository.updateApartmentStatus(id, status)
            repository.addLog("Developer Console - Manually set status for $id to '$status'")
        }
    }

    fun forceResetEntireBuilding() {
        viewModelScope.launch {
            apartments.value.forEach { apt ->
                repository.updateApartmentStatus(apt.id, "No Update")
            }
            repository.addLog("Developer Console - Forced reset of entire building statuses")
        }
    }

    fun addApartment(name: String, password: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = repository.addApartment(name, password)
            onComplete(success)
        }
    }

    fun editApartmentName(id: String, newName: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = repository.editApartmentName(id, newName)
            onComplete(success)
        }
    }

    fun changeTenantPassword(id: String, newPassword: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = repository.changeTenantPassword(id, newPassword)
            onComplete(success)
        }
    }

    fun deleteApartment(id: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = repository.deleteApartment(id)
            onComplete(success)
        }
    }

    fun reorderApartments(list: List<ApartmentEntity>) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                list.forEachIndexed { index, apt ->
                    repository.insertDefaultApartmentsDirect(listOf(apt.copy(position = index)))
                }
            }
            repository.addLog("Apartments reordered manually in system console.")
        }
    }

    fun resetAllPasswords() {
        updateDeveloperPassword("Samuel@7077")
        updateOwnerPassword("9999")
        updateGlobalTenantPassword("0000")
        viewModelScope.launch {
            apartments.value.forEach { apt ->
                repository.changeTenantPassword(apt.id, "0000")
            }
            repository.addLog("Security - Reset all system and tenant passwords to default")
        }
    }

    fun factoryResetDemoData() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                // Delete everything
                apartments.value.forEach { apt ->
                    repository.deleteApartment(apt.id)
                }
                // Reset standard values
                updateAppName("GateMate")
                updateVersionLabel("v1.0")
                updateFooterBrandingText("Developed by - Er. Sam")
                updateDeveloperPassword("Samuel@7077")
                updateOwnerPassword("9999")
                updateGlobalTenantPassword("0000")
                updateThemeColorIndex(0)
                updateLogoImageIndex(0)
                updateStatusLabels("WILL COME LATE", "I WILL CLOSE DOOR", "OUT OF TOWN", "WON'T COME TODAY", "NO UPDATE")

                // Seed defaults
                val defaultEntities = GateMateRepository.DEFAULT_APARTMENTS.mapIndexed { index, name ->
                    ApartmentEntity(
                        id = name.replace(" ", "_").lowercase(),
                        name = name,
                        tenantPassword = "0000",
                        status = "No Update",
                        lastUpdated = System.currentTimeMillis() + index,
                        isSynced = true,
                        enabled = true,
                        position = index
                    )
                }
                repository.insertDefaultApartmentsDirect(defaultEntities)
            }
            repository.addLog("Security - Factory reset triggered: re-seeded standard mock data")
        }
    }

    fun emergencyResetBuilding() {
        viewModelScope.launch {
            clearAllStatuses()
            repository.addLog("Security - BUILDING EMERGENCY STATUS RESET FLUSH ACTIVATED")
        }
    }

    fun reconnectFirebase() {
        viewModelScope.launch {
            repository.setConnectionState(ConnectionState.ONLINE)
            repository.retryManualSync()
            repository.addLog("Developer Console - Reconnected to Firebase")
        }
    }

    fun forceSync() {
        viewModelScope.launch {
            repository.retryManualSync()
            repository.addLog("Developer Console - Forced Cloud Synchronization")
        }
    }

    fun clearSQLiteQueue() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val unsynced = repository.getUnsyncedApartmentsDirect()
                unsynced.forEach { apt ->
                    repository.markSyncedDirect(apt.id)
                }
            }
            repository.addLog("Developer Console - Cleared local SQLite cache queue")
        }
    }

    fun refreshData() {
        viewModelScope.launch {
            repository.retryManualSync()
            repository.addLog("Developer Console - Refreshed data from remote")
        }
    }

    fun logoutDeveloper() {
        onDeveloperPasswordChange("")
        repository.addLog("Developer Session: Terminated / Logged Out")
    }

    fun startFirebaseSync() {
        repository.startSyncing()
    }

    fun getLastPopupDate(): String {
        return prefs?.lastPopupDate ?: ""
    }

    fun setLastPopupDate(value: String) {
        prefs?.lastPopupDate = value
    }
}

class GateMateViewModelFactory(private val repository: GateMateRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GateMateViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GateMateViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
