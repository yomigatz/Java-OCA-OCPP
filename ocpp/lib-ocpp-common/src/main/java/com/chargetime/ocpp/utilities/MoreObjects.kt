package com.chargetime.ocpp.utilities

import java.time.ZonedDateTime
import java.util.Queue

/*
* Copyright (C) 2014 The Guava Authors
*
* Modified by Evgeny Pakhomov <eugene.pakhomov@ubitricity.com>
* Copyright (C) 2019 Kevin Raddatz <kevin.raddatz@valtech-mobility.com>
*
* Changes:
*  * Cut Guava specific annotations
*  * ToStringHelper renamed to ToStringHelperImpl
*  * Instead of original ToStringHelper new adapter implementation is used which provides few additional functionalities (output secrets in the masked form, output only size for collections)
*  * References to Guava versions in methods JavaDoc are cut as it won't be relevant
*
* Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
* in compliance with the License. You may obtain a copy of the License at
*
* http://www.apache.org/licenses/LICENSE-2.0
*
* Unless required by applicable law or agreed to in writing, software distributed under the License
* is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
* or implied. See the License for the specific language governing permissions and limitations under
* the License.
*/

/**
 * This class consists of `static` utility methods for operating on objects. These utilities
 * include `null`-safe or `null`-tolerant methods for computing the hash code of an
 * object, returning a string for an object, comparing two objects, etc.
 * 
 * 
 * Cut and modified version from Guava (needed to minimize dependency tree for client).
 * 
 * @author [Eugene Pakhomov](mailto:eugene.pakhomov@ubitricity.com)
 */
class MoreObjects private constructor() {
    /** Utility classes should have no instances.  */
    init {
        throw AssertionError("No Objects instances should exist")
    }

