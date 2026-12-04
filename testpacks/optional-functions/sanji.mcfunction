# Requer Epic Sanji. Instalar explicitamente apenas no laboratorio com o addon.
function drakolab:setup
item replace entity @s weapon.mainhand with epicsanji:sanji
tellraw @s {"text":"DRAKO LAB: Epic Sanji equipado; alvo reiniciado para 200 HP.","color":"gold"}
