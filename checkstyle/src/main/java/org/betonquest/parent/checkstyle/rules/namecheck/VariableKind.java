package org.betonquest.parent.checkstyle.rules.namecheck;

/**
 * The kind of declaration being checked.
 */
public enum VariableKind {
    /**
     * A constructor parameter.
     */
    CONSTRUCTOR_PARAMETER,
    /**
     * A method parameter.
     */
    METHOD_PARAMETER,
    /**
     * A constant field.
     */
    CONSTANT,
    /**
     * A non-constant field.
     */
    FIELD,
    /**
     * A local variable.
     */
    LOCAL_VARIABLE
}
