# Leitura apenas; nao move jogador/alvo, nao concede carga ou causa dano.
execute store result score #now drako_audit run data get entity @e[tag=drakolab_target,limit=1] Health 1000
execute unless score #now drako_audit = #last drako_audit as @a run function drakolab:report
scoreboard players operation #last drako_audit = #now drako_audit
execute if entity @e[tag=drakolab_target,limit=1] run schedule function drakolab:audit_watch 5t replace
