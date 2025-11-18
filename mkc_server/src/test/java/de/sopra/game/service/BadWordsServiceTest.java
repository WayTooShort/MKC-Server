package de.sopra.game.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BadWordsServiceTest {

    @Test
    void test_safe_for_work_message_should_return_true() {

        String message = "good message";
        String badWordsUrl = "https://bw-1.bad-words.de/check";

        boolean result = BadWordsService.isSafeForWork(message, badWordsUrl);

        assertTrue(result);
    }

    @Test
    void test_not_safe_for_work_message_should_return_false() {

        String message = "ugly message";
        String badWordsUrl = "https://bw-1.bad-words.de/check";

        boolean result = BadWordsService.isSafeForWork(message, badWordsUrl);

        assertFalse(result);
    }
}