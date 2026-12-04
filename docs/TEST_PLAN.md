# Plano de testes

Estado corrente: menu/mundo e golpes singleplayer executados; dedicado iniciou; dois clientes conectaram por LAN no mesmo PC. Consulte B2_TEST_RESULTS.md para o escopo e as pendências. Preparação de arquivos não conta como teste de gameplay.

## T0 — Ferramentas e diagnóstico

Executar o script de inspeção; verificar JSON válido, runtime declarado e lista de JARs. Confirmar que ele não altera a instância. Executar `java -version` e `javac -version` pelo caminho explícito do JDK escolhido. Esses testes não substituem iniciar Minecraft ou compilar o mod.

## T1 — Inicialização

Em instância separada e mundo descartável: iniciar Forge sem mods, abrir mundo e fechar; repetir com Epic Fight; repetir ao adicionar cada addon. Verificar logs localmente e registrar somente trechos necessários, removendo informações privadas.

Aceite: sem crash ou erro impeditivo; combate básico responde; mundo reabre. Registrar o que foi realmente observado, inclusive limitações.

## T2 — Servidor dedicado e combate

Iniciar servidor dedicado; conectar um cliente; testar ataques, defesa, esquiva e habilidades; conectar dois clientes e repetir simultaneamente. Reconectar e reiniciar servidor. Verificar animação, dano e equipamentos nos dois clientes. Não considerar duas entidades simuladas equivalentes a dois clientes reais.

## T3 — Primeira Ruptura

Executar os 16 passos do cenário do documento mestre: personagem, base, equipamento inicial, Ruptura nível 50, criatura nível 50, habilidade Epic Fight, recompensa, retorno, depósito, fechamento e reabertura. Conferir personagem, construção, equipamento e progresso. Repetir em servidor dedicado e com dois jogadores.

## T4 — Falhas e integridade

Somente em cópia descartável: desconectar antes/durante/depois da transição; reiniciar e interromper servidor nos pontos de salvamento; repetir pedido de recompensa; tentar acesso concorrente ao personagem. Verificar recuperação sem perda nem duplicação, incluindo item depositado em baú antes da falha. Confirmar comportamento previsto para morte e transferência incompleta.

## T5 — Desempenho

Fixar versões, seed, distância de renderização/simulação, resolução e rota. Medir frame time, FPS, memória, TPS/MSPT e disco em exploração, combate e geração. Comparar antes/depois de cada alteração relevante. Não definir promessa de desempenho antes dessas medições.

## Como registrar uma execução

Para cada teste real, registrar: data, responsável, combinação de versões e hashes, cliente/servidor, jogadores reais, cenário, esperado, observado, resultado, evidência e limitações. Não publicar logs brutos com dados privados.

## T2-LAN — execução prioritária de diagnóstico

Usar a instância host e a cópia convidada, com nomes de jogador diferentes. Publicar o mundo descartável em Open to LAN, ler a porta atual e conectar a cópia por `127.0.0.1:PORTA`. Confirmar `/list` e as duas janelas. Este procedimento testa dois processos no mesmo PC, sem simular um teste entre máquinas.

Executar `/function drakolab:setup` no host ou convidado com comandos habilitados. A função não concede roll/guard: esses comandos podem falhar durante o carregamento inicial do registro de habilidades. Para investigá-los, executar separadamente em chat depois da entrada no mundo, sem acoplar ao carregamento da função básica. A função opcional `/function drakolab:sanji` exige o addon ativo. Conferir o resultado de `/function drakolab:report`; não confiar somente no aviso de preparação.

Registrar HP antes/depois do golpe, arma e jogador atacante. Repetir com espada e Sanji, observar a mesma entidade nas duas janelas, sair/reentrar com o convidado e verificar equipamento/posição e alvo. Salvar e reabrir o host para testar persistência. Não usar comandos `/damage` como prova de dano do mod. A aprovação LAN não substitui T2 no dedicado.