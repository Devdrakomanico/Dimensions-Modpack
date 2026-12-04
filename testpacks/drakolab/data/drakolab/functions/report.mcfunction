execute if entity @e[tag=drakolab_target] run tellraw @s [{"text":"DRAKO LAB target HP: ","color":"aqua"},{"nbt":"Health","entity":"@e[tag=drakolab_target,limit=1,sort=nearest]"}]
execute unless entity @e[tag=drakolab_target] run tellraw @s {"text":"DRAKO LAB: alvo ausente ou derrotado.","color":"red"}
