package examen.ism.pattern.mapper;

import examen.ism.pattern.dto.TransactionResponse;
import examen.ism.pattern.dto.WalletResponse;
import examen.ism.pattern.model.Wallet;
import examen.ism.pattern.model.WalletEvent;

public final class WalletMapper {

    private WalletMapper() {
    }

    public static WalletResponse toResponse(Wallet wallet) {
        return new WalletResponse(
                wallet.getId(),
                wallet.getCode(),
                wallet.getOwner() != null ? wallet.getOwner().getPhoneNumber() : null,
                wallet.getCurrency(),
                wallet.getBalance(),
                wallet.getCreatedAt()
        );
    }

    public static TransactionResponse toTransactionResponse(WalletEvent event) {
        return new TransactionResponse(
                event.getId(),
                event.getEventType(),
                event.getAmount(),
                event.getStatus(),
                event.getMetadata(),
                event.getCreatedAt()
        );
    }
}
