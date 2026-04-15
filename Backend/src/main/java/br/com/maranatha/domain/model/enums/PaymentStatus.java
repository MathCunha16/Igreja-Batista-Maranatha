package br.com.maranatha.domain.model.enums;

public enum PaymentStatus {

    PENDING {
        @Override
        public boolean canTransitionTo(PaymentStatus newStatus) {
            return newStatus == PAID || newStatus == FAILED || newStatus == CANCELED;
        }
    },

    PAID {
        @Override
        public boolean canTransitionTo(PaymentStatus newStatus) {
            return newStatus == REFUNDED;
        }
    },

    FAILED {
        @Override
        public boolean canTransitionTo(PaymentStatus newStatus) {
            return false;
        }
    },

    REFUNDED {
        @Override
        public boolean canTransitionTo(PaymentStatus newStatus) {
            return false;
        }
    },

    CANCELED {
        @Override
        public boolean canTransitionTo(PaymentStatus newStatus) {
            return false;
        }
    };


    public abstract boolean canTransitionTo(PaymentStatus newStatus);
}
