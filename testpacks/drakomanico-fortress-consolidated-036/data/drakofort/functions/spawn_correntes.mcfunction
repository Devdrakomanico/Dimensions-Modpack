summon minecraft:husk 14.5 65 40.5 {Tags:["drako_fort_enemy","drako_fort_c"],DeathLootTable:"drakofort:c_husk",PersistenceRequired:1b,CanPickUpLoot:0b,CustomName:'{"text":"Sentinela das Correntes","color":"gray"}',HandItems:[{id:"minecraft:stone_sword",Count:1b},{}],HandDropChances:[0.0f,0.0f]}
summon minecraft:husk 14.5 65 56.5 {Tags:["drako_fort_enemy","drako_fort_c"],DeathLootTable:"drakofort:c_husk",PersistenceRequired:1b,CanPickUpLoot:0b,CustomName:'{"text":"Sentinela das Correntes","color":"gray"}',HandItems:[{id:"minecraft:stone_sword",Count:1b},{}],HandDropChances:[0.0f,0.0f]}
summon minecraft:skeleton 20.5 65 48.5 {Tags:["drako_fort_enemy","drako_fort_c"],DeathLootTable:"drakofort:c_skeleton",PersistenceRequired:1b,CanPickUpLoot:0b,CustomName:'{"text":"Sentinela das Correntes","color":"gray"}',HandItems:[{id:"minecraft:bow",Count:1b},{}],HandDropChances:[0.0f,0.0f]}
scoreboard players set #cspawn drkfort 1

execute if score #hard drkfort matches 1 run summon minecraft:husk 14.5 65 48.5 {Tags:["drako_fort_enemy","drako_fort_c"],DeathLootTable:"drakofort:c_husk",PersistenceRequired:1b,CanPickUpLoot:0b,CustomName:'{"text":"Sentinela das Correntes","color":"gray"}',HandItems:[{id:"minecraft:stone_sword",Count:1b},{}],HandDropChances:[0.0f,0.0f]}
execute as @e[tag=drako_fort_c,tag=!drako_fort_bound] run drako_fortress_bind c
