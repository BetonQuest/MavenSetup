package org.betonquest.parent.checkstyle.rules.namecheck;

/**
 * Checkstyle rule for local variable names.
 */
public final class LocalVariableNameCheck extends VariableNameCheck {

    public LocalVariableNameCheck() {
        super(VariableKind.LOCAL_VARIABLE);
    }
}
