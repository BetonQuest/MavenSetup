package org.betonquest.parent.checkstyle.rules.namecheck;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Validates variable names against configured type names.
 */
final class VariableNameRules {

    /**
     * Type names selected for validation.
     */
    private Pattern includePattern;

    /**
     * Type names excluded from validation.
     */
    private Pattern excludePattern;

    /**
     * Whether generic declarations are skipped.
     */
    private boolean ignoreGenericTypes;

    void setIncludePattern(final String pattern) {
        includePattern = Pattern.compile(pattern);
    }

    void setExcludePattern(final String pattern) {
        excludePattern = Pattern.compile(pattern);
    }

    void setIgnoreGenericTypes(final boolean ignoreGenerics) {
        ignoreGenericTypes = ignoreGenerics;
    }

    boolean isValidName(final String name, final String typeName) {
        return isValidName(name, typeName, false, false);
    }

    boolean isValidName(final String name, final String typeName,
                        final boolean hasGenericType,
                        final boolean duplicateType) {
        if (typeName == null
                || ignoreGenericTypes && hasGenericType
                || includePattern == null && excludePattern == null) {
            return true;
        }
        if ((includePattern != null
                && !includePattern.matcher(typeName).matches())
                || excludePattern != null
                && excludePattern.matcher(typeName).matches()) {
            return true;
        }
        final String normalizedTypeName = normalizeName(typeName);
        final String normalizedVariableName = normalizeName(name);
        return duplicateType
                ? normalizedVariableName.contains(normalizedTypeName)
                && !normalizedVariableName.equals(normalizedTypeName)
                : normalizedTypeName.contains(normalizedVariableName);
    }

    Violation validate(final DetailAST ast,
                       final VariableKind kind) {
        if (!isVariableKind(ast, kind)) {
            return null;
        }
        final DetailAST identifier = ast.findFirstToken(TokenTypes.IDENT);
        if (identifier == null) {
            return null;
        }
        final String name = identifier.getText();
        final String typeName = getTypeName(ast);
        final boolean hasGenericType = hasGenericType(ast);
        final boolean duplicateType = hasDuplicateType(ast, kind, typeName);
        if (isValidName(name, typeName, hasGenericType, duplicateType)) {
            return null;
        }
        return new Violation(name, typeName, kind);
    }

    private boolean isVariableKind(final DetailAST ast,
                                   final VariableKind kind) {
        if (kind == VariableKind.CONSTRUCTOR_PARAMETER
                || kind == VariableKind.METHOD_PARAMETER) {
            if (ast.getType() != TokenTypes.PARAMETER_DEF
                    || ast.getParent() == null
                    || ast.getParent().getType() != TokenTypes.PARAMETERS
                    || ast.getParent().getParent() == null) {
                return false;
            }
            final int ownerType = ast.getParent().getParent().getType();
            return kind == VariableKind.CONSTRUCTOR_PARAMETER
                    ? ownerType == TokenTypes.CTOR_DEF
                    : ownerType == TokenTypes.METHOD_DEF;
        }
        if (ast.getType() == TokenTypes.ENUM_CONSTANT_DEF) {
            return kind == VariableKind.CONSTANT;
        }
        if (ast.getType() != TokenTypes.VARIABLE_DEF
                || ast.getParent() == null) {
            return false;
        }
        final boolean classMember =
                ast.getParent().getType() == TokenTypes.OBJBLOCK;
        final boolean constant = classMember
                && hasModifier(ast, TokenTypes.LITERAL_STATIC)
                && hasModifier(ast, TokenTypes.FINAL);
        return switch (kind) {
            case CONSTANT -> constant;
            case FIELD -> classMember && !constant;
            case LOCAL_VARIABLE -> !classMember;
            default -> false;
        };
    }

    private boolean hasDuplicateType(final DetailAST ast,
                                     final VariableKind kind,
                                     final String typeName) {
        if (typeName == null) {
            return false;
        }
        final boolean classScope = kind == VariableKind.FIELD
                || kind == VariableKind.CONSTANT;
        DetailAST scope = ast;
        while (scope != null
                && !(classScope ? isTypeDefinition(scope)
                : isCallable(scope))) {
            scope = scope.getParent();
        }
        if (scope == null && !classScope) {
            scope = ast;
            while (scope != null && !isTypeDefinition(scope)) {
                scope = scope.getParent();
            }
        }
        return scope != null
                && countTypeDeclarations(scope, scope, typeName, classScope)
                > 1;
    }

