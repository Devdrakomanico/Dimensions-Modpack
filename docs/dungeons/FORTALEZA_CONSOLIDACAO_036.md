# Fortaleza dos Quatro Selos — consolidação036

02/12/2026. Candidato Core0.36.0-alpha.1. Consolida o **laboratório plano**: seleção, encontros, conclusão, prêmio e saída. Não apresenta a prova anterior de dimensão própria como instância completa. A proteção dimensional continua separada e não protege este cenário plano contra quebra por jogador.

## Preparação e dificuldade

Hub > Poderes > Rupturas > FORTALEZA. Normal/Difícil são prévias; CONFIRMAR ESCOLHA envia o pedido ao servidor e mostra a confirmação pelo chat. Cada jogador precisa confirmar individualmente no cenário, em sobrevivência/aventura e desmontado. O servidor rejeita escolhas divergentes, personagem alterado, grupo vazio ou acima de4. Público não recebe comando de conclusão ou ligação de inimigos.

INICIAR ou a placa do pátio valida os participantes presentes e congela o snapshot. Entradas tardias não entram no recibo. Logout antes de iniciar apaga a prontidão; depois de iniciar preserva a participação para reconexão. STATUS consulta a sessão real, não a prévia do cliente.

| Snapshot | Normal | Difícil |
|---|---|---|
| Base do laboratório |45 manual|45 manual|
| Recomendado |45|50|
| Correntes |3guardas|4guardas|
| Runas |4guardas|5guardas|
| Vida dos guardas |baseline|baseline×1,15|
| Dano dos guardas |baseline|baseline×1,10|
| Boss |1Wroughtnaut provisório|mesmo boss, sem multiplicador extra|
| Prêmio por personagem elegível |80XP|100XP|

Base45 é fixture explícita, não nível físico resolvido do Atlas, nem requisito de entrada. Os limiares de caçada035 não são usados para inventar a região da Fortaleza. No planejamento geral, Difícil continua base+5 limitado a100. Grupo não multiplica os guardas ou o prêmio individual. Uma expedição por cópia; sem reset automático e sem grupos simultâneos independentes.

## Encontros e puzzles

Pack036 separado preserva construção/puzzles anteriores. Cada mob gerado recebe vínculo servidor→UUID→função(c/r/boss)→expedição. As metas das portas vêm do snapshot3/4 ou4/5. O Core confere morte não cancelada após o evento, conta uma vez e persiste inimigos vivos/contadores. Desaparecer, descarregar ou repetir evento não equivale a matar.

O progresso deixou de depender de papéis derrubados. As loot tables continuam delegando ao loot nativo, sem o papel de contador. doMobLoot=false não impede registrar a morte; os drops materiais ainda respeitam a regra vanilla. Boss só conclui com os guardas registrados derrotados e os selos/portão confirmados. Scoreboard sozinho não libera o prêmio nas sessões novas.

O bônus de vida usa UUID próprio, multiplicação total da vida existente e aplicação única no vínculo. Preserva bônus externos e não se acumula num segundo bind. Esqueletos também recebem o fator de dano pelo evento atribuído ao mob. Não altera velocidade, alcance, hitbox, moveset ou atributos do boss. O perfil035 exclui guardas nomeados/com tags da Fortaleza, evitando dupla escala.

## Recompensa e retorno

O prêmio80/100 vem do snapshot persistido, nunca do botão/scoreboard. Usa o recibo central `ProfileStore.claimAdventureReward`, sem nova moeda/XP paralela. Cada proprietário e identidade de personagem devem corresponder à inscrição. Reconectar ou repetir resgate não paga de novo; prêmios elegíveis offline ficam pendentes. Desistir ou morrer antes da conclusão retira elegibilidade. Morte depois da conclusão não desfaz o prêmio já conquistado.

A saída procura piso de blackstone polida e dois blocos de ar no pátio, antes de mover/retirar participação. Obstrução não teleporta nem consome a participação. Após teleporte válido envia a XP vanilla inalterada ao cliente. Inventário e níveis vanilla são mantidos nesse retorno; morte segue keepInventory do mundo (o laboratório usa true). Registro de expedição protegido não deve impedir a saída física válida.

O retorno aqui é ao pátio do mesmo laboratório, **não** retorno arbitrário entre dimensões. A implementação dimensional completa, tickets por instância, entrada vinculada a região real, proteção geral e recuperação de todas as formas de teleporte continuam pendentes.

## Persistência e compatibilidade

FortressLabStore schema2 armazena plano versionado, elenco, desistências, contadores e UUIDs de inimigos vivos. Schema1 continua legado Normal/80XP, sem reinterpretar uma sessão anterior como Difícil. Dados futuros/inconsistentes ficam protegidos. ProfileStore, inventário e protocolos RPG anteriores não foram migrados. Prontidão pré-início é efêmera; snapshot iniciado é persistente.

Flags de funcionalidade do laboratório: `drako.fortress.lab=true` e `drako.fortress.selection=true`. São opt-in; a distribuição habitual não foi alterada. `drako.fortress.protection` pertence à dimensão de teste anterior, não ao terreno plano036. Não habilitar simultaneamente os packsLab0.1/trial0.2/036.

## Evidência

93JUnit. Ensaio Forge com entidades/classes reais e jogadores sintéticos percorre Normal e Difícil: concordância/rejeição de escolhas, snapshot congelado, spawn7/9, HP/dano, bônus externo de vida, bind idempotente, morte cancelada, metas, saída obstruída/desistência, boss com loot desligado, prêmio80/100 único, intruso rejeitado, inventário/nível24 preservados e serialização.

Outro processo Forge reinicia o mesmo mundo: plano Difícil e encontros concluídos persistem; um personagem já pago não recebe novamente, e outro personagem recebe100XP pendentes uma única vez. Preparação manual independente constrói a Fortaleza sem iniciar uma sessão. Todos encerram por save/stop normal. Relatórios em reports/fortress-036.

São ensaios de fluxo/eventos, não execução humana de puzzles, combate Epic Fight/magias, LAN ou benchmark. A primeira versão do ensaio passou, mas foi preservada em before-health-operation: a revisão posterior corrigiu a composição do bônus de vida com atributos externos e reexecutou a validação relevante. Sem novas screenshots036; testes práticos ficam com o usuário.

Na fixture, as mortes são eventos de validação com entidades reais e os selos são marcados administrativamente. Não comprova a morte animada do Wroughtnaut nem a solução humana dos puzzles. Esses pontos precisam do seu percurso prático.

## Cópias para seu teste

`scripts/Start-FortressFlowCandidate.ps1` abre A; `-Second` abre B; `-Menu` abre o menu. Duas cópias limpas, **DRAKO-FORTRESS-036-A/B**,87JARs, sem expedição iniciada. Criar/nomear o personagem e escolher o kit segue o fluxo normal. B é outra cópia para testar o segundo modo; o nome da cópia não força a dificuldade.

Builder é destrutivo somente na área fixaX-8..103/Z-8..116 e muda regras do mundo de laboratório. Não executar `function drakofort:build` em save pessoal. As cópias já estão construídas. Mantêm arsenal034; Core035 está incluído, mas caçada natural não é o objetivo deste cenário sem spawns ambientais. Não há promoção às instâncias habituais.
