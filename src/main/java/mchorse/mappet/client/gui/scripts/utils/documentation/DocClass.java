package mchorse.mappet.client.gui.scripts.utils.documentation;

import mchorse.mappet.client.gui.utils.text.GuiText;
import mchorse.mclib.client.gui.framework.elements.GuiScrollElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

public class DocClass extends DocEntry
{
    public List<DocMethod> methods = new ArrayList<DocMethod>();
    public List<DocField> fields = new ArrayList<DocField>();

    @Override
    public List<DocEntry> getEntries()
    {
        List<DocEntry> entries = new ArrayList<DocEntry>();

        entries.addAll(this.methods);

        return entries;
    }

    public DocMethod getMethod(String name)
    {
        for (DocMethod method : this.methods)
        {
            if (method.name.equals(name))
            {
                return method;
            }
        }

        return null;
    }

    public DocMethod getExactMethod(String name) {
        for (DocMethod method : this.methods) {
            if (method.getName().equals(name)) {
                return method;
            }
        }

        return null;
    }

    public void setup()
    {
        this.methods.removeIf(method -> method.annotations.contains("mchorse.mappet.api.ui.utils.DiscardMethod"));

        for (DocMethod method : this.methods)
        {
            method.parent = this;
        }
    }

    @Override
    public void fillIn(MinecraftClient mc, GuiScrollElement target)
    {
        super.fillIn(mc, target);

        if (this.fields.isEmpty())
        {
            return;
        }

        target.add(new GuiText(mc).text(Formatting.GOLD + "Fields:").marginTop(12));

        for (DocField field : this.fields)
        {
            target.add(new GuiText(mc).text(Formatting.GOLD + field.type + Formatting.RESET + " " + field.name).marginTop(6));

            if (!field.doc.isEmpty())
            {
                DocEntry.process(field.doc, mc, target);
            }
        }
    }
}