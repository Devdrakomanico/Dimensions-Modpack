execute store result score #before drkfort run scoreboard players get #cstep drkfort
setblock 6 65 48 minecraft:lever[face=floor,facing=north,powered=false]
scoreboard players set #cool drkfort 4
execute unless score #before drkfort matches 1 run scoreboard players set #cstep drkfort 0
execute unless score #before drkfort matches 1 run title @a[x=0,y=63,z=0,dx=95,dy=30,dz=95] actionbar {"text":"Sequência reiniciada. Consulte a inscrição.","color":"red"}
execute if score #before drkfort matches 1 run scoreboard players add #cstep drkfort 1
execute if score #before drkfort matches 1 run playsound minecraft:block.note_block.chime master @a[x=0,y=63,z=0,dx=95,dy=30,dz=95] 6 66 48 .4 1
execute if score #cstep drkfort matches 3 run function drakofort:solved_c
