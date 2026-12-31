package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.scripts.user.conditions.utils.IScriptPropertyConditionBlock;

/**
 * Script wrapper around a state condition block.
 */
public interface IScriptStateConditionBlock extends IScriptPropertyConditionBlock
{
    /** Check whether state with given ID is an array. */
    boolean isArray(String id);

    /** Check whether state with given ID is an object. */
    boolean isObject(String id);

    /** Check whether array or object state with given ID contains given value. */
    boolean contains(String id, Object value);

    /** Get length of a string state or size of an array/object state, or 0. */
    int size(String id);
}
