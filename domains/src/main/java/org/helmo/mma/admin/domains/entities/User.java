/*
 * This class manages users
 */
package org.helmo.mma.admin.domains.entities;

import java.util.Objects;
public record User(String name, String matricule, String email){
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(name, user.name) && Objects.equals(matricule, user.matricule) && Objects.equals(email, user.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, matricule, email);
    }

    @Override
    public String toString(){
        return matricule + " " + name + " " + email;
    }
}

