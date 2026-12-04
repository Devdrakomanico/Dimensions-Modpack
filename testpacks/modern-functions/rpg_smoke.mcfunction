# One confirmed hostile kill (10 Core XP at default settings), then one NoAI kill (0 XP).
# Operator-only disposable lab fixture. No weapon combat, grants, item loot or PvP.
summon minecraft:husk 8.5 100 16.5 {Tags:["drako_rpg_reward_probe"],Silent:1b,Health:1.0f,PersistenceRequired:1b,DeathLootTable:"minecraft:empty",Attributes:[{Name:"minecraft:generic.max_health",Base:20.0d}]}
damage @e[type=minecraft:husk,tag=drako_rpg_reward_probe,limit=1] 2 minecraft:player_attack by @s
summon minecraft:husk 10.5 100 16.5 {Tags:["drako_rpg_noai_probe"],NoAI:1b,Silent:1b,Health:1.0f,PersistenceRequired:1b,DeathLootTable:"minecraft:empty",Attributes:[{Name:"minecraft:generic.max_health",Base:20.0d}]}
damage @e[type=minecraft:husk,tag=drako_rpg_noai_probe,limit=1] 2 minecraft:player_attack by @s
