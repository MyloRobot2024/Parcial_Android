package com.example.parcial_app.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Usuario(
    @SerialName("id_usuario")
    val idUsuario: Int? = null,

    @SerialName("nombre_completo")
    val nombreCompleto: String,

    @SerialName("correo_electronico")
    val correoElectronico: String,

    val telefono: String,

    @SerialName("foto_ruta")
    val fotoRuta: String? = null
)