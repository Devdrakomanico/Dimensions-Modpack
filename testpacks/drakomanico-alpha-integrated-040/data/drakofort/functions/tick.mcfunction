execute in drako_fort_test:fortress if entity @e[type=minecraft:marker,tag=drako_fort_anchor,limit=1] run scoreboard players add #clock drkfort 1
execute if score #clock drkfort matches 5.. in drako_fort_test:fortress if entity @a[x=-4,y=63,z=-4,dx=104,dy=34,dz=121] run function drakofort:update
execute if score #clock drkfort matches 5.. run scoreboard players set #clock drkfort 0