    /**
     * Simple decorator to encapsulate actual toString helper implementation. If array of primitives
     * passed as input parameter to [add] function when if array length more than
     * [MAXIMUM_ARRAY_SIZE_TO_OUTPUT_DETAILS] then only length of that array will
     * be written in output. If any container (list, set, queue, map) or array of objects passed as
     * input parameter to [add] function then only size of that container (array
     * of objects) will be written in output (this behaviour might be changed with [ ][.outputFullDetails] constructor argument).
     */
    class ToStringHelper(
        private val helperImplementation: ToStringHelperImpl,
        private val outputFullDetails: Boolean
    ) {
        constructor(self: Any) : this(toStringHelper(self), false)

        constructor(clazz: Class<*>) : this(Companion.toStringHelper(clazz), false)

        constructor(className: String?) : this(toStringHelper(className), false)

        constructor(self: Any, outputFullDetails: Boolean) : this(
            toStringHelper(self),
            outputFullDetails
        )

        constructor(
            clazz: Class<*>,
            outputFullDetails: Boolean
        ) : this(Companion.toStringHelper(clazz), outputFullDetails)

        constructor(className: String?, outputFullDetails: Boolean) : this(
            toStringHelper(
                className
            ), outputFullDetails
        )

        /**
         * Exclude from output fields with null value.
         * 
         * @return ToStringHelper instance
         */
        fun omitNullValues(): ToStringHelper {
            helperImplementation.omitNullValues()
            return this
        }

        /**
         * Add field name and value to output. It's safe to pass null as value.
         * 
         * @param name field name
         * @param value field value
         * @return ToStringHelper instance
         */
        fun add(name: String?, value: Any?): ToStringHelper {
            helperImplementation.add(name, value)
            return this
        }

        /**
         * Add field name and value to output. It's safe to pass null as value.
         * 
         * @param name field name
         * @param value field value
         * @return ToStringHelper instance
         */
        fun add(name: String?, value: ZonedDateTime?): ToStringHelper {
            helperImplementation.add(name, value)
            return this
        }

        /**
         * Add field name and value to output. It's safe to pass null as value.
         * 
         * @param name field name
         * @param value field value
         * @return ToStringHelper instance
         */
        fun add(name: String?, value: Boolean): ToStringHelper {
            helperImplementation.add(name, value.toString())
            return this
        }

        /**
         * Add field name and value to output. It's safe to pass null as value.
         * 
         * @param name field name
         * @param value field value
         * @return ToStringHelper instance
         */
        fun add(name: String?, value: Char): ToStringHelper {
            helperImplementation.add(name, value.toString())
            return this
        }

        /**
         * Add field name and value to output. It's safe to pass null as value.
         * 
         * @param name field name
         * @param value field value
         * @return ToStringHelper instance
         */
        fun add(name: String?, value: Double): ToStringHelper {
            helperImplementation.add(name, value.toString())
            return this
        }

        /**
         * Add field name and value to output. It's safe to pass null as value.
         * 
         * @param name field name
         * @param value field value
         * @return ToStringHelper instance
         */
        fun add(name: String?, value: Float): ToStringHelper {
            helperImplementation.add(name, value.toString())
            return this
        }

        /**
         * Add field name and value to output. It's safe to pass null as value.
         * 
         * @param name field name
         * @param value field value
         * @return ToStringHelper instance
         */
        fun add(name: String?, value: Int): ToStringHelper {
            helperImplementation.add(name, value.toString())
            return this
        }

        /**
         * Add field name and value to output. It's safe to pass null as value.
         * 
         * @param name field name
         * @param value field value
         * @return ToStringHelper instance
         */
        fun add(name: String?, value: Long): ToStringHelper {
            helperImplementation.add(name, value.toString())
            return this
        }

        /**
         * Add field name and value to output. It's safe to pass null as value.
         * 
         * @param name field name
         * @param value field value
         * @return ToStringHelper instance
         */
        fun add(name: String?, value: MutableList<*>?): ToStringHelper {
            return addCollection(name, value)
        }

        /**
         * Add field name and value to output. It's safe to pass null as value.
         * 
         * @param name field name
         * @param value field value
         * @return ToStringHelper instance
         */
        fun add(name: String?, value: MutableSet<*>?): ToStringHelper {
            return addCollection(name, value)
        }

        /**
         * Add field name and value to output. It's safe to pass null as value.
         * 
         * @param name field name
         * @param value field value
         * @return ToStringHelper instance
         */
        fun add(name: String?, value: MutableMap<*, *>?): ToStringHelper {
            return addMap(name, value)
        }

        /**
         * Add field name and value to output. It's safe to pass null as value.
         * 
         * @param name field name
         * @param value field value
         * @return ToStringHelper instance
         */
        fun add(name: String?, value: Queue<*>?): ToStringHelper {
            return addCollection(name, value)
        }

        private fun addCollection(name: String?, value: MutableCollection<*>?): ToStringHelper {
            if (value != null && !outputFullDetails) {
                helperImplementation.add(name + FIELD_NAME_SIZE_POSTFIX, value.size)
            } else {
                helperImplementation.add(name, value)
            }
            return this
        }

        private fun addMap(name: String?, value: MutableMap<*, *>?): ToStringHelper {
            if (value != null && !outputFullDetails) {
                helperImplementation.add(name + FIELD_NAME_SIZE_POSTFIX, value.size)
            } else {
                helperImplementation.add(name, value)
            }
            return this
        }

        /**
         * Add field name and value to output. It's safe to pass null as value.
         * 
         * @param name field name
         * @param value field value
         * @param <T> type of passed array elements
         * @return ToStringHelper instance
        </T> */
        fun <T> add(name: String?, value: Array<T?>?): ToStringHelper {
            if (value != null && !outputFullDetails) {
                helperImplementation.add(name + FIELD_NAME_LENGTH_POSTFIX, value.size)
            } else {
                helperImplementation.add(name, value.contentToString())
            }
            return this
        }

        /**
         * Add field name and value to output. It's safe to pass null as value.
         * 
         * @param name field name
         * @param value field value
         * @return ToStringHelper instance
         */
        fun add(name: String?, value: ByteArray?): ToStringHelper {
            if (value != null && value.size > MAXIMUM_ARRAY_SIZE_TO_OUTPUT_DETAILS && !outputFullDetails) {
                helperImplementation.add(name + FIELD_NAME_LENGTH_POSTFIX, value.size)
            } else {
                helperImplementation.add(name, value.contentToString())
            }
            return this
        }

        /**
         * Add field name and value to output. It's safe to pass null as value.
         * 
         * @param name field name
         * @param value field value
         * @return ToStringHelper instance
         */
        fun add(name: String?, value: BooleanArray?): ToStringHelper {
            if (value != null && value.size > MAXIMUM_ARRAY_SIZE_TO_OUTPUT_DETAILS && !outputFullDetails) {
                helperImplementation.add(name + FIELD_NAME_LENGTH_POSTFIX, value.size)
            } else {
                helperImplementation.add(name, value.contentToString())
            }
            return this
        }

        /**
         * Add field name and value to output. It's safe to pass null as value.
         * 
         * @param name field name
         * @param value field value
         * @return ToStringHelper instance
         */
        fun add(name: String?, value: CharArray?): ToStringHelper {
            if (value != null && value.size > MAXIMUM_ARRAY_SIZE_TO_OUTPUT_DETAILS && !outputFullDetails) {
                helperImplementation.add(name + FIELD_NAME_LENGTH_POSTFIX, value.size)
            } else {
                helperImplementation.add(name, value.contentToString())
            }
            return this
        }

        /**
         * Add field name and value to output. It's safe to pass null as value.
         * 
         * @param name field name
         * @param value field value
         * @return ToStringHelper instance
         */
        fun add(name: String?, value: DoubleArray?): ToStringHelper {
            if (value != null && value.size > MAXIMUM_ARRAY_SIZE_TO_OUTPUT_DETAILS && !outputFullDetails) {
                helperImplementation.add(name + FIELD_NAME_LENGTH_POSTFIX, value.size)
            } else {
                helperImplementation.add(name, value.contentToString())
            }
            return this
        }

        /**
         * Add field name and value to output. It's safe to pass null as value.
         * 
         * @param name field name
         * @param value field value
         * @return ToStringHelper instance
         */
        fun add(name: String?, value: FloatArray?): ToStringHelper {
            if (value != null && value.size > MAXIMUM_ARRAY_SIZE_TO_OUTPUT_DETAILS && !outputFullDetails) {
                helperImplementation.add(name + FIELD_NAME_LENGTH_POSTFIX, value.size)
            } else {
                helperImplementation.add(name, value.contentToString())
            }
            return this
        }

        /**
         * Add field name and value to output. It's safe to pass null as value.
         * 
         * @param name field name
         * @param value field value
         * @return ToStringHelper instance
         */
        fun add(name: String?, value: IntArray?): ToStringHelper {
            if (value != null && value.size > MAXIMUM_ARRAY_SIZE_TO_OUTPUT_DETAILS && !outputFullDetails) {
                helperImplementation.add(name + FIELD_NAME_LENGTH_POSTFIX, value.size)
            } else {
                helperImplementation.add(name, value.contentToString())
            }
            return this
        }

        /**
         * Add field name and value to output. It's safe to pass null as value.
         * 
         * @param name field name
         * @param value field value
         * @return ToStringHelper instance
         */
        fun add(name: String?, value: LongArray?): ToStringHelper {
            if (value != null && value.size > MAXIMUM_ARRAY_SIZE_TO_OUTPUT_DETAILS && !outputFullDetails) {
                helperImplementation.add(name + FIELD_NAME_LENGTH_POSTFIX, value.size)
            } else {
                helperImplementation.add(name, value.contentToString())
            }
            return this
        }

        /**
         * Add field name and mask instead of real value to output. It's safe to pass null as value.
         * 
         * @param name field name
         * @param value field value
         * @return ToStringHelper instance
         */
        fun addSecure(name: String?, value: String?): ToStringHelper {
            var value = value
            value = SECURE_FIELD_VALUE_REPLACEMENT
            helperImplementation.add(name, value)
            return this
        }

        /**
         * Add value to output.
         * 
         * @param value to add to output
         * @return ToStringHelper instance
         */
        fun addValue(value: Any?): ToStringHelper {
            helperImplementation.addValue(value)
            return this
        }

        /**
         * Add value to output.
         * 
         * @param value to add to output
         * @return ToStringHelper instance
         */
        fun addValue(value: Boolean): ToStringHelper {
            helperImplementation.addValue(value.toString())
            return this
        }

        /**
         * Add value to output.
         * 
         * @param value to add to output
         * @return ToStringHelper instance
         */
        fun addValue(value: Char): ToStringHelper {
            helperImplementation.addValue(value.toString())
            return this
        }

        /**
         * Add value to output.
         * 
         * @param value to add to output
         * @return ToStringHelper instance
         */
        fun addValue(value: Double): ToStringHelper {
            helperImplementation.addValue(value.toString())
            return this
        }

        /**
         * Add value to output.
         * 
         * @param value to add to output
         * @return ToStringHelper instance
         */
        fun addValue(value: Float): ToStringHelper {
            helperImplementation.addValue(value.toString())
            return this
        }

        /**
         * Add value to output.
         * 
         * @param value to add to output
         * @return ToStringHelper instance
         */
        fun addValue(value: Int): ToStringHelper {
            helperImplementation.addValue(value.toString())
            return this
        }

        /**
         * Add value to output.
         * 
         * @param value to add to output
         * @return ToStringHelper instance
         */
        fun addValue(value: Long): ToStringHelper {
            helperImplementation.addValue(value.toString())
            return this
        }

        /**
         * Returns resulting output string.
         * 
         * @return resulting output string
         */
        override fun toString(): String {
            return helperImplementation.toString()
        }

        companion object {
            const val MAXIMUM_ARRAY_SIZE_TO_OUTPUT_DETAILS: Int = 32
            const val FIELD_NAME_LENGTH_POSTFIX: String = ".length"
            const val FIELD_NAME_SIZE_POSTFIX: String = ".size"
            const val SECURE_FIELD_VALUE_REPLACEMENT: String = "********"

            /**
             * Creates an instance of [ToStringHelperImpl].
             * 
             * @param self the object to generate the string for (typically `this`), used only for its
             * class name
             */
            fun toStringHelper(self: Any): ToStringHelperImpl {
                return MoreObjects.ToStringHelperImpl(self.javaClass.getSimpleName())
            }

            /**
             * Creates an instance of [ToStringHelperImpl] in the same manner as [ ][.toStringHelper], but using the simple name of `clazz` instead of using an
             * instance's [Object.getClass].
             * 
             * @param clazz the [Class] of the instance
             */
            fun toStringHelper(clazz: Class<*>): ToStringHelperImpl {
                return ToStringHelperImpl(clazz.getSimpleName())
            }

            /**
             * Creates an instance of [ToStringHelperImpl] in the same manner as [ ][.toStringHelper], but using `className` instead of using an instance's [ ][Object.getClass].
             * 
             * @param className the name of the instance type
             * @return an instance of [ToStringHelperImpl]
             */
            fun toStringHelper(className: String?): ToStringHelperImpl {
                return ToStringHelperImpl(className)
            }
        }
    }

