execute store success score #runReady drkfort run drako_fortress_lab start
execute if score #runReady drkfort matches 1 run scoreboard players set #started drkfort 1
execute if score #runReady drkfort matches 1 run tellraw @a[x=0,y=63,z=0,dx=95,dy=30,dz=116] {"text":"Expedição iniciada. Participantes registrados; restaure Correntes e Runas.","color":"gold"}
