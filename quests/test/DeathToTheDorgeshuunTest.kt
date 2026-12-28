package lwqtest

import core.api.*
import core.game.node.entity.skill.Skills
import local.quests.*
import local.quests.content.DeathToTheDorgeshuun

object TDeathToTheDorgeshuun : QuestTest(DeathToTheDorgeshuun) {
    override suspend fun T.play() {
        val k = DeathToTheDorgeshuun
        suspend fun door(id: Int,x: Int,y: Int) {
            if (core.game.world.map.RegionManager.getObject(p.location.z,x,y,id)!=null) obj(id,x,y,"Open")
        }
        val suit = ids(4298,4300,4302,4304,4306,4308,4310)
        // Harness.grant sets stages only. Lost Tribe.finish also sets varp 465.
        setVarbit(p,532,11,true)
        give(4550)
        walk(3208,3210)
        obj(36844,3208,3211,"Open")
        obj(36687,"Climb-down"); wait(4)
        obj(6898,3219,9618,"Squeeze-through"); wait(4)
        walk(3232,9610)
        npc(2086,"Follow"); wait(18); close()
        talk(2084,1,1); stage(k,10)
        npc(2084,"Follow"); wait(18); close()
        walk(3222,9618)
        obj(6899,3221,9618,"Squeeze-through"); wait(6); at(3219,9618)
        talk(4337,1,1); stage(k,10)
        relog()
        suit.forEach { give(it,2) }
        talk(4337,1,1); stage(k,20)
        suit.forEach { has(it); equip(it) }
        obj(29355,"Climb-up"); wait(4)
        talk(278)
        door(36844,3208,3211)
        walk(3206,3228)
        obj(36776,"Climb-up"); wait(4)
        door(36844,3207,3222)
        talk(741,3)
        door(36844,3207,3222)
        obj(36777,"Climb-down"); wait(4)
        walk(3222,3219)
        talk(0); talk(1)
        walk(3228,3204); talk(519,1)
        walk(3242,3207); talk(456,4)
        walk(3233,3228); talk(2244); talk(3777,1)
        walk(3218,3241); talk(520,2)
        walk(3248,3233); wait(4)
        ok(k.has(p,"goblin"),"met a surface goblin")
        talk(4339,2,1); stage(k,30)
        walk(3218,3235)
        walk(3171,3249); walk(3165,3251)
        var tries=0
        while (getVarbit(p,235)==0 && tries++<40) { obj(5492,3165,3252,"Pick-lock"); wait(4) }
        obj(5492,3165,3252,"Climb-down"); wait(5)
        door(1530,3158,9640)
        walk(3160,9635)
        walk(3171,9622)
        door(1530,3171,9621)
        talk(1709,4,3); stage(k,35)
        door(1530,3171,9621)
        obj(15766,3166,9622,"Pick-lock")
        obj(15766,3166,9622,"Climb-down"); wait(5)
        val room=p.cell()!!
        suspend fun step(x:Int,y:Int) {
            val l=room.loc(x,y)
            walk(l.x,l.y)
        }
        step(2572,5189); step(2570,5189); npc(4301)
        step(2569,5189); obj(15731,"Squeeze-through"); wait(3)
        step(2569,5193)
        fun east() = findNpc(4303).location.x-room.base.x == 8
        until("eastbound guard",80) { east() }
        obj(15731,room.base.x+9,room.base.y+10,"Squeeze-through"); wait(3)
        step(2566,5196); npc(4302)
        until("guard facing east",80) { findNpc(4303).location.x==room.base.x+8 }
        talk(4341,1)
        step(2575,5195); step(2576,5195); wait(3); talk(4341,2)
        step(2566,5195); step(2566,5189); step(2577,5189)
        step(2577,5199); step(2577,5200); wait(3); talk(4341,2)
        step(2577,5195); step(2566,5195); step(2566,5201)
        obj(15757,"Listen-at"); say(); wait(3); stage(k,40)
        obj(1530,3174,9641,"Open"); wait(3)
        walk(3160,9635); door(1530,3158,9640); walk(3149,9652)
        obj(5493,"Climb-up"); wait(5)
        obj(15712,3161,3245,"Inspect"); say(); has(8870)
        walk(3171,3249); walk(3204,3213,120); walk(3208,3210)
        door(36844,3208,3211)
        obj(36687,"Climb-down"); wait(4)
        obj(6898,3219,9618,"Squeeze-through"); wait(4)
        obj(6912,3224,9603,"Squeeze-through"); wait(5)
        walk(3226,9573,120); walk(3221,9556)
        obj(5949,"Jump-across"); wait(10)
        obj(32944,"Enter"); wait(4)
        walk(3239,9525)
        obj(6673,3240,9525,"Climb"); wait(4)
        walk(3251,9516)
        obj(6657,"Talk-to"); say(1); wait(22)
        val walls=content.region.misthalin.lumbridge.quest.tearsofguthix.TearsOfGuthixGlobalTick
        tries=0
        while (q(k)==50 && tries++<60) {
            val w=walls.allWalls[walls.globalWallState.indexOf(1)]
            obj(6660,w.x,w.y,"Collect-from")
            wait(5)
        }
        wait(5); say(); stage(k,60); hasNot(8870)
        // Ordinary return to Lumbridge after the trip through the swamp.
        tele(3208,3210)
        door(36844,3208,3211)
        obj(36687,"Climb-down"); wait(4)
        talk(4337,1)
        obj(29355,"Climb-up"); wait(4)
        door(36844,3208,3211)
        walk(3222,3219); walk(3233,3242)
        walk(3238,3284,100)
        door(36913,3237,3284)
        walk(3229,3281)
        obj(15704,3228,3280,"Search"); say(1,1); has(8871)
        obj(15765,3230,3286,"Go-down"); wait(6); hasNot(8871)
        at(2023,5087)
        walk(2002,5089)
        repeat(4) { until("opponent") { p.fighting() }; kill() }
        stage(k,80)
        obj(15713,"Smash"); say(); stage(k,90)
        walk(2018,5089); walk(2015,5076); walk(2021,5061); walk(2028,5057)
        val qp=p.questRepository.points
        val thief=p.skills.getExperience(Skills.THIEVING)
        val range=p.skills.getExperience(Skills.RANGE)
        obj(15748,"Squeeze-through"); say(); finished(k)
        ok(p.questRepository.points==qp+1,"one quest point")
        ok(p.skills.getExperience(Skills.THIEVING)>=thief+2000,"Thieving reward")
        ok(p.skills.getExperience(Skills.RANGE)>=range+2000,"Ranged reward")
        at(3313,9612)
        obj(32952,3316,9601,"Open"); wait(3); at(2747,5374)
        obj(22945,2747,5375,"Open"); wait(3); at(3317,9603)
        npc(2084,"Follow"); wait(18); close()
        talk(2086,3); wait(3); at(3245,9648)
        obj(15763,3245,9649,"Squeeze-through"); wait(3); at(3245,9662)
        npc(4314,"Follow"); wait(3); at(3313,9612)
    }
}
