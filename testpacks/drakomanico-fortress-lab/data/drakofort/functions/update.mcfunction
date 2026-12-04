execute if score #cool drkfort matches 1.. run scoreboard players remove #cool drkfort 1
execute if score #started drkfort matches 0 if block 48 65 84 minecraft:heavy_weighted_pressure_plate[power=1] run function drakofort:start
execute as @a[x=47,y=64,z=91,dx=2,dy=3,dz=2] if block 48 65 92 minecraft:light_weighted_pressure_plate unless block 48 65 92 minecraft:light_weighted_pressure_plate[power=0] run tp @s 48.5 65 108.5 180 0
execute if score #started drkfort matches 1 if score #cspawn drkfort matches 0 if entity @a[x=4,y=64,z=33,dx=19,dy=12,dz=29] run function drakofort:spawn_correntes
execute if score #started drkfort matches 1 if score #rspawn drkfort matches 0 if entity @a[x=73,y=64,z=33,dx=16,dy=12,dz=29] run function drakofort:spawn_runas
execute as @e[type=minecraft:item,nbt={Item:{id:"minecraft:paper",tag:{drako_fort_death:"c"}}}] run function drakofort:death_correntes
execute as @e[type=minecraft:item,nbt={Item:{id:"minecraft:paper",tag:{drako_fort_death:"r"}}}] run function drakofort:death_runas
execute as @e[type=minecraft:item,nbt={Item:{id:"minecraft:paper",tag:{drako_fort_death:"boss"}}}] run function drakofort:death_boss
execute if score #started drkfort matches 1 if score #cpuzzle drkfort matches 0 if score #cool drkfort matches 0 if block 6 65 42 minecraft:lever[powered=true] run function drakofort:input/c0
execute if score #started drkfort matches 1 if score #cpuzzle drkfort matches 0 if score #cool drkfort matches 0 if block 6 65 48 minecraft:lever[powered=true] run function drakofort:input/c1
execute if score #started drkfort matches 1 if score #cpuzzle drkfort matches 0 if score #cool drkfort matches 0 if block 6 65 56 minecraft:lever[powered=true] run function drakofort:input/c2
execute if score #cdoor drkfort matches 0 if score #cpuzzle drkfort matches 1 if score #ckill drkfort matches 3 if score #cspawn drkfort matches 1 run function drakofort:open_c
execute if score #cdoor drkfort matches 1 if score #cseal drkfort matches 0 if block 1 65 48 minecraft:light_weighted_pressure_plate unless block 1 65 48 minecraft:light_weighted_pressure_plate[power=0] run function drakofort:seal_c
execute if score #started drkfort matches 1 if score #rpuzzle drkfort matches 0 if score #cool drkfort matches 0 if block 86 65 42 minecraft:lever[powered=true] run function drakofort:input/r0
execute if score #started drkfort matches 1 if score #rpuzzle drkfort matches 0 if score #cool drkfort matches 0 if block 86 65 48 minecraft:lever[powered=true] run function drakofort:input/r1
execute if score #started drkfort matches 1 if score #rpuzzle drkfort matches 0 if score #cool drkfort matches 0 if block 86 65 58 minecraft:lever[powered=true] run function drakofort:input/r2
execute if score #rdoor drkfort matches 0 if score #rpuzzle drkfort matches 1 if score #rkill drkfort matches 4 if score #rspawn drkfort matches 1 run function drakofort:open_r
execute if score #rdoor drkfort matches 1 if score #rseal drkfort matches 0 if block 93 65 48 minecraft:light_weighted_pressure_plate unless block 93 65 48 minecraft:light_weighted_pressure_plate[power=0] run function drakofort:seal_r
execute if score #gate drkfort matches 0 if score #cseal drkfort matches 1 if score #rseal drkfort matches 1 run function drakofort:open_gate
execute if score #gate drkfort matches 1 if score #boss drkfort matches 0 if block 48 65 28 minecraft:heavy_weighted_pressure_plate[power=1] run function drakofort:spawn_boss
