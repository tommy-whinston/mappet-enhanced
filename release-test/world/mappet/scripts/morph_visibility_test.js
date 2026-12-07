/*
 * Mappet Enhanced 1.2.0 — morph visibility test
 *
 * Target:  Tommy_Whinston
 * Viewers: Lilya_Whinston (diamond block)
 *          Tester_Whinston (emerald block)
 *
 * Commands (run from the server console or as an operator):
 *   mp script_server exec Tommy_Whinston morph_visibility_test setup
 *   mp script_server exec Tommy_Whinston morph_visibility_test debug
 *   mp script_server exec Tommy_Whinston morph_visibility_test base
 *   mp script_server exec Tommy_Whinston morph_visibility_test base2
 *   mp script_server exec Tommy_Whinston morph_visibility_test clear
 *   mp script_server exec Tommy_Whinston morph_visibility_test clearA
 *   mp script_server exec Tommy_Whinston morph_visibility_test localSet
 *   mp script_server exec Tommy_Whinston morph_visibility_test localClear
 *   mp script_server exec Tommy_Whinston morph_visibility_test state
 *   mp script_server exec Tommy_Whinston morph_visibility_test npcSetup
 *   mp script_server exec Tommy_Whinston morph_visibility_test npcBase
 *   mp script_server exec Tommy_Whinston morph_visibility_test npcClear
 *   mp script_server exec Tommy_Whinston morph_visibility_test npcCleanup
 */

var TARGET = "Tommy_Whinston";
var VIEWER_A = "Lilya_Whinston";
var VIEWER_B = "Tester_Whinston";

function block(name)
{
    return mappet.createMorph('{Name:"block",Block:"minecraft:' + name + '"}');
}

function players(c)
{
    var server = c.getServer();
    var target = server.getPlayer(TARGET);
    var a = server.getPlayer(VIEWER_A);
    var b = server.getPlayer(VIEWER_B);

    if (!target || !a || !b)
    {
        c.send("Need online: " + TARGET + ", " + VIEWER_A + ", " + VIEWER_B);
        return null;
    }

    return { target: target, a: a, b: b };
}

function setup(c)
{
    var p = players(c);

    if (!p)
    {
        return;
    }

    var diamond = block("diamond_block");
    var emerald = block("emerald_block");

    if (!diamond || !emerald)
    {
        c.send("Morph creation failed");
        return;
    }

    p.target.setMorphVisibleTo(diamond, p.a);
    p.target.setMorphVisibleTo(emerald, p.b);

    c.send("PLAYER setup: " + VIEWER_A + "=diamond block, " + VIEWER_B + "=emerald block");
}

function clear(c)
{
    var p = players(c);

    if (!p)
    {
        return;
    }

    p.target.setMorphVisibleTo(null, p.a);
    p.target.setMorphVisibleTo(null, p.b);

    c.send("PLAYER overrides cleared");
}

function clearA(c)
{
    var p = players(c);

    if (!p)
    {
        return;
    }

    p.target.setMorphVisibleTo(null, p.a);
    c.send("PLAYER override cleared only for " + VIEWER_A);
}

function base(c)
{
    var p = players(c);

    if (!p)
    {
        return;
    }

    p.target.setMorph(block("gold_block"));
    c.send("PLAYER base=gold_block; old overrides must be gone");
}

function base2(c)
{
    var p = players(c);

    if (!p)
    {
        return;
    }

    p.target.setMorph(block("iron_block"));
    c.send("PLAYER base=iron_block; overrides must be gone even if base was already set");
}

function base3(c)
{
    var p = players(c);

    if (!p)
    {
        return;
    }

    p.target.setMorph(block("lapis_block"));
    c.send("PLAYER base=lapis_block; overrides must be gone");
}

function debug(c)
{
    var manager = Java.type("mchorse.mappet.utils.MorphVisibilityManager");

    c.send("DEBUG " + manager.debugInfo());
}

function localSet(c)
{
    var p = players(c);

    if (!p)
    {
        return;
    }

    p.target.setLocalMorph(block("redstone_block"));
    c.send("LOCAL set: " + (p.target.getLocalMorph() != null));
}

function localClear(c)
{
    var p = players(c);

    if (!p)
    {
        return;
    }

    p.target.setMorph(block("gold_block"));
    c.send("AFTER setMorph local is null: " + (p.target.getLocalMorph() == null));
}

function state(c)
{
    var p = players(c);

    if (!p)
    {
        return;
    }

    c.send("LOCAL=" + p.target.getLocalMorph());
    c.send("BASE=" + p.target.getMorph());
}

function findNpc(c)
{
    var entities = c.getServer().getEntities("@e[type=mappet:npc,limit=64]");

    for (var i = 0; i < entities.length; i++)
    {
        var entity = entities[i];

        if (entity.isNPC() && entity.getNpcId() === "morph_test_npc")
        {
            return entity;
        }
    }

    return null;
}

function npcSetup(c)
{
    var p = players(c);

    if (!p)
    {
        return;
    }

    var npc = findNpc(c);

    if (!npc)
    {
        var pos = p.target.getPosition();

        npc = p.target.getWorld().spawnNpc("morph_test_npc", pos.x + 2, pos.y, pos.z);
    }

    if (!npc)
    {
        c.send("NPC spawn failed; check npcs/morph_test_npc.json");
        return;
    }

    npc.setMorphVisibleTo(block("diamond_block"), p.a);
    npc.setMorphVisibleTo(block("emerald_block"), p.b);

    c.send("NPC setup done");
}

function npcBase(c)
{
    var npc = findNpc(c);

    if (!npc)
    {
        c.send("NPC not found");
        return;
    }

    npc.setMorph(block("gold_block"));
    c.send("NPC base=gold_block; old overrides must be gone");
}

function npcClear(c)
{
    var p = players(c);
    var npc = findNpc(c);

    if (!p || !npc)
    {
        return;
    }

    npc.setMorphVisibleTo(null, p.a);
    npc.setMorphVisibleTo(null, p.b);

    c.send("NPC overrides cleared");
}

function npcCleanup(c)
{
    var npcs = c.getServer().getEntities("@e[type=mappet:npc,limit=64]");

    for (var i = 0; i < npcs.length; i++)
    {
        var npc = npcs[i];

        if (npc.isNPC() && npc.getNpcId() === "morph_test_npc")
        {
            npc.remove();
        }
    }

    c.send("NPC test entities removed");
}
