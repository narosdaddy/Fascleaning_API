package com.fastcleaning.service;

import com.fastcleaning.model.Reclamation;
import com.fastcleaning.model.Reclamation.StatutReclamation;
import com.fastcleaning.model.Reclamation.TypeReclamation;
import com.fastcleaning.model.Reclamation.PrioriteReclamation;
import com.fastcleaning.model.Utilisateur;
import com.fastcleaning.model.PointCollecte;
import com.fastcleaning.repository.ReclamationRepository;
import com.fastcleaning.repository.UtilisateurRepository;
import com.fastcleaning.repository.PointCollecteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ReclamationService {
    
    @Autowired
    private ReclamationRepository reclamationRepository;
    
    @Autowired
    private UtilisateurRepository utilisateurRepository;
    
    @Autowired
    private PointCollecteRepository pointCollecteRepository;
    
    // Récupérer toutes les réclamations
    public List<Reclamation> getAllReclamations() {
        return reclamationRepository.findAll();
    }
    
    // Récupérer une réclamation par ID
    public Optional<Reclamation> getReclamationById(Long id) {
        return reclamationRepository.findById(id);
    }
    
    // Récupérer les réclamations d'un utilisateur
    public List<Reclamation> getReclamationsByUtilisateur(Long utilisateurId) {
        Optional<Utilisateur> utilisateur = utilisateurRepository.findById(utilisateurId);
        return utilisateur.map(reclamationRepository::findByUtilisateur).orElse(List.of());
    }
    
    // Récupérer les réclamations par point de collecte
    public List<Reclamation> getReclamationsByPointCollecte(Long pointCollecteId) {
        Optional<PointCollecte> pointCollecte = pointCollecteRepository.findById(pointCollecteId);
        return pointCollecte.map(reclamationRepository::findByPointCollecte).orElse(List.of());
    }
    
    // Récupérer les réclamations par type
    public List<Reclamation> getReclamationsByType(TypeReclamation type) {
        return reclamationRepository.findByType(type);
    }
    
    // Récupérer les réclamations par statut
    public List<Reclamation> getReclamationsByStatut(StatutReclamation statut) {
        return reclamationRepository.findByStatut(statut);
    }
    
    // Récupérer les réclamations par priorité
    public List<Reclamation> getReclamationsByPriorite(PrioriteReclamation priorite) {
        return reclamationRepository.findByPriorite(priorite);
    }
    
    // Récupérer les réclamations urgentes
    public List<Reclamation> getReclamationsUrgentes() {
        return reclamationRepository.findByPriorite(PrioriteReclamation.URGENTE);
    }
    
    // Récupérer les réclamations ouvertes
    public List<Reclamation> getReclamationsOuvertes() {
        return reclamationRepository.findByStatut(StatutReclamation.OUVERTE);
    }
    
    // Récupérer les réclamations récentes (7 derniers jours)
    public List<Reclamation> getReclamationsRecentes() {
        LocalDateTime dateLimite = LocalDateTime.now().minusDays(7);
        return reclamationRepository.findByDateCreationAfter(dateLimite);
    }
    
    // Créer une nouvelle réclamation
    public Reclamation createReclamation(Reclamation reclamation) {
        // Vérifier que l'utilisateur existe
        if (reclamation.getUtilisateur() == null || reclamation.getUtilisateur().getId() == null) {
            throw new RuntimeException("Utilisateur requis");
        }
        
        Optional<Utilisateur> utilisateur = utilisateurRepository.findById(reclamation.getUtilisateur().getId());
        if (utilisateur.isEmpty()) {
            throw new RuntimeException("Utilisateur non trouvé");
        }
        
        // Vérifier que le point de collecte existe si spécifié
        if (reclamation.getPointCollecte() != null && reclamation.getPointCollecte().getId() != null) {
            Optional<PointCollecte> pointCollecte = pointCollecteRepository.findById(reclamation.getPointCollecte().getId());
            if (pointCollecte.isEmpty()) {
                throw new RuntimeException("Point de collecte non trouvé");
            }
        }
        
        // Définir le statut par défaut
        if (reclamation.getStatut() == null) {
            reclamation.setStatut(StatutReclamation.OUVERTE);
        }
        
        // Définir la priorité par défaut
        if (reclamation.getPriorite() == null) {
            reclamation.setPriorite(PrioriteReclamation.MOYENNE);
        }
        
        return reclamationRepository.save(reclamation);
    }
    
    // Mettre à jour une réclamation
    public Reclamation updateReclamation(Long id, Reclamation reclamationDetails) {
        Optional<Reclamation> reclamationOpt = reclamationRepository.findById(id);
        if (reclamationOpt.isEmpty()) {
            throw new RuntimeException("Réclamation non trouvée");
        }
        
        Reclamation reclamation = reclamationOpt.get();
        
        // Mettre à jour les champs
        if (reclamationDetails.getTitre() != null) {
            reclamation.setTitre(reclamationDetails.getTitre());
        }
        if (reclamationDetails.getDescription() != null) {
            reclamation.setDescription(reclamationDetails.getDescription());
        }
        if (reclamationDetails.getType() != null) {
            reclamation.setType(reclamationDetails.getType());
        }
        if (reclamationDetails.getStatut() != null) {
            reclamation.setStatut(reclamationDetails.getStatut());
        }
        if (reclamationDetails.getPriorite() != null) {
            reclamation.setPriorite(reclamationDetails.getPriorite());
        }
        if (reclamationDetails.getAgentAssigne() != null) {
            reclamation.setAgentAssigne(reclamationDetails.getAgentAssigne());
        }
        if (reclamationDetails.getReponse() != null) {
            reclamation.setReponse(reclamationDetails.getReponse());
            reclamation.setDateReponse(LocalDateTime.now());
        }
        
        return reclamationRepository.save(reclamation);
    }
    
    // Assigner un agent à une réclamation
    public Reclamation assignerAgent(Long reclamationId, Long agentId) {
        Optional<Reclamation> reclamationOpt = reclamationRepository.findById(reclamationId);
        if (reclamationOpt.isEmpty()) {
            throw new RuntimeException("Réclamation non trouvée");
        }
        
        Optional<Utilisateur> agentOpt = utilisateurRepository.findById(agentId);
        if (agentOpt.isEmpty()) {
            throw new RuntimeException("Agent non trouvé");
        }
        
        Utilisateur agent = agentOpt.get();
        if (!com.fastcleaning.model.Role.AGENT.equals(agent.getRole())) {
            throw new RuntimeException("L'utilisateur doit avoir le rôle AGENT");
        }
        
        Reclamation reclamation = reclamationOpt.get();
        reclamation.setAgentAssigne(agent);
        reclamation.setStatut(StatutReclamation.EN_COURS);
        
        return reclamationRepository.save(reclamation);
    }
    
    // Répondre à une réclamation
    public Reclamation repondreReclamation(Long id, String reponse) {
        Optional<Reclamation> reclamationOpt = reclamationRepository.findById(id);
        if (reclamationOpt.isEmpty()) {
            throw new RuntimeException("Réclamation non trouvée");
        }
        
        Reclamation reclamation = reclamationOpt.get();
        reclamation.setReponse(reponse);
        reclamation.setDateReponse(LocalDateTime.now());
        
        return reclamationRepository.save(reclamation);
    }
    
    // Résoudre une réclamation
    public Reclamation resoudreReclamation(Long id, String reponse) {
        Optional<Reclamation> reclamationOpt = reclamationRepository.findById(id);
        if (reclamationOpt.isEmpty()) {
            throw new RuntimeException("Réclamation non trouvée");
        }
        
        Reclamation reclamation = reclamationOpt.get();
        reclamation.setStatut(StatutReclamation.RESOLUE);
        reclamation.setDateResolution(LocalDateTime.now());
        if (reponse != null) {
            reclamation.setReponse(reponse);
            reclamation.setDateReponse(LocalDateTime.now());
        }
        
        return reclamationRepository.save(reclamation);
    }
    
    // Fermer une réclamation
    public Reclamation fermerReclamation(Long id) {
        Optional<Reclamation> reclamationOpt = reclamationRepository.findById(id);
        if (reclamationOpt.isEmpty()) {
            throw new RuntimeException("Réclamation non trouvée");
        }
        
        Reclamation reclamation = reclamationOpt.get();
        reclamation.setStatut(StatutReclamation.FERMEE);
        
        return reclamationRepository.save(reclamation);
    }
    
    // Supprimer une réclamation
    public void deleteReclamation(Long id) {
        reclamationRepository.deleteById(id);
    }
    
    // Récupérer les statistiques des réclamations
    public Object getStatistiquesReclamations() {
        List<Reclamation> reclamationsDuMois = reclamationRepository.findByDateCreationAfter(
            LocalDateTime.now().minusDays(30)
        );
        
        long totalReclamations = reclamationsDuMois.size();
        long reclamationsOuvertes = reclamationsDuMois.stream()
                .filter(r -> r.getStatut() == StatutReclamation.OUVERTE)
                .count();
        long reclamationsEnCours = reclamationsDuMois.stream()
                .filter(r -> r.getStatut() == StatutReclamation.EN_COURS)
                .count();
        long reclamationsResolues = reclamationsDuMois.stream()
                .filter(r -> r.getStatut() == StatutReclamation.RESOLUE)
                .count();
        long reclamationsFermees = reclamationsDuMois.stream()
                .filter(r -> r.getStatut() == StatutReclamation.FERMEE)
                .count();
        
        long reclamationsUrgentes = reclamationsDuMois.stream()
                .filter(r -> r.getPriorite() == PrioriteReclamation.URGENTE)
                .count();
        
        return new Object() {
            public final long total = totalReclamations;
            public final long ouvertes = reclamationsOuvertes;
            public final long enCours = reclamationsEnCours;
            public final long resolues = reclamationsResolues;
            public final long fermees = reclamationsFermees;
            public final long urgentes = reclamationsUrgentes;
        };
    }
} 