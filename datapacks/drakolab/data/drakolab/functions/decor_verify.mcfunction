# Read-only block assertions in the disposable gallery; no reward/progression edits.
scoreboard objectives add drako_decor dummy
execute store success score #seal drako_decor if block 43 103 38 drakomanico_core:selo_carmesim[facing=north]
execute store success score #urn drako_decor if block 40 103 37 supplementaries:urn
execute store success score #chipped drako_decor if block 36 100 27 chipped:angry_blackstone
execute store success score #brazier drako_decor if block 37 100 33 decorative_blocks:brazier[lit=true]
execute store success score #furniture drako_decor if block 36 100 21 mcwfurnitures:dark_oak_bookshelf
execute store success score #door drako_decor if block 41 100 16 mcwdoors:dark_oak_mystic_door
execute store success score #window drako_decor if block 32 102 26 mcwwindows:blackstone_brick_gothic
execute store success score #roof drako_decor if block 32 107 20 mcwroofs:blackstone_steep_roof
execute store success score #fence drako_decor if block 45 100 16 mcwfences:blackstone_railing_gate
execute store success score #light drako_decor if block 35 101 17 mcwlights:bell_lantern
tellraw @s {"text":"Galeria: verificações de blocos registradas no scoreboard drako_decor.","color":"gold"}
