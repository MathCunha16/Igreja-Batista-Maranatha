package br.com.maranatha.domain.model.enums;

public enum BillingStatus {

    PENDING {
        @Override
        public boolean canTransitionTo(BillingStatus newStatus) {
            return newStatus == PAID || newStatus == FAILED || newStatus == CANCELED;
        }
    },

    PAID {
        @Override
        public boolean canTransitionTo(BillingStatus newStatus) {
            return newStatus == REFUND_REQUESTED;
        }
    },

    FAILED {
        @Override
        public boolean canTransitionTo(BillingStatus newStatus) {
            return false;
        }
    },

    REFUND_REQUESTED {
        @Override
        public boolean canTransitionTo(BillingStatus newStatus) {
            return newStatus == PROCESSING_REFUND || newStatus == REFUNDED;
        }
    },

    PROCESSING_REFUND {
        @Override
        public boolean canTransitionTo(BillingStatus newStatus) {
            return newStatus == REFUNDED || newStatus == PAID;
        }
    },

    REFUNDED {
        @Override
        public boolean canTransitionTo(BillingStatus newStatus) {
            return false;
        }
    },

    CANCELED {
        @Override
        public boolean canTransitionTo(BillingStatus newStatus) {
            return false;
        }
    };

    public abstract boolean canTransitionTo(BillingStatus newStatus);
}
