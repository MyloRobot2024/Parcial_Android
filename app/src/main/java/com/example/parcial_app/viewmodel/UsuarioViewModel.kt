package com.example.parcial_app.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.parcial_app.model.Usuario
import com.example.parcial_app.repository.UsuarioRepository
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class UsuarioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UsuarioRepository()

    // Estados para la lista de usuarios
    private val _usuarios = mutableStateOf<List<Usuario>>(emptyList())
    val usuarios: State<List<Usuario>> = _usuarios

    // Estados para el formulario
    private val _nombreCompleto = mutableStateOf("")
    val nombreCompleto: State<String> = _nombreCompleto

    private val _correoElectronico = mutableStateOf("")
    val correoElectronico: State<String> = _correoElectronico

    private val _telefono = mutableStateOf("")
    val telefono: State<String> = _telefono

    private val _fotoUri = mutableStateOf<Uri?>(null)
    val fotoUri: State<Uri?> = _fotoUri

    // Estados para UI
    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: State<String?> = _errorMessage

    private val _successMessage = mutableStateOf<String?>(null)
    val successMessage: State<String?> = _successMessage

    // Usuario seleccionado para edición
    private val _selectedUsuario = mutableStateOf<Usuario?>(null)
    val selectedUsuario: State<Usuario?> = _selectedUsuario

    init {
        loadUsuarios()
    }

    // Funciones para actualizar el formulario
    fun updateNombreCompleto(nombre: String) {
        _nombreCompleto.value = nombre
    }

    fun updateCorreoElectronico(correo: String) {
        _correoElectronico.value = correo
    }

    fun updateTelefono(telefono: String) {
        _telefono.value = telefono
    }

    fun updateFotoUri(uri: Uri?) {
        _fotoUri.value = uri
    }

    // Limpiar formulario
    fun clearForm() {
        _nombreCompleto.value = ""
        _correoElectronico.value = ""
        _telefono.value = ""
        _fotoUri.value = null
        _selectedUsuario.value = null
        _errorMessage.value = null
        _successMessage.value = null
    }

    // Cargar usuario para editar
    fun loadUsuarioForEdit(usuario: Usuario) {
        _selectedUsuario.value = usuario
        _nombreCompleto.value = usuario.nombreCompleto
        _correoElectronico.value = usuario.correoElectronico
        _telefono.value = usuario.telefono
        // No cargamos la foto URI porque sería la URL remota
    }

    // Obtener todos los usuarios
    fun loadUsuarios() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            repository.getAllUsuarios()
                .onSuccess { usuariosList ->
                    _usuarios.value = usuariosList
                    Log.d("UsuarioViewModel", "Usuarios cargados: ${usuariosList.size}")
                }
                .onFailure { error ->
                    _errorMessage.value = "Error al cargar usuarios: ${error.message}"
                    Log.e("UsuarioViewModel", "Error al cargar usuarios", error)
                }

            _isLoading.value = false
        }
    }

    // Guardar usuario (crear o actualizar)
    fun saveUsuario() {
        if (!validateForm()) return

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null

            try {
                var fotoUrl: String? = null

                // Subir foto si existe
                _fotoUri.value?.let { uri ->
                    val file = uriToFile(uri, getApplication())
                    if (file != null) {
                        val fileName = "foto_${UUID.randomUUID()}.jpg"
                        repository.uploadImage(file, fileName)
                            .onSuccess { url ->
                                fotoUrl = url
                                Log.d("UsuarioViewModel", "Imagen subida: $url")
                            }
                            .onFailure { error ->
                                _errorMessage.value = "Error al subir imagen: ${error.message}"
                                _isLoading.value = false
                                return@launch
                            }
                    }
                }

                val usuario = Usuario(
                    idUsuario = _selectedUsuario.value?.idUsuario,
                    nombreCompleto = _nombreCompleto.value,
                    correoElectronico = _correoElectronico.value,
                    telefono = _telefono.value,
                    fotoRuta = fotoUrl ?: _selectedUsuario.value?.fotoRuta
                )

                // Crear o actualizar usuario
                if (_selectedUsuario.value == null) {
                    // Crear nuevo usuario
                    repository.createUsuario(usuario)
                        .onSuccess {
                            _successMessage.value = "Usuario creado exitosamente"
                            clearForm()
                            loadUsuarios()
                        }
                        .onFailure { error ->
                            _errorMessage.value = "Error al crear usuario: ${error.message}"
                        }
                } else {
                    // Actualizar usuario existente
                    repository.updateUsuario(usuario)
                        .onSuccess {
                            _successMessage.value = "Usuario actualizado exitosamente"
                            clearForm()
                            loadUsuarios()
                        }
                        .onFailure { error ->
                            _errorMessage.value = "Error al actualizar usuario: ${error.message}"
                        }
                }

            } catch (e: Exception) {
                _errorMessage.value = "Error inesperado: ${e.message}"
                Log.e("UsuarioViewModel", "Error inesperado", e)
            }

            _isLoading.value = false
        }
    }

    // Eliminar usuario
    fun deleteUsuario(usuario: Usuario) {
        viewModelScope.launch {
            _isLoading.value = true

            val userId = usuario.idUsuario
            if (userId != null) {
                repository.deleteUsuario(userId)
                    .onSuccess {
                        _successMessage.value = "Usuario eliminado exitosamente"
                        loadUsuarios()
                    }
                    .onFailure { error ->
                        _errorMessage.value = "Error al eliminar usuario: ${error.message}"
                    }
            } else {
                _errorMessage.value = "Error: ID de usuario no válido"
            }

            _isLoading.value = false
        }
    }

    // Validar formulario
    private fun validateForm(): Boolean {
        return when {
            _nombreCompleto.value.isBlank() -> {
                _errorMessage.value = "El nombre completo es requerido"
                false
            }
            _correoElectronico.value.isBlank() -> {
                _errorMessage.value = "El correo electrónico es requerido"
                false
            }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(_correoElectronico.value).matches() -> {
                _errorMessage.value = "El correo electrónico no es válido"
                false
            }
            _telefono.value.isBlank() -> {
                _errorMessage.value = "El teléfono es requerido"
                false
            }
            else -> true
        }
    }

    // Convertir URI a File
    private fun uriToFile(uri: Uri, context: Context): File? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val tempFile = File(context.cacheDir, "temp_image_${System.currentTimeMillis()}.jpg")
            val outputStream = FileOutputStream(tempFile)

            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()

            tempFile
        } catch (e: Exception) {
            Log.e("UsuarioViewModel", "Error al convertir URI a File", e)
            null
        }
    }

    // Limpiar mensajes
    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }
}