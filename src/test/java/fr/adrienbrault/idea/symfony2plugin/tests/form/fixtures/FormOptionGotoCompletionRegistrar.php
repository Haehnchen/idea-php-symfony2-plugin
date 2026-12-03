<?php
const GLOBAL_CONST_OPTION = 'global_const_option';
define('GLOBAL_CONST_DEFINE', 'global_const_define');
namespace Foo\Form {

    class Bar {
        const CLASS_CONST_OPTION = 'class_const_option';
        public function configureOptions($resolver)
        {
            $resolver->setDefaults([
                'configure_options' => null,
                self::CLASS_CONST_OPTION => null,
                GLOBAL_CONST_OPTION => null,
                GLOBAL_CONST_DEFINE => null,
            ]);
        }

        public function getName() {
            return 'foo';
        }
    }

    class BarWithHelperMethods {
        public function configureOptions($resolver)
        {
            $this->configureHelperOptions($resolver);
        }

        private function configureHelperOptions($options)
        {
            $options->setDefaults([
                'helper_option' => null,
            ]);

            self::configureNestedHelperOptions(true, $options);
        }

        private static function configureNestedHelperOptions($flag, $resolver)
        {
            $resolver->setRequired('nested_helper_option');
        }

        private function configureUnusedOptions($resolver)
        {
            $resolver->setDefaults([
                'unused_helper_option' => null,
            ]);
        }
    }
}