package com.example.alphaproject;

import org.junit.Test;

import static org.junit.Assert.assertTrue;

public class OnitamaChatPromptTest {
    @Test
    public void systemPromptGroundsTheRulesAndLimitsScopeAndLength() {
        String prompt = OnitamaChatPrompt.systemInstruction();
        assertTrue(prompt.contains("Always answer in Hebrew"));
        assertTrue(prompt.contains("capturing the opposing Master"));
        assertTrue(prompt.contains("opposing temple square"));
        assertTrue(prompt.contains("two short sentences"));
        assertTrue(prompt.contains("אני עונה רק על שאלות על אוניטמה."));
    }

    @Test
    public void passRequiresBothCardsToHaveNoLegalMoves() {
        String prompt = OnitamaChatPrompt.systemInstruction();
        assertTrue(prompt.contains("If neither card"));
        assertTrue(prompt.contains("still exchange one chosen card"));
    }
}

