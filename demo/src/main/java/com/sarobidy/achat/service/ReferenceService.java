package com.sarobidy.achat.service;

import org.springframework.stereotype.Service;

import java.time.Year;
import java.util.function.Predicate;

@Service
public class ReferenceService {

    public String suivante(String prefixe, Predicate<String> existeDeja) {
        int annee = Year.now().getValue();
        int sequence = 1;
        String reference;
        do {
            reference = prefixe + "-" + annee + "-" + String.format("%04d", sequence++);
        } while (existeDeja.test(reference));
        return reference;
    }
}
