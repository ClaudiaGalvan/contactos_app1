package com.example.contactos_app1.viewmodel

import com.example.contactos_app1.data.sync.SyncQueueEntity
import com.example.contactos_app1.data.sync.SyncStatus
import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.contactos_app1.data.AppDatabase
import com.example.contactos_app1.data.Contact
import com.example.contactos_app1.data.remote.RetrofitInstance
import com.example.contactos_app1.data.remote.UserDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.contactos_app1.worker.SyncWorker
class ContactViewModel(application: Application) :
    AndroidViewModel(application) {


    private val dao = AppDatabase.getDatabase(application).contactDao()

    private val syncDao =
        AppDatabase.getDatabase(application)
            .syncQueueDao()
    val contacts = dao.getAllContacts()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    init {
        syncUsersFromApi()
    }

    fun getContactById(id: Int): Flow<Contact?> {
        return dao.getContactById(id)
    }

    fun syncUsersFromApi() {

        viewModelScope.launch {

            try {

                val response = RetrofitInstance.api.getUsers()

                if (response.isSuccessful) {

                    val users = response.body()?.data ?: emptyList()


                    users.forEach { user ->

                        val localContact =
                            dao.getContactByIdSync(
                                user.id ?: 0
                            )

                        dao.insert(
                            Contact(
                                id = user.id ?: 0,
                                name = user.name,
                                phone = user.phone ?: "",
                                email = user.email ?: "",
                                imageUri = localContact?.imageUri,
                                bannerUri = localContact?.bannerUri,
                                isFavorite = localContact?.isFavorite ?: false
                            )
                        )
                    }

                    Log.d(
                        "GET_USERS",
                        "Usuarios sincronizados: ${users.size}"
                    )
                }

            } catch (e: Exception) {

                Log.e(
                    "GET_USERS",
                    "ERROR",
                    e
                )

            }
        }
    }
    private fun runSyncWorker() {
        Log.d(
            "WORK_TEST",
            "runSyncWorker ejecutado"
        )
        val request =
            OneTimeWorkRequestBuilder<SyncWorker>()
                .build()

        WorkManager
            .getInstance(getApplication())
            .enqueue(request)
    }
    fun insert(contact: Contact) {

        viewModelScope.launch {

            try {

                dao.insert(contact)

                syncDao.insert(
                    SyncQueueEntity(
                        contactLocalId = contact.id,
                        action = SyncStatus.CREATE,
                        status = SyncStatus.PENDING
                    )
                )

                runSyncWorker()

                Log.d(
                    "POST_TEST",
                    "PHONE = ${contact.phone}"
                )

                val dto = UserDto(
                    name = contact.name,
                    email = if (contact.email.isBlank())
                        "temp${System.currentTimeMillis()}@gmail.com"
                    else
                        contact.email,
                    phone = contact.phone
                        .replace("+52", "")
                        .replace(" ", "")
                        .trim()
                )

                Log.d(
                    "POST_TEST",
                    "ENVIANDO = $dto"
                )

                val response =
                    RetrofitInstance.api.createUser(dto)

                Log.d(
                    "POST_TEST",
                    "CODE = ${response.code()}"
                )

                Log.d(
                    "POST_TEST",
                    "SUCCESS = ${response.isSuccessful}"
                )

                val raw =
                    response.errorBody()?.string()
                        ?: response.body()?.string()

                Log.d(
                    "POST_TEST",
                    "RAW = $raw"
                )

            } catch (e: Exception) {

                Log.e(
                    "POST_TEST",
                    "ERROR",
                    e
                )

            }
        }
    }

    fun update(contact: Contact) {

        viewModelScope.launch {

            try {

                dao.update(contact)

                syncDao.insert(
                    SyncQueueEntity(
                        contactLocalId = contact.id,
                        action = SyncStatus.UPDATE,
                        status = SyncStatus.PENDING
                    )
                )

                runSyncWorker()

                val dto = UserDto(
                    id = contact.id,
                    name = contact.name,
                    email = if (contact.email.isBlank())
                        "temp${System.currentTimeMillis()}@gmail.com"
                    else
                        contact.email,
                    phone = contact.phone
                        .replace("+52", "")
                        .replace(" ", "")
                        .trim()
                )

                val response =
                    RetrofitInstance.api.updateUser(
                        contact.id,
                        dto
                    )

                Log.d(
                    "UPDATE_TEST",
                    "CODE = ${response.code()}"
                )

            } catch (e: Exception) {

                Log.e(
                    "UPDATE_TEST",
                    "ERROR",
                    e
                )

            }
        }
    }
    fun delete(contact: Contact) {

        viewModelScope.launch {

            try {

                dao.delete(contact)

                syncDao.insert(
                    SyncQueueEntity(
                        contactLocalId = contact.id,
                        action = SyncStatus.DELETE,
                        status = SyncStatus.PENDING
                    )
                )

                runSyncWorker()

                val response =
                    RetrofitInstance.api.deleteUser(
                        contact.id
                    )

                Log.d(
                    "DELETE_TEST",
                    "CODE = ${response.code()}"
                )

            } catch (e: Exception) {

                Log.e(
                    "DELETE_TEST",
                    "ERROR",
                    e
                )

            }
        }
    }

    fun deleteAll() {

        viewModelScope.launch {
            dao.deleteAll()
        }

    }


}
