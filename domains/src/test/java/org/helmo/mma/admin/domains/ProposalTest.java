package org.helmo.mma.admin.domains;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import java.time.LocalTime;

class ProposalTest {
    private Proposal proposal1, proposal2, proposal3;
    private Slot slot1, slot2;
    private LocalDate date;

    @BeforeEach
    void setUp() {
        date = LocalDate.of(2023, 10, 25);
        slot1 = new Slot(LocalTime.of(9, 0), LocalTime.of(10, 0));
        slot2 = new Slot(LocalTime.of(10, 0), LocalTime.of(11, 0));
        proposal1 = new Proposal("Room1", date, slot1, 85.0);
        proposal2 = new Proposal("Room1", date, slot1, 85.0);
        proposal3 = new Proposal("Room2", date, slot2, 70.0);
    }

    @Test
    void should_initialize_fields_correctly() {
        assertEquals("Room1", proposal1.idRoom());
        assertEquals(date, proposal1.date());
        assertEquals(slot1, proposal1.slot());
        assertEquals(85.0, proposal1.score());
    }

    @Test
    void should_return_true_for_identical_proposals() {
        assertEquals(proposal1, proposal2);
    }

    @Test
    void should_return_false_for_different_idRoom() {
        Proposal differentIdRoomProposal = new Proposal("Room2", date, slot1, 85.0);
        assertNotEquals(proposal1, differentIdRoomProposal);
    }

    @Test
    void should_return_false_for_different_date() {
        Proposal differentDateProposal = new Proposal("Room1", date.plusDays(1), slot1, 85.0);
        assertNotEquals(proposal1, differentDateProposal);
    }

    @Test
    void should_return_false_for_different_slots() {
        Proposal differentSlotProposal = new Proposal("Room1", date, slot2, 85.0);
        assertNotEquals(proposal1, differentSlotProposal);
    }

    @Test
    void should_return_false_for_null_proposal() {
        assertNotEquals(proposal1, null);
    }

    @Test
    void should_return_false_for_different_class() {
        assertNotEquals(proposal1, "Some String");
    }

    @Test
    void should_be_consistent_with_eqaul() {
        assertEquals(proposal1.hashCode(), proposal2.hashCode());
    }

    @Test
    void should_return_positive_when_score_is_higher() {
        Proposal lowerScoreProposal = new Proposal("Room1", date, slot1, 60.0);
        assertTrue(proposal1.compareTo(lowerScoreProposal) < 0);
    }

    @Test
    void should_return_negative_when_score_is_lower() {
        Proposal higherScoreProposal = new Proposal("Room1", date, slot1, 90.0);
        assertTrue(proposal1.compareTo(higherScoreProposal) > 0);
    }

    @Test
    void should_return_zero_when_score_is_equal() {
        assertEquals(0, proposal1.compareTo(proposal2));
    }
}