    /**
     * Support class for [toStringHelper].
     * 
     * @author Jason Lee
     */
    public class ToStringHelperImpl(private val className: String?) {
        private val holderHead = ValueHolder()
        private var holderTail: ValueHolder = holderHead
        private var omitNullValues = false

        /**
         * Configures the [ToStringHelperImpl] so [.toString] will ignore properties with
         * null value. The order of calling this method, relative to the `add()`/`addValue()` methods, is not significant.
         * 
         * @return this instance of [ToStringHelperImpl]
         */
        fun omitNullValues(): ToStringHelperImpl {
            omitNullValues = true
            return this
        }

        /**
         * Adds a name/value pair to the formatted output in `name=value` format. If `value`
         * is `null`, the string `"null"` is used, unless [.omitNullValues] is
         * called, in which case this name/value pair will not be added.
         * 
         * @param name the name
         * @param value the [Object] value
         * @return this instance of [ToStringHelperImpl]
         */
        fun add(name: String?, value: Any?): ToStringHelperImpl {
            return addHolder(name, value)
        }

        /**
         * Adds a name/value pair to the formatted output in `name=value` format.
         * 
         * @param name the name
         * @param value the [ZonedDateTime] value
         * @return this instance of [ToStringHelperImpl]
         */
        fun add(name: String?, value: ZonedDateTime?): ToStringHelperImpl {
            return addHolder(name, value)
        }

