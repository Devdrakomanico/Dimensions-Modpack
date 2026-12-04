# Disposable local lab, hands/trinkets slot 0 initially empty. Does not touch the backpack.
tag @s add drako_accessory_probe
execute store result storage drakolab:accessories baseline.attackSpeed double 0.000001 run attribute @s minecraft:generic.attack_speed get 1000000
execute store result storage drakolab:accessories baseline.movementSpeed double 0.000001 run attribute @s minecraft:generic.movement_speed get 1000000
curios replace hands 0 @s with artifacts:feral_claws
curios replace trinkets 0 @s with nameless_trinkets:speed_force
schedule function drakolab:accessories_measure 40t replace
