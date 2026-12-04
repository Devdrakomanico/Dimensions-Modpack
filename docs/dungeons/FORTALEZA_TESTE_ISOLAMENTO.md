# Teste de viabilidade — Fortaleza em dimensão própria

Preparação de 30/11/2026, inicialmente sem execução. Depois o usuário autorizou a prova nativa descrita abaixo. Estado atual **VALIDAÇÃO NATIVA PARCIAL**; sem comprovação de ganho de desempenho ou proteção.

## Atualização: execução posteriormente autorizada

O usuário autorizou testar após a preparação. Foram iniciados dois processos Forge, somente servidor, em `local/fortress-isolation-runtime-01`, porta127.0.0.1:25586, online-mode=true, sem RCON e sem jogadores. Core0.16.0 e conteúdo fixado do laboratório de servidor, sem trocar as instâncias habituais. O mundo é uma nova cópia descartável; recebeu o scaffold somente nessa cópia.

A dimensão foi reconhecida pelos codecs nativos. A construção executou791 comandos e recebeu os três ajustes de luz existentes; oito amostras de geometria passaram. Um bloco de controle nas mesmas coordenadas ficou separado do Overworld. Foram criados os guardas nativos das duas alas; não houve percurso, combate humano, boss ou concessão de XP.

O primeiro ensaio observou12 dos13 marcadores esperados e terminou com asserção de teste falhando, embora o servidor tenha salvado/encerrado normalmente. A consulta de inimigos inicialmente não possuía restrição espacial e não comprovava isolamento por dimensão. Ela foi corrigida para contexto e distância explícitos; não esconder essa falha nem interpretá-la como vazamento de monstros.

No segundo processo, o marcador e os inimigos persistiram; a consulta restrita à dimensão confirmou ausência dos inimigos da Fortaleza no Overworld. As12 verificações dirigidas dessa retomada passaram, incluindo oito verificações de geometria repetidas. Isso não significa12 testes de gameplay ou isolamento completo do controlador atual. Na migração, auditar TODOS os seletores do datapack, principalmente recibos de morte, além do bridge hardcoded.

Nos dois ensaios o carregamento forçado temporário da dimensão foi removido e a consulta retornou zero chunks forçados. Após25s o ponto de controle continuou carregado no primeiro processo, mas **estava descarregado no segundo**. Houve observação nativa de descarregamento, com comportamento variável entre preparação e retomada; não foi comprovado prazo garantido, descarregamento de todos os chunks ou liberação de memória. Não confundir ausência de tickets forçados com ausência de chunks carregados ou redução de trabalho de simulação. Validar o ciclo completo com jogadores antes de prometer otimização.

Ambos os servidores receberam `stop`, salvaram todas as dimensões e encerraram com exit0, sem finalização forçada. Evidência: `reports/fortress-isolation-test/native-probe.json`, `native-resume.json` e `validation.json`, logs locais preservados. Scripts: `Run-FortressIsolationProbe.py` e `Summarize-FortressIsolation.py`. A preparação original continua identificada como histórica; a folha de benchmark permanece vazia.

Conclusão: base de dimensão/construção/persistência tecnicamente viável, **validação parcial**. Proteção, transferência/retorno de jogadores, ciclo de descarregamento com participantes, LAN real, grupos independentes e comparação A/B de FPS/TPS ainda pendentes. Nenhum ganho de desempenho estabelecido. Os requisitos e cenários abaixo continuam sendo o plano completo, não resultados já obtidos.

## Recorte

Uma expedição,1–4 jogadores, Normal, mesma Fortaleza e sete guardas/um boss do laboratório atual. Comparar a mesma cena no Overworld e em dimensão vazia própria com a Fortaleza previamente construída. A dimensão vazia tem custo de preparação, gravação e troca; não é otimização garantida. Múltiplos grupos independentes ficam fora desta primeira prova.

O scaffold em `testpacks/drakomanico-fortress-isolation-scaffold` contém SOMENTE JSONs de dimensão/tipo, derivados do padrão da Ruptura existente. Sem funções load/tick, entrada, construção, proteção ou teleporte automático. Não instalado em qualquer mundo. **Não teleportar jogadores ao vazio**: primeiro implementar plataforma, retorno e recuperação.

## Bloqueios reais antes de executar

`FortressLabBridge` usa explicitamente Overworld para região e saída. O scoreboard/controlador e os recibos da Lab0.2 ainda não isolam expedições por dimensão. Apenas copiar o datapack não torna a dungeon funcional em outra dimensão.

Reutilizar `ReturnPoint` e o recibo XP de `ProfileStore`; adaptar a ponte para dimensão/expedição explícitas e guardar retorno por jogador antes do teleporte. Validar piso e dois blocos de espaço livre, dimensão existente, fallback seguro e recuperação após desconexão/reinício. Falha na entrada deve manter o jogador na origem; falha na saída não pode conceder prêmio repetido nem perder inventário.