        /**
         * Adds a name/value pair to the formatted output in `name=value` format.
         * 
         * @param name the name
         * @param value the `boolean` value
         * @return this instance of [ToStringHelperImpl]
         */
        fun add(name: String?, value: Boolean): ToStringHelperImpl {
            return addHolder(name, value.toString())
        }

        /**
         * Adds a name/value pair to the formatted output in `name=value` format.
         * 
         * @param name the name
         * @param value the `char` value
         * @return this instance of [ToStringHelperImpl]
         */
        fun add(name: String?, value: Char): ToStringHelperImpl {
            return addHolder(name, value.toString())
        }

        /**
         * Adds a name/value pair to the formatted output in `name=value` format.
         * 
         * @param name the name
         * @param value the `double` value
         * @return this instance of [ToStringHelperImpl]
         */
        fun add(name: String?, value: Double): ToStringHelperImpl {
            return addHolder(name, value.toString())
        }

        /**
         * Adds a name/value pair to the formatted output in `name=value` format.
         * 
         * @param name the name
         * @param value the `float` value
         * @return this instance of [ToStringHelperImpl]
         */
        fun add(name: String?, value: Float): ToStringHelperImpl {
            return addHolder(name, value.toString())
        }

        /**
         * Adds a name/value pair to the formatted output in `name=value` format.
         * 
         * @param name the name
         * @param value the `int` value
         * @return this instance of [ToStringHelperImpl]
         */
        fun add(name: String?, value: Int): ToStringHelperImpl {
            return addHolder(name, value.toString())
        }

