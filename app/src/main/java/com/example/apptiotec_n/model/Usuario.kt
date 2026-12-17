package com.example.apptiotec_n.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Usuario de la app, guardado en Room (tabla "usuarios").
 *
 * La contraseña y la palabra clave NO se guardan tal cual: se guarda su hash
 * SHA-256 (ver UsuarioRepository.aplicarHash).
 */
@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val correo: String,
    val contrasena: String,
    val palabraClave: String,
    val rol: String
)
