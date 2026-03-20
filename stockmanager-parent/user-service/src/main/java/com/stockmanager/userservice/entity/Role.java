package com.stockmanager.userservice.entity;

import java.util.Set;

public enum Role {
    USER(Set.of(Permition.READ)),
    ADMIN(Set.of(Permition.READ, Permition.WRITE, Permition.DELETE));
    private Set<Permition> permition;
    Role(Set<Permition> permition) {
        this.permition = permition;
    }
    public Set<Permition> getPermition() {
        return permition;
    }
}
