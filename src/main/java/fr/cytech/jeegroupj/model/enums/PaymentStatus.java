package fr.cytech.jeegroupj.model.enums;

public enum PaymentStatus {
    PENDING,
    LATE,
    DONE;

    @Override
    public String toString() {
        return switch (this) {
            case PENDING -> "EN_ATTENTE";
            case LATE -> "EN_RETARD";
            case DONE -> "EFFECTUE";
        };
    }
}
