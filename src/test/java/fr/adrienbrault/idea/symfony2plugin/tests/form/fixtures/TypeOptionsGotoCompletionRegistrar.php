<?php

namespace Foo\Type
{
    use Symfony\Component\OptionsResolver\OptionsResolver;

    class FooType
    {
        public function configureOptions(OptionsResolver $resolver)
        {
            $resolver->setDefaults([
                'foo_option' => null,
            ]);
        }

        public function getParent()
        {
            return null;
        }
    }

    class BarType
    {
        public function configureOptions(OptionsResolver $resolver)
        {
            $resolver->setDefaults([
                'bar_option' => 2,
            ]);

            $resolver->setRequired('bar_required');
        }

        public function getParent()
        {
            return FooType::class;
        }
    }

    class WithoutOptions
    {
    }

    interface Builder
    {
        public function add(string $name, ?string $type = null, array $options = []);
        public function addWithAttributes(string $type, array $attributes = [], array $options = []);
    }

    interface Factory
    {
        public function create(string $type, array $options = []);
    }
}
