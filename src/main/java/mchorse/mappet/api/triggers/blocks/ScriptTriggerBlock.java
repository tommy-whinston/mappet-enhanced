package mchorse.mappet.api.triggers.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.utils.ScriptUtils;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Formatting;

import javax.script.ScriptException;

public class ScriptTriggerBlock extends DataTriggerBlock
{
    public String function = "";

    public boolean inline = false;
    public String code = "";

    public ScriptTriggerBlock()
    {
        super();
    }

    public ScriptTriggerBlock(String string, String function)
    {
        super(string);

        this.function = function;
    }

    @Override
    public boolean isEmpty()
    {
        return this.inline ? this.code.isEmpty() : this.string.isEmpty();
    }

    @Override
    public String stringify()
    {
        if (this.string.isEmpty())
        {
            return super.stringify();
        }

        String id = this.string.endsWith(".js") ? this.string : this.string + ".js";

        if (!this.function.isEmpty())
        {
            return id + " (" + Formatting.GRAY + this.function + Formatting.RESET + ")";
        }

        return id;
    }

    @Override
    public void trigger(DataContext context)
    {
        if (this.inline)
        {
            try
            {
                Mappet.scripts.eval(ScriptUtils.createEngine(), this.code, context);
            }
            catch (ScriptException scriptException)
            {
                Mappet.logger.error(scriptException.getMessage());
            }
        }

        if (!this.string.isEmpty())
        {
            try
            {
                DataContext data = this.apply(context);

                Mappet.scripts.execute(this.string, this.function.trim(), data);

                if (!context.isCanceled())
                {
                    context.cancel(data.isCanceled());
                }
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
        }
    }

    @Override
    protected String getKey()
    {
        return "Script";
    }

    @Override
    protected void serializeNBT(NbtCompound tag)
    {
        super.serializeNBT(tag);

        tag.putString("Function", this.function);
        tag.putBoolean("Inline", this.inline);
        tag.putString("Code", this.code);
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        super.deserializeNBT(tag);

        this.function = tag.getString("Function");

        if (tag.contains("Inline"))
        {
            this.inline = tag.getBoolean("Inline");
        }

        if (tag.contains("Code"))
        {
            this.code = tag.getString("Code");
        }
    }
}