package org.betonquest.parent.checkstyle.rules.namecheck;

import com.puppycrawl.tools.checkstyle.Checker;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.api.CheckstyleException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VariableNameCheckTest {

    @Test
    void checksEveryVariableKind(@TempDir final Path tempDir)
            throws IOException, CheckstyleException {
        final File sourceFile = tempDir.resolve("Sample.java").toFile();
        Files.writeString(sourceFile.toPath(), """
                package sample;

                class Sample {
                    static class BetonquestLoggerFactory {
                    }

                    static final BetonquestLoggerFactory BETONQUEST_LOGGER_FACTORY_LOG = null;
                    static final BetonquestLoggerFactory UNRELATED_CONSTANT = null;
                    BetonquestLoggerFactory betonquestLoggerFactoryLogger;
                    BetonquestLoggerFactory unrelatedField;

                    Sample(final BetonquestLoggerFactory betonquestLoggerFactoryLogger,
                           final BetonquestLoggerFactory unrelatedConstructorParameter,
                           final int unrelatedPrimitive) {
                    }

                    void method(final BetonquestLoggerFactory betonquestLoggerFactoryLogger,
                                final BetonquestLoggerFactory unrelatedMethodParameter) {
                        final BetonquestLoggerFactory betonquestLoggerFactoryLog = null;
                        final BetonquestLoggerFactory unrelatedLocalVariable = null;
                        final java.util.function.Consumer<BetonquestLoggerFactory> consumer =
                                (BetonquestLoggerFactory unrelatedLambdaParameter) -> { };
                    }
                }
                """);

        assertEquals(5, runChecks(sourceFile,
                check("ConstructorParameterNameCheck", "includePattern", "BetonquestLoggerFactory"),
                check("MethodParameterNameCheck", "includePattern", "BetonquestLoggerFactory"),
                check("ConstantNameCheck", "includePattern", "BetonquestLoggerFactory"),
                check("FieldNameCheck", "includePattern", "BetonquestLoggerFactory"),
                check("LocalVariableNameCheck", "includePattern", "BetonquestLoggerFactory")));
    }

    @Test
    void duplicateTypesRequireTypeNamesAndRespectScopes(@TempDir final Path tempDir)
            throws IOException, CheckstyleException {
        final File sourceFile = tempDir.resolve("Sample.java").toFile();
        Files.writeString(sourceFile.toPath(), """
                class Sample {
                    static class Logger { }
                    static class Component { }

                    Logger logger;
                    Logger firstLogger;
                    Logger secondLogger;

                    void multiple(Logger firstLogger, Logger secondLogger) { }
                    void single(Logger logger) { }
                    void splitWidth(Component component, int maxLineWidth) { }
                    void combine(Component firstComponent, Component secondComponent) { }
                    void splitWidth(Component toBeSplit, int maxLineWidth, long width) { }
                }
                """);

        assertEquals(2, runChecks(sourceFile,
                check("MethodParameterNameCheck", "includePattern", "Logger|Component"),
                check("FieldNameCheck", "includePattern", "Logger")));
    }

    @Test
    void patternsGenericsAndCheckKindsControlValidation(@TempDir final Path tempDir)
            throws IOException, CheckstyleException {
        final File sourceFile = tempDir.resolve("Sample.java").toFile();
        Files.writeString(sourceFile.toPath(), """
                import java.util.List;

                class Sample {
                    static class Logger { }
                    static class LoggerFactory { }
                    static class BetonQuestLogger { }
                    static class BetonQuestLoggerFactory { }
                    static class Processor { }
                    static class OtherType { }

                    static final Logger unrelatedConstant = null;
                    Logger unrelatedField;

                    Sample(BetonQuestLogger unrelatedLogger,
                           BetonQuestLoggerFactory unrelatedFactory,
                           Processor unrelatedProcessor,
                           OtherType unrelatedOther) { }

                    void method(LoggerFactory unrelated,
                                List<LoggerFactory> unrelatedGeneric) { }
                }
                """);

        assertEquals(5, runChecks(sourceFile,
                check("FieldNameCheck", "includePattern", "Logger"),
                check("ConstructorParameterNameCheck", "includePattern", ".*",
                        "excludePattern", "OtherType"),
                check("MethodParameterNameCheck", "includePattern", ".*",
                        "ignoreGenericTypes", "true")));
    }

    private int runChecks(final File sourceFile, final DefaultConfiguration... checks)
            throws CheckstyleException {
        final DefaultConfiguration checkerConfiguration = new DefaultConfiguration("Checker");
        final DefaultConfiguration treeWalkerConfiguration = new DefaultConfiguration("TreeWalker");
        for (final DefaultConfiguration check : checks) {
            treeWalkerConfiguration.addChild(check);
        }
        checkerConfiguration.addChild(treeWalkerConfiguration);

        final Checker checker = new Checker();
        try {
            checker.setModuleClassLoader(getClass().getClassLoader());
            checker.configure(checkerConfiguration);
            return checker.process(List.of(sourceFile));
        } finally {
            checker.destroy();
        }
    }

    private DefaultConfiguration check(final String checkName, final String... properties) {
        final DefaultConfiguration configuration =
                new DefaultConfiguration("org.betonquest.parent.checkstyle.rules.namecheck." + checkName);
        for (int index = 0; index < properties.length; index += 2) {
            configuration.addAttribute(properties[index], properties[index + 1]);
        }
        return configuration;
    }
}
