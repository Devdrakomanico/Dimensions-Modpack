summon mowziesmobs:ferrous_wroughtnaut 48.5 65 16.5 {Tags:["drako_fort_enemy","drako_fort_boss"],DeathLootTable:"drakofort:boss",PersistenceRequired:1b,CustomName:'{"text":"Avatar provisório do Vigia","color":"dark_red"}',CustomNameVisible:1b}
scoreboard players set #boss drkfort 1

execute as @e[tag=drako_fort_boss,tag=!drako_fort_bound] run drako_fortress_bind boss
