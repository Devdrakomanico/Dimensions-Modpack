execute as @a[tag=drako_accessory_probe] store result storage drakolab:accessories control.attackSpeed double 0.000001 run attribute @s minecraft:generic.attack_speed get 1000000
execute as @a[tag=drako_accessory_probe] store result storage drakolab:accessories control.movementSpeed double 0.000001 run attribute @s minecraft:generic.movement_speed get 1000000
execute as @a[tag=drako_accessory_probe] run curios replace hands 0 @s with artifacts:feral_claws
execute as @a[tag=drako_accessory_probe] run curios replace trinkets 0 @s with nameless_trinkets:speed_force
data modify storage drakolab:accessories ready set value 1b
tellraw @a[tag=drako_accessory_probe] {"text":"[LAB] Acessorios: baseline, equipado e controle registrados; itens reequipados para persistencia.","color":"green"}
