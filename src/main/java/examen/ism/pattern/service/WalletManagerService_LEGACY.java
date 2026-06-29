package examen.ism.pattern.service;

/**
 * ⚠️ LEGACY CLASS - DEPRECATED
 * 
 * Cette classe a été remplacée par l'architecture propre suivante:
 * - IWalletService (interface de contrat)
 * - WalletServiceImpl (implémentation principale)
 * 
 * WalletManagerService était une GOD CLASS qui violait SOLID:
 * - Responsabilité unique (SRP) : ❌ Gère 8+ responsabilités
 * - Ouvert/Fermé (OCP) : ❌ Dépend de Stripe/Twilio/Minio directement
 * - Inversion dépendances (DIP) : ❌ Couplé aux implémentations
 * 
 * La nouvelle architecture utilise:
 * - Dependency Injection via constructeur
 * - Interfaces pour découpler l'infrastructure
 * - Services métier isolés et testables
 * 
 * Conservé à titre historique uniquement.
 */
@Deprecated(forRemoval = true)
public class WalletManagerService_LEGACY {
    // Voir WalletServiceImpl pour l'implémentation actuelle
}
