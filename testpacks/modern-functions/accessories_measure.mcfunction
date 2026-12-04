execute as @a[tag=drako_accessory_probe] store result storage drakolab:accessories equipped.attackSpeed double 0.000001 run attribute @s minecraft:generic.attack_speed get 1000000
execute as @a[tag=drako_accessory_probe] store result storage drakolab:accessories equipped.movementSpeed double 0.000001 run attribute @s minecraft:generic.movement_speed get 1000000
execute as @a[tag=drako_accessory_probe] run curios replace hands 0 @s with minecraft:air
execute as @a[tag=drako_accessory_probe] run curios replace trinkets 0 @s with minecraft:air
schedule function drakolab:accessories_control 40t replace
