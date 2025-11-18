package de.sopra.game.repository;

import one.microstream.persistence.types.PersistenceEagerStoringFieldEvaluator;

import java.lang.reflect.Field;

public class CustomEagerStoringFieldEvaluator
        implements PersistenceEagerStoringFieldEvaluator
{
    @Override
    public boolean isEagerStoring(Class<?> clazz, Field field)
    {
        return true;
    }
}
