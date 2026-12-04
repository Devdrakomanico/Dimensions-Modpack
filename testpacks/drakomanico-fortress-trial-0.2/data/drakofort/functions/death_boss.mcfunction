kill @s
scoreboard players set #complete drkfort 1
execute store success score #coreFinished drkfort run drako_fortress_lab finish
execute if score #coreFinished drkfort matches 1 run tellraw @a[x=0,y=63,z=0,dx=95,dy=30,dz=116] {"text":"Fortaleza concluída. Participantes elegíveis recebem 80 XP do Legado uma única vez.","color":"gold"}
execute if score #coreFinished drkfort matches 1 run playsound minecraft:ui.toast.challenge_complete master @a[x=0,y=63,z=0,dx=95,dy=30,dz=116] 48 65 16 .5 1