        /**
         * Adds a name/value pair to the formatted output in `name=value` format.
         * 
         * @param name the name
         * @param value the `long` value
         * @return this instance of [ToStringHelperImpl]
         */
        fun add(name: String?, value: Long): ToStringHelperImpl {
            return addHolder(name, value.toString())
        }

        /**
         * Adds an unnamed value to the formatted output.
         * 
         * 
         * It is strongly encouraged to use [.add] instead and give value a
         * readable name.
         * 
         * @param value the [Object] value
         * @return this instance of [ToStringHelperImpl]
         */
        fun addValue(value: Any?): ToStringHelperImpl {
            return addHolder(value)
        }

        /**
         * Adds an unnamed value to the formatted output.
         * 
         * 
         * It is strongly encouraged to use [.add] instead and give value a
         * readable name.
         * 
         * @param value the `boolean` value
         * @return this instance of [ToStringHelperImpl]
         */
        fun addValue(value: Boolean): ToStringHelperImpl {
            return addHolder(value.toString())
        }

        /**
         * Adds an unnamed value to the formatted output.
         * 
         * 
         * It is strongly encouraged to use [.add] instead and give value a
         * readable name.
         * 
         * @param value the `char` value
         * @return this instance of [ToStringHelperImpl]
         */
        fun addValue(value: Char): ToStringHelperImpl {
            return addHolder(value.toString())
        }

        /**
         * Adds an unnamed value to the formatted output.
         * 
         * 
         * It is strongly encouraged to use [.add] instead and give value a
         * readable name.
         * 
         * @param value the `double` value
         * @return this instance of [ToStringHelperImpl]
         */
        fun addValue(value: Double): ToStringHelperImpl {
            return addHolder(value.toString())
        }

        /**
         * Adds an unnamed value to the formatted output.
         * 
         * 
         * It is strongly encouraged to use [.add] instead and give value a
         * readable name.
         * 
         * @param value the `float` value
         * @return this instance of [ToStringHelperImpl]
         */
        fun addValue(value: Float): ToStringHelperImpl {
            return addHolder(value.toString())
        }

        /**
         * Adds an unnamed value to the formatted output.
         * 
         * 
         * It is strongly encouraged to use [.add] instead and give value a
         * readable name.
         * 
         * @param value the `int` value
         * @return this instance of [ToStringHelperImpl]
         */
        fun addValue(value: Int): ToStringHelperImpl {
            return addHolder(value.toString())
        }

