package com.marriott.mrt.core_test

import kotlin.reflect.KClass
import kotlin.reflect.full.primaryConstructor

/**
 * Class that sets up Default Values for Data classes and the like even if the data class does not
 * provide its own defaults.
 *
 * If you have a Data Class that you would like to construct without having to provide all
 * the arguments of the constructor, this is the way to do it:
 */
object DataDefaults {

    private val defaultsRegistry = mutableMapOf<KClass<*>, Any>()

    init {
        resetDefaults()
    }

    /**
     * Resets registered value bindings to initial state with primitives only.
     */
    fun resetDefaults() {
        defaultsRegistry.clear()
        registerDefaultValue(0)
        registerDefaultValue(0.toByte())
        registerDefaultValue(0.toChar())
        registerDefaultValue(0.toDouble())
        registerDefaultValue(0.toFloat())
        registerDefaultValue(0.toShort())
        registerDefaultValue(0.toLong())
        registerDefaultValue(false)
        registerDefaultValue("")
    }

    /**
     * Registers [value] to be used when calling [default] for [T].
     * Overrides previous default registering for the class of type [T].
     *
     * Generic classes are not supported.
     */
    inline fun <reified T : Any> registerDefaultValue(value: T) {
        registerDefaultValue(T::class, value)
    }

    /**
     * Registers [value] to be used when calling [defaultData] for [T].
     * Overrides previous default registering for the class of type [T].
     *
     * Generic classes are not supported.
     */
    fun <T : Any> registerDefaultValue(kClass: KClass<T>, value: T) {
        //generics not supported.
        require(kClass.typeParameters.isEmpty())
        defaultsRegistry[kClass] = value
    }

    /**
     * Returns a default value registered with [defaultsRegistry] for [T]
     * or an empty Kotlin collection
     * or a data class instantiated with default values.
     * Defaults for [Array] are not supported.
     *
     * Note, that if you class of type [T] has defaults in its constructor, even if you registered
     * new defaults here the constructor defaults are used.
     */
    inline fun <reified T : Any> defaultData(): T {
        return defaultData(T::class)
    }

    /**
     * This methods returns a given size of  list of objects of type [T] registered
     * with [defaultsRegistry].Internally , method works similar to [defaultData] but returns
     * object in a list of given size.
     *
     * Method allows to modify the data by using lambda function [copy]
     */
    inline fun <reified T : Any> defaultDataList(size: Int, copy: (Int, T) -> T = { _, model -> model }): List<T> {
        val list = mutableListOf<T>()
        repeat(times = size) {
            list.add(copy(it, defaultData(T::class)))
        }
        return list
    }

    /**
     * Returns a default value registered with [defaultsRegistry] for [T]
     * or an empty Kotlin collection
     * or a data class instantiated with default values.
     * Defaults for [Array] are not supported.
     *
     * Note, that if you class of type [T] has defaults in its constructor, even if you registered
     * new defaults here the constructor defaults are used.
     */
    @Suppress("UNCHECKED_CAST")
    fun <T : Any> defaultData(kClass: KClass<T>): T {
        return defaultsRegistry[kClass] as? T ?: run {
            when {
                kClass.isData -> defaultDataClass(kClass)
                kClass == List::class -> emptyList<Any>() as T
                kClass == MutableList::class -> mutableListOf<Any>() as T
                kClass == Map::class -> emptyMap<Any, Any>() as T
                kClass == MutableMap::class -> mutableMapOf<Any, Any>() as T
                kClass == Set::class -> emptySet<Any>() as T
                kClass == MutableSet::class -> mutableSetOf<Any>() as T
                kClass == HashMap::class -> java.util.HashMap<Any, Any>() as T
                kClass.java.isEnum -> kClass.java.enumConstants.firstOrNull() as T
                else -> error(message = "Class $kClass is not registered")
            }
        }
    }

    private fun <T : Any> defaultDataClass(kClass: KClass<T>): T {
        val constructor = kClass.primaryConstructor
            ?: throw IllegalArgumentException("No primary constructor found for data class $kClass")
        val arguments = constructor.parameters.asSequence()
            .filter {
                !it.isOptional
            }
            .associate { param ->
                when {
                    param.type.isMarkedNullable -> {
                        //If its of type nullable, we want to first check and see if we can build it out before defaulting to null
                        val paramClassifier = param.type.classifier
                        if (paramClassifier is KClass<*>) {
                            if (defaultsRegistry[paramClassifier] == null && !paramClassifier.isData) {
                                param to null
                            } else {
                                param to defaultData(param.type.classifier as KClass<*>)
                            }
                        } else {
                            param to null
                        }
                    }

                    param.type.classifier is KClass<*> -> {
                        //if registered
                        param to defaultData(param.type.classifier as KClass<*>)
                    }

                    else -> {
                        throw IllegalArgumentException("Unsupported type ${param.type}")
                    }
                }
            }
        return constructor.callBy(arguments)
    }
}
