package org.betonquest.parent.checkstyle.rules.namecheck;

/**
 * Checkstyle rule for constant names.
 */
public final class ConstantNameCheck extends VariableNameCheck {

    public ConstantNameCheck() {
        super(VariableKind.CONSTANT);
    }
}
