package fr.cytech.jeegroupj.model.enums;

public enum PaymentMethod {
    CASH,
    CHECK,
    TRANSFER;

    public String getCode() { return name(); }

    @Override
    public String toString() {
        return switch (this) {
            case CASH -> "Espèces";
            case CHECK -> "Chèque";
            case TRANSFER -> "Virement";
        };
    }
}