        /**
         * Adds an unnamed value to the formatted output.
         * 
         * 
         * It is strongly encouraged to use [.add] instead and give value a
         * readable name.
         * 
         * @param value the `long` value
         * @return this instance of [ToStringHelperImpl]
         */
        fun addValue(value: Long): ToStringHelperImpl {
            return addHolder(value.toString())
        }

        /**
         * Returns a string in the format specified by [toStringHelper].
         * 
         * 
         * After calling this method, you can keep adding more properties to later call toString()
         * again and get a more complete representation of the same object; but properties cannot be
         * removed, so this only allows limited reuse of the helper instance. The helper allows
         * duplication of properties (multiple name/value pairs with the same name can be added).
         */
        override fun toString(): String {
            // create a copy to keep it consistent in case value changes
            val omitNullValuesSnapshot = omitNullValues
            var nextSeparator = ""
            val builder = StringBuilder(32).append(className).append('{')
            var valueHolder = holderHead.next
            while (valueHolder != null
            ) {
                val value = valueHolder.value
                if (!omitNullValuesSnapshot || value != null) {
                    builder.append(nextSeparator)
                    nextSeparator = ", "

                    if (valueHolder.name != null) {
                        builder.append(valueHolder.name).append('=')
                    }
                    if (value != null && value.javaClass.isArray()) {
                        val objectArray = arrayOf<Any?>(value)
                        val arrayString = objectArray.contentDeepToString()
                        builder.append(arrayString, 1, arrayString.length - 1)
                    } else {
                        builder.append(value)
                    }
                }
                valueHolder = valueHolder.next
            }
            return builder.append('}').toString()
        }

        private fun addHolder(): ValueHolder {
            val valueHolder = ValueHolder()
            holderTail.next = valueHolder
            holderTail = holderTail.next!!
            return valueHolder
        }

        private fun addHolder(value: Any?): ToStringHelperImpl {
            val valueHolder = addHolder()
            valueHolder.value = value
            return this
        }

        private fun addHolder(name: String?, value: Any?): ToStringHelperImpl {
            val valueHolder = addHolder()
            valueHolder.value = value
            valueHolder.name = name
            return this
        }

        private fun addHolder(name: String?, value: ZonedDateTime?): ToStringHelperImpl {
            val valueHolder = addHolder()
            valueHolder.value = "\"" + zonedDateTimeToString(value) + "\""
            valueHolder.name = name
            return this
        }

        private class ValueHolder {
            var name: String? = null
            var value: Any? = null
            var next: ValueHolder? = null
        }
    }

