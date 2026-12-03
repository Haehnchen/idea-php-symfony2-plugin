package fr.adrienbrault.idea.symfony2plugin.tests.form

import com.intellij.patterns.PlatformPatterns
import com.jetbrains.php.lang.PhpFileType
import com.jetbrains.php.lang.psi.elements.StringLiteralExpression
import fr.adrienbrault.idea.symfony2plugin.tests.SymfonyLightCodeInsightFixtureTestCase

/**
 * @see fr.adrienbrault.idea.symfony2plugin.form.util.getOptionsType
 */
class TypeOptionsGotoCompletionRegistrarTest : SymfonyLightCodeInsightFixtureTestCase() {
    override fun setUp() {
        super.setUp()
        myFixture.copyFileToProject("classes.php")
        myFixture.copyFileToProject("TypeOptionsGotoCompletionRegistrar.php")
    }

    override fun getTestDataPath() = "src/test/java/fr/adrienbrault/idea/symfony2plugin/tests/form/fixtures"

    fun testOptionCompletionAndNavigationWithParentType() {
        assertCompletionContains(
            PhpFileType.INSTANCE, builderCode("add('bar', BarType::class, ['<caret>'])"),
            "bar_option", "bar_required", "foo_option"
        )
        assertCompletionContains(
            PhpFileType.INSTANCE, builderCode("add('bar', BarType::class, ['<caret>' => 2])"),
            "bar_option", "bar_required", "foo_option"
        )
        assertNavigationMatch(
            PhpFileType.INSTANCE, builderCode("add('bar', BarType::class, ['bar_option<caret>' => 2])"),
            PlatformPatterns.psiElement(StringLiteralExpression::class.java).withText("'bar_option'")
        )
        assertNavigationMatch(
            PhpFileType.INSTANCE, builderCode("add('bar', BarType::class, ['foo_option<caret>' => null])"),
            PlatformPatterns.psiElement(StringLiteralExpression::class.java).withText("'foo_option'")
        )
    }

    fun testParameterPositionsAndNamedArguments() {
        assertCompletionContains(
            PhpFileType.INSTANCE, factoryCode("create(BarType::class, ['<caret>'])"), "bar_option"
        )
        assertCompletionContains(
            PhpFileType.INSTANCE, builderCode("add(options: ['<caret>'], name: 'bar', type: BarType::class)"), "bar_option"
        )
        assertCompletionContains(
            PhpFileType.INSTANCE, builderCode("addWithAttributes(BarType::class, options: ['<caret>'])"), "bar_option"
        )
    }

    fun testOtherArraysAndTypesAreIgnored() {
        assertCompletionNotContains(
            PhpFileType.INSTANCE, builderCode("addWithAttributes(BarType::class, ['<caret>'])"), "bar_option"
        )
        assertCompletionNotContains(
            PhpFileType.INSTANCE, builderCode("add('foo', FooType::class, ['<caret>'])"), "bar_option", "configure_options"
        )
        assertCompletionNotContains(
            PhpFileType.INSTANCE, builderCode("add('foo', WithoutOptions::class, ['<caret>'])"), "foo_option"
        )
        assertCompletionNotContains(
            PhpFileType.INSTANCE, builderCode("add('foo', null, ['<caret>'])"), "foo_option"
        )
    }

    private fun builderCode(call: String) = code("Builder", call)

    private fun factoryCode(call: String) = code("Factory", call)

    private fun code(subjectClass: String, call: String) = """
        <?php
        namespace Foo\Type;

        /** @var ${'$'}subject $subjectClass */
        ${'$'}subject->$call;
    """.trimIndent()
}
