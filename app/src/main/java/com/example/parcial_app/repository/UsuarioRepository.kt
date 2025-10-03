package com.example.parcial_app.repository

import android.util.Log
import com.example.parcial_app.model.Usuario
import com.example.parcial_app.network.SupabaseClient
import io.github.jan.supabase.storage.storage
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import java.io.File

class UsuarioRepository {

    // Cliente HTTP para la API local CON TIMEOUT
    private val httpClient = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
            })
        }

        // Configuración de timeout
        install(HttpTimeout) {
            requestTimeoutMillis = 60000
            connectTimeoutMillis = 30000
            socketTimeoutMillis = 60000
        }
    }

    // URL para EMULADOR de Android Studio
    private val API_BASE_URL = "http://10.0.2.2:8000"

    // Cliente de Supabase solo para storage de imágenes
    private val supabaseClient = SupabaseClient.client

    // Obtener todos los usuarios
    suspend fun getAllUsuarios(): Result<List<Usuario>> {
        return try {
            Log.d("UsuarioRepository", "GET: $API_BASE_URL/usuarios")

            val response = httpClient.get("$API_BASE_URL/usuarios")

            if (response.status == HttpStatusCode.OK) {
                val usuarios: List<Usuario> = response.body()
                Log.d("UsuarioRepository", "Usuarios obtenidos: ${usuarios.size}")
                Result.success(usuarios)
            } else {
                Log.e("UsuarioRepository", "Error HTTP: ${response.status}")
                Result.failure(Exception("Error HTTP: ${response.status}"))
            }
        } catch (e: Exception) {
            Log.e("UsuarioRepository", "Error al obtener usuarios", e)
            Result.failure(e)
        }
    }

    // Crear nuevo usuario
    suspend fun createUsuario(usuario: Usuario): Result<Usuario> {
        return try {
            Log.d("UsuarioRepository", "POST: $API_BASE_URL/usuarios")
            Log.d("UsuarioRepository", "Datos: ${usuario.nombreCompleto}")

            val response = httpClient.post("$API_BASE_URL/usuarios") {
                contentType(ContentType.Application.Json)
                setBody(usuario)
            }

            Log.d("UsuarioRepository", "Response status: ${response.status}")

            if (response.status == HttpStatusCode.OK) {
                val nuevoUsuario: Usuario = response.body()
                Log.d("UsuarioRepository", "Usuario creado: ${nuevoUsuario.idUsuario}")
                Result.success(nuevoUsuario)
            } else {
                val errorBody = try {
                    response.body<String>()
                } catch (e: Exception) {
                    "Sin detalles"
                }
                Log.e("UsuarioRepository", "Error HTTP ${response.status}: $errorBody")
                Result.failure(Exception("Error HTTP: ${response.status} - $errorBody"))
            }
        } catch (e: Exception) {
            Log.e("UsuarioRepository", "Error al crear usuario", e)
            Result.failure(e)
        }
    }

    // Actualizar usuario existente
    suspend fun updateUsuario(usuario: Usuario): Result<Usuario> {
        return try {
            Log.d("UsuarioRepository", "PUT: $API_BASE_URL/usuarios/${usuario.idUsuario}")

            val response = httpClient.put("$API_BASE_URL/usuarios/${usuario.idUsuario}") {
                contentType(ContentType.Application.Json)
                setBody(usuario)
            }

            if (response.status == HttpStatusCode.OK) {
                val usuarioActualizado: Usuario = response.body()
                Log.d("UsuarioRepository", "Usuario actualizado")
                Result.success(usuarioActualizado)
            } else {
                Log.e("UsuarioRepository", "Error HTTP: ${response.status}")
                Result.failure(Exception("Error HTTP: ${response.status}"))
            }
        } catch (e: Exception) {
            Log.e("UsuarioRepository", "Error al actualizar usuario", e)
            Result.failure(e)
        }
    }

    // Eliminar usuario
    suspend fun deleteUsuario(idUsuario: Int): Result<Unit> {
        return try {
            Log.d("UsuarioRepository", "DELETE: $API_BASE_URL/usuarios/$idUsuario")

            val response = httpClient.delete("$API_BASE_URL/usuarios/$idUsuario")

            if (response.status == HttpStatusCode.OK) {
                Log.d("UsuarioRepository", "Usuario eliminado")
                Result.success(Unit)
            } else {
                Log.e("UsuarioRepository", "Error HTTP: ${response.status}")
                Result.failure(Exception("Error HTTP: ${response.status}"))
            }
        } catch (e: Exception) {
            Log.e("UsuarioRepository", "Error al eliminar usuario", e)
            Result.failure(e)
        }
    }

    // Subir imagen al storage (Supabase)
    suspend fun uploadImage(imageFile: File, fileName: String): Result<String> {
        return try {
            Log.d("UsuarioRepository", "Subiendo imagen: $fileName")
            val bucket = supabaseClient.storage.from("fotos_usuarios")
            bucket.upload(fileName, imageFile.readBytes())
            val publicUrl = bucket.publicUrl(fileName)
            Log.d("UsuarioRepository", "Imagen subida exitosamente: $publicUrl")
            Result.success(publicUrl)
        } catch (e: Exception) {
            Log.e("UsuarioRepository", "Error al subir imagen", e)
            Result.failure(e)
        }
    }

    // Actualizar imagen de usuario
    suspend fun updateUserImage(idUsuario: Int, imageUrl: String): Result<Unit> {
        return try {
            Log.d("UsuarioRepository", "Actualizando imagen usuario $idUsuario")

            val response = httpClient.put("$API_BASE_URL/usuarios/$idUsuario") {
                contentType(ContentType.Application.Json)
                setBody(mapOf("foto_ruta" to imageUrl))
            }

            if (response.status == HttpStatusCode.OK) {
                Log.d("UsuarioRepository", "Imagen actualizada")
                Result.success(Unit)
            } else {
                Log.e("UsuarioRepository", "Error HTTP: ${response.status}")
                Result.failure(Exception("Error HTTP: ${response.status}"))
            }
        } catch (e: Exception) {
            Log.e("UsuarioRepository", "Error al actualizar imagen", e)
            Result.failure(e)
        }
    }
}