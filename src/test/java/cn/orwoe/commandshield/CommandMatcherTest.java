package cn.orwoe.commandshield;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommandMatcherTest {
    @Test
    void blocksNamespacedAliasesAndCaseVariants() {
        CommandMatcher matcher = new CommandMatcher(List.of("plugins", "help"), List.of());

        assertTrue(matcher.isBlocked("/plugins"));
        assertTrue(matcher.isBlocked("/plUgInS"));
        assertTrue(matcher.isBlocked("/bukkit:plugins"));
        assertTrue(matcher.isBlocked("/minecraft:help some-topic"));
        assertTrue(matcher.isBlocked("//bukkit:plugins"));
    }

    @Test
    void supportsWholeNamespaceBlocking() {
        CommandMatcher matcher = new CommandMatcher(List.of(), List.of("bukkit"));

        assertTrue(matcher.isBlocked("/bukkit:plugins"));
        assertTrue(matcher.isBlocked("bukkit:help"));
        assertFalse(matcher.isBlocked("/minecraft:help"));
    }

    @Test
    void doesNotBlockCommandsWithBlockedWordsOnlyInArguments() {
        CommandMatcher matcher = new CommandMatcher(List.of("plugins"), List.of());

        assertFalse(matcher.isBlocked("/say plugins"));
        assertFalse(matcher.isBlocked("/home"));
        assertFalse(matcher.isBlocked("/"));
        assertFalse(matcher.isBlocked(null));
    }
}
