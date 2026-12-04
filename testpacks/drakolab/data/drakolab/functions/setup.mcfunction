# Somente para o mundo descartavel DRAKO-LAB-02-COMBAT.
gamerule doMobSpawning false
gamerule doMobLoot false
gamerule doDaylightCycle false
time set noon
weather clear
fill -8 99 -8 8 99 8 minecraft:stone
fill -8 100 -8 8 106 8 minecraft:air
kill @e[tag=drakolab_target]
tp @s 0.5 100 0.5 0 0
spawnpoint @s 0 100 0
item replace entity @s weapon.mainhand with minecraft:diamond_sword
effect give @s minecraft:resistance 99999 4 true
effect give @s minecraft:saturation 99999 0 true
summon minecraft:husk 0.5 100 3 {Tags:["drakolab_target"],NoAI:1b,PersistenceRequired:1b,Silent:1b,Health:200f,Attributes:[{Name:"minecraft:generic.max_health",Base:200d}],CustomName:'{"text":"DRAKO LAB TARGET"}',CustomNameVisible:1b}
epicfight mode battle @s
tellraw @s {"text":"DRAKO LAB: alvo 200 HP; espada equipada. Use /function drakolab:report antes/depois de atacar.","color":"gold"}
function drakolab:report
