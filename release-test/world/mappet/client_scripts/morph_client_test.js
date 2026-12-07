/*
 * Client-side smoke test for Mappet Enhanced 1.2.0.
 *
 * Run on each client:
 *   mp script_client exec Lilya_Whinston morph_client_test clientSet
 *   mp script_client exec Lilya_Whinston morph_client_test clientClear
 *   mp script_client exec Tester_Whinston morph_client_test clientSet
 *   mp script_client exec Tester_Whinston morph_client_test clientClear
 */

function block(name)
{
    return mappet.createMorph('{Name:"block",Block:"minecraft:' + name + '"}');
}

function clientSet(c)
{
    var player = c.getPlayer();

    if (!player)
    {
        c.send("No local player");
        return;
    }

    player.setMorph(block("redstone_block"));
    c.send("CLIENT morph set: " + (player.getMorph() != null));
}

function clientClear(c)
{
    var player = c.getPlayer();

    if (!player)
    {
        c.send("No local player");
        return;
    }

    player.setMorph(null);
    c.send("CLIENT morph cleared: " + (player.getMorph() == null));
}
