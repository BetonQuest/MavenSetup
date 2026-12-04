package org.betonquest.parent.checkstyle.rules.namecheck;

/**
 * Checkstyle rule for method parameter names.
 */
public final class MethodParameterNameCheck extends VariableNameCheck {

    public MethodParameterNameCheck() {
        super(VariableKind.METHOD_PARAMETER);
    }
}
