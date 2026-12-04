package org.betonquest.parent.checkstyle.rules.namecheck;

/**
 * Checkstyle rule for constructor parameter names.
 */
public final class ConstructorParameterNameCheck extends VariableNameCheck {

    public ConstructorParameterNameCheck() {
        super(VariableKind.CONSTRUCTOR_PARAMETER);
    }
}
