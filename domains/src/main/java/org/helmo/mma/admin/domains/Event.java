/*
* This record manages events
 */
package org.helmo.mma.admin.domains;

import java.time.LocalDateTime;

/*
* Constructeur
 */
public record Event(String idRoom, String matricule, LocalDateTime begin, LocalDateTime end, String description, String summary){
        /*private String idRoom;
    private String userMatricule;
    private LocalDateTime begin;
    private LocalDateTime end;
    private String description;
    private String summary;*/
        /*idRoom = idRoom;
        matricule = matricule;
        begin = begin;
        end = end;
        description = description; summary = summary;*/
}
