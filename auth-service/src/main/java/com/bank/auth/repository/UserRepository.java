package com.bank.auth.repository;

import com.bank.auth.model.User;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

/**
 * Repositorio reactivo para operaciones de persistencia de usuarios.
 * Extiende ReactiveMongoRepository para operaciones CRUD no bloqueantes.
 */
@Repository
public interface UserRepository extends ReactiveMongoRepository<User, String> {

    /**
     * Busca un usuario por nombre de usuario.
     * @param username nombre de usuario
     * @return Mono con el usuario o vacío si no existe
     */
    Mono<User> findByUsername(String username);

    /**
     * Busca un usuario por email.
     * @param email correo electrónico
     * @return Mono con el usuario o vacío si no existe
     */
    Mono<User> findByEmail(String email);

    /**
     * Verifica si existe un usuario con el nombre de usuario dado.
     * @param username nombre de usuario
     * @return Mono boolean true si existe
     */
    Mono<Boolean> existsByUsername(String username);

    /**
     * Verifica si existe un usuario con el email dado.
     * @param email correo electrónico
     * @return Mono boolean true si existe
     */
    Mono<Boolean> existsByEmail(String email);
}
