# Strategie de branches

Ce projet suit une organisation de type Git Flow simplifiee, conformement aux consignes du sujet.

## Branches principales

- `main` : branche stable, reservee au livrable final.
- `develop` : branche d'integration. Elle contient uniquement les endpoints termines et testes.

## Regle de developpement

Chaque endpoint ou groupe fonctionnel tres proche doit etre developpe dans une branche `feature/...` creee depuis `develop`.

Une branche `feature/...` est fusionnee dans `develop` uniquement lorsque :

- l'endpoint compile ;
- la logique metier est terminee ;
- les tests ou validations manuelles sont passes ;
- le code respecte l'architecture du projet.

## Branches feature prevues

### Initialisation

- `feature/project-setup`
- `feature/database-config`
- `feature/api-response-exceptions`

### Wallet API

- `feature/wallet-seeder`
- `feature/create-wallet`
- `feature/list-wallets`
- `feature/get-wallet-by-phone`
- `feature/get-wallet-balance`
- `feature/deposit-wallet`
- `feature/withdraw-wallet`
- `feature/transfer-wallet`
- `feature/pay-current-invoice`
- `feature/pay-specific-invoices`
- `feature/wallet-transactions-history`

### Payment Service / Client externe

- `feature/payment-client`
- `feature/payment-seed-invoices`
- `feature/current-unpaid-invoices`
- `feature/current-unpaid-invoices-by-unit`
- `feature/unpaid-invoices-by-period`

## Workflow recommande

```bash
git checkout develop
git pull origin develop
git checkout -b feature/nom-endpoint

# developpement + tests

git add .
git commit -m "feat: implement nom endpoint"
git checkout develop
git merge feature/nom-endpoint
git push origin develop
git push origin feature/nom-endpoint
```

Les branches `feature/...` restent disponibles sur GitHub pour prouver que chaque endpoint a ete developpe separement.