    private int countTypeDeclarations(final DetailAST ast,
                                      final DetailAST scope,
                                      final String typeName,
                                      final boolean classScope) {
        if (ast != scope && isScopeBoundary(ast, classScope)) {
            return 0;
        }
        if (ast.getType() == TokenTypes.OBJBLOCK
                && ast.getParent() != scope) {
            return 0;
        }
        int count = isVariableDeclaration(ast)
                && typeName.equals(getTypeName(ast)) ? 1 : 0;
        DetailAST child = ast.getFirstChild();
        while (child != null) {
            count += countTypeDeclarations(child, scope, typeName, classScope);
            child = child.getNextSibling();
        }
        return count;
    }

    private boolean isVariableDeclaration(final DetailAST ast) {
        return ast.getType() == TokenTypes.PARAMETER_DEF
                || ast.getType() == TokenTypes.VARIABLE_DEF
                || ast.getType() == TokenTypes.ENUM_CONSTANT_DEF;
    }

    private boolean isScopeBoundary(final DetailAST ast,
                                    final boolean classScope) {
        if (isTypeDefinition(ast)) {
            return true;
        }
        if (classScope) {
            return ast.getType() == TokenTypes.METHOD_DEF
                    || ast.getType() == TokenTypes.CTOR_DEF
                    || ast.getType() == TokenTypes.STATIC_INIT
                    || ast.getType() == TokenTypes.INSTANCE_INIT
                    || ast.getType() == TokenTypes.LAMBDA;
        }
        return isCallable(ast);
    }

    private boolean isTypeDefinition(final DetailAST ast) {
        return ast.getType() == TokenTypes.CLASS_DEF
                || ast.getType() == TokenTypes.INTERFACE_DEF
                || ast.getType() == TokenTypes.ENUM_DEF
                || ast.getType() == TokenTypes.ANNOTATION_DEF
                || ast.getType() == TokenTypes.RECORD_DEF;
    }

    private boolean isCallable(final DetailAST ast) {
        return ast.getType() == TokenTypes.METHOD_DEF
                || ast.getType() == TokenTypes.CTOR_DEF
                || ast.getType() == TokenTypes.LAMBDA;
    }

    private boolean hasGenericType(final DetailAST ast) {
        final DetailAST type = ast.findFirstToken(TokenTypes.TYPE);
        return type != null && containsToken(type, TokenTypes.TYPE_ARGUMENTS);
    }

    private boolean containsToken(final DetailAST ast, final int tokenType) {
        if (ast.getType() == tokenType) {
            return true;
        }
        DetailAST child = ast.getFirstChild();
        while (child != null) {
            if (containsToken(child, tokenType)) {
                return true;
            }
            child = child.getNextSibling();
        }
        return false;
    }

    private String getTypeName(final DetailAST ast) {
        final DetailAST type = ast.findFirstToken(TokenTypes.TYPE);
        if (type == null) {
            return null;
        }
        DetailAST typeName = type.getFirstChild();
        while (typeName != null
                && typeName.getType() != TokenTypes.DOT
                && typeName.getType() != TokenTypes.IDENT) {
            typeName = typeName.getFirstChild();
        }
        while (typeName != null && typeName.getType() == TokenTypes.DOT) {
            typeName = typeName.getLastChild();
        }
        return typeName != null && typeName.getType() == TokenTypes.IDENT
                ? typeName.getText() : null;
    }

    private boolean hasModifier(final DetailAST ast, final int modifierType) {
        final DetailAST modifiers = ast.findFirstToken(TokenTypes.MODIFIERS);
        return modifiers != null
                && modifiers.findFirstToken(modifierType) != null;
    }

    private String normalizeName(final String name) {
        return name.replace("_", "").toLowerCase(Locale.ROOT);
    }

    /**
     * @param name     Name of the declaration that violated the rule.
     * @param typeName Declared type of the invalid variable.
     * @param kind     Kind of declaration that violated the rule.
     */
    record Violation(String name, String typeName,
                     VariableKind kind) {
    }
}
