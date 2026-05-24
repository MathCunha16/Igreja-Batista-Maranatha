package br.com.maranatha.application.event.user;

import br.com.maranatha.domain.model.User;

public record UserRegisteredEvent(User createdUser) {
}

