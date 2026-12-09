package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.Approbation;
import com.sarobidy.achat.domain.StatutApprobation;
import com.sarobidy.achat.domain.TypeDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ApprobationRepository extends JpaRepository<Approbation, Long> {
    List<Approbation> findByStatutOrderByDateCreationAsc(StatutApprobation statut);

    List<Approbation> findByTypeDocumentAndDocumentIdOrderByNiveauAsc(TypeDocument typeDocument, Long documentId);

    List<Approbation> findByDocumentIdAndTypeDocument(Long documentId, TypeDocument typeDocument);

    long countByStatut(StatutApprobation statut);

    long countByStatutAndNiveauIn(StatutApprobation statut, Collection<Integer> niveaux);

    List<Approbation> findByStatutAndNiveauInOrderByDateCreationAsc(StatutApprobation statut, Collection<Integer> niveaux);
}
