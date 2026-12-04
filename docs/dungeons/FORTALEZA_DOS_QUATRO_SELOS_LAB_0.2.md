# Fortaleza dos Quatro Selos — candidato Lab0.2

Data: 30/11/2026. Continuação do blockout visual aprovado no chat. Escopo: conclusão, participação, recompensa e saída **somente em cópia descartável plana**. A construção e as seis fotografias da Lab0.1 continuam válidas como evidência visual histórica; esta etapa não muda a geometria nem produz novas fotografias.

## Comportamento preparado

- Core candidato `0.17.0-lab.1`, bridge desativada por padrão; requer `-Ddrako.fortress.lab=true` e scoreboard de construção da Fortaleza. As instâncias habituais continuam no Core0.16.0.
- Início registra de um a quatro personagens reais em sobrevivência/aventura dentro da região de laboratório. Espectadores e criativos não entram na lista. A lista fica congelada; reconexão não adiciona participantes.
- A confirmação de conclusão exige os dois selos, portão, encontro e recibo nativo de morte. A ausência da entidade por descarregamento não vale vitória. São os mecanismos já existentes do datapack, ligados ao Core por comando de servidor.
- Prêmio provisório: **80 XP do Legado**, reutilizando `ProfileStore.claimAdventureReward`, inclusive seu recibo de expedição. Nenhum segundo sistema de XP ou recompensa em itens foi introduzido.
- Participantes conectados recebem a tentativa de resgate na conclusão; quem estava desconectado pode receber ao entrar novamente ou usar a saída. Repetir não concede novamente. Outro personagem da mesma conta não herda a elegibilidade.
- Usar a saída antes de concluir registra desistência e perde o prêmio dessa expedição. Desconectar por si só não é desistência.
- Saída procura espaço com piso de pedra negra polida e dois blocos de ar, em posição conhecida do pátio. Obstrução mantém o jogador no lugar sem alterar participação ou equipamento. Dados de recompensa protegidos não impedem uma saída física segura.
- Uma expedição por cópia de laboratório; não há reset automático, instâncias de grupo, seleção de dificuldade ou aplicação em geração natural.

## Limites e recuperação

O datapack é autoridade de mecanismos neste protótipo opt-in; operadores podem alterar scoreboards ou forjar recibos. Isso não é endurecimento anticheat para distribuição pública. A função `drakofort:build` continua destrutiva e não deve ser usada em outro mundo.

XP e recibo são serializados juntos no ProfileStore. O estado da expedição fica em SavedData próprio; não há transação de sistema de arquivos envolvendo os dois arquivos nem garantia contra corrupção arbitrária ou queda de energia. Dados desconhecidos/malformados são preservados e bloqueiam prêmio. Não apague o registro para tentar liberar recompensa.

Se a morte foi registrada no scoreboard mas a finalização falhou transitoriamente, um operador do **laboratório habilitado** pode repetir `/drako_fortress_lab finish`. O recibo central continua impedindo repetição de XP. Verifique os dados protegidos antes de repetir; não restaure arquivos isolados de versões diferentes.

## Fontes e execução

- `scripts/Build-FortressCore.ps1`: build explícito do candidato; não atualiza manifestos de instalação.
- `scripts/Build-FortressTrial.py`: deriva pack separado de Lab0.1 em `testpacks/drakomanico-fortress-trial-0.2`.
- `scripts/Run-FortressTrial.py probe` e depois `resume`: servidor localhost em cópia nova, fechamento `stop`, segunda inicialização do mesmo mundo para conferir persistência real.
- `reports/fortress-lab/core-candidate.json`: identidade/hash do JAR.
- `reports/fortress-lab/trial-probe.json` e `trial-resume.json`: resultados reais. A existência de código de teste não significa teste aprovado; confira `success`, erros e salvamento nesses arquivos.
- `local/fortress-trial-runtime-03/DRAKO-FORTALEZA-TRIAL-03`: cópia alterada pelas provas, **não um mundo pronto para jogador**.

## Validação e pendências

Build candidato: 84 testes JUnit, zero falhas/erros. Seis novos testes cobrem lista congelada, conclusão persistente, desistência, limites e preservação de dados inválidos.

Execução concluída: um GameTest nativo passou no primeiro processo (165 ms de corpo do teste) e a verificação de persistência passou no segundo processo (75 ms). Esses tempos não são benchmark de TPS/FPS. Ambos encerraram com `stop`, salvamento de todas as dimensões e exit0. O Wroughtnaut vivo não concluiu o encontro; depois de dano administrativo `generic_kill`, o loot/recibo real acionou a conclusão. Os dois marcadores nativos passaram. Não houve falhas de carregamento das funções da Fortaleza.

Verificação consolidada: `reports/fortress-lab/trial-validation.json`, produzida por `scripts/Verify-FortressTrial.py`. Inclui hashes do candidato e comparação dos JARs e configurações selecionadas das instâncias habituais com a auditoria anterior.

A prova GameTest usa jogadores simulados sem conexão TCP e flags de conclusão sintéticas para isolar o fluxo de participação/XP/saída. A segunda inicialização confere o recibo já pago e um participante ainda pendente em dados efetivamente salvos pelo processo anterior. Isso não homologa combate humano ou LAN. O ensaio nativo separado usa dano administrativo no Wroughtnaut; quando aprovado, prova apenas o callback/loot de morte, não armas, magias ou balanceamento.

Primeira inicialização do novo launcher falhou ao criar seletor/socket local do Java: faltava o parâmetro de diretório de sockets já utilizado pelo harness antigo. A falha foi preservada em `local/fortress-trial-runtime`; nova cópia `-03` recebe o parâmetro corrigido. Avisos de recursos de mods de terceiros devem continuar distinguíveis de falhas da Fortaleza.

Continuam pendentes: percurso humano completo solo, morte/respawn e desistência em combate, dois jogadores reais em LAN, compatibilidade das armas/magias contra o guardião, balanceamento de 80 XP, performance, acabamento monumental e integração futura com Atlas/objetivos. Nenhum mod novo, save pessoal ou worldgen global foi alterado. Kill Shatter permanece questão separada e aberta.
