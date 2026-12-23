package mchorse.mappet.api.blocks;

import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextContent;

import java.util.Collections;
import java.util.List;

/** Tab title that always reflects the current creative tab config entry. */
public class CustomTabText implements Text
{
    private final String registryId;

    public CustomTabText(String registryId)
    {
        this.registryId = registryId;
    }

    private Text current()
    {
        CreativeTabData data = CustomContentHelper.getTabByRegistryId(this.registryId);

        return Text.literal(data == null || data.title == null ? "" : data.title);
    }

    @Override
    public Style getStyle()
    {
        return Style.EMPTY;
    }

    @Override
    public TextContent getContent()
    {
        return this.current().getContent();
    }

    @Override
    public List<Text> getSiblings()
    {
        return Collections.emptyList();
    }

    @Override
    public OrderedText asOrderedText()
    {
        return this.current().asOrderedText();
    }
}
