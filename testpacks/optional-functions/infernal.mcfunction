# Requer Infernal Gainer; nao incluir na base cooperativa enquanto incompatível.
function drakolab:setup
item replace entity @s weapon.mainhand with epicfight:infernal_gainer
tellraw @s {"text":"DRAKO LAB: Infernal Gainer equipado. Alvo reiniciado para 200 HP.","color":"gold"}
