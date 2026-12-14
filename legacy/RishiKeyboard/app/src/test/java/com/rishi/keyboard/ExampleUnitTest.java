package com.rishi.keyboard;

import org.junit.Test;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;

public class ExampleUnitTest {
    @Test
    public void prefixAndAtAreNotDuplicated() {
        assertEquals("@Rishi", AutoTypeComposer.tag("@", "Rishi"));
        assertEquals("TEAM@Rishi", AutoTypeComposer.tag("TEAM", "Rishi"));
        assertEquals("TEAM@Rishi", AutoTypeComposer.tag("TEAM@", "Rishi"));
    }

    @Test
    public void composeHonorsNameAndHeaderSwitches() {
        assertEquals("TEAM@Rishi Hello Welcome", AutoTypeComposer.composeLine(
                "TEAM", "Rishi", "Hello", "Welcome", true, true));
        assertEquals("Welcome", AutoTypeComposer.composeLine(
                "TEAM", "Rishi", "Hello", "Welcome", false, false));
    }

    @Test
    public void tagAllJoinsEveryImportedName() {
        assertEquals("@One @Two ", AutoTypeComposer.joinTags("@", Arrays.asList("One", "Two")));
    }
}
