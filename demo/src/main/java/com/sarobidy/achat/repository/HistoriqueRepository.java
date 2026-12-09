package com.sarobidy.achat.repository;

import com.sarobidy.achat.domain.Historique;
import com.sarobidy.achat.domain.TypeDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoriqueRepository extends JpaRepository<Historique, Long> {
    List<Historique> findAllByOrderByDateActionDesc();

    List<Historique> findTop300ByOrderByDateActionDesc();

    List<Historique> findByTypeDocumentAndDocumentIdOrderByDateActionDesc(TypeDocument typeDocument, Long documentId);
}
