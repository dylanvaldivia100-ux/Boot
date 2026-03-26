package com.bank.auth.model;

/**
 * Roles disponibles en el sistema bancario.
 * Determinan los permisos de acceso a los recursos de la API.
 */
public enum Role {

    /** Usuario estándar con acceso a operaciones bancarias propias. */
    ROLE_USER,

    /** Administrador con acceso completo al sistema. */
    ROLE_ADMIN
}
