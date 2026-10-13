package hu.nye.progtech.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PositionTest {

    @Test
    void testPositionCreationAndGetters() {
        Position position = new Position(2, 4);

        assertEquals(2, position.row());
        assertEquals(4, position.col());
    }

    @Test
    void testPositionEqualsAndHashCode() {
        Position pos1 = new Position(1, 3);
        Position pos2 = new Position(1, 3);
        Position pos3 = new Position(2, 3);

        assertEquals(pos1, pos2);
        assertEquals(pos1.hashCode(), pos2.hashCode());
        assertNotEquals(pos1, pos3);
    }

    @Test
    void testPositionToString() {
        Position position = new Position(1, 2);
        assertTrue(position.toString().contains("1"));
        assertTrue(position.toString().contains("2"));
    }
}
