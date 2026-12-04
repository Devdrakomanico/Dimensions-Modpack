# Disposable UI fixture; temporary materials/book only, never a personal save.
give @s minecraft:oak_planks 2
createSpellBook 1 randomize
tellraw @s {"text":"Fixture de interface: 2 tábuas e 1 grimório nativo. O laboratório será restaurado ao checkpoint ao terminar.","color":"gold"}
