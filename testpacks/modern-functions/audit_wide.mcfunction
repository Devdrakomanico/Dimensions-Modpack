# Somente arena descartavel. Teste de habilidade em criativo, nao balanceamento.
schedule clear drakolab:audit_watch
function drakolab:setup
fill -32 99 -32 32 99 32 minecraft:stone
fill -32 100 -32 32 105 32 minecraft:air
attribute @e[tag=drakolab_target,limit=1] minecraft:generic.max_health base set 1024
attribute @e[tag=drakolab_target,limit=1] minecraft:generic.knockback_resistance base set 1
data modify entity @e[tag=drakolab_target,limit=1] Health set value 1024.0f
item replace entity @s weapon.mainhand with ascended_arts:skysplitter_jian
tp @s 0.5 100 1.25 0 0
gamemode creative @s
scoreboard objectives add drako_audit dummy
execute store result score #last drako_audit run data get entity @e[tag=drakolab_target,limit=1] Health 1000
say DRAKO-WIDE-20261125 START: creative skill trial; 65x65 arena; stationary target 1024HP; knockback resistance 1
function drakolab:report
schedule function drakolab:audit_watch 5t replace