    companion object {
        /**
         * Returns `true` if the arguments are equal to each other and `false` otherwise.
         * Consequently, if both arguments are `null`, `true` is returned and if exactly one
         * argument is `null`, `false` is returned. Otherwise, equality is determined by using
         * the [equals][Object.equals] method of the first argument.
         * 
         * @param a an object
         * @param b an object to be compared with `a` for equality
         * @return `true` if the arguments are equal to each other and `false` otherwise
         * @see Object.equals
         */
        fun equals(a: Any?, b: Any?): Boolean {
            return (a === b) || (a != null && a == b)
        }

        /**
         * Returns `true` if the arguments are deeply equal to each other and `false`
         * otherwise.
         * 
         * 
         * Two `null` values are deeply equal. If both arguments are arrays, the algorithm in
         * [Arrays.deepEquals] is used to determine equality.
         * Otherwise, equality is determined by using the [equals][Object.equals] method of the first
         * argument.
         * 
         * @param a an object
         * @param b an object to be compared with `a` for deep equality
         * @return `true` if the arguments are deeply equal to each other and `false`
         * otherwise
         * @see Arrays.deepEquals
         * @see equals
         */
        fun deepEquals(a: Any?, b: Any?): Boolean {
            if (a === b) {
                return true
            } else if (a == null || b == null) {
                return false
            } else {
                return arrayOf<Any>(a).contentDeepEquals(arrayOf<Any>(b))
            }
        }

        /**
         * Returns the hash code of a non-`null` argument and 0 for a `null` argument.
         * 
         * @param o an object
         * @return the hash code of a non-`null` argument and 0 for a `null` argument
         * @see Object.hashCode
         */
        fun hashCode(o: Any?): Int {
            return if (o != null) o.hashCode() else 0
        }

        /**
         * Generates a hash code for a sequence of input values. The hash code is generated as if all the
         * input values were placed into an array, and that array were hashed by calling [ ][Arrays.hashCode].
         * 
         * 
         * This method is useful for implementing [Object.hashCode] on objects containing
         * multiple fields. For example, if an object that has three fields, `x`, `y`, and
         * `z`, one could write:
         * 
         * <blockquote>
         * 
         * <pre>
         * &#064;Override public int hashCode() {
         * return Objects.hash(x, y, z);
         * }
        </pre> * 
         * 
        </blockquote> * 
         * 
         * **Warning: When a single object reference is supplied, the returned value does not equal the
         * hash code of that object reference.** This value can be computed by calling [ ][.hashCode].
         * 
         * @param values the values to be hashed
         * @return a hash value of the sequence of input values
         * @see Arrays.hashCode
         */
        fun hash(vararg values: Any?): Int {
            return values.contentHashCode()
        }

        /**
         * Creates shallow copy of input array. Returns null in case when null is passed as argument.
         * 
         * @param array the array to be copied
         * @param <T> type of passed array elements
         * @return copy of input array or null in case when null is passed as argument
        </T> */
        fun <T> clone(array: Array<T?>?): Array<T?>? {
            return if (array == null) null else array.copyOf<T?>(array.size)
        }

        /**
         * Creates shallow copy of input array. Returns null in case when null is passed as argument.
         * 
         * @param array the array to be copied
         * @return copy of input array or null in case when null is passed as argument
         */
        fun clone(array: ByteArray?): ByteArray? {
            return if (array == null) null else array.copyOf(array.size)
        }

        /**
         * Returns helper to generate string representation of given input object.
         * 
         * @param self the object to be represented as string
         * @return helper to generate string representation of given input object
         */
        fun toStringHelper(self: Any): ToStringHelper {
            return ToStringHelper(self)
        }

        /**
         * Returns helper to generate string representation of given input object.
         * 
         * @param self the object to be represented as string
         * @param outputFullDetails the flag to be set to output all elements of container (list, set,
         * queue, map) or array of objects
         * @return helper to generate string representation of given input object
         */
        fun toStringHelper(self: Any, outputFullDetails: Boolean): ToStringHelper {
            return MoreObjects.ToStringHelper(self, outputFullDetails)
        }

        /**
         * Returns helper to generate string representation of given input class.
         * 
         * @param clazz the class to be represented as string
         * @return helper to generate string representation of given input class
         */
        fun toStringHelper(clazz: Class<*>): ToStringHelper {
            return MoreObjects.ToStringHelper(clazz)
        }

        /**
         * Returns helper to generate string representation of given input class.
         * 
         * @param clazz the class to be represented as string
         * @param outputFullDetails the flag to be set to output all elements of container (list, set,
         * queue, map) or array of objects
         * @return helper to generate string representation of given input class
         */
        fun toStringHelper(clazz: Class<*>, outputFullDetails: Boolean): ToStringHelper {
            return MoreObjects.ToStringHelper(clazz, outputFullDetails)
        }

        /**
         * Returns helper to generate string representation of class with given className.
         * 
         * @param className the name of class to be represented as string
         * @return helper to generate string representation of class with given className
         */
        fun toStringHelper(className: String?): ToStringHelper {
            return ToStringHelper(className)
        }

        /**
         * Returns helper to generate string representation of class with given className.
         * 
         * @param className the name of class to be represented as string
         * @param outputFullDetails the flag to be set to output all elements of container (list, set,
         * queue, map) or array of objects
         * @return helper to generate string representation of class with given className
         */
        fun toStringHelper(className: String?, outputFullDetails: Boolean): ToStringHelper {
            return ToStringHelper(className, outputFullDetails)
        }

        fun zonedDateTimeToString(zonedDateTime: ZonedDateTime?): String {
            if (zonedDateTime == null) return ""
            return zonedDateTime.toString()
        }
    }
}
