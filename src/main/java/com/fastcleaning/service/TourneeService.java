package com.fastcleaning.service;

import com.fastcleaning.model.Tournee;
import com.fastcleaning.model.Tournee.StatutTournee;
import com.fastcleaning.model.Utilisateur;
import com.fastcleaning.repository.TourneeRepository;
import com.fastcleaning.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class TourneeService {
    
    @Autowired
    private TourneeRepository tourneeRepository;
    
    @Autowired
    private UtilisateurRepository utilisateurRepository;
    
    // Récupérer toutes les tournées
    public List<Tournee> getAllTournees() {
        return tourneeRepository.findAll();
    }
    
    // Récupérer une tournée par ID
    public Optional<Tournee> getTourneeById(Long id) {
        return tourneeRepository.findById(id);
    }
    
    // Récupérer les tournées par agent
    public List<Tournee> getTourneesByAgent(Long agentId) {
        Optional<Utilisateur> agent = utilisateurRepository.findById(agentId);
        return agent.map(tourneeRepository::findByAgent).orElse(List.of());
    }
    
    // Récupérer les tournées par statut
    public List<Tournee> getTourneesByStatut(StatutTournee statut) {
        return tourneeRepository.findByStatut(statut);
    }
    
    // Récupérer les tournées par période
    public List<Tournee> getTourneesByPeriode(LocalDateTime debut, LocalDateTime fin) {
        return tourneeRepository.findByPeriode(debut, fin);
    }
    
    // Récupérer les tournées du jour
    public List<Tournee> getTourneesDuJour() {
        LocalDateTime debut = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime fin = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
        return tourneeRepository.findByPeriode(debut, fin);
    }
    
    // Récupérer les tournées de la semaine
    public List<Tournee> getTourneesDeLaSemaine() {
        LocalDateTime debut = LocalDateTime.now().minusDays(7);
        LocalDateTime fin = LocalDateTime.now().plusDays(7);
        return tourneeRepository.findByPeriode(debut, fin);
    }
    
    // Récupérer les tournées futures
    public List<Tournee> getTourneesFutures() {
        return tourneeRepository.findByStatutAndDateFutur(StatutTournee.PLANIFIEE, LocalDateTime.now());
    }
    
    // Rechercher des tournées par mot-clé
    public List<Tournee> searchTournees(String keyword) {
        return tourneeRepository.findByKeyword(keyword);
    }
    
    // Créer une nouvelle tournée
    public Tournee createTournee(Tournee tournee) {
        // Vérifier que l'agent existe et a le rôle AGENT
        if (tournee.getAgent() != null && tournee.getAgent().getId() != null) {
            Optional<Utilisateur> agent = utilisateurRepository.findById(tournee.getAgent().getId());
            if (agent.isEmpty() || !com.fastcleaning.model.Role.AGENT.equals(agent.get().getRole())) {
                throw new RuntimeException("L'utilisateur doit avoir le rôle AGENT");
            }
        }
        
        // Définir le statut par défaut
        if (tournee.getStatut() == null) {
            tournee.setStatut(StatutTournee.PLANIFIEE);
        }
        
        // Définir la date de planification si non fournie
        if (tournee.getDatePlanification() == null) {
            tournee.setDatePlanification(LocalDateTime.now().plusDays(1));
        }
        
        return tourneeRepository.save(tournee);
    }
    
    // Mettre à jour une tournée
    public Tournee updateTournee(Long id, Tournee tourneeDetails) {
        Optional<Tournee> tourneeOpt = tourneeRepository.findById(id);
        if (tourneeOpt.isEmpty()) {
            throw new RuntimeException("Tournée non trouvée");
        }
        
        Tournee tournee = tourneeOpt.get();
        
        // Mettre à jour les champs
        if (tourneeDetails.getNom() != null) {
            tournee.setNom(tourneeDetails.getNom());
        }
        if (tourneeDetails.getDescription() != null) {
            tournee.setDescription(tourneeDetails.getDescription());
        }
        if (tourneeDetails.getAgent() != null) {
            tournee.setAgent(tourneeDetails.getAgent());
        }
        if (tourneeDetails.getPointsCollecte() != null) {
            tournee.setPointsCollecte(tourneeDetails.getPointsCollecte());
        }
        if (tourneeDetails.getDatePlanification() != null) {
            tournee.setDatePlanification(tourneeDetails.getDatePlanification());
        }
        if (tourneeDetails.getDateDebut() != null) {
            tournee.setDateDebut(tourneeDetails.getDateDebut());
        }
        if (tourneeDetails.getDateFin() != null) {
            tournee.setDateFin(tourneeDetails.getDateFin());
        }
        if (tourneeDetails.getStatut() != null) {
            tournee.setStatut(tourneeDetails.getStatut());
        }
        
        return tourneeRepository.save(tournee);
    }
    
    // Supprimer une tournée (soft delete)
    public void deleteTournee(Long id) {
        Optional<Tournee> tourneeOpt = tourneeRepository.findById(id);
        if (tourneeOpt.isPresent()) {
            Tournee tournee = tourneeOpt.get();
            tournee.setActif(false);
            tourneeRepository.save(tournee);
        }
    }
    
    // Démarrer une tournée
    public Tournee demarrerTournee(Long id) {
        Optional<Tournee> tourneeOpt = tourneeRepository.findById(id);
        if (tourneeOpt.isEmpty()) {
            throw new RuntimeException("Tournée non trouvée");
        }
        
        Tournee tournee = tourneeOpt.get();
        if (tournee.getStatut() != StatutTournee.PLANIFIEE) {
            throw new RuntimeException("Seules les tournées planifiées peuvent être démarrées");
        }
        
        tournee.setStatut(StatutTournee.EN_COURS);
        tournee.setDateDebut(LocalDateTime.now());
        
        return tourneeRepository.save(tournee);
    }
    
    // Terminer une tournée
    public Tournee terminerTournee(Long id) {
        Optional<Tournee> tourneeOpt = tourneeRepository.findById(id);
        if (tourneeOpt.isEmpty()) {
            throw new RuntimeException("Tournée non trouvée");
        }
        
        Tournee tournee = tourneeOpt.get();
        if (tournee.getStatut() != StatutTournee.EN_COURS) {
            throw new RuntimeException("Seules les tournées en cours peuvent être terminées");
        }
        
        tournee.setStatut(StatutTournee.TERMINEE);
        tournee.setDateFin(LocalDateTime.now());
        
        return tourneeRepository.save(tournee);
    }
    
    // Annuler une tournée
    public Tournee annulerTournee(Long id, String raison) {
        Optional<Tournee> tourneeOpt = tourneeRepository.findById(id);
        if (tourneeOpt.isEmpty()) {
            throw new RuntimeException("Tournée non trouvée");
        }
        
        Tournee tournee = tourneeOpt.get();
        if (tournee.getStatut() == StatutTournee.TERMINEE) {
            throw new RuntimeException("Une tournée terminée ne peut pas être annulée");
        }
        
        tournee.setStatut(StatutTournee.ANNULEE);
        if (raison != null) {
            tournee.setDescription(tournee.getDescription() + " [ANNULÉE: " + raison + "]");
        }
        
        return tourneeRepository.save(tournee);
    }
    
    // Assigner un agent à une tournée
    public Tournee assignerAgent(Long tourneeId, Long agentId) {
        Optional<Tournee> tourneeOpt = tourneeRepository.findById(tourneeId);
        if (tourneeOpt.isEmpty()) {
            throw new RuntimeException("Tournée non trouvée");
        }
        
        Optional<Utilisateur> agentOpt = utilisateurRepository.findById(agentId);
        if (agentOpt.isEmpty()) {
            throw new RuntimeException("Agent non trouvé");
        }
        
        Utilisateur agent = agentOpt.get();
        if (!com.fastcleaning.model.Role.AGENT.equals(agent.getRole())) {
            throw new RuntimeException("L'utilisateur doit avoir le rôle AGENT");
        }
        
        Tournee tournee = tourneeOpt.get();
        tournee.setAgent(agent);
        
        return tourneeRepository.save(tournee);
    }
    
    // Récupérer les statistiques des tournées
    public Object getStatistiquesTournees() {
        List<Tournee> tourneesDuMois = getTourneesByPeriode(
            LocalDateTime.now().minusDays(30), 
            LocalDateTime.now().plusDays(30)
        );
        
        long totalTournees = tourneesDuMois.size();
        long tourneesPlanifiees = tourneesDuMois.stream()
                .filter(t -> t.getStatut() == StatutTournee.PLANIFIEE)
                .count();
        long tourneesEnCours = tourneesDuMois.stream()
                .filter(t -> t.getStatut() == StatutTournee.EN_COURS)
                .count();
        long tourneesTerminees = tourneesDuMois.stream()
                .filter(t -> t.getStatut() == StatutTournee.TERMINEE)
                .count();
        long tourneesAnnulees = tourneesDuMois.stream()
                .filter(t -> t.getStatut() == StatutTournee.ANNULEE)
                .count();
        
        return Map.of(
            "total", totalTournees,
            "planifiees", tourneesPlanifiees,
            "enCours", tourneesEnCours,
            "terminees", tourneesTerminees,
            "annulees", tourneesAnnulees
        );
    }
} 