Construção somente na dimensão de teste, uma vez, antes de admitir jogadores; as funções de autoria alteram coordenadas fixas. Nunca executá-las automaticamente no Overworld. Não reciclar a arena da Ruptura Carmesim nem seus tickets ou dados de sessões.

Proteção no servidor deve cobrir quebra/colocação, explosões, pistões, líquidos/baldes, fogo, griefing de entidades e habilidades de mods. Liberar somente ações e posições de puzzles previstas. Adventure mode auxilia a experiência, mas não substitui a proteção. Não alterar gamerules do mundo principal. Testar explosão/colocação também junto aos limites; documentar qualquer mod que faça alteração direta não interceptada.

Carregamento temporário deve ser identificado por expedição e liberado no último retorno, cancelamento e recuperação de reinício. Nunca executar limpeza global de `/forceload` em mundo compartilhado. Sem ticket nosso, aguardar o descarregamento normal e verificar quem ainda mantém os chunks; não prometer descarregar tudo instantaneamente ou zerar RAM/VRAM.

## Cenários preparados

| Caso | Verificação |
|---|---|
| A | Fortaleza no Overworld: referência com mesma geometria/câmera/inimigos. |
| B | Solo na dimensão: separar ganho do cliente e custo do servidor; auditar tickets exteriores. |
| C | Todo o grupo dentro: começar com dois, depois quatro jogadores. |
| D | Um jogador fora: exploração, inventário, mobs e construções externas continuam normais. |
| E | Último jogador sai: retorno correto, prêmio único, nenhum ticket da expedição restante. |
| F | Desconexão/reinício: retorno recuperável, sem queda no vazio, duplicação ou perda de itens. |
| G | Tentativas de destruição e atalhos: proteção efetiva, puzzles utilizáveis, rota de fuga segura. |

No caso D o servidor precisa manter as regiões dos jogadores externos. Mesmo com todos dentro, spawn/carregadores/mods podem manter trabalho externo. Não pausar globalmente o Overworld. Dimensões adicionais, por si só, não distribuem automaticamente o processamento entre núcleos de CPU.

## Medição curta futura

Primeiro resolver os bloqueios e verificar os casos funcionais, depois medir. Usar cópias descartáveis, mesma versão/JARs, terreno pré-gerado, mesma resolução/câmera, distâncias de renderização/simulação, VSync/limitador, partículas e instrumentação. Separar cena parada de combate; registrar também inimigos vivos por cena. Não comparar dungeon vazia com Overworld cheio de mobs.

Referência inicial:60s de aquecimento e60s por amostra, três pares A/B em ordem A-B/B-A/A-B. É plano ajustável, não execução já feita. Usar JFR/F3+L/spark disponíveis conforme `docs/PERFORMANCE.md`, sem upload externo. Registrar FPS/frametime p95 do cliente, TPS/MSPT p95 do servidor, heap, chunks/entidades por dimensão e proprietários de tickets; VRAM somente se coletável. Medir separadamente a latência de entrada/retorno. Sem trocar FPS por desempenho do servidor na conclusão.

`reports/fortress-isolation-test/measurements-template.csv` contém só cabeçalho; células ausentes significam NÃO MEDIDO, nunca zero. Registrar hardware e hashes do ambiente quando executar, sem tokens/argumentos de autenticação.

## Critério de decisão

Prioridade: retorno/inventário/recompensa corretos, proteção eficaz, puzzles e jogador externo funcionando, zero tickets órfãos nossos. Falha nesses pontos reprova a integração mesmo se FPS aumentar.

Para performance, comparar medianas dos pares e picos de frametime/MSPT, com dispersão e estado das entidades. Ganho menor que a variação das repetições é inconclusivo; FPS limitado pode esconder diferenças. A dimensão pode ser útil pelo isolamento e controle dos encontros mesmo sem ganho mensurável, mas nesse caso não chamá-la de otimização comprovada. Regressão persistente exige investigação antes de aplicar.

## Arquivos e próxima ação

Especificação: `config/fortress-isolation-test.draft.json`. Preparação estática: `scripts/Prepare-FortressIsolationTest.py`. Evidência de preparação: `reports/fortress-isolation-test/preparation.json`. A checagem de JSON não valida os codecs nativos nem o comportamento dos mods.

Próxima implementação: adaptar ponte/retorno/proteção para a dimensão de teste e criar a plataforma, mantendo o mundo principal intacto; somente então iniciar o caso funcional B. Sem instalar mods, alterar saves pessoais ou executar benchmark neste pedido.
