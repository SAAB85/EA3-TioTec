package com.example.apptiotec_n.model

/**
 * Roles de usuario de TioTec.
 *
 * Herencia: cada rol hereda de [Rol], que trae todos los permisos en false.
 * Polimorfismo: cada rol sobrescribe (override) solo los permisos que tiene.
 *
 * | Permiso             | Administrador | Técnico | Cliente | Invitado |
 * |---------------------|---------------|---------|---------|----------|
 * | Ver historial       | sí            | sí      | sí      | no       |
 * | Editar perfil       | sí            | sí      | sí      | no       |
 * | Crear/editar consejo| sí            | sí      | no      | no       |
 * | Eliminar consejo    | sí            | no      | no      | no       |
 * | Ver usuarios        | sí            | no      | no      | no       |
 */
sealed class Rol(val nombre: String) {

    open val puedeVerHistorial: Boolean = false
    open val puedeEditarPerfil: Boolean = false
    open val puedeEditarConsejos: Boolean = false
    open val puedeEliminarConsejos: Boolean = false
    open val puedeVerUsuarios: Boolean = false

    data object Administrador : Rol("Administrador") {
        override val puedeVerHistorial = true
        override val puedeEditarPerfil = true
        override val puedeEditarConsejos = true
        override val puedeEliminarConsejos = true
        override val puedeVerUsuarios = true
    }

    data object Tecnico : Rol("Técnico") {
        override val puedeVerHistorial = true
        override val puedeEditarPerfil = true
        override val puedeEditarConsejos = true
    }

    data object Cliente : Rol("Cliente") {
        override val puedeVerHistorial = true
        override val puedeEditarPerfil = true
    }

    data object Invitado : Rol("Invitado")

    companion object {
        // En la base de datos el rol se guarda como texto; aquí se convierte de vuelta.
        fun desdeNombre(nombre: String): Rol = when (nombre) {
            "Administrador" -> Administrador
            "Técnico" -> Tecnico
            "Cliente" -> Cliente
            else -> Invitado
        }
    }
}
