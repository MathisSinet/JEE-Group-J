package fr.cytech.jeegroupj.dao;

import fr.cytech.jeegroupj.model.Payment;

public class PaymentDAO extends GenericDAO<Payment> {
    public PaymentDAO() {
        super(Payment.class);
    }
}
