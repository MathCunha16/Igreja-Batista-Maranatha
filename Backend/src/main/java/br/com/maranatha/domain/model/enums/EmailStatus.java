package br.com.maranatha.domain.model.enums;

public enum EmailStatus {

    /**
     * Initial internal application state (Outbox).
     * The email has been saved to the database and is waiting to be processed.
     */
    PENDING {
        @Override
        public boolean canTransitionTo(EmailStatus newStatus) {
            return newStatus == PROCESSING
                    || newStatus == FAILED
                    || newStatus == INVALID;
        }
    },

    /**
     * The system (scheduler or listener) has picked up the email and is attempting to send it via SMTP.
     */
    PROCESSING {
        @Override
        public boolean canTransitionTo(EmailStatus newStatus) {
            return newStatus == SENT
                    || newStatus == FAILED;
        }
    },

    /**
     * Sent: Triggered when the email is dispatched (accepted by the provider).
     */
    SENT {
        @Override
        public boolean canTransitionTo(EmailStatus newStatus) {
            return newStatus == DELIVERED
                    || newStatus == DEFERRED
                    || newStatus == SOFT_BOUNCE
                    || newStatus == HARD_BOUNCE
                    || newStatus == BLOCKED
                    || newStatus == FAILED;
        }
    },

    /**
     * Delivered: Triggered when the email is placed in the recipient's inbox.
     */
    DELIVERED {
        @Override
        public boolean canTransitionTo(EmailStatus newStatus) {
            return newStatus == UNIQUE_OPENED
                    || newStatus == UNSUBSCRIBED
                    || newStatus == BLOCKED; // Can be marked as spam after delivery
        }
    },

    /**
     * Unique opened: Triggered when the email is opened for the first time.
     */
    UNIQUE_OPENED {
        @Override
        public boolean canTransitionTo(EmailStatus newStatus) {
            return newStatus == UNSUBSCRIBED
                    || newStatus == BLOCKED;
        }
    },

    /**
     * Deferred: Triggered when the recipient's inbox temporarily refuses delivery.
     * The provider (e.g., Brevo) will continue trying to deliver it.
     */
    DEFERRED {
        @Override
        public boolean canTransitionTo(EmailStatus newStatus) {
            return newStatus == DELIVERED
                    || newStatus == SOFT_BOUNCE
                    || newStatus == HARD_BOUNCE
                    || newStatus == FAILED;
        }
    },

    /**
     * Soft bounce: Triggered when the email server is temporarily unavailable or full.
     * Can eventually evolve into a success or a definitive failure.
     */
    SOFT_BOUNCE {
        @Override
        public boolean canTransitionTo(EmailStatus newStatus) {
            return newStatus == DELIVERED
                    || newStatus == HARD_BOUNCE
                    || newStatus == FAILED;
        }
    },

    /**
     * Hard bounce: Triggered when the recipient's inbox definitively rejects the email.
     * (Terminal State)
     */
    HARD_BOUNCE {
        @Override
        public boolean canTransitionTo(EmailStatus newStatus) {
            return false;
        }
    },

    /**
     * Invalid: Triggered when the recipient's address is not valid.
     * (Terminal State)
     */
    INVALID {
        @Override
        public boolean canTransitionTo(EmailStatus newStatus) {
            return false;
        }
    },

    /**
     * Blocked: Triggered when the email is marked as spam (complaint).
     * (Terminal State)
     */
    BLOCKED {
        @Override
        public boolean canTransitionTo(EmailStatus newStatus) {
            return false;
        }
    },

    /**
     * Unsubscribed: Triggered when a recipient is added to your blocklist.
     * (Terminal State)
     */
    UNSUBSCRIBED {
        @Override
        public boolean canTransitionTo(EmailStatus newStatus) {
            return false;
        }
    },

    /**
     * Error: Triggered when a server error (internal or provider) is generated.
     * Can be reprocessed by the application's Scheduler, returning to PENDING/PROCESSING.
     */
    FAILED {
        @Override
        public boolean canTransitionTo(EmailStatus newStatus) {
            return newStatus == PENDING
                    || newStatus == PROCESSING;
        }
    };

    /**
     * Validates if the current status can transition to the new status.
     *
     * @param newStatus The next status to be applied.
     * @return true if the transition is valid within the state machine logic.
     */
    public abstract boolean canTransitionTo(EmailStatus newStatus);
}