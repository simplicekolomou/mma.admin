package org.helmo.mma.admin.domains;
import java.time.LocalDate;
import java.util.Objects;

public record Proposal (String idRoom, LocalDate date, Slot slot, double score) implements Comparable<Proposal>{
    @Override
    public boolean equals(Object o) {
        if (this == o){
            return true;
        }
        if (o == null || getClass() != o.getClass()){
            return false;
        }
        Proposal proposal = (Proposal) o;
        return idRoom.equals(proposal.idRoom) && date.equals(proposal.date) &&
                slot.equals(proposal.slot);
    }

    @Override
    public int hashCode() {
        return Objects.hash(slot, score);
    }

    @Override
    public int compareTo(Proposal other) {
        int dateComparison = this.date.compareTo(other.date);
        if (dateComparison != 0) {
            return dateComparison;
        }

        return Double.compare(other.score, this.score);
    }
}
