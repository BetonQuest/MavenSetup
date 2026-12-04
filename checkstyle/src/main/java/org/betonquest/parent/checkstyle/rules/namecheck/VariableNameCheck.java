package org.betonquest.parent.checkstyle.rules.namecheck;

import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

/**
 * Base Checkstyle adapter for validating a single variable declaration kind.
 */
public abstract class VariableNameCheck extends AbstractCheck {

    /**
     * Shared naming rules for this check's declaration kind.
     */
    private final VariableNameRules nameRules = new VariableNameRules();

    /**
     * The kind of variable to check.
     */
    private final VariableKind variableKind;

    public VariableNameCheck(VariableKind variableKind) {
        this.variableKind = variableKind;
    }

    /**
     * Sets the type-name pattern that selects declarations for validation.
     *
     * @param pattern pattern used to select declared types
     */
    public final void setIncludePattern(final String pattern) {
        nameRules.setIncludePattern(pattern);
    }

    /**
     * Sets the type-name pattern that excludes declarations from validation.
     *
     * @param pattern pattern used to exclude declared types
     */
    public final void setExcludePattern(final String pattern) {
        nameRules.setExcludePattern(pattern);
    }

    /**
     * Sets whether declarations with generic types are ignored.
     *
     * @param ignoreGenericTypes whether generic declarations are skipped
     */
    public final void setIgnoreGenericTypes(final boolean ignoreGenericTypes) {
        nameRules.setIgnoreGenericTypes(ignoreGenericTypes);
    }

    @Override
    public final int[] getDefaultTokens() {
        return switch (variableKind) {
            case CONSTRUCTOR_PARAMETER, METHOD_PARAMETER -> new int[]{TokenTypes.PARAMETER_DEF};
            case CONSTANT -> new int[]{TokenTypes.VARIABLE_DEF,
                    TokenTypes.ENUM_CONSTANT_DEF};
            case FIELD, LOCAL_VARIABLE -> new int[]{TokenTypes.VARIABLE_DEF};
        };
    }

    @Override
    public final int[] getAcceptableTokens() {
        return getDefaultTokens();
    }

    @Override
    public final int[] getRequiredTokens() {
        return new int[0];
    }

    @Override
    public final void visitToken(final DetailAST ast) {
        final VariableNameRules.Violation violation =
                nameRules.validate(ast, variableKind);
        if (violation != null) {
            log(ast, "variable.name", violation.name(), violation.typeName(),
                    violation.kind());
        }
    }

}
