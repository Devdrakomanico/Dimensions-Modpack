kill @s
scoreboard players set #complete drkfort 1
tellraw @a[x=0,y=63,z=0,dx=95,dy=30,dz=116] {"text":"Fortaleza concluída — protótipo de laboratório. Recompensa de conclusão ainda desativada; loot segue o mob-base.","color":"gold"}
playsound minecraft:ui.toast.challenge_complete master @a[x=0,y=63,z=0,dx=95,dy=30,dz=116] 48 65 16 .5 1
