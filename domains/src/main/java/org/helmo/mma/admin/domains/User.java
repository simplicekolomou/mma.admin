/*
 * This class manages users
 */
package org.helmo.mma.admin.domains;

public class User {
    private String name;
    private String matricule;
    private String email;

    /*
    * Constructor
     */
    public User(String name, String matricule, String email){
        name = name;
        matricule = matricule;
        email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
    @Override
    public String toString(){
        return matricule + " " + name + " " + email;
    }
}
