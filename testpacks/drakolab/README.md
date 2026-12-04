# Arena de diagnóstico 1.20.1

Datapack de teste, fora do conteúdo distribuído do modpack. Usar exclusivamente no mundo descartável `DRAKO-LAB-02-COMBAT` da instância de laboratório, com comandos habilitados e Epic Fight 20.6.5.

Copiar a pasta `drakolab` para `saves/DRAKO-LAB-02-COMBAT/datapacks`, executar `/reload` e conferir `/datapack list`. Se necessário, habilitar `file/drakolab`.

`/function drakolab:setup` altera regras do mundo, limpa uma área pequena nas coordenadas 0/100/0, coloca uma plataforma, teleporta o executor, equipa espada, concede efeitos de proteção e habilidades de teste, e cria um husk sem IA com 200 HP. Executar somente como jogador, nesse mundo. Não usar em mundos pessoais: os blocos da área são substituídos. Não importar automaticamente no Mundo Natal ou na campanha futura.

`/function drakolab:report` mostra a vida do alvo. Anotar o valor antes e depois de cada ataque. Reiniciar `setup` restaura o cenário e remove apenas entidades marcadas como alvos desse teste. O datapack não comprova sozinho animação, habilidade, sincronização ou estabilidade; esses resultados devem ser observados e registrados.

Funções que dependem de addons ficam em `testpacks/optional-functions` e não devem ser copiadas automaticamente. Copiar apenas a função do addon presente para `data/drakolab/functions` no mundo de teste. Infernal Gainer foi desativado da base cooperativa após falhar no servidor dedicado. O setup desativa drops de mobs somente nesse mundo de teste para evitar loot extra ao reiniciar o alvo.
