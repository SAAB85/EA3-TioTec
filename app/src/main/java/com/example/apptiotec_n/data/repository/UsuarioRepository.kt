package com.example.apptiotec_n.data.repository

import android.content.Context
import com.example.apptiotec_n.data.local.AppDatabase
import com.example.apptiotec_n.data.local.UsuarioDao
import com.example.apptiotec_n.model.Rol
import com.example.apptiotec_n.model.Usuario
import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest

/**
 * Inicio de sesión, registro y recuperación de contraseña, con los usuarios
 * guardados en Room. Los ViewModel no hablan con el DAO: pasan por aquí.
 */
class UsuarioRepository(private val usuarioDao: UsuarioDao) {

    constructor(context: Context) : this(AppDatabase.obtener(context).usuarioDao())

    val usuarios: Flow<List<Usuario>> = usuarioDao.observarTodos()

    /** La primera vez que se abre la app crea un usuario de prueba por cada rol. */
    suspend fun crearUsuariosDemo() {
        if (usuarioDao.contar() > 0) return

        usuarioDao.insertarTodos(
            listOf(
                usuarioDemo("Ana Admin", "admin@tiotec.cl", Rol.Administrador),
                usuarioDemo("Tomás Técnico", "tecnico@tiotec.cl", Rol.Tecnico),
                usuarioDemo("Carla Cliente", "cliente@tiotec.cl", Rol.Cliente),
                usuarioDemo("Iván Invitado", "invitado@tiotec.cl", Rol.Invitado)
            )
        )
    }

    /** Devuelve el usuario si el correo y la contraseña coinciden; si no, null. */
    suspend fun iniciarSesion(correo: String, contrasena: String): Usuario? {
        val usuario = usuarioDao.buscarPorCorreo(limpiarCorreo(correo)) ?: return null
        return if (usuario.contrasena == aplicarHash(contrasena)) usuario else null
    }

    /** Crea una cuenta nueva con rol Cliente. Devuelve false si el correo ya existe. */
    suspend fun registrar(
        nombre: String,
        correo: String,
        contrasena: String,
        palabraClave: String
    ): Boolean {
        val correoLimpio = limpiarCorreo(correo)
        if (usuarioDao.buscarPorCorreo(correoLimpio) != null) return false

        usuarioDao.insertar(
            Usuario(
                nombre = nombre.trim(),
                correo = correoLimpio,
                contrasena = aplicarHash(contrasena),
                palabraClave = aplicarHash(limpiarPalabra(palabraClave)),
                rol = Rol.Cliente.nombre
            )
        )
        return true
    }

    /** Cambia la contraseña si la palabra clave coincide. Devuelve false si no. */
    suspend fun recuperarContrasena(
        correo: String,
        palabraClave: String,
        nuevaContrasena: String
    ): Boolean {
        val usuario = usuarioDao.buscarPorCorreo(limpiarCorreo(correo)) ?: return false
        if (usuario.palabraClave != aplicarHash(limpiarPalabra(palabraClave))) return false

        usuarioDao.actualizar(usuario.copy(contrasena = aplicarHash(nuevaContrasena)))
        return true
    }

    private fun usuarioDemo(nombre: String, correo: String, rol: Rol) = Usuario(
        nombre = nombre,
        correo = correo,
        contrasena = aplicarHash("tiotec123"),
        palabraClave = aplicarHash("tiotec"),
        rol = rol.nombre
    )

    private fun limpiarCorreo(correo: String) = correo.trim().lowercase()

    private fun limpiarPalabra(palabra: String) = palabra.trim().lowercase()

    companion object {
        /**
         * Hash SHA-256: convierte el texto en un código de 64 caracteres.
         * Es de una sola vía: con el hash no se puede volver a la contraseña,
         * pero la misma contraseña siempre da el mismo hash, y así se compara.
         */
        fun aplicarHash(texto: String): String {
            val bytes = MessageDigest.getInstance("SHA-256").digest(texto.toByteArray())
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }
}
