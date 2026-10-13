package hu.nye.progtech.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class OrientationTest {

    @Test
    void testOrientationValues() {
        assertEquals(Orientation.HORIZONTAL, Orientation.valueOf("HORIZONTAL"));
        assertEquals(Orientation.VERTICAL, Orientation.valueOf("VERTICAL"));
        assertEquals(2, Orientation.values().length);
    }
}
