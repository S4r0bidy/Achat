package com.sarobidy.achat.service;

import com.sarobidy.achat.domain.AuditLog;
import com.sarobidy.achat.domain.Historique;
import com.sarobidy.achat.domain.TypeDocument;
import com.sarobidy.achat.domain.Utilisateur;
import com.sarobidy.achat.repository.AuditLogRepository;
import com.sarobidy.achat.repository.HistoriqueRepository;
import com.sarobidy.achat.repository.UtilisateurRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Centralise la tracabilite : historique metier et journal d'audit. */
@Service
public class AuditService {

    private final HistoriqueRepository historiques;
    private final AuditLogRepository audits;
    private final UtilisateurRepository utilisateurs;

    public AuditService(HistoriqueRepository historiques, AuditLogRepository audits, UtilisateurRepository utilisateurs) {
        this.historiques = historiques;
        this.audits = audits;
        this.utilisateurs = utilisateurs;
    }

    public String identifiantCourant() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return "systeme";
        }
        return auth.getName();
    }

    public Utilisateur utilisateurCourant() {
        return utilisateurs.findByIdentifiantRh(identifiantCourant())
                .orElseThrow(() -> new IllegalStateException("Utilisateur courant introuvable"));
    }

    public Optional<Utilisateur> utilisateurCourantOptional() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return Optional.empty();
        }
        return utilisateurs.findByIdentifiantRh(auth.getName());
    }

    @Transactional
    public void historique(TypeDocument type, Long documentId, String reference, String action,
                           String ancienEtat, String nouvelEtat, String motif) {
        historiques.save(new Historique(type, documentId, reference, action, ancienEtat, nouvelEtat,
                identifiantCourant(), motif));
    }

    @Transactional
    public void audit(String action, String cible, String details) {
        audits.save(new AuditLog(identifiantCourant(), action, cible, details));
    }

    public List<Historique> historiqueDocument(TypeDocument type, Long documentId) {
        return historiques.findByTypeDocumentAndDocumentIdOrderByDateActionDesc(type, documentId);
    }

    public List<Historique> derniersHistoriques() {
        return historiques.findTop300ByOrderByDateActionDesc();
    }

    public List<AuditLog> derniersAudits() {
        return audits.findTop300ByOrderByDateActionDesc();
    }
}
