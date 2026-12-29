package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.database.ApartmentDao
import com.example.data.database.ApartmentEntity
import com.example.data.database.AppDatabase
import com.example.data.database.DoorStatusHistoryDao
import com.example.data.database.DoorStatusHistoryEntity
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class ConnectionState {
    ONLINE,
    OFFLINE,
    RECONNECTING
}

data class SyncLog(
    val timestamp: Long = System.currentTimeMillis(),
    val message: String,
    val isError: Boolean = false
)

class GateMateRepository(
    private val apartmentDao: ApartmentDao,
    private val externalScope: CoroutineScope,
    private val context: Context? = null
) {
    val appPreferences: AppPreferences? by lazy {
        context?.let { AppPreferences.getInstance(it) }
    }

    val doorStatusHistoryDao: DoorStatusHistoryDao? by lazy {
        context?.let { AppDatabase.getDatabase(it).doorStatusHistoryDao() }
    }

    val latestDoorHistoryFlow: Flow<List<DoorStatusHistoryEntity>> by lazy {
        doorStatusHistoryDao?.getLatestHistoryFlow() ?: kotlinx.coroutines.flow.flowOf(emptyList())
    }

    val currentDoorStatusFlow: Flow<DoorStatusHistoryEntity?> by lazy {
        doorStatusHistoryDao?.getCurrentStatusFlow() ?: kotlinx.coroutines.flow.flowOf(null)
    }

    suspend fun updateDoorStatus(status: String, updatedBy: String, userRole: String) = withContext(Dispatchers.IO) {
        try {
            val record = DoorStatusHistoryEntity(
                status = status,
                updatedBy = updatedBy,
                userRole = userRole,
                timestamp = System.currentTimeMillis()
            )
            doorStatusHistoryDao?.insertRecord(record)
            addLog("Gate status updated to $status by $updatedBy ($userRole)")
        } catch (e: Throwable) {
            addLog("Error updating door status in local cache: ${e.localizedMessage}", isError = true)
        }
    }

    suspend fun clearDoorHistory() = withContext(Dispatchers.IO) {
        try {
            doorStatusHistoryDao?.clearAll()
            addLog("Gate status history log cleared by administrator.")
        } catch (e: Throwable) {
            addLog("Error clearing door history: ${e.localizedMessage}", isError = true)
        }
    }

    suspend fun getUnsyncedApartmentsDirect(): List<ApartmentEntity> {
        return apartmentDao.getUnsyncedApartments()
    }

    suspend fun markSyncedDirect(id: String) {
        val apt = apartmentDao.getApartmentById(id)
        if (apt != null) {
            apartmentDao.insertApartment(apt.copy(isSynced = true))
        }
    }

    suspend fun insertDefaultApartmentsDirect(entities: List<ApartmentEntity>) {
        apartmentDao.insertApartments(entities)
    }

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        addLog("Unexpected error: ${throwable.localizedMessage ?: "Unknown Error"}", isError = true)
    }

    private val safeScope = CoroutineScope(
        externalScope.coroutineContext + SupervisorJob() + exceptionHandler
    )

    private val _connectionState = MutableStateFlow(ConnectionState.ONLINE)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _syncLogs = MutableStateFlow<List<SyncLog>>(emptyList())
    val syncLogs: StateFlow<List<SyncLog>> = _syncLogs.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    val apartmentsFlow: Flow<List<ApartmentEntity>> = apartmentDao.getAllApartmentsFlow()

    private var isManualOffline = false

    companion object {
        @Volatile
        private var INSTANCE: GateMateRepository? = null

        fun getInstance(context: Context, apartmentDao: ApartmentDao): GateMateRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: run {
                    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
                    val instance = GateMateRepository(apartmentDao, appScope, context.applicationContext)
                    INSTANCE = instance
                    instance
                }
            }
        }

        val DEFAULT_APARTMENTS = listOf(
            "Ground Floor 2BHK",
            "1st Floor 1RK",
            "2nd Floor 2BHK",
            "2nd Floor 1RK",
            "3rd Floor 1RK"
        )
    }

    private fun isInternetAvailable(): Boolean {
        if (context == null) return true // default to true in JUnit/Robolectric tests
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            if (cm != null) {
                val activeNetwork = cm.activeNetwork
                if (activeNetwork != null) {
                    val capabilities = cm.getNetworkCapabilities(activeNetwork)
                    if (capabilities != null) {
                        val hasInternetCap = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                        val hasValidTransport = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ||
                                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
                        if (hasInternetCap && hasValidTransport) {
                            return true
                        }
                    }
                }
                @Suppress("DEPRECATION")
                val activeInfo = cm.activeNetworkInfo
                if (activeInfo != null && activeInfo.isConnected) {
                    return true
                }
                false
            } else {
                true
            }
        } catch (e: Throwable) {
            true // fallback to true to prevent blocking core flow
        }
    }

    init {
        // Initialize default apartments if empty or migrate legacy entries
        safeScope.launch(Dispatchers.IO) {
            try {
                var existing = apartmentDao.getAllApartments()
                val legacyApt = existing.find { it.name == "1st Floor 2BHK" || it.id == "1st_floor_2bhk" }
                if (legacyApt != null) {
                    apartmentDao.deleteApartmentById(legacyApt.id)
                    val updatedApt = legacyApt.copy(
                        id = "2nd_floor_2bhk",
                        name = "2nd Floor 2BHK"
                    )
                    apartmentDao.insertApartments(listOf(updatedApt))
                    existing = apartmentDao.getAllApartments()
                }

                if (existing.isEmpty()) {
                    addLog("Database initialized: Populating default apartments.")
                    val defaultEntities = DEFAULT_APARTMENTS.map { name ->
                        ApartmentEntity(
                            id = name.replace(" ", "_").lowercase(),
                            name = name,
                            tenantPassword = "0000",
                            status = "No Update",
                            lastUpdated = System.currentTimeMillis(),
                            isSynced = true,
                            enabled = true
                        )
                    }
                    apartmentDao.insertApartments(defaultEntities)
                    addLog("5 default apartments successfully seeded.")
                } else {
                    addLog("Database loaded: ${existing.size} apartments ready.")
                }
            } catch (e: Throwable) {
                addLog("Database initialization error: ${e.localizedMessage}", isError = true)
            }
        }
    }

    private var isSyncStarted = false

    fun startSyncing() {
        if (isSyncStarted) return
        isSyncStarted = true
        // Periodic background polling task to auto-pull remote updates from Firebase Realtime DB
        safeScope.launch(Dispatchers.IO) {
            while (true) {
                val hasInternet = isInternetAvailable()
                val currentMode = _connectionState.value

                if (hasInternet && !isManualOffline) {
                    try {
                        // Test actual Firebase reachability by performing the sync pull
                        pullLatestFromFirebase()

                        if (currentMode == ConnectionState.OFFLINE) {
                            addLog("Firebase connection restored! Transitioning to Online.")
                            try {
                                triggerReconciliation()
                            } catch (e: Throwable) {
                                addLog("Error during auto-reconciliation: ${e.localizedMessage}", isError = true)
                            }
                        } else if (currentMode != ConnectionState.ONLINE && currentMode != ConnectionState.RECONNECTING) {
                            _connectionState.value = ConnectionState.ONLINE
                        }
                    } catch (e: Throwable) {
                        // If Firebase fails with actual network or server issues
                        if (currentMode != ConnectionState.OFFLINE) {
                            addLog("Firebase connection failed or host unreachable. Switching to Offline Cache Mode.", isError = true)
                            _connectionState.value = ConnectionState.OFFLINE
                        }
                    }
                } else {
                    if (currentMode != ConnectionState.OFFLINE) {
                        addLog("No internet connection or manual offline toggled. Switching to Offline Cache Mode.", isError = true)
                        _connectionState.value = ConnectionState.OFFLINE
                    }
                }
                delay(3000) // Poll every 3 seconds for responsiveness without spamming
            }
        }
    }

    private suspend fun pullLatestFromFirebase() = withContext(Dispatchers.IO) {
        val remoteMap = RetrofitClient.firebaseApi.getGateMateApartments()
        val localList = apartmentDao.getAllApartments()
        val localMap = localList.associateBy { it.id }

        if (remoteMap != null) {
            for ((remoteId, remoteApt) in remoteMap) {
                val nameValue = remoteApt.name ?: continue // Skip entries without a valid name
                val passwordValue = remoteApt.tenantPassword ?: "0000"
                val statusValue = remoteApt.status ?: "No Update"
                val timestampValue = remoteApt.timestamp ?: System.currentTimeMillis()
                val enabledValue = remoteApt.enabled ?: true

                val local = localMap[remoteId]
                if (local == null) {
                    apartmentDao.insertApartment(
                        ApartmentEntity(
                            id = remoteId,
                            name = nameValue,
                            tenantPassword = passwordValue,
                            status = statusValue,
                            lastUpdated = timestampValue,
                            isSynced = true,
                            enabled = enabledValue
                        )
                    )
                } else {
                    if (local.isSynced) {
                        if (local.status != statusValue || 
                            local.tenantPassword != passwordValue || 
                            local.name != nameValue ||
                            local.enabled != enabledValue) {
                            
                            apartmentDao.insertApartment(
                                ApartmentEntity(
                                    id = remoteId,
                                    name = nameValue,
                                    tenantPassword = passwordValue,
                                    status = statusValue,
                                    lastUpdated = timestampValue,
                                    isSynced = true,
                                    enabled = enabledValue
                                )
                            )
                        }
                    }
                }
            }

            val remoteIds = remoteMap.keys
            for (localApt in localList) {
                if (localApt.isSynced && !remoteIds.contains(localApt.id)) {
                    apartmentDao.deleteApartmentById(localApt.id)
                }
            }
        }
    }

    fun addLog(message: String, isError: Boolean = false) {
        val newLog = SyncLog(message = message, isError = isError)
        _syncLogs.value = (listOf(newLog) + _syncLogs.value).take(50)
    }

    fun setConnectionState(state: ConnectionState) {
        val oldState = _connectionState.value
        if (oldState == state) return

        if (state == ConnectionState.OFFLINE) {
            isManualOffline = true
        } else if (state == ConnectionState.ONLINE) {
            isManualOffline = false
        }

        _connectionState.value = state
        addLog("Network status changed to: $state")

        if (oldState == ConnectionState.OFFLINE && state == ConnectionState.ONLINE) {
            safeScope.launch {
                triggerReconciliation()
            }
        }
    }

    private suspend fun triggerReconciliation() = withContext(Dispatchers.IO) {
        _connectionState.value = ConnectionState.RECONNECTING
        addLog("Auto-reconnect triggered. Reconciling offline local data changes with Cloud server...")
        _isSyncing.value = true

        try {
            val unsynced = apartmentDao.getUnsyncedApartments()

            if (unsynced.isEmpty()) {
                addLog("Reconciliation completed: All local states are already in sync.")
            } else {
                addLog("Reconciliation: Found ${unsynced.size} unsynced updates in outbox queue.")
                for (apt in unsynced) {
                    addLog("Pushing update: ${apt.name} -> '${apt.status}' to Firebase...")
                    
                    val response = RetrofitClient.firebaseApi.updateApartment(
                        apartmentId = apt.id,
                        apartment = FirebaseApartment(
                            name = apt.name,
                            tenantPassword = apt.tenantPassword,
                            status = apt.status,
                            timestamp = apt.lastUpdated,
                            enabled = apt.enabled
                        )
                    )
                    
                    apartmentDao.insertApartment(
                        ApartmentEntity(
                            id = apt.id,
                            name = response.name ?: apt.name,
                            tenantPassword = response.tenantPassword ?: apt.tenantPassword,
                            status = response.status ?: apt.status,
                            lastUpdated = response.timestamp ?: apt.lastUpdated,
                            isSynced = true,
                            enabled = response.enabled ?: apt.enabled
                        )
                    )
                    addLog("Cloud synced successfully for ${apt.name}.")
                }
                addLog("Outbox queue successfully fully flushed!")
            }
            _connectionState.value = ConnectionState.ONLINE
        } catch (e: Throwable) {
            addLog("Outbox sync failed: ${e.localizedMessage}. Saved to local outbox, will retry later.", isError = true)
            _connectionState.value = ConnectionState.OFFLINE
        } finally {
            _isSyncing.value = false
        }
    }

    suspend fun updateApartmentStatus(name: String, status: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val apt = apartmentDao.getApartmentByName(name) ?: apartmentDao.getApartmentById(name)
                if (apt == null) {
                    addLog("Update status failed: Apartment '$name' not found.", isError = true)
                    return@withContext false
                }

                val hasInternet = isInternetAvailable()
                val isOnline = hasInternet && _connectionState.value != ConnectionState.OFFLINE
                addLog("Updating ${apt.name} status locally to '$status' (${if (isOnline) "Direct Online" else "Offline Queue"}).")
                
                val lastUpdated = System.currentTimeMillis()
                apartmentDao.updateApartmentStatus(
                    id = apt.id,
                    status = status,
                    lastUpdated = lastUpdated,
                    isSynced = isOnline
                )

                if (isOnline) {
                    _isSyncing.value = true
                    try {
                        RetrofitClient.firebaseApi.updateApartmentStatus(
                            apartmentId = apt.id,
                            status = status
                        )
                        addLog("Cloud confirmation received: Realtime Database updated for ${apt.name} -> $status.")
                        _connectionState.value = ConnectionState.ONLINE
                    } catch (e: Throwable) {
                        addLog("Network send failed! Reverting to local outbox cache for ${apt.name}. Error: ${e.localizedMessage}", isError = true)
                        apartmentDao.updateApartmentStatus(
                            id = apt.id,
                            status = status,
                            lastUpdated = lastUpdated,
                            isSynced = false
                        )
                        _connectionState.value = ConnectionState.OFFLINE
                    } finally {
                        _isSyncing.value = false
                    }
                } else {
                    addLog("Network Offline: Saved status locally in SQLite Queue.")
                    _connectionState.value = ConnectionState.OFFLINE
                }
                true
            } catch (e: Throwable) {
                addLog("Status update error: ${e.localizedMessage}", isError = true)
                _isSyncing.value = false
                false
            }
        }
    }

    suspend fun addApartment(name: String, password: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val id = java.util.UUID.randomUUID().toString()
                val hasInternet = isInternetAvailable()
                val isOnline = hasInternet && _connectionState.value != ConnectionState.OFFLINE
                
                val apartment = ApartmentEntity(
                    id = id,
                    name = name,
                    tenantPassword = password,
                    status = "No Update",
                    lastUpdated = System.currentTimeMillis(),
                    isSynced = isOnline,
                    enabled = true
                )
                
                apartmentDao.insertApartment(apartment)
                addLog("Created apartment '${name}' locally (${if (isOnline) "Direct Online" else "Offline Queue"}).")

                if (isOnline) {
                    _isSyncing.value = true
                    try {
                        RetrofitClient.firebaseApi.updateApartment(
                            apartmentId = id,
                            apartment = FirebaseApartment(
                                name = name,
                                tenantPassword = password,
                                status = "No Update",
                                timestamp = apartment.lastUpdated,
                                enabled = true
                            )
                        )
                        addLog("Cloud confirmation received: Apartment '${name}' added to Remote Database.")
                    } catch (e: Throwable) {
                        addLog("Network send failed! Queuing apartment '${name}' offline. Error: ${e.localizedMessage}", isError = true)
                        apartmentDao.insertApartment(apartment.copy(isSynced = false))
                        _connectionState.value = ConnectionState.OFFLINE
                    } finally {
                        _isSyncing.value = false
                    }
                }
                true
            } catch (e: Throwable) {
                addLog("Error adding apartment: ${e.localizedMessage}", isError = true)
                false
            }
        }
    }

    suspend fun editApartmentName(id: String, newName: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val apt = apartmentDao.getApartmentById(id) ?: return@withContext false
                val hasInternet = isInternetAvailable()
                val isOnline = hasInternet && _connectionState.value != ConnectionState.OFFLINE
                
                val lastUpdated = System.currentTimeMillis()
                apartmentDao.updateApartmentName(id, newName, lastUpdated, isOnline)
                addLog("Renamed apartment '${apt.name}' to '${newName}' locally (${if (isOnline) "Direct Online" else "Offline Queue"}).")

                if (isOnline) {
                    _isSyncing.value = true
                    try {
                        RetrofitClient.firebaseApi.updateApartmentName(id, newName)
                        addLog("Cloud confirmation received: Renamed apartment on Remote Database.")
                    } catch (e: Throwable) {
                        addLog("Network send failed! Saved rename offline. Error: ${e.localizedMessage}", isError = true)
                        apartmentDao.updateApartmentName(id, newName, lastUpdated, false)
                        _connectionState.value = ConnectionState.OFFLINE
                    } finally {
                        _isSyncing.value = false
                    }
                }
                true
            } catch (e: Throwable) {
                addLog("Error renaming apartment: ${e.localizedMessage}", isError = true)
                false
            }
        }
    }

    suspend fun changeTenantPassword(id: String, newPassword: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val apt = apartmentDao.getApartmentById(id) ?: return@withContext false
                val hasInternet = isInternetAvailable()
                val isOnline = hasInternet && _connectionState.value != ConnectionState.OFFLINE
                
                val lastUpdated = System.currentTimeMillis()
                apartmentDao.updateApartmentPassword(id, newPassword, lastUpdated, isOnline)
                addLog("Changed password for '${apt.name}' locally (${if (isOnline) "Direct Online" else "Offline Queue"}).")

                if (isOnline) {
                    _isSyncing.value = true
                    try {
                        RetrofitClient.firebaseApi.updateApartmentPassword(id, newPassword)
                        addLog("Cloud confirmation received: Password updated on Remote Database for '${apt.name}'.")
                    } catch (e: Throwable) {
                        addLog("Network send failed! Saved new password offline. Error: ${e.localizedMessage}", isError = true)
                        apartmentDao.updateApartmentPassword(id, newPassword, lastUpdated, false)
                        _connectionState.value = ConnectionState.OFFLINE
                    } finally {
                        _isSyncing.value = false
                    }
                }
                true
            } catch (e: Throwable) {
                addLog("Error changing password: ${e.localizedMessage}", isError = true)
                false
            }
        }
    }

    suspend fun deleteApartment(id: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val apt = apartmentDao.getApartmentById(id) ?: return@withContext false
                val hasInternet = isInternetAvailable()
                val isOnline = hasInternet && _connectionState.value != ConnectionState.OFFLINE
                
                apartmentDao.deleteApartmentById(id)
                addLog("Deleted apartment '${apt.name}' locally.")

                if (isOnline) {
                    _isSyncing.value = true
                    try {
                        RetrofitClient.firebaseApi.deleteApartment(id)
                        addLog("Cloud confirmation received: Deleted apartment '${apt.name}' from Remote Database.")
                    } catch (e: Throwable) {
                        addLog("Network send failed! Saved deletion state offline. Error: ${e.localizedMessage}", isError = true)
                        _connectionState.value = ConnectionState.OFFLINE
                    } finally {
                        _isSyncing.value = false
                    }
                }
                true
            } catch (e: Throwable) {
                addLog("Error deleting apartment: ${e.localizedMessage}", isError = true)
                false
            }
        }
    }

    suspend fun retryManualSync(): Boolean {
        if (_connectionState.value == ConnectionState.OFFLINE) {
            addLog("Manual Sync: Cannot sync while simulated network is Offline.", isError = true)
            return false
        }
        triggerReconciliation()
        return true
    }

    fun clearLog() {
        _syncLogs.value = emptyList()
    }
}
