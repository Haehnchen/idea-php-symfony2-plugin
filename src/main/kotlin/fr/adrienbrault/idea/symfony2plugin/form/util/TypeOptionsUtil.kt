package fr.adrienbrault.idea.symfony2plugin.form.util

import com.intellij.psi.PsiElement
import com.jetbrains.php.lang.psi.elements.Method
import com.jetbrains.php.lang.psi.elements.MethodReference
import fr.adrienbrault.idea.symfony2plugin.util.PhpElementsUtil
import fr.adrienbrault.idea.symfony2plugin.util.PsiElementUtils

/**
 * Returns the type class of a call that takes a "type" and an "options" parameter,
 * for types outside the Form component that declare their options the same way.
 *
 * ```php
 * // public function add(string $name, string $type, array $options = []);
 * $foo->add('bar', BarType::class, ['<caret>']);
 *
 * class BarType {
 *     public function configureOptions(OptionsResolver $resolver) {}
 *     public function getParent() { return FooType::class; }
 * }
 * ```
 *
 * @param options the array the caret is in; it must be the "options" argument of the call
 */
fun getOptionsType(method: MethodReference, options: PsiElement): String? {
    val arguments = method.parameters
    if (arguments.size < 2) {
        return null
    }

    for (result in method.multiResolve(false)) {
        val parameterNames = (result.element as? Method)?.parameters?.map { it.name } ?: continue
        val typeIndex = parameterNames.indexOf("type")
        val optionsIndex = parameterNames.indexOf("options")
        if (typeIndex < 0 || optionsIndex < 0) {
            continue
        }

        if (PsiElementUtils.getParameterOrNamedArgument(arguments, "options", optionsIndex) !== options) {
            continue
        }

        val type = PsiElementUtils.getParameterOrNamedArgument(arguments, "type", typeIndex) ?: continue
        val phpClass = FormUtil.getFormTypeClassOnParameter(type) ?: continue

        // Form types keep their own providers: form builder and form factory calls.
        if (PhpElementsUtil.isInstanceOf(phpClass, FormUtil.ABSTRACT_FORM_INTERFACE)) {
            continue
        }

        if (FormOptionsUtil.FORM_OPTION_METHODS.any { phpClass.findMethodByName(it) != null }) {
            return phpClass.fqn
        }
    }

    return null
}
