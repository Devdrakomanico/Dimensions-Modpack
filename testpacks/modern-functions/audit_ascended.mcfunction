# Arena descartavel; dano e habilidade precisam ser acionados pelo jogador.
function drakolab:setup
tp @s 0.5 100 1.25 0 0
item replace entity @s weapon.mainhand with ascended_arts:skysplitter_jian
say DRAKO-AUDIT-20261125: Ascended Skysplitter, target 200 HP, distance 1.75 blocks
drako perfil
function drakolab:report
