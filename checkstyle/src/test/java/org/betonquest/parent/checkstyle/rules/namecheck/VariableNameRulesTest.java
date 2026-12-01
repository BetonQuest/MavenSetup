package org.betonquest.parent.checkstyle.rules.namecheck;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VariableNameRulesTest {

    @Test
    void includeAndExcludePatternsSelectTypesForValidation() {
        final VariableNameRules rules = new VariableNameRules();
        rules.setIncludePattern("Logger.*");

        assertFalse(rules.isValidName("unrelated", "Logger"));
        assertTrue(rules.isValidName("logger", "LoggerFactory"));
        assertTrue(rules.isValidName("unrelated", "OtherType"));

        final VariableNameRules excludeOnly = new VariableNameRules();
        excludeOnly.setExcludePattern("LoggerFactory");

        assertFalse(excludeOnly.isValidName("unrelated", "Logger"));
        assertTrue(excludeOnly.isValidName("unrelated", "LoggerFactory"));
        assertTrue(new VariableNameRules().isValidName("unrelated", "Logger"));
    }

    @Test
    void genericDuplicateAndUntypedDeclarationsUseTheirConfiguredRules() {
        final VariableNameRules rules = new VariableNameRules();
        rules.setIncludePattern(".*");
        rules.setIgnoreGenericTypes(true);

        assertTrue(rules.isValidName("unrelated", "List", true, false));
        assertFalse(rules.isValidName("unrelated", "LoggerFactory", false, false));
        assertTrue(rules.isValidName("firstLogger", "Logger", false, true));
        assertFalse(rules.isValidName("logger", "Logger", false, true));
        assertTrue(rules.isValidName("unrelated", null));
    }
}
