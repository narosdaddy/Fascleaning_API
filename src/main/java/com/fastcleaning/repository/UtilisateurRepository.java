package com.fastcleaning.repository;

import com.fastcleaning.model.Role;
import com.fastcleaning.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    
    Optional<Utilisateur> findByUsername(String username);
    
    Optional<Utilisateur> findByEmail(String email);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    List<Utilisateur> findByRole(Role role);
    
    List<Utilisateur> findByActif(boolean actif);
    
    @Query("SELECT u FROM Utilisateur u WHERE u.role = :role AND u.actif = true")
    List<Utilisateur> findActiveByRole(@Param("role") Role role);
    
    @Query("SELECT u FROM Utilisateur u WHERE u.nom LIKE %:keyword% OR u.prenom LIKE %:keyword% OR u.email LIKE %:keyword%")
    List<Utilisateur> findByKeyword(@Param("keyword") String keyword);
} 