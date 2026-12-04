execute store result score #before drkfort run scoreboard players get #rstep drkfort
setblock 86 65 42 minecraft:lever[face=floor,facing=north,powered=false]
scoreboard players set #cool drkfort 4
execute unless score #before drkfort matches 0 run scoreboard players set #rstep drkfort 0
execute unless score #before drkfort matches 0 run title @a[x=0,y=63,z=0,dx=95,dy=30,dz=95] actionbar {"text":"Sequência reiniciada. Consulte a inscrição.","color":"red"}
execute if score #before drkfort matches 0 run scoreboard players add #rstep drkfort 1
execute if score #before drkfort matches 0 run playsound minecraft:block.note_block.chime master @a[x=0,y=63,z=0,dx=95,dy=30,dz=95] 86 66 42 .4 1
execute if score #rstep drkfort matches 3 run function drakofort:solved_r
