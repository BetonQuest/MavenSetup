package org.betonquest.parent.checkstyle.rules.namecheck;

/**
 * Checkstyle rule for field names.
 */
public final class FieldNameCheck extends VariableNameCheck {

    public FieldNameCheck() {
        super(VariableKind.FIELD);
    }
}
