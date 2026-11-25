package com.example.finalproject.ui.screens.users

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.finalproject.data.model.CreateUserRequest
import com.example.finalproject.data.model.UpdateUserRequest
import com.example.finalproject.data.model.User
import com.example.finalproject.data.remote.ApiClient
import com.example.finalproject.data.repository.WearIqRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UserManagementUiState(
    val users: List<User> = emptyList(),
    val loading: Boolean = false,
    val saving: Boolean = false,
    val error: String? = null,
    val formError: String? = null,
    val query: String = "",
    val role: String? = null
)

sealed interface UserEvent {
    data class Message(val text: String, val isError: Boolean = false) : UserEvent
    data object Saved : UserEvent
}

@OptIn(FlowPreview::class)
class UserManagementViewModel(
    private val repository: WearIqRepository
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val role = MutableStateFlow<String?>(null)

    private val _state = MutableStateFlow(UserManagementUiState())
    val state = _state.asStateFlow()

    private val _uiEvent = Channel<UserEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        combine(
            query.debounce(300L),
            role
        ) { q, r -> q to r }
            .onEach { (q, r) -> load(q, r) }
            .launchIn(viewModelScope)
    }

    fun setQuery(value: String) {
        query.value = value
        _state.update { it.copy(query = value) }
    }

    fun setRole(value: String?) {
        role.value = value
        _state.update { it.copy(role = value) }
    }

    fun clearFormError() {
        _state.update { it.copy(formError = null) }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    fun load(q: String = query.value, r: String? = role.value) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            repository.getUsers(q, r).fold(
                onSuccess = { list ->
                    _state.update { it.copy(users = list, loading = false, error = null) }
                },
                onFailure = { throwable ->
                    Log.e(TAG, "Gagal memuat daftar pengguna (q=$q, role=$r)", throwable)
                    val msg = throwable.message?.takeIf { it.isNotBlank() }
                        ?: "Gagal memuat daftar pengguna."
                    _state.update { it.copy(loading = false, error = msg) }
                }
            )
        }
    }

    fun save(
        id: String?,
        fullName: String,
        username: String,
        email: String,
        password: String,
        userRole: String,
        active: Boolean
    ) {
        viewModelScope.launch {
            _state.update { it.copy(saving = true, formError = null) }
            val result = if (id == null) {
                repository.createUser(
                    CreateUserRequest(
                        fullName = fullName.trim(),
                        username = username.trim(),
                        email = email.trim(),
                        password = password,
                        role = userRole
                    )
                )
            } else {
                repository.updateUser(
                    id = id,
                    request = UpdateUserRequest(
                        fullName = fullName.trim(),
                        username = username.trim(),
                        email = email.trim(),
                        password = password.ifBlank { null },
                        role = userRole,
                        isActive = active
                    )
                )
            }

            result.fold(
                onSuccess = {
                    _state.update { it.copy(saving = false, formError = null) }
                    _uiEvent.send(
                        UserEvent.Message(
                            if (id == null) "Staf baru berhasil ditambahkan." else "Data staf berhasil diperbarui."
                        )
                    )
                    _uiEvent.send(UserEvent.Saved)
                    load()
                },
                onFailure = { throwable ->
                    Log.e(TAG, "Gagal menyimpan staf (id=$id)", throwable)
                    val msg = throwable.message?.takeIf { it.isNotBlank() }
                        ?: "Gagal menyimpan data staf."
                    _state.update { it.copy(saving = false, formError = msg) }
                    _uiEvent.send(UserEvent.Message(msg, isError = true))
                }
            )
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            repository.deleteUser(id).fold(
                onSuccess = { msg ->
                    _uiEvent.send(UserEvent.Message(msg))
                    load()
                },
                onFailure = { throwable ->
                    Log.e(TAG, "Gagal menghapus staf (id=$id)", throwable)
                    val msg = throwable.message?.takeIf { it.isNotBlank() }
                        ?: "Gagal menghapus staf."
                    _uiEvent.send(UserEvent.Message(msg, isError = true))
                }
            )
        }
    }

    companion object {
        private const val TAG = "UserManagementVM"

        fun provideFactory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return UserManagementViewModel(ApiClient.getRepository(context)) as T
                }
            }
    }
}
