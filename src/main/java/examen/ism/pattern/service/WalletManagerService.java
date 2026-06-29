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
 * - Ouvert/Fermé (OCP) : ❌ Modification directe pour ajouter features
 * - Inversion dépendances (DIP) : ❌ Couplé à Stripe/Twilio/Minio
 * 
 * La nouvelle architecture respecte SOLID:
 * - Dependency Injection via constructeur
 * - Interfaces pour découpler l'infrastructure
 * - Services métier isolés et testables
 * 
 * Voir: WalletServiceImpl pour l'implémentation actuelle
 */
@Deprecated(forRemoval = true)
public class WalletManagerService {
    // Legacy monolithic implementation - DO NOT USE
    // Use WalletServiceImpl instead
}
