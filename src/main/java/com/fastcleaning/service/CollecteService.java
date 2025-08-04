package com.fastcleaning.service;

import com.fastcleaning.model.Collecte;
import com.fastcleaning.model.Collecte.StatutCollecte;
import com.fastcleaning.model.PointCollecte;
import com.fastcleaning.model.Utilisateur;
import com.fastcleaning.repository.CollecteRepository;
import com.fastcleaning.repository.PointCollecteRepository;
import com.fastcleaning.repository.UtilisateurRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class CollecteService {
    
    private static final Logger logger = LoggerFactory.getLogger(CollecteService.class);
    
    @Autowired
    private CollecteRepository collecteRepository;
    
    @Autowired
    private PointCollecteRepository pointCollecteRepository;
    
    @Autowired
    private UtilisateurRepository utilisateurRepository;
    
    @Autowired
    private AuditService auditService;
    
    // Récupérer toutes les collectes avec pagination
    @Cacheable("collectes")
    public Page<Collecte> getAllCollectes(Pageable pageable) {
        logger.info("Récupération des collectes avec pagination: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        return collecteRepository.findAll(pageable);
    }
    
    // Récupérer toutes les collectes (sans pagination pour compatibilité)
    public List<Collecte> getAllCollectes() {
        logger.info("Récupération de toutes les collectes");
        return collecteRepository.findAll();
    }
    
    // Récupérer une collecte par ID
    public Optional<Collecte> getCollecteById(Long id) {
        return collecteRepository.findById(id);
    }
    
    // Récupérer les collectes par point de collecte
    public List<Collecte> getCollectesByPointCollecte(Long pointCollecteId) {
        Optional<PointCollecte> pointCollecte = pointCollecteRepository.findById(pointCollecteId);
        return pointCollecte.map(collecteRepository::findByPointCollecte).orElse(Arrays.asList());
    }
    
    // Récupérer les collectes par agent
    public List<Collecte> getCollectesByAgent(Long agentId) {
        Optional<Utilisateur> agent = utilisateurRepository.findById(agentId);
        return agent.map(collecteRepository::findByAgent).orElse(Arrays.asList());
    }
    
    // Récupérer les collectes par client (point de collecte)
    public List<Collecte> getCollectesByClient(Long clientId) {
        // Pour un client, on récupère les collectes liées à ses points de collecte
        // On suppose que le clientId correspond à l'ID du point de collecte
        Optional<PointCollecte> pointCollecte = pointCollecteRepository.findById(clientId);
        return pointCollecte.map(collecteRepository::findByPointCollecte).orElse(Arrays.asList());
    }
    
    // Récupérer les collectes par statut
    public List<Collecte> getCollectesByStatut(StatutCollecte statut) {
        return collecteRepository.findByStatut(statut);
    }
    
    // Récupérer les collectes par période
    public List<Collecte> getCollectesByPeriode(LocalDateTime debut, LocalDateTime fin) {
        return collecteRepository.findByPeriode(debut, fin);
    }
    
    // Récupérer les collectes du jour
    public List<Collecte> getCollectesDuJour() {
        LocalDateTime debut = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime fin = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
        return collecteRepository.findByPeriode(debut, fin);
    }
    
    // Récupérer les collectes de la semaine
    public List<Collecte> getCollectesDeLaSemaine() {
        LocalDateTime debut = LocalDateTime.now().minusDays(7);
        LocalDateTime fin = LocalDateTime.now();
        return collecteRepository.findByPeriode(debut, fin);
    }
    
    // Récupérer les collectes du mois
    public List<Collecte> getCollectesDuMois() {
        LocalDateTime debut = LocalDateTime.now().minusDays(30);
        LocalDateTime fin = LocalDateTime.now();
        return collecteRepository.findByPeriode(debut, fin);
    }
    
    // Créer une nouvelle collecte
    @CacheEvict(value = {"collectes", "statistiques"}, allEntries = true)
    public Collecte createCollecte(Collecte collecte) {
        logger.info("=== DÉBUT CRÉATION COLLECTE ===");
        logger.info("Création d'une nouvelle collecte pour le point: {}", 
                   collecte.getPointCollecte() != null ? collecte.getPointCollecte().getId() : "null");
        logger.info("Agent: {}", collecte.getAgent() != null ? collecte.getAgent().getId() : "null");
        logger.info("Statut: {}", collecte.getStatut());
        logger.info("Date collecte: {}", collecte.getDateCollecte());
        
        try {
            // Vérifier que le point de collecte existe
            if (collecte.getPointCollecte() == null || collecte.getPointCollecte().getId() == null) {
                logger.error("❌ Point de collecte manquant");
                throw new RuntimeException("Point de collecte requis");
            }
            
            // Vérifier que l'agent existe
            if (collecte.getAgent() == null || collecte.getAgent().getId() == null) {
                logger.error("❌ Agent manquant");
                throw new RuntimeException("Agent requis");
            }
            
            // Vérifier que l'agent a le rôle AGENT
            Optional<Utilisateur> agent = utilisateurRepository.findById(collecte.getAgent().getId());
            if (agent.isEmpty()) {
                logger.error("❌ Agent avec ID {} non trouvé", collecte.getAgent().getId());
                throw new RuntimeException("Agent non trouvé");
            }
            
            if (!com.fastcleaning.model.Role.AGENT.equals(agent.get().getRole())) {
                logger.error("❌ L'utilisateur {} n'a pas le rôle AGENT", agent.get().getUsername());
                throw new RuntimeException("L'utilisateur doit avoir le rôle AGENT");
            }
            
            // Vérifier que le point de collecte existe
            Optional<PointCollecte> pointCollecte = pointCollecteRepository.findById(collecte.getPointCollecte().getId());
            if (pointCollecte.isEmpty()) {
                logger.error("❌ Point de collecte avec ID {} non trouvé", collecte.getPointCollecte().getId());
                throw new RuntimeException("Point de collecte non trouvé");
            }
            
            // Définir la date de collecte si non fournie
            if (collecte.getDateCollecte() == null) {
                collecte.setDateCollecte(LocalDateTime.now());
                logger.info("📅 Date de collecte définie automatiquement: {}", collecte.getDateCollecte());
            }
            
            // Définir le statut par défaut
            if (collecte.getStatut() == null) {
                collecte.setStatut(StatutCollecte.PLANIFIEE);
                logger.info("📊 Statut défini par défaut: {}", collecte.getStatut());
            }
            
            // S'assurer que la collecte est active
            collecte.setActif(true);
            
            logger.info("💾 Tentative de sauvegarde de la collecte...");
            Collecte savedCollecte = collecteRepository.save(collecte);
            logger.info("✅ Collecte sauvegardée avec succès! ID: {}", savedCollecte.getId());
            
            // Audit log
            try {
                auditService.logDataModification(
                    agent.get().getId(),
                    agent.get().getUsername(),
                    "COLLECTE",
                    savedCollecte.getId().toString(),
                    "CREATE",
                    true,
                    String.format("Collecte créée pour le point %s par l'agent %s", 
                        pointCollecte.get().getNom(), 
                        agent.get().getNom() + " " + agent.get().getPrenom())
                );
            } catch (Exception auditError) {
                logger.warn("⚠️ Erreur lors de l'audit: {}", auditError.getMessage());
            }
            
            return savedCollecte;
            
        } catch (Exception e) {
            logger.error("❌ Erreur lors de la création de la collecte: {}", e.getMessage(), e);
            throw new RuntimeException("Erreur lors de la création de la collecte: " + e.getMessage());
        } finally {
            logger.info("=== FIN CRÉATION COLLECTE ===");
        }
    }
    
    // Mettre à jour une collecte
    public Collecte updateCollecte(Long id, Collecte collecteDetails) {
        Optional<Collecte> collecteOpt = collecteRepository.findById(id);
        if (collecteOpt.isEmpty()) {
            throw new RuntimeException("Collecte non trouvée");
        }
        
        Collecte collecte = collecteOpt.get();
        
        // Mettre à jour les champs
        if (collecteDetails.getPointCollecte() != null) {
            collecte.setPointCollecte(collecteDetails.getPointCollecte());
        }
        if (collecteDetails.getAgent() != null) {
            collecte.setAgent(collecteDetails.getAgent());
        }
        if (collecteDetails.getTournee() != null) {
            collecte.setTournee(collecteDetails.getTournee());
        }
        if (collecteDetails.getDateCollecte() != null) {
            collecte.setDateCollecte(collecteDetails.getDateCollecte());
        }
        if (collecteDetails.getQuantiteCollectee() != null) {
            collecte.setQuantiteCollectee(collecteDetails.getQuantiteCollectee());
        }
        if (collecteDetails.getStatut() != null) {
            collecte.setStatut(collecteDetails.getStatut());
        }
        if (collecteDetails.getObservations() != null) {
            collecte.setObservations(collecteDetails.getObservations());
        }
        if (collecteDetails.getNiveauAvantCollecte() != null) {
            collecte.setNiveauAvantCollecte(collecteDetails.getNiveauAvantCollecte());
        }
        if (collecteDetails.getNiveauApresCollecte() != null) {
            collecte.setNiveauApresCollecte(collecteDetails.getNiveauApresCollecte());
        }
        
        return collecteRepository.save(collecte);
    }
    
    // Supprimer une collecte (soft delete)
    public void deleteCollecte(Long id) {
        Optional<Collecte> collecteOpt = collecteRepository.findById(id);
        if (collecteOpt.isPresent()) {
            Collecte collecte = collecteOpt.get();
            collecte.setActif(false);
            collecteRepository.save(collecte);
        }
    }
    
    // Démarrer une collecte
    public Collecte demarrerCollecte(Long id) {
        Optional<Collecte> collecteOpt = collecteRepository.findById(id);
        if (collecteOpt.isEmpty()) {
            throw new RuntimeException("Collecte non trouvée");
        }
        
        Collecte collecte = collecteOpt.get();
        if (collecte.getStatut() != StatutCollecte.PLANIFIEE) {
            throw new RuntimeException("Seules les collectes planifiées peuvent être démarrées");
        }
        
        collecte.setStatut(StatutCollecte.EN_COURS);
        collecte.setDateCollecte(LocalDateTime.now());
        
        return collecteRepository.save(collecte);
    }
    
    // Terminer une collecte
    public Collecte terminerCollecte(Long id, Double quantiteCollectee, String observations) {
        Optional<Collecte> collecteOpt = collecteRepository.findById(id);
        if (collecteOpt.isEmpty()) {
            throw new RuntimeException("Collecte non trouvée");
        }
        
        Collecte collecte = collecteOpt.get();
        if (collecte.getStatut() != StatutCollecte.EN_COURS) {
            throw new RuntimeException("Seules les collectes en cours peuvent être terminées");
        }
        
        collecte.setStatut(StatutCollecte.TERMINEE);
        collecte.setQuantiteCollectee(quantiteCollectee);
        collecte.setObservations(observations);
        collecte.setNiveauApresCollecte(0); // Point vidé après collecte
        
        // Mettre à jour le niveau de remplissage du point de collecte
        PointCollecte pointCollecte = collecte.getPointCollecte();
        pointCollecte.setNiveauRemplissage(0);
        pointCollecteRepository.save(pointCollecte);
        
        return collecteRepository.save(collecte);
    }
    
    // Annuler une collecte
    public Collecte annulerCollecte(Long id, String raison) {
        Optional<Collecte> collecteOpt = collecteRepository.findById(id);
        if (collecteOpt.isEmpty()) {
            throw new RuntimeException("Collecte non trouvée");
        }
        
        Collecte collecte = collecteOpt.get();
        if (collecte.getStatut() == StatutCollecte.TERMINEE) {
            throw new RuntimeException("Une collecte terminée ne peut pas être annulée");
        }
        
        collecte.setStatut(StatutCollecte.ANNULEE);
        collecte.setObservations(raison);
        
        return collecteRepository.save(collecte);
    }
    
    // Récupérer les statistiques des collectes
    public Object getStatistiquesCollectes() {
        LocalDateTime debut = LocalDateTime.now().minusDays(30);
        LocalDateTime fin = LocalDateTime.now();
        List<Collecte> collectesDuMois = collecteRepository.findByPeriode(debut, fin);
        
        long totalCollectes = collectesDuMois.size();
        long collectesTerminees = collectesDuMois.stream()
                .filter(c -> c.getStatut() == StatutCollecte.TERMINEE)
                .count();
        long collectesEnCours = collectesDuMois.stream()
                .filter(c -> c.getStatut() == StatutCollecte.EN_COURS)
                .count();
        long collectesPlanifiees = collectesDuMois.stream()
                .filter(c -> c.getStatut() == StatutCollecte.PLANIFIEE)
                .count();
        long collectesAnnulees = collectesDuMois.stream()
                .filter(c -> c.getStatut() == StatutCollecte.ANNULEE)
                .count();
        
        double totalQuantite = collectesDuMois.stream()
                .filter(c -> c.getQuantiteCollectee() != null)
                .mapToDouble(Collecte::getQuantiteCollectee)
                .sum();
        
        // Calculer le temps moyen (simulation)
        double tempsMoyen = 2.5; // heures par collecte
        
        // Données d'évolution (simulation)
        double evolutionCollectes = 15.5; // +15.5% vs période précédente
        double evolutionQuantite = 12.3; // +12.3% vs période précédente
        
        // Données pour le graphique d'évolution (simulation)
        List<Integer> evolution = Arrays.asList(12, 19, 15, 22, 18, 25, 20);
        List<String> labels = Arrays.asList("Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim");
        
        Map<String, Object> result = new HashMap<>();
        result.put("total", totalCollectes);
        result.put("terminees", collectesTerminees);
        result.put("enCours", collectesEnCours);
        result.put("planifiees", collectesPlanifiees);
        result.put("annulees", collectesAnnulees);
        result.put("quantiteTotale", totalQuantite);
        result.put("tempsMoyen", tempsMoyen);
        result.put("evolutionCollectes", evolutionCollectes);
        result.put("evolutionQuantite", evolutionQuantite);
        result.put("evolution", evolution);
        result.put("labels", labels);
        return result;
    }
    
    // Récupérer les top collectes (plus grandes quantités)
    public List<Collecte> getTopCollectes() {
        return collecteRepository.findTopCollectes();
    }

    // Récupérer les statistiques des collectes pour un client
    public Object getStatistiquesCollectesClient(Long clientId) {
        // Pour un client, on retourne des statistiques basées sur les réclamations et les points de collecte
        // car les collectes ne sont pas directement liées aux clients
        
        // Statistiques simulées pour le client
        long totalCollectes = 15; // Nombre de collectes dans sa zone
        long collectesTerminees = 12;
        long collectesEnCours = 2;
        long collectesPlanifiees = 1;
        long collectesAnnulees = 0;
        
        double totalQuantite = 1250.5; // kg collectés dans sa zone
        
        // Données d'évolution (simulation)
        List<Integer> evolution = Arrays.asList(2, 3, 1, 4, 2, 5, 3);
        List<String> labels = Arrays.asList("Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim");
        
        Map<String, Object> result = new HashMap<>();
        result.put("total", totalCollectes);
        result.put("terminees", collectesTerminees);
        result.put("enCours", collectesEnCours);
        result.put("planifiees", collectesPlanifiees);
        result.put("annulees", collectesAnnulees);
        result.put("quantiteTotale", totalQuantite);
        result.put("evolution", evolution);
        result.put("labels", labels);
        return result;
    }
} 