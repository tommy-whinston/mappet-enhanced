package mchorse.mappet.utils;

import java.util.function.Predicate;
import mchorse.mappet.api.states.States;
import mchorse.mappet.entities.EntityNpc;
import mchorse.mclib.math.IValue;
import mchorse.mclib.math.MathBuilder;
import mchorse.mclib.math.Variable;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.command.EntitySelectorReader;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import mchorse.mappet.mixins.EntitySelectorOptionsAccessor;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MappetNpcSelector
{
    public static final String ARGUMENT_MAPPET_NPC_ID = "mpid";
    public static final String ARGUMENT_MAPPET_STATES = "mpe";

    public static final SelectorMathBuilder BUILDER = new SelectorMathBuilder();

    public static void register()
    {
        EntitySelectorOptionsAccessor.mappet$putOption(ARGUMENT_MAPPET_NPC_ID, reader ->
        {
            List<Predicate<Entity>> predicates = new ArrayList<>();
            new MappetNpcSelector().addNpcIdPredicate(predicates, reader.getReader().readString());
            predicates.forEach(reader::setPredicate);
        }, reader -> true, Text.literal("Mappet NPC id"));

        EntitySelectorOptionsAccessor.mappet$putOption(ARGUMENT_MAPPET_STATES, reader ->
        {
            List<Predicate<Entity>> predicates = new ArrayList<>();
            new MappetNpcSelector().addStatesPredicate(predicates, reader.getReader().readString());
            predicates.forEach(reader::setPredicate);
        }, reader -> true, Text.literal("Mappet entity states expression"));
    }

    @Nonnull
    public List<Predicate<Entity>> createPredicates(Map<String, String> arguments, String mainSelector, ServerCommandSource sender, Vec3d position)
    {
        List<Predicate<Entity>> list = new ArrayList<Predicate<Entity>>();

        if (arguments.containsKey(ARGUMENT_MAPPET_NPC_ID))
        {
            this.addNpcIdPredicate(list, arguments.get(ARGUMENT_MAPPET_NPC_ID));
        }

        if (arguments.containsKey(ARGUMENT_MAPPET_STATES))
        {
            this.addStatesPredicate(list, arguments.get(ARGUMENT_MAPPET_STATES));
        }

        return list;
    }

    private void addNpcIdPredicate(List<Predicate<Entity>> list, String id)
    {
        boolean negative = id.startsWith("!");

        if (negative)
        {
            id = id.substring(1);
        }

        final String finalId = id;

        list.add((e) ->
        {
            if (e instanceof EntityNpc)
            {
                String npcId = ((EntityNpc) e).getNpcId();

                return negative != npcId.equals(finalId);
            }

            return false;
        });
    }

    private void addStatesPredicate(List<Predicate<Entity>> list, String expression)
    {
        BUILDER.reset();

        try
        {
            IValue value = BUILDER.parse(expression);

            list.add((e) ->
            {
                States states = EntityUtils.getStates(e);

                if (states == null)
                {
                    return false;
                }

                for (Variable variable : BUILDER.variables.values())
                {
                    Object v = states.values.get(variable.getName());

                    if (v != null)
                    {
                        if (v instanceof String)
                        {
                            variable.set((String) v);
                        }
                        else if (v instanceof Number)
                        {
                            variable.set(((Number) v).doubleValue());
                        }
                    }
                    else
                    {
                        variable.set(0);
                    }
                }

                return value.booleanValue();
            });
        }
        catch (Exception e)
        {}
    }

    /**
     * A little hackaroony to avoid having extra symbols in expressions
     */
    public static class SelectorMathBuilder extends MathBuilder
    {
        public void reset()
        {
            this.variables.clear();
        }

        @Override
        protected Variable getVariable(String name)
        {
            /* For any string-like literal this creates a variable and later
             * substituted to corresponding state's value */
            Variable variable = super.getVariable(name);

            if (variable == null)
            {
                variable = new Variable(name, 0);
                this.variables.put(name, variable);
            }

            return variable;
        }
    }
}